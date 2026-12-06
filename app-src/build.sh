set -e
W=~/work; cd $W
[ -d jdk ] || { curl -fsSL -o jdk.tgz "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse" && mkdir jdk && tar xzf jdk.tgz -C jdk --strip-components=1 && rm jdk.tgz; }
[ -d gradle ] || { curl -fsSL -o g.zip https://services.gradle.org/distributions/gradle-8.11.1-bin.zip && unzip -q g.zip && mv gradle-8.11.1 gradle && rm g.zip; }
[ -d sdk/cmdline-tools ] || { mkdir -p sdk/cmdline-tools && curl -fsSL -o c.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip && unzip -q c.zip -d sdk/cmdline-tools && mv sdk/cmdline-tools/cmdline-tools sdk/cmdline-tools/latest && rm c.zip; }
export JAVA_HOME=$W/jdk
[ -d sdk/build-tools/36.0.0 ] || yes | sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=$W/sdk "platforms;android-36" "build-tools;36.0.0" >sdk.log 2>&1
[ -d site ] || git clone -q https://github.com/yaqeen-site-web/yaqeen-site-web.github.io site
python3 ~/work/app-src/assets.py
bash ~/work/app-src/setup_proj.sh
cd ~/work/proj && ~/work/gradle/bin/gradle --no-daemon assembleDebug && cp app/build/outputs/apk/debug/app-debug.apk ~/work/yaqeen-1.2-test.apk && echo BUILD_OK
