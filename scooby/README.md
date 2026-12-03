# ScoobyLawnchair

A personal release build of Lawnchair 15 beta 3 (`app.lawnchair.scooby`, label "Lawnchair (Scooby)") for one phone. Branch `scooby-release`; each build that went on the phone is tagged `scooby-rN`.

- **What's changed and why:** one commit per change, with the reason in its message (`git log v15.0.0-beta3.0..scooby-release`). The full change tables, test results and phone history are kept in the owner's private setup notes (the Lawnchair fork journal), not in this repo.
- **Build:** `scooby/build.sh`. It asks for the keystore password (never stored) and needs `keystore.properties` (gitignored; only the key's path and alias, the key itself is kept outside the repo) and refuses any APK not signed with that key. APKs land in `scooby/builds/` (gitignored).
- **Update the phone in place:** `adb install -r --user 0 <apk>`, then `adb shell cmd package compile -m speed -f app.lawnchair.scooby`.
