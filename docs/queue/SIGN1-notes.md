# SIGN1: a signed Windows build, so Smart App Control lets the game start

Jerus, 2026-12-16, desk chat: Steam's "Civic Ledger Demo" was blocked on another
ASUS laptop, "An Application Control policy has blocked this file" (0x11C7),
Smart App Control. "Fine iñl do the azure thing". The brief is
`docs/queue/SIGN1.md`: four steps, nothing more. Builder: Claude (Opus 5.5),
headless, worktree `cl-SIGN1`. No slice: the harness is tightly bound to the
three tools it tests, and its brief would have been as long as its code (★).

## What was found on main, reproduced

`Build EXE.bat` on main (b727b758b, 0.9.346), built in the worktree with main's
data hard-linked in, run on scratch (APPDATA and `user.home` redirected; his
saves folder listed before and after, unchanged every run):

- **69 exe and dll files, one unsigned, the launcher** (`Get-AuthenticodeSignature`:
  19 Eclipse Foundation, 46 Microsoft Corporation, 3 Microsoft Windows Software
  Compatibility Publisher, `CityBuilderSim.exe` NotSigned). Desk-chat's count, exactly.
- **JavaFX unpacked 55 DLLs into `<user.home>\.openjfx\cache\21+31\amd64`** at the
  first start, and the running game loaded glass, prism_d3d, javafx_font,
  jfxmedia, gstreamer-lite and glib-lite from there (the process's module list).
  The log said `WARNING: Unsupported JavaFX configuration: classes were loaded
  from 'unnamed module'`: JavaFX from the classpath.
- The cause is as the brief says. JavaFX 21's `NativeLibLoader` (read in the
  pinned source, `jfx-21+31.tar.gz`) tries `<jar folder>\..\bin` first (no such
  folder in a jpackage image), then unpacks the DLL resource from the jar into
  the cache; only when JavaFX is a module of the runtime (`jrt:`) does it look in
  `<java.home>\bin\javafx`, which is where jlink puts a JavaFX jmod's DLLs.

## What was built

1. **JavaFX's DLLs inside the image (step 1).** `Build EXE.bat` links
   `javafx.controls,javafx.fxml,javafx.media` into the runtime from OpenJFX's
   jmods: `--module-path "build\javafx-jmods"` on Temurin's own jlink. The jmods
   are Gluon's `openjfx-21_windows-x64_bin-jmods.zip`, pinned in
   `tools/credits/source-archives.properties` as an **input** (`inputs=jmods`):
   `Packaging fetch` fetches and checks it into the source cache like the
   archives, never stages it (its source is the openjfx archive already shipped),
   and the new `Packaging jmods` unpacks its seven `.jmod` files from the checked
   zip. The README beside the source names the zip, its URL and SHA-256, and the
   jlink line (`runtime.jlink` in the pins, held to the batch file by
   PackagingCheck as before). `Packaging verify` now refuses an image whose
   `runtime/release` lacks a JavaFX module or whose `runtime/bin/javafx/glass.dll`
   is missing.
2. **The signing step (step 2).** `Packaging sign <settings> <image>`, called after
   `Packaging verify` and before the zip, a failure to `:unfit`. Without the
   settings file it prints `signing skipped: no Artifact Signing settings in <path>`
   and the build goes on. With it, every exe and dll without a signature is signed,
   20 to a call (`SIGN_BATCH`), with Microsoft's documented command:
   `signtool sign /v /debug /fd SHA256 /tr <timestamp> /td SHA256 /dlib <dlib> /dmdf <metadata> <files>`
   (learn.microsoft.com/azure/artifact-signing/how-to-signing-integrations, read
   2026-12-16). Files Temurin and Microsoft signed are left as they are.
3. **The check (step 3).** `Packaging unsigned <settings> <image>`, straight after
   the signing step: names every exe and dll without a signature with its path,
   and the count; exit 1 (the image removed, no zip) only when the settings file
   exists and a file is left. A signature is read from the PE header's
   certificate table (data directory 4), a PKCS #7 `WIN_CERTIFICATE`, in Java, so
   PackagingCheck can test it on the Linux gate box.
4. **PackagingCheck section 8** (161 ok): fixture PE files signed and unsigned
   each way a table can be absent or false, this JVM's real `java.exe` read as
   signed on Windows; the unsigned list; the skip line; the signtool command and
   its batching; every faulty setting; the jmods unpacked from the pinned zip,
   refused changed or missing; the batch file's order.

