# BlueMoon - dong goi ban chay tren Windows, khong can cai Java.
# Ket qua: target\dong-goi\BlueMoon\BlueMoon.exe (jpackage --type app-image,
# khong can WiX). Can JDK 21 va Maven 3.9+. Huong dan: docs/setup.md, muc 8.
#
#   powershell -ExecutionPolicy Bypass -File scripts\dong-goi.ps1
#
# Khong dong goi config\db.properties vi tep nay chua mat khau; chi kem
# config\db.properties.example canh tep exe.

param(
    # Lenh Maven; ghi duong dan day du toi mvn.cmd neu Maven khong o PATH.
    [string]$Maven = "mvn",
    # Thu muc JDK 21, mac dinh lay bien moi truong JAVA_HOME.
    [string]$Jdk = $env:JAVA_HOME
)

$ErrorActionPreference = "Stop"
$Goc = Split-Path $PSScriptRoot -Parent
$ThuVien = Join-Path $Goc "target\dong-goi-thu-vien"
$Dich = Join-Path $Goc "target\dong-goi"
$UngDung = Join-Path $Dich "BlueMoon"

if (-not $Jdk) { throw "Chua dat JAVA_HOME (JDK 21); hoac them -Jdk <thu muc>." }
$JPackage = Join-Path $Jdk "bin\jpackage.exe"
if (-not (Test-Path $JPackage)) { throw "Khong thay $JPackage. Can JDK 21." }
if (-not (Get-Command $Maven -ErrorAction SilentlyContinue)) {
    throw "Khong thay Maven. Them -Maven <duong dan toi mvn.cmd>."
}
$env:JAVA_HOME = $Jdk

# Manifest cua BlueMoon.exe: them activeCodePage = UTF-8, giu nguyen phan con
# lai. Thieu muc nay, Java di kem doc duong dan theo bang ma ANSI cua may, nen
# de trong thu muc nhu "Do an" viet co dau thi exe thoat ngay, khong bao gi.
# Windows 10 ban 1903 tro len moi hieu muc nay; ban cu hon thi bo qua.
Add-Type -TypeDefinition @'
using System;
using System.ComponentModel;
using System.Runtime.InteropServices;
using System.Text;

public static class ManifestExe {
    private static readonly IntPtr Loai = (IntPtr) 24; // RT_MANIFEST
    private static readonly IntPtr Ten = (IntPtr) 1;

