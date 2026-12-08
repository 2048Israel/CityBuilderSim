param(
    [Parameter(Mandatory=$true)][string]$Classes,
    [Parameter(Mandatory=$true)][string]$Output,
    [Parameter(Mandatory=$true)][string]$Label,
    [ValidateSet('all','pages','islands')][string]$Mode='all'
)
# Run from the worktree root after batch-check.sh --fast has written target/classpath.txt.
$ErrorActionPreference='Stop'
$env:JDK_JAVA_OPTIONS='-Dcbs.earth=C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/earth-2.bin -Dcbs.world=C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/data/world-1.bin'
function Run-Owned([string]$Program,[string[]]$Arguments,[string]$Part) {
    do {
        $committed=(Get-Counter '\Memory\% Committed Bytes In Use').CounterSamples.CookedValue
        Write-Output "committed=$committed"
        if($committed -ge 85){Start-Sleep -Seconds 10}
    } while($committed -ge 85)
    $process=Start-Process $Program -ArgumentList $Arguments -WindowStyle Hidden -PassThru -RedirectStandardOutput "$logs/$Part.log" -RedirectStandardError "$logs/$Part.err"
    $processHandle=$process.Handle
    Write-Output "$Part pid=$($process.Id)"
    Add-Content -Path "$logs/owned-pids.txt" -Value "$($process.Id) $Part"
    $process.WaitForExit(); $process.Refresh()
    if($process.ExitCode -ne 0){throw "$Part failed $($process.ExitCode)"}
}
# End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f.
$logs="target/uxe2-pictures-$Label"
$dest="$logs/classes"
New-Item -ItemType Directory -Path $dest,$Output -Force | Out-Null
$classpath=$Classes+';'+(Get-Content target/classpath.txt -Raw).Trim()
Run-Owned 'javac' @('-cp',('"'+$classpath+'"'),'-d',$dest,'docs/studies/uxe2/drivers/UXE2PictureCity.java','docs/studies/uxe2/drivers/UXE2CausedPictures.java') 'compile'
Run-Owned 'java' @('-Xms64m','-Xmx2048m','-XX:+UnlockDiagnosticVMOptions','-XX:GCLockerRetryAllocationCount=100','-Dprism.order=sw','-cp',('"'+$dest+';'+$classpath+'"'),'ham.citybuildersim.ui.UXE2CausedPictures',$Output,$Label,$Mode) 'pictures'
