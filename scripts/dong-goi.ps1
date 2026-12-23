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
