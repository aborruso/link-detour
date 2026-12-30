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

You need Android 12 or later, and the Netflix or Prime Video app. Istruzioni in italiano più sotto, in «Dopo l'installazione».

1. On the phone, download [link-detour.apk](https://github.com/aborruso/link-detour/releases/latest/download/link-detour.apk).
2. Open the file. The app is not on the Play Store, so Android asks you to allow the installation from the browser or the file manager you are using.

## After the installation (only once)

You need Android 12 or later. The APK does not come from the Play Store: Android asks you to allow the installation.

1. Open Link Detour: it opens the right settings by itself, one screen after the other. If the next one does not appear, go back.
2. **Netflix** screen: choose **In your browser**.
3. **Prime Video** screen: choose **In your browser**.
4. **Link Detour** screen: choose **In the app**, tap **Add link**, select all the addresses and tap **Add**: `www.netflix.com`, `www.primevideo.com`, `app.primevideo.com`, `watch.amazon.com`.
5. At the end you see **✅ All set**. You do not need to open the app again, but it must stay installed.

Notes:

- If only one of Netflix and Prime Video is installed, the step of the other is skipped.
- "Add link" appears only after you choose "In the app".
- The names of the options may change with the brand of the phone (tested on a Pixel).
- These steps cannot be avoided: Android leaves them to the user.
- Link Detour does not become the default browser. It goes online only to read the Prime Video page you tapped.
- If you have trouble signing in to Prime Video, set it back to "In the app" for the time you need to sign in.
- To uninstall: remove Link Detour and set Netflix and Prime Video back to "In the app".

## Dopo l'installazione (una volta sola)

Serve Android 12 o successivo. L'APK non viene dal Play Store: Android chiede di autorizzare l'installazione.

1. Apri Link Detour: apre da sola le impostazioni giuste, una schermata dopo l'altra. Se la successiva non compare, torna indietro.
2. Schermata di **Netflix**: scegli **Nel browser**.
3. Schermata di **Prime Video**: scegli **Nel browser**.
4. Schermata di **Link Detour**: scegli **Nell'app**, tocca **Aggiungi link**, spunta tutti gli indirizzi e tocca **Aggiungi**: `www.netflix.com`, `www.primevideo.com`, `app.primevideo.com`, `watch.amazon.com`.
5. Alla fine compare **✅ Tutto pronto**. Poi l'app non va più aperta, ma deve restare installata.

Note:

- Se è installata solo una fra Netflix e Prime Video, il passo dell'altra non viene chiesto.
- "Aggiungi link" si vede solo dopo aver scelto "Nell'app".
- I nomi delle voci possono cambiare secondo la marca del telefono (provato su un Pixel).
- Questi passi non si possono evitare: Android li riserva all'utente.
- Link Detour non diventa il browser predefinito. Va in rete solo per leggere la pagina di Prime Video toccata.
- Se l'accesso a Prime Video dà problemi, rimettila su "Nell'app" per il tempo di entrare.
- Per disinstallare: togli Link Detour e rimetti Netflix e Prime Video su "Nell'app".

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