    private delegate bool GapNgonNgu(IntPtr m, IntPtr loai, IntPtr ten,
            ushort ngonNgu, IntPtr thamSo);

    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern IntPtr LoadLibraryEx(string tep, IntPtr h, uint co);
    [DllImport("kernel32.dll")]
    private static extern bool FreeLibrary(IntPtr m);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern bool EnumResourceLanguages(IntPtr m, IntPtr loai,
            IntPtr ten, GapNgonNgu gap, IntPtr thamSo);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern IntPtr FindResourceEx(IntPtr m, IntPtr loai,
            IntPtr ten, ushort ngonNgu);
    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern IntPtr LoadResource(IntPtr m, IntPtr r);
    [DllImport("kernel32.dll")]
    private static extern IntPtr LockResource(IntPtr r);
    [DllImport("kernel32.dll")]
    private static extern uint SizeofResource(IntPtr m, IntPtr r);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern IntPtr BeginUpdateResource(string tep, bool xoaHet);
    [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
    private static extern bool UpdateResource(IntPtr h, IntPtr loai,
            IntPtr ten, ushort ngonNgu, byte[] noiDung, uint soByte);
    [DllImport("kernel32.dll", SetLastError = true)]
    private static extern bool EndUpdateResource(IntPtr h, bool boQua);

    public static string Doc(string tep, out ushort ngonNgu) {
        // 0x22: chi doc tai nguyen, khong chay ma trong tep.
        IntPtr m = LoadLibraryEx(tep, IntPtr.Zero, 0x22);
        if (m == IntPtr.Zero) { throw new Win32Exception(); }
        try {
            int so = 0;
            ushort thay = 0;
            GapNgonNgu gap = (a, b, c, n, d) => { so++; thay = n; return true; };
            EnumResourceLanguages(m, Loai, Ten, gap, IntPtr.Zero);
            if (so != 1) {
                throw new InvalidOperationException(
                        "Can dung mot manifest trong exe, thay " + so + ".");
            }
            IntPtr r = FindResourceEx(m, Loai, Ten, thay);
            byte[] noiDung = new byte[SizeofResource(m, r)];
            Marshal.Copy(LockResource(LoadResource(m, r)), noiDung, 0,
                    noiDung.Length);
            ngonNgu = thay;
            return new UTF8Encoding(false).GetString(noiDung);
        } finally {
            FreeLibrary(m);
        }
    }

    public static void Ghi(string tep, ushort ngonNgu, string noiDung) {
        byte[] b = new UTF8Encoding(false).GetBytes(noiDung);
        IntPtr h = BeginUpdateResource(tep, false);
        if (h == IntPtr.Zero) { throw new Win32Exception(); }
        bool duoc = UpdateResource(h, Loai, Ten, ngonNgu, b, (uint) b.Length);
        int loi = Marshal.GetLastWin32Error();
        if (!EndUpdateResource(h, !duoc)) { throw new Win32Exception(); }
        if (!duoc) { throw new Win32Exception(loi); }
    }
}
'@

function Add-BangMaUtf8 {
    param([string]$Exe)
    [uint16]$NgonNgu = 0
    $Cu = [ManifestExe]::Doc($Exe, [ref]$NgonNgu)
    $Dong = "</asmv3:windowsSettings>"
    if ($Cu.Contains("activeCodePage") -or
            ($Cu -split [regex]::Escape($Dong)).Count -ne 2) {
        throw "Manifest cua exe khac mau da biet, xem lai Add-BangMaUtf8."
    }
    $Them = '<activeCodePage xmlns="http://schemas.microsoft.com/SMI/2019/WindowsSettings">UTF-8</activeCodePage>'
    $Moi = $Cu.Replace($Dong, $Them + $Dong)
    # jpackage dat tep exe o che do chi doc.
    $Tep = Get-Item $Exe
    $ChiDoc = $Tep.IsReadOnly
    $Tep.IsReadOnly = $false
    [ManifestExe]::Ghi($Exe, $NgonNgu, $Moi)
    if ([ManifestExe]::Doc($Exe, [ref]$NgonNgu) -cne $Moi) {
        throw "Khong ghi duoc manifest vao $Exe."
    }
    $Tep.IsReadOnly = $ChiDoc
}

Push-Location $Goc
try {
    # "clean" xoa ca ban dong goi cu trong target.
    & $Maven -B -q clean package dependency:copy-dependencies `
        "-DskipTests" "-DincludeScope=runtime" "-DoutputDirectory=$ThuVien"
    if ($LASTEXITCODE -ne 0) { throw "Maven loi, ma $LASTEXITCODE." }

    [xml]$Pom = Get-Content (Join-Path $Goc "pom.xml") -Raw
    $PhienBan = $Pom.project.version
    $TepJar = "bluemoon-$PhienBan.jar"
    Copy-Item (Join-Path $Goc "target\$TepJar") $ThuVien

    # user.dir: luon tim config\ canh BlueMoon.exe, du mo tep exe bang cach nao.
    & $JPackage --type app-image --name BlueMoon `
        --app-version ($PhienBan -replace "-.*$", "") `
        --input $ThuVien --main-jar $TepJar `
        --main-class com.bluemoon.Launcher --dest $Dich `
        --icon (Join-Path $PSScriptRoot "bluemoon.ico") `
        --java-options '-Duser.dir=$ROOTDIR'
    if ($LASTEXITCODE -ne 0) { throw "jpackage loi, ma $LASTEXITCODE." }
    Add-BangMaUtf8 (Join-Path $UngDung "BlueMoon.exe")

    $CauHinh = Join-Path $UngDung "config"
    New-Item -ItemType Directory -Force $CauHinh | Out-Null
    Copy-Item (Join-Path $Goc "config\*.example") $CauHinh

    # Chan cuoi: khong bao gio de lot tep cau hinh that vao ban dong goi.
    if (Get-ChildItem $UngDung -Recurse -Filter "db.properties") {
        throw "Ban dong goi co db.properties, khong duoc dua cho ai."
    }
    Write-Host "Xong: $(Join-Path $UngDung 'BlueMoon.exe')"
}
finally {
    Pop-Location
}
