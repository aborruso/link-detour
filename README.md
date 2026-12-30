# Link Detour

**Open the page of a film or a series, not the player.**

On an Android phone you search for a film or a series, tap the link of a streaming service, and most of the time the video starts playing. But maybe you only wanted to read what it is about, and then decide where and when to watch it.

Link Detour is a small Android app that fixes this. When you tap one of those links, it opens the **title page** in the app of the service: you read the information, and press play only if you want to.

It works with **Netflix** and **Prime Video**.

## How it works

1. You tap a link, for example in the results of a search.
2. Android hands it to Link Detour, which changes it from "play this" to "show the page of this".
3. The Netflix or Prime Video app opens on the title page.

For example, `netflix.com/watch/81392163` starts the video, while `netflix.com/title/81392163` shows its page. Link Detour turns the first into the second.

After the setup there is nothing else to do: you never need to open Link Detour again, just keep it installed. If something goes wrong, the link opens in the browser as usual.

## Install

You need Android 6 or later, and the Netflix or Prime Video app.

1. On the phone, download [link-detour.apk](https://github.com/aborruso/link-detour/releases/latest/download/link-detour.apk).
2. Open the file. The app is not on the Play Store, so Android asks you to allow the installation from the browser or the file manager you are using.

The first time you open Link Detour, it takes you to the Android settings to change, one screen at a time:

- for Netflix and Prime Video, choose "In your browser", so that they stop taking the links;
- for Link Detour, choose "In the app", tap "Add link", select all the addresses and tap "Add".

When it says "All set", you can close it.

## Privacy

Link Detour collects no data. It handles only the links of the sites listed below, and it is not your default browser. It goes online in one case only: for links to the Prime Video website, it reads the page you tapped to find the code that the app needs.

It is an unofficial app, not connected to Netflix or Amazon.

## Links it changes

| Site | From | To |
|---|---|---|
| Netflix | `/watch/ID` (starts the video) | `/title/ID` (title page) |
| Prime Video | `app.primevideo.com` and `watch.amazon.com` links with `gti=` (start the video) | `app.primevideo.com/detail?gti=...` (title page) |
| Prime Video (web) | `www.primevideo.com/.../detail/ID` (opens in the browser) | `app.primevideo.com/detail?gti=...` (title page in the app) |

The Prime Video code (GTI) is read in the page. If it is not there, or the app is not installed, the link opens in the browser.

## Add a rule

1. `Rule.java`: a new entry in `ALL`.
2. `AndroidManifest.xml`: the hosts in the intent filter, and the app package in `<queries>`.
3. `RuleTest.java`: some links to check.
4. Raise `versionCode` and `versionName`, and the version in the User-Agent of `Page.java`.

Android reads the hosts from the manifest, so a new site needs a new version of the app. After the update, users must also select the new addresses in "Open by default".

## Build

`./build.sh` (Debian/Ubuntu, packages listed in the script). It creates `link-detour.apk`.

### Release

GitHub builds the app (`.github/workflows/build.yml`): a test APK at every push to `main`, signed with a throwaway key, and a release with the signed APK at every version tag.

```bash
git tag v1.7 && git push origin v1.7
```

The tag must be the `versionName` of the manifest. The signing key is in the repository secrets `SIGNING_KEY` (the file in base64) and `SIGNING_PASSWORD`.

### Signing key

The key and its password are not in this repository. The script reads them from `~/.config/link-detour/` (`signing.jks` and `password`), and stops if they are missing.

To build your own copy, create them once:

```bash
(
umask 077
mkdir -p ~/.config/link-detour && cd ~/.config/link-detour
[ ! -e signing.jks ] || { echo "The key is already there"; exit 1; }
openssl rand -hex 24 > password
keytool -genkeypair -keystore signing.jks -storetype PKCS12 -storepass:file password -alias app -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Link Detour"
)
```

Keep a private backup of both files: updates must have the same signature.

## License

[MIT](LICENSE)
