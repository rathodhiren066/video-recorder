#!/bin/bash
set -e
cd /tmp/proj
export JAVA_HOME=/tmp/sdk/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$PATH
BT=/tmp/sdk/android-14
AJ=/tmp/sdk/android-35/android.jar
CP=$(paste -sd: /tmp/mlk/jars.txt)

rm -rf build/classes-exp dex-exp build/exp-unsigned.apk build/exp-aligned.apk build/VideoRecorder-6.0-mlkit.apk
mkdir -p build/classes-exp
javac -encoding UTF-8 -nowarn -source 8 -target 8 -bootclasspath "$AJ" -classpath "libs/*:$CP" -d build/classes-exp src/com/instinct/videorecorder/*.java

$BT/aapt2 link -o build/base-exp.apk -I "$AJ" --manifest AndroidManifest-exp.xml -R build/res.zip -A assets-exp --min-sdk-version 24 --target-sdk-version 34 --auto-add-overlay
mkdir -p dex-exp
$BT/d8 --min-api 24 --lib "$AJ" --output dex-exp \
    $(find build/classes-exp -name '*.class') \
    libs/*.jar $(cat /tmp/mlk/jars-filtered.txt | tr "\n" " ")

python3 - <<'PY'
import zipfile, os
base = '/tmp/proj/build/base-exp.apk'
out = '/tmp/proj/build/exp-unsigned.apk'
zin = zipfile.ZipFile(base, 'r')
zout = zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    if item.filename in ('classes.dex',) or item.filename.startswith('lib/'):
        continue
    zout.writestr(item, zin.read(item.filename))
for name in sorted(os.listdir('/tmp/proj/dex-exp')):
    if name.endswith('.dex'):
        zout.write('/tmp/proj/dex-exp/' + name, name)
libs = {
    '/tmp/aar/jni/arm64-v8a/libmediapipe_tasks_vision_jni.so': 'lib/arm64-v8a/libmediapipe_tasks_vision_jni.so',
    '/tmp/aar/jni/armeabi-v7a/libmediapipe_tasks_vision_jni.so': 'lib/armeabi-v7a/libmediapipe_tasks_vision_jni.so',
    '/tmp/mlk/jni/arm64-v8a/libface_detector_v2_jni.so': 'lib/arm64-v8a/libface_detector_v2_jni.so',
    '/tmp/mlk/jni/armeabi-v7a/libface_detector_v2_jni.so': 'lib/armeabi-v7a/libface_detector_v2_jni.so',
}
for src, dst in libs.items():
    zout.write(src, dst)
zout.close()
zin.close()
print('unsigned', os.path.getsize(out))
PY

$BT/zipalign -f -p 4 build/exp-unsigned.apk build/exp-aligned.apk
$BT/apksigner sign --ks keystore.jks --ks-key-alias vr --ks-pass pass:vrpass123 --key-pass pass:vrpass123 \
    --out build/VideoRecorder-6.0-mlkit.apk build/exp-aligned.apk
$BT/apksigner verify --print-certs build/VideoRecorder-6.0-mlkit.apk | head -3
$BT/aapt2 dump badging build/VideoRecorder-6.0-mlkit.apk | head -2
ls -la build/VideoRecorder-6.0-mlkit.apk
sha256sum build/VideoRecorder-6.0-mlkit.apk
