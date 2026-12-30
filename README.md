# Link Detour

A tiny Android app that rewrites some links and opens them in the right app. It is not the default browser. It goes online only for Prime Video.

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
4. Raise `versionCode` and `versionName`, then run `./build.sh`.

Android reads the hosts from the manifest, so a new site needs a new version of the app. After the update, users must also select the new addresses in "Open by default".

## Build

`./build.sh` (Debian/Ubuntu, packages listed in the script). It creates `link-detour.apk`.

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
