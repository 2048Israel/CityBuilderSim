param(
    [Parameter(Mandatory=$true)][string]$Name,
    [int]$Months=2400,
    [int]$Seed=0,
    [string]$Heap='8g',
    [string]$Earth='',
    [ValidateSet('today','1900')][string]$Founded='today',
    [string]$Out='target/fortune-spending',
    [switch]$Compile
)
$ErrorActionPreference='Stop'
$javaHome='C:/Program Files/Java/jdk-21'
$dataRoot='C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data'
$env:JDK_JAVA_OPTIONS="-Dcbs.earth=$dataRoot/earth-2.bin -Dcbs.world=$dataRoot/world-1.bin"
New-Item -ItemType Directory -Force $Out | Out-Null
$Out=(Resolve-Path -LiteralPath $Out).Path.Replace('\','/')
$deps=(Get-Content target/classpath.txt -Raw).Trim()

function Invoke-StudyJvm([string]$Exe, [string[]]$CommandArgs, [string]$Log) {
    $line=($CommandArgs | ForEach-Object { '"'+$_.Replace('"','\"')+'"' }) -join ' '
    do {
        $pct=(Get-Counter '\Memory\% Committed Bytes In Use').CounterSamples.CookedValue
        if ($pct -ge 80) { Write-Output "memory $pct%; waiting"; Start-Sleep -Seconds 15 }
    } while ($pct -ge 80)
    $p=Start-Process -FilePath "$javaHome/bin/$Exe.exe" -ArgumentList $line -WindowStyle Hidden -PassThru -RedirectStandardOutput $Log -RedirectStandardError "$Log.stderr"
    $null=$p.Handle
    "pid=$($p.Id) committed=$pct program=$Exe args=$line" | Add-Content "$Out/processes.txt"
    Write-Output "started pid=$($p.Id) committed=$pct log=$Log"
    $p.WaitForExit()
    if ($null -eq $p.ExitCode) { throw 'No process exit status was returned; inspect the owned PID and logs.' }
    if ($p.ExitCode -ne 0) { throw "owned pid=$($p.Id) exited $($p.ExitCode); see $Log.stderr" }
}

if ($Compile) {
    python -I docs/studies/fortune-spending/prepare.py "$Out/src"
    if ($LASTEXITCODE -ne 0) { throw 'preparation failed' }
    New-Item -ItemType Directory -Force "$Out/classes" | Out-Null
    Invoke-StudyJvm 'javac' @('-nowarn','-d',"$Out/classes",'-cp',"target/classes;$deps",
        "$Out/src/Household.java","$Out/src/HouseholdBalance.java","$Out/src/LongPlaytest.java",
        'docs/studies/fortune-spending/FortuneProbe.java',
        'docs/studies/fortune-spending/FortuneRun.java') "$Out/compile.txt"
    git rev-parse HEAD | Set-Content "$Out/source.txt"
    git rev-parse origin/main | Set-Content "$Out/main.txt"
    Get-FileHash "$dataRoot/earth-2.bin","$dataRoot/world-1.bin" | Format-List | Out-File "$Out/data-hashes.txt"
}
if (!(Test-Path "$Out/classes/ham/citybuildersim/FortuneRun.class")) { throw 'Use -Compile once after batch-check.sh --fast.' }
if (Test-Path "$Out/$Name.csv") { throw "Use a fresh name; $Name already exists." }
$arguments=@('-Xms64m',"-Xmx$Heap",'-XX:+UnlockDiagnosticVMOptions','-XX:GCLockerRetryAllocationCount=100','-Dfortune.observe=true',"-Dfortune.out=$Out/$Name.csv",
    "-Dfortune.months=$Months","-Dplaytest.months=$Months","-Dplaytest.seed=$Seed",
    "-Dplaytest.founded=$Founded",'-cp',"$Out/classes;target/classes;$deps",'ham.citybuildersim.FortuneRun')
if ($Earth) { $arguments+=@('--earth',$Earth) }
Invoke-StudyJvm 'java' $arguments "$Out/$Name.log"
