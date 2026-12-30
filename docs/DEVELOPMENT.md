# Development (Linux, no Android Studio)
1. Install JDK 17 or 21 and Android "command line tools" (into $HOME/Android/Sdk/cmdline-tools/latest).
2. export ANDROID_HOME=$HOME/Android/Sdk
   export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools
3. sdkmanager --licenses
4. sdkmanager "platform-tools" "platforms;android-35" "build-tools;34.0.0"
5. ./gradlew assembleDebug
6. ./gradlew test
7. Turn on USB debugging on the phone, then: adb install -r app/build/outputs/apk/debug/app-debug.apk

## Signed release APK
1. Once: keytool -genkeypair -v -keystore ~/yoghurt.jks -alias yoghurt -keyalg RSA -keysize 2048 -validity 10000
2. export YOGHURT_KEYSTORE=$HOME/yoghurt.jks YOGHURT_STORE_PASSWORD=... YOGHURT_KEY_PASSWORD=...
3. ./gradlew assembleRelease (output: app/build/outputs/apk/release/)
Never commit the keystore or passwords. Back the keystore up: updates must be signed with the same key.
