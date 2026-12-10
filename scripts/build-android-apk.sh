#!/bin/sh
set -eu

# Build from an explicit client revision in a disposable working directory.
repo=https://github.com/mcDandy/enterprise-messages-client.git
: "${ANDROID_CLIENT_REF:?Set ANDROID_CLIENT_REF}"
profile="${EMS_PROFILE:-production}"
case "$profile" in
    development)
        task=:app:assembleDebug
        apk=app/build/outputs/apk/debug/app-debug.apk
        filename=enterprise-messages.apk
        ;;
    production)
        task=:app:assembleRelease
        apk=app/build/outputs/apk/release/app-release-unsigned.apk
        filename=enterprise-messages-release-unsigned.apk
        ;;
    *) echo 'Invalid EMS_PROFILE' >&2; exit 1 ;;
esac
case "$ANDROID_CLIENT_REF" in
    -*|*[!A-Za-z0-9_./-]*) echo 'Invalid ANDROID_CLIENT_REF' >&2; exit 1 ;;
esac

work=$(mktemp -d)
output_tmp=''
cleanup() {
    rm -rf "$work"
    if [ -n "$output_tmp" ]; then rm -f "$output_tmp"; fi
}
trap cleanup EXIT
trap 'exit 1' HUP INT TERM

mkdir -p "$GRADLE_USER_HOME" "$ANDROID_USER_HOME"
git init -q "$work/client"
git -C "$work/client" remote add origin "$repo"
git -C "$work/client" fetch --depth=1 origin "$ANDROID_CLIENT_REF"
git -C "$work/client" checkout --detach FETCH_HEAD
revision=$(git -C "$work/client" rev-parse HEAD)
echo "Building Android client revision $revision"

java /opt/ems/ConfigureAndroidApk.java /client-config/android/res "$work/client" "$profile"
cd "$work/client"
sh ./gradlew "$task" --no-daemon --no-build-cache --max-workers=2
sh ./gradlew :app:generateJavadocs --no-daemon --no-build-cache --max-workers=2

test -s "$apk"
if [ "$profile" = production ]; then
    # Fail closed if a known development certificate leaked into the release APK.
    "$ANDROID_HOME/build-tools/36.0.0/aapt2" dump resources "$apk" > "$work/apk-resources.txt"
    if grep -Eq 'raw/devserver([[:space:]]|$)' "$work/apk-resources.txt"; then
        echo 'ERROR: Development certificate found in release APK.' >&2
        exit 1
    fi
fi
mkdir -p /output
output_tmp=$(mktemp "/output/.$filename.XXXXXX")
cp "$apk" "$output_tmp"
chmod 0644 "$output_tmp"
mv -f "$output_tmp" "/output/$filename"
output_tmp=''
echo "APK exported to /output/$filename"
if [ "$profile" = production ]; then
    echo 'Production APK must be signed with a separately managed Android signing key before installation.'
fi

docs=app/build/docs/javadoc
test -s "$docs/index.html"
rm -rf /output/android-javadoc
mkdir -p /output/android-javadoc
cp -R "$docs/." /output/android-javadoc/

echo 'Android JavaDoc exported to /output/android-javadoc'
