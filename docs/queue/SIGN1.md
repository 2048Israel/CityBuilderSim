# SIGN1: a signed Windows build, so Smart App Control lets the game start

Jerus, 2026-12-16, desk chat. He sent a photo of another ASUS laptop where Steam's "Civic Ledger Demo" fails to start with "An Application Control policy has blocked this file." (0x11C7): Windows 11 Smart App Control, which blocks unsigned exe and dll files it does not recognise. After the costs and steps: "Fine iñl do the azure thing but its extremely annoying im in the middle of fuking exam week". He is setting up Azure Artifact Signing (formerly Trusted Signing, about $9.99 USD a month) himself; its identity check takes days. His own need, so it takes no place from the 12.

## What desk-chat measured on his PC (Smart App Control is off there, so the block does not reproduce)

- The installed demo (`steamapps\common\Civic Ledger Demo`) has 69 exe and dll files. 68 are signed (Eclipse Foundation, Microsoft). The only unsigned one is the launcher, `CityBuilderSim.exe`.
- JavaFX's native DLLs (glass.dll, prism_d3d.dll, javafx_font.dll, decora_sse.dll) are not in the app folder. JavaFX unpacks them unsigned from the jar into `%USERPROFILE%\.openjfx\cache` at start-up. Smart App Control checks DLLs too, so signing the exe alone would most likely move the block to these.

## The batch

1. Ship the JavaFX natives inside the app image (for example jlink the JavaFX jmods into the runtime, so the DLLs sit in `runtime\bin`), so nothing unpacks into the user's folder at run time. Confirm on a scratch run that `.openjfx\cache` is not written.
2. Add a signing step to the exe build: sign every unsigned exe and dll in the image with signtool and the Artifact Signing dlib plus a metadata json, with an RFC 3161 timestamp. Until the account exists, the step skips with a clear one-line warning and never fails the build.
3. Add a check that lists every unsigned exe and dll in a built image: it reports the count, and is red when signing is configured and anything is left unsigned.
4. Smoke-run the built exe on scratch (never his saves).
5. Not this batch's: the test with Smart App Control on (the laptop in his photo, after the signed build exists, his and later); creating, buying or signing in to anything on Azure; Steam uploads and setting builds live.

Size it small. His exam week: no questions to him unless they are truly his.
