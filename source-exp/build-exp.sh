#!/bin/bash
set -e
cd /tmp/proj
export JAVA_HOME=/tmp/sdk/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$PATH
BT=/tmp/sdk/bt/android-14
AJ=/tmp/sdk/plat/android-35/android.jar
CP=$(paste -sd: /tmp/mlk/jars.txt)
VER="$1"

rm -rf build/classes-exp dex-exp build/exp-unsigned.apk build/exp-aligned.apk
mkdir -p build/classes-exp
javac -encoding UTF-8 -nowarn -source 8 -target 8 -bootclasspath "$AJ" -classpath "libs/*:$CP" -d build/classes-exp src/com/instinct/videorecorder/*.java
echo "compiled: $(find build/classes-exp -name '*.class' | wc -l) classes"

$BT/aapt2 link -o build/base-exp.apk -I "$AJ" --manifest AndroidManifest-exp.xml -R build/res.zip -A assets-exp --min-sdk-version 24 --target-sdk-version 34 --auto-add-overlay
mkdir -p dex-exp
# MediaPipe is left out of this build to keep the file small: his own report showed it at zero
# frames for a whole session, so its two native libraries and model files were dead weight.
LIBS=$(ls libs/*.jar | grep -v 'tasks-core-\|tasks-vision-')
$BT/d8 --min-api 24 --lib "$AJ" --output dex-exp \
    $(find build/classes-exp -name '*.class') \
    $LIBS $(cat /tmp/mlk/jars-filtered.txt | tr "\n" " ")
echo "dex: $(ls dex-exp | tr '\n' ' ')"

VER="$VER" python3 - <<'PY'
import zipfile, os
base='/tmp/proj/build/base-exp.apk'
out='/tmp/proj/build/exp-unsigned.apk'
zin=zipfile.ZipFile(base,'r'); zout=zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    if item.filename=='classes.dex' or item.filename.startswith('lib/'):
        continue
    zout.writestr(item, zin.read(item.filename))
for name in sorted(os.listdir('/tmp/proj/dex-exp')):
    if name.endswith('.dex'):
        zout.write('/tmp/proj/dex-exp/'+name, name)
libs={
 '/tmp/mlk/jni/arm64-v8a/libface_detector_v2_jni.so':'lib/arm64-v8a/libface_detector_v2_jni.so',
 '/tmp/mlk/jni/armeabi-v7a/libface_detector_v2_jni.so':'lib/armeabi-v7a/libface_detector_v2_jni.so',
}
for src,dst in libs.items():
    zout.write(src,dst)
zout.close(); zin.close()
print('unsigned', os.path.getsize(out))
PY

$BT/zipalign -f -p 4 build/exp-unsigned.apk build/exp-aligned.apk
$BT/apksigner sign --ks keystore.jks --ks-key-alias vr --ks-pass pass:vrpass123 --key-pass pass:vrpass123 \
    --out "build/VideoRecorder-$VER.apk" build/exp-aligned.apk
$BT/apksigner verify --print-certs "build/VideoRecorder-$VER.apk" | head -3
$BT/aapt2 dump badging "build/VideoRecorder-$VER.apk" | head -2
ls -la "build/VideoRecorder-$VER.apk"
sha256sum "build/VideoRecorder-$VER.apk"
