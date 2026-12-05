$ErrorActionPreference='Stop'
$sdk='C:\Users\Indrajeet\AppData\Local\Android\Sdk'
$bt=Join-Path $sdk 'build-tools\36.0.0'
$jar=Join-Path $sdk 'platforms\android-34\android.jar'
$jdk='C:\Program Files\Android\Android Studio\jbr'
$env:JAVA_HOME=$jdk
New-Item -ItemType Directory -Force build-manual, build-manual\classes, build-manual\dex | Out-Null
& "$bt\aapt.exe" package -f -M app\src\main\AndroidManifest.xml -I $jar -S app\src\main\res -A app\src\main\assets -F build-manual\unsigned.apk
if ($LASTEXITCODE -ne 0) { throw 'Resource packaging failed' }
& "$jdk\bin\javac.exe" -encoding UTF-8 -source 8 -target 8 -classpath $jar -d build-manual\classes app\src\main\java\com\levelup\study\MainActivity.java
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed' }
$classes=Get-ChildItem build-manual\classes -Recurse -Filter '*.class' | ForEach-Object FullName
& "$bt\d8.bat" --min-api 23 --lib $jar --output build-manual\dex $classes
if ($LASTEXITCODE -ne 0) { throw 'Dex compilation failed' }
Push-Location build-manual\dex
& "$jdk\bin\jar.exe" uf ..\unsigned.apk classes.dex
Pop-Location
if ($LASTEXITCODE -ne 0) { throw 'Dex packaging failed' }
& "$bt\zipalign.exe" -f 4 build-manual\unsigned.apk build-manual\aligned.apk
if ($LASTEXITCODE -ne 0) { throw 'Alignment failed' }
if (!(Test-Path build-manual\debug.keystore)) { throw 'Signing key missing. Use the original signing key to preserve update compatibility.' }
if ($LASTEXITCODE -ne 0) { throw 'Key generation failed' }
& "$bt\apksigner.bat" sign --ks build-manual\debug.keystore --ks-key-alias levelup --ks-pass pass:android --key-pass pass:android --out build-manual\LevelUp.apk build-manual\aligned.apk
if ($LASTEXITCODE -ne 0) { throw 'Signing failed' }
& "$bt\apksigner.bat" verify --verbose build-manual\LevelUp.apk
if ($LASTEXITCODE -ne 0) { throw 'Verification failed' }