## Measured (step 1 and step 3)

| | main's build (before) | SIGN1's build (after) |
|---|---|---|
| image folder | 586.3 MB | 605.9 MB (+19.6) |
| `runtime` | 103.5 MB | 123.1 MB (`bin\javafx` 5.3 MB) |
| `app` (the jar) | 37.0 MB | 37.0 MB |
| zip | 510.7 MB | 516.8 MB (+6.1) |
| exe and dll files | 69 | 127 |
| unsigned (Windows and `Packaging unsigned` agree) | 1: the launcher | 12: the launcher and 11 JavaFX DLLs |
| window shown after start, s (4 runs, first fresh each pair) | 5.89, 6.51, 5.65, 4.70: mean 5.69 | 4.80, 4.33, 4.74, 4.34: mean 4.55 |
| `.openjfx` under the scratch `user.home` | written, 55 DLLs | not written |
| JavaFX's DLLs loaded from | `<home>\.openjfx\cache\21+31\amd64` | `<image>\runtime\bin\javafx` |
| log | "Unsupported JavaFX configuration" | no warning |

The runs alternated (before, after, before, after) at 68-72% committed on a
laptop running about a dozen builders, so the start-up figures are load-noisy;
the drop (about 1.1 s) is the unpacking and the cache's checking gone.

The 12 unsigned after step 1 are exactly the files the build did not sign:
`CityBuilderSim.exe` and `runtime/bin/javafx/` decora_sse, fxplugins, glass,
glib-lite, gstreamer-lite, javafx_font, javafx_iio, jfxmedia, prism_common,
prism_d3d, prism_sw. The other 47 new files are Microsoft's C runtime (41
`api-ms-win-*`, ucrtbase, msvcp140 x3, vcruntime140 x2), signed by Microsoft;
Windows reports three of them (msvcp140, vcruntime140, vcruntime140_1) as
catalog-signed on this PC, and each also carries its embedded signature (the
PE reader finds it), so a player's PC without that catalog sees them signed too.
All 58 are already named by `tools/credits/microsoft` and OpenJFX's notices;
`Packaging verify` passed on the built image.

The jmods' 58 DLLs were compared with those in pom.xml's `javafx-*-21-win.jar`s
by SHA-256: all identical. So the natives that run are the same binaries as
before, and the pinned `jfx-21+31` source still covers them.

## Real signtool, before any account exists

SignTool 10.0.26100.0 (x64) is installed on the PC, and .NET 8.0.21, both what
Artifact Signing needs (signtool at least 10.0.2261.755; the 20348 SDK is not
supported).

- A scratch copy of `glass.dll` signed with a self-signed key (keytool PKCS12;
  no certificate store touched) reads as signed to `Packaging unsigned`, while
  Windows says UnknownError (an untrusted root): the check reads that a
  signature is there; that it is trusted is Windows' to say. Nothing edits a
  file after the build signs it.
- **A finding mended in the batch.** Settings naming the real signtool and a
  text file for the dlib: signtool did not stop at the dlib, it went to the
  Windows certificate store and stopped only because several certificates
  qualified there ("Multiple certificates were found"); with exactly one it
  would have signed the game with it (an Intune device certificate, say). So
  `Packaging signing` now refuses, before signtool runs, a dlib that is not a
  DLL for signtool's own machine (a text file, a 32-bit dlib beside the x64
  signtool, a program) and metadata without Endpoint, CodeSigningAccountName
  and CertificateProfileName. Rerun: refused, signtool never started. ★ A
  dlib that loads but is the wrong DLL is not caught; the first signed build's
  eye check below covers it.

## The file Jerus fills in, once his identity check passes

`C:\Users\Jerus\Tools\CityBuilderSim-signing\signing.txt` (or the file
`CBS_SIGNING` names). Plain `key=value` lines, read as written, so Windows
paths need no doubled backslashes; quotes around a value are allowed; `#` starts
a comment. All four keys are required:

    signtool=C:\Program Files (x86)\Windows Kits\10\bin\10.0.26100.0\x64\signtool.exe
    dlib=C:\Users\Jerus\Tools\CityBuilderSim-signing\dlib\bin\x64\Azure.CodeSigning.Dlib.dll
    metadata=C:\Users\Jerus\Tools\CityBuilderSim-signing\metadata.json
    timestamp=http://timestamp.acs.microsoft.com

