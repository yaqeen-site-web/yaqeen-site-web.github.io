set -e
mkdir -p ~/work/proj/app/src/main; cd ~/work/proj
cp -r ~/work/app-src/main-src/. app/src/main/ 
cp ~/work/app-src/settings.gradle ~/work/app-src/build.gradle ~/work/app-src/gradle.properties .
cp ~/work/app-src/app.gradle app/build.gradle
echo "sdk.dir=$HOME/work/sdk" > local.properties
