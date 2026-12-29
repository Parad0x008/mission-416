#requires -Version 7.3
param([switch]$Preview)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
$sep=[IO.Path]::PathSeparator
if(Test-Path sdk/android-15){
    $env:JAVA_HOME=(Resolve-Path 'sdk/jdk-17*').Path
    $tools="$PWD/sdk/android-15"
    $android="$PWD/sdk/android-35/android.jar"
}else{
    $tools="$env:ANDROID_HOME/build-tools/35.0.0"
    $android="$env:ANDROID_HOME/platforms/android-35/android.jar"
}
$env:PATH="$env:JAVA_HOME/bin$sep$tools$sep$env:PATH"
$work="out/$([guid]::NewGuid().ToString('N'))"
New-Item -ItemType Directory "$work/classes","$work/tests" | Out-Null
$manifest=Get-Content AndroidManifest.xml -Raw
$version=([xml]$manifest).manifest.versionName
$apk="Mission416-v$version.apk"
$key='signing.p12'
if($Preview){
    $manifest=$manifest.Replace('android:label="Mission 416"','android:label="Mission 416 Preview"')
    $rename=@('--rename-manifest-package','app.mission.grid416.preview')
    $apk='Mission416-preview.apk'
    $key='out/preview.p12'
    $env:MISSION_PASS='android'
    if(!(Test-Path $key)){
        keytool -genkeypair -keystore $key -storepass:env MISSION_PASS -alias preview -keyalg RSA -validity 3650 -dname "CN=Preview"
    }
}else{
    $rename=@()
    if(!(Test-Path $key)){throw 'Missing local release key. Use -Preview for development.'}
    $env:MISSION_PASS=Get-Content signing.pass
}
$manifest | Set-Content "$work/AndroidManifest.xml"
aapt2 compile --dir res -o "$work/res.zip"
aapt2 link -o "$work/base.apk" -I $android --manifest "$work/AndroidManifest.xml" --java $work @rename "$work/res.zip"
$sources=(Get-ChildItem src/*.java).FullName
javac -encoding UTF-8 --release 8 -classpath $android -d "$work/classes" "$work/app/mission/grid416/R.java" @sources
$cp="$work/classes$sep$android"
javac --release 8 -cp $cp -d "$work/tests" tests/ProgressTest.java
java -ea -cp "$work/tests$sep$cp" app.mission.grid416.ProgressTest
jar cf "$work/code.jar" -C "$work/classes" .
java -cp "$tools/lib/d8.jar" com.android.tools.r8.R8 --release --pg-conf shrink.pro --min-api 26 --lib $android --output $work "$work/code.jar"
jar uf "$work/base.apk" -C $work classes.dex
zipalign -f 4 "$work/base.apk" "$work/aligned.apk"
java -jar "$tools/lib/apksigner.jar" sign --v1-signing-enabled false --ks $key --ks-pass env:MISSION_PASS --out $apk "$work/aligned.apk"
Remove-Item Env:MISSION_PASS
java -jar "$tools/lib/apksigner.jar" verify --verbose $apk
$permissions=aapt2 dump permissions $apk
if($permissions | Where-Object {$_ -match 'uses-permission' -and $_ -notmatch 'android\.permission\.(POST_NOTIFICATIONS|RECEIVE_BOOT_COMPLETED)\b'}){throw 'Unexpected permission in offline build'}
Get-FileHash $apk