- `signtool`: the x64 SignTool above, already on the PC.
- `dlib`: the x64 `Azure.CodeSigning.Dlib.dll` from Microsoft's NuGet package
  `Microsoft.ArtifactSigning.Client` (`nuget install Microsoft.ArtifactSigning.Client -x`,
  or the zip from nuget.org), unpacked anywhere; or the Artifact Signing Client
  Tools (winget `Microsoft.Azure.ArtifactSigningClientTools`). The path must
  end in the `x64` copy.
- `metadata`: a JSON file he writes beside it, three fields:

      {
        "Endpoint": "https://<region>.codesigning.azure.net",
        "CodeSigningAccountName": "<his Artifact Signing account's name>",
        "CertificateProfileName": "<his certificate profile's name>"
      }

  `<region>` is the code of the region his account and profile are in (eus for
  East US, wus2 for West US 2, weu for West Europe; the Azure portal shows the
  account's URI). An optional `"CorrelationId"` is his to add.
- `timestamp`: Microsoft's timestamp server, as above.
- Sign-in: the dlib signs as whoever `DefaultAzureCredential` finds; the plain
  way is `az login` once on the PC, as an account holding the role
  **Artifact Signing Certificate Profile Signer** on the profile.

Nothing of this is in the repository: the batch file names only where the file
is looked for. Then `Build EXE.bat` signs every unsigned exe and dll; if the
check after it finds one left, the build stops and removes the image.

**Eye check, the first signed build** (not pending work): in PowerShell,
`Get-AuthenticodeSignature dist\CityBuilderSim\CityBuilderSim.exe` says Valid
and the signer is his verified name; the same for `runtime\bin\javafx\glass.dll`.

## Calls taken

- ★ **Gluon's jmods, pinned, rather than jmods made from the Maven jars.**
  Byte-identical DLLs (checked), one file pinned by SHA-256 through the fetch
  the source archives already use, no `jmod` step in the batch file. Fetched
  into the existing source cache, never staged.
- ★ **The jar keeps its copy of JavaFX.** `Play CityBuilderSim.bat` runs the fat
  jar on a plain JDK, and the build's own `java -cp` steps read it. In the
  image the copy is never loaded: the runtime's named modules own those
  packages, and with JavaFX a module of the runtime its loader never unpacks
  the jar's DLLs. Thinning the jar would save about 15 MB of the zip; not this
  batch's size.
- ★ **The settings file is plain `key=value`, not Java properties**, so a
  Windows path is read as he types it.
- ★ **Once the settings file exists, signing is configured**: a fault in it, a
  failed signtool or a file left unsigned stops the build; only its absence
  skips. A build that cannot sign never ships unsigned by surprise after he
  has set signing up.
- ★ **A signature is read from the PE header in Java**, not through
  PowerShell, so the check runs and is tested on any machine. It reads presence,
  not trust; on this image it agreed with Windows file for file.
- **No change to the game's code or the model**: the diff is the batch file,
  `tools.Packaging`, `Credits.sourceReadme` (the README's jmods paragraph),
  the pins and PackagingCheck. Not the process: `Build EXE.bat` and
  `tools.Packaging` are the product's packaging, so no rule line was added and
  the one-in-one-out count does not apply.
- No question went to Jerus (exam week; nothing here was his).

## Checks

- `./batch-check.sh --here PackagingCheck`: green, 161 ok.
- The pick (`sh tools/pick.sh origin/main HEAD`): CreditsCheck PackagingCheck
  SoundCheck TimingCheck; scope "leaves the simulation alone"; review not needed.
  `./batch-check.sh --pick` (the box could not reach GitHub, so the laptop):
  5 harnesses passed in 72 s, maps regenerated with nothing to commit, Stale 0
  firm, exit 0. PackagingCheck took 10.5 s, CreditsCheck 5.1 s.
- The exe smoke run on scratch, before and after (step 4), above: the window
  opens, JavaFX's DLLs come from the image, his saves folder untouched.
- No 80, no dry run: no model change, the pick is not ALL.

## For the manual

Nothing: the game plays the same. (The manual is not this batch's.)

## Left for Jerus (his, from the brief)

Creating the Artifact Signing account and its identity check; the settings
file above; the Smart App Control test on the laptop in his photo once a signed
build exists; Steam uploads and setting builds live.
