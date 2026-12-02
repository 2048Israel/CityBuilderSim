# Native main format-67 refusal fixture

Unedited save and history bytes produced by main 0.9.249, format/floor 67,
commit `62a04e49b524503543ca825fcc4f13dd81294a41`. The producer is
`tools/fixtures/ReserveFormat67Fixture.java`, SHA-256
`da07e0b7bb0058b93bc320b00012cba6247618094213b8ca9034d945bd879689`.

The donor was `crl2-audit/target/classes`, compiled from that main model.
Its only changed Java source was the separate CreditsCheck harness; no
candidate model class was reused. The producer verifies Game, GameVersion,
DataSave, HistorySave, GameFiles, LongPlaytest and ForeignAccounts all load
from the donor directory. Reflection pins the runtime version, format,
floor and the old CHOSEN ordinal 3. `PROVENANCE.txt` records the exact
commands, source Git blobs and SHA-256 hashes, class hashes and origins.

Oracle JDK 21.0.4+8-LTS-274 ran the external producer alone. The final
compiler PID was 33980 at 76.558% committed memory, exit 0; the final native
JVM PID was 40996 at 77.983%, exit 0, confirmed by ProcessHandle in its log.
The direct JDK bin executables were used. Earlier PATH-shim attempts are
recorded for completeness; none of their output bytes is installed here.

GameFiles.scratch and native slot 10 were used. LongPlaytest.probeCity sets
up month 19; twelve more months produce month 31. The producer selects
CHOSEN with synthetic weights `.4,.3,.1,.1,.05,.025,.015,.01,0` and makes a
native purchase. No external reserve-share data is used. The native array
has 159 slots, with the old policy ordinal 3 at slot 121. The history has
two debt-survey rows. The native format-67 schema contains housingMarket,
homePayIndices and usedCarTrade, unlike the older RES3 refusal fixtures.

No JSON header, stamp, value or history was relabelled or converted. Python
gzip level 9 packages the exact bytes with an empty filename and mtime 0;
both headers are `1f8b08000000000002ff`. Decompression reproduces the raw
bytes exactly. Existing format-62 through format-66 fixtures are unchanged.

| File | Raw bytes | Uncompressed SHA-256 | gzip bytes | gzip SHA-256 |
| --- | ---: | --- | ---: | --- |
| save.json | 1753483 | `86456e3db73e72135fe10aee8b52a8ca74e7e493f1f535b800a304be4af430f1` | 386922 | `dfc17945f79b7f9c2659dc87aec5e0573ebcc316b7255735e9c21e03be1b2a56` |
| history.json | 264233 | `f1ba459edab2eb40bf0c268af1cd01e3daec481f89ad5acc240c5049b4f62e7d` | 29406 | `3a829d837eabbfbbc25c4b7e6d75501dfb12eb391d8e3b2b46a50a397699d03f` |

The successful commands use the following exact directories and the pinned
dependency classpath written by the donor's batch-check:

```powershell
$builder = 'C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/cl-CRL2'
$donor = 'C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/crl2-audit'
$evidence = "$builder/target/CRL2-format67-producer"
$producerClasses = "$evidence/producer-classes"
$deps = (Get-Content -Raw "$donor/target/classpath.txt").Trim()
$modelClasspath = "$donor/target/classes;$deps"
$compileArgs = @('-J-Xmx256m', '--release', '21', '-cp', $modelClasspath, '-d', $producerClasses, "$builder/tools/fixtures/ReserveFormat67Fixture.java")
$nativeArgs = @('-Xms32m', '-Xmx768m', '-Dcbs.earth=C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/earth-2.bin', '-Dcbs.world=C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/world-1.bin', '-Xlog:class+load=info:file=target/CRL2-format67-producer/class-load.log', '-cp', "$producerClasses;$modelClasspath", 'ham.citybuildersim.ReserveFormat67Fixture', "$evidence/raw", "$donor/target/classes")
function Run-ProducerJvm($name, $exe, $arguments) {
    $memory = (Get-Counter '\Memory\% Committed Bytes In Use').CounterSamples.CookedValue
    if ($memory -gt 80) { throw 'Wait for committed memory <=80%; no JVM started' }
    $process = Start-Process $exe -ArgumentList $arguments -WorkingDirectory $builder -WindowStyle Hidden -RedirectStandardOutput "$evidence/$name.out" -RedirectStandardError "$evidence/$name.err" -PassThru
    $null = $process.Handle
    "$name PID=$($process.Id), committed=$memory"
    $process.WaitForExit()
    if ($process.ExitCode -ne 0) { throw "$name failed: $($process.ExitCode)" }
}
Run-ProducerJvm 'javac' 'C:/Program Files/Java/jdk-21/bin/javac.exe' $compileArgs
Run-ProducerJvm 'producer' 'C:/Program Files/Java/jdk-21/bin/java.exe' $nativeArgs
```

The generation evidence remains in `target/CRL2-format67-producer/`:
run.ps1, commands.txt, class-load.log, source-blobs.txt, donor-diff.txt,
model-source-hashes.txt, class-hashes.txt, raw native bytes, package.py and
package.json. No SaveFileCheck or ReadPathCheck run is claimed by this
producer; the builder owns the candidate's normal checks.

SaveFileCheck pins this pair's schema and raw hashes, then applies its
unchanged fresh/running load-refusal guards: both files, managers, family
floor, history object, complete saved city, month and money stay intact.
ReadPathCheck repeats those guards after repeated reads. The exact
floor-minus-one header case uses this real format-67 pair at floor 68.
