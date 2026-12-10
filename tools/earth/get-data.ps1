# WD1: one verifier replaces the batch file's duplicated download/hash paths.
$ErrorActionPreference = 'Stop'
$cbsTag = $env:CBS_DATA_TAG
if ($cbsTag -notin @('earth-1', 'earth-2', 'world-1', 'world-2')) { throw 'Unknown data release' }
$cbsKind = if ($cbsTag.StartsWith('world-')) { 'world' } else { 'earth' }
$cbsFile = "data/$cbsTag.bin"
$cbsPart = "$cbsFile.$PID.download"
try {
    $cbsWanted = ((Get-Content -LiteralPath "tools/$cbsKind/$cbsTag.sha256" -Raw) -split '\s+')[0]
    if ((Test-Path -LiteralPath $cbsFile) -and (Get-FileHash -LiteralPath $cbsFile -Algorithm SHA256).Hash -eq $cbsWanted) {
        Write-Host "Data: $cbsFile is verified."; exit 0
    }
    New-Item -ItemType Directory -Force data | Out-Null
    $cbsUrl = "https://github.com/2048Israel/CityBuilderSim/releases/download/$cbsTag/$cbsTag.bin"
    $cbsFetched = $false
    if (Get-Command curl.exe -ErrorAction SilentlyContinue) {
        & curl.exe -fL --retry 3 --connect-timeout 15 --max-time 1800 --progress-bar -o $cbsPart $cbsUrl
        $cbsFetched = $LASTEXITCODE -eq 0
    }
    if (-not $cbsFetched) {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -UseBasicParsing -Uri $cbsUrl -OutFile $cbsPart
    }
    if ((Get-FileHash -LiteralPath $cbsPart -Algorithm SHA256).Hash -ne $cbsWanted) { throw 'Downloaded data SHA-256 differs' }
    Move-Item -LiteralPath $cbsPart -Destination $cbsFile -Force
    Write-Host "Data: fetched and verified $cbsFile."; exit 0
} catch {
    Write-Host "Data: $($_.Exception.Message)"; exit 1
} finally {
    if (Test-Path -LiteralPath $cbsPart) { Remove-Item -LiteralPath $cbsPart }
}
