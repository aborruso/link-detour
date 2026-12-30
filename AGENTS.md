# Link Detour: notes for agents

## Goal

On Android, searching for a film or a series and tapping a platform's link often starts the video at once. The user wants the title page instead: read what it is about, then decide where and when to watch it.

This is the test for every rule: a link to a title opens its **title page**, in the platform's app, and playback never starts by itself.

`README.md` covers the current rules, how to add one and how to build. Read it first.

## Behaviour to keep

- **In doubt, the browser.** App not installed, code not found, timeout: the original link opens in the browser.
- **Open the browser by package name** (`Apps.browser`). A plain VIEW intent would send the link back to Link Detour, in a loop.
- **Rewrite without network when the link is enough.** Reading the page (`Page.java`) is for sites that hide the app's code there. If this changes, the `note` string, which tells users what goes online, must change too.

## Keep aligned

On top of the README steps for a new rule or version:

- `Page.java`: the User-Agent contains the version number.
- `res/values/strings.xml` and `res/values-it/strings.xml`: `intro` and `note` name the services. Edit both languages.
- `README.md`: in English only. The setup steps quote the labels of `res/values/strings.xml` and the hosts of the manifest. The release notes have the same steps.
- `Rule.java`: `examples` needs one link for each host in the manifest. `MainActivity` uses them to know if the setup is complete, so a missing host shows "All set" too early.

## Check

The rules can be tested with only a JDK, from the root of the project:

```bash
mkdir -p build/test
javac -nowarn --release 8 -d build/test src/io/github/aborruso/linkdetour/{Rule,Page}.java test/io/github/aborruso/linkdetour/RuleTest.java
java -cp build/test io.github.aborruso.linkdetour.RuleTest
```

It must print `test ok`. This proves the rewriting only. Whether Android delivers the link, and whether the platform's app shows the title page without playing, can be seen only on a phone: ask the user to try it, and say so until they have.

The signing key and its password live in `~/.config/link-detour/`, outside the project (see README). If they are missing, ask the user to restore their backup: with a new key, installed copies cannot be updated.
