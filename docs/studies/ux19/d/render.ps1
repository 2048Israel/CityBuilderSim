# Renders this folder's mockups to PNG at 1920x1080 with Edge headless (UX1's way): .\render.ps1 [mock-01-policy-hub ...]
# Without its own profile folder Edge writes nothing, so it gets one on scratch.
$Names = $args
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$profile = Join-Path $env:TEMP "cbs-UX19D-scratch\edge-profile"
New-Item -ItemType Directory -Force $profile | Out-Null
if (-not $Names) { $Names = Get-ChildItem $here -Filter "mock-*.html" | ForEach-Object { $_.BaseName } }
foreach ($n in $Names) {
  $html = Join-Path $here "$n.html"; $png = Join-Path $here "$n.png"
  $url = "file:///" + ($html -replace '\\', '/')
  & $edge --headless=new --disable-gpu --hide-scrollbars --allow-file-access-from-files --user-data-dir="$profile" --window-size=1920,1080 --virtual-time-budget=4000 --screenshot="$png" $url 2>$null | Out-Null
  if (Test-Path $png) { "$n.png" } else { "FAILED $n" }
}
