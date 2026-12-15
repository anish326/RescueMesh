$env:JAVA_HOME = Split-Path (Split-Path (Get-Command javac.exe).Source)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$sdk = $env:ANDROID_HOME
$bt = "$sdk/build-tools/36.0.0"
$jar = "$sdk/platforms/android-36/android.jar"
function Invoke-BuildStep($exe) {
    & $exe @args
    if ($LASTEXITCODE) { throw "$exe failed" }
}
New-Item -ItemType Directory -Force build/classes,build/dex | Out-Null
Invoke-BuildStep "$bt/aapt2.exe" compile --dir app/src/main/res -o build/res.zip
Invoke-BuildStep "$bt/aapt2.exe" link -I $jar --manifest app/src/main/AndroidManifest.xml -o build/base.apk build/res.zip
Invoke-BuildStep javac -encoding UTF-8 -source 8 -target 8 -classpath $jar -d build/classes app/src/main/java/org/rescuemesh/app/MainActivity.java
Invoke-BuildStep jar cf build/code.jar -C build/classes .
Invoke-BuildStep "$bt/d8.bat" --lib $jar --min-api 26 --output build/dex build/code.jar
Invoke-BuildStep jar uf build/base.apk -C build/dex classes.dex
Invoke-BuildStep "$bt/zipalign.exe" -f 4 build/base.apk build/aligned.apk
if (!(Test-Path build/debug.jks)) {
    Invoke-BuildStep keytool -genkeypair -keystore build/debug.jks -storepass android -keypass android -alias debug -keyalg RSA -validity 3650 -dname 'CN=Android Debug'
}
Invoke-BuildStep "$bt/apksigner.bat" sign --ks build/debug.jks --ks-pass pass:android --out build/RescueMesh.apk build/aligned.apk
Invoke-BuildStep "$bt/apksigner.bat" verify --verbose build/RescueMesh.apk
