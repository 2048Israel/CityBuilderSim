param([string]$PairRoot = (Join-Path $PSScriptRoot '../../../../target/uxe2/trace-pair'))
$ErrorActionPreference = 'Stop'
$pairRoot = (Resolve-Path -LiteralPath $PairRoot).ProviderPath
$mainRoot = Join-Path $pairRoot 'main'
$branchRoot = Join-Path $pairRoot 'branch'
Add-Type -TypeDefinition @'
using System.IO;
public static class TraceBytes {
    public static long FirstDifference(string a, string b) {
        using(var left = new FileStream(a,FileMode.Open,FileAccess.Read,FileShare.Read))
        using(var right = new FileStream(b,FileMode.Open,FileAccess.Read,FileShare.Read)) {
            if(left.Length != right.Length) return System.Math.Min(left.Length,right.Length);
            long offset=0;
            while(true) {
                int x=left.ReadByte(), y=right.ReadByte();
                if(x!=y)return offset;
                if(x<0)return -1;
                offset++;
            }
        }
    }
}
'@
$wanted = @('bank','bonds','borrow','build','house','labour','month','pop')
$rows = foreach($name in $wanted) {
    $main = Get-Item -LiteralPath (Join-Path $mainRoot "UXE2-main-$name.csv")
    $branch = Get-Item -LiteralPath (Join-Path $branchRoot "UXE2-branch-$name.csv")
    $mainHash = (Get-FileHash -LiteralPath $main.FullName -Algorithm SHA256).Hash
    $branchHash = (Get-FileHash -LiteralPath $branch.FullName -Algorithm SHA256).Hash
    $first = [TraceBytes]::FirstDifference($main.FullName,$branch.FullName)
    [pscustomobject]@{ Name=$name; MainBytes=$main.Length; BranchBytes=$branch.Length; MainSHA256=$mainHash; BranchSHA256=$branchHash; FirstDifference=$first; Identical=($first -eq -1 -and $mainHash -eq $branchHash) }
}
$rows | Export-Csv -LiteralPath (Join-Path $pairRoot 'comparison.csv') -NoTypeInformation -Encoding UTF8
$mainMonth = [int](((Get-Content -LiteralPath (Join-Path $mainRoot 'UXE2-main-month.csv') -Tail 1) -split ',')[0])
$branchMonth = [int](((Get-Content -LiteralPath (Join-Path $branchRoot 'UXE2-branch-month.csv') -Tail 1) -split ',')[0])
$result = [pscustomobject]@{ MainCommit='d36f035c6'; BranchCommit='7ebb717c1fa5fd26d5de4ba8dcd79e0ade3ed70f'; TargetMonths=2400; MainLastMonth=$mainMonth; BranchLastMonth=$branchMonth; Files=$rows.Count; Identical=(@($rows | Where-Object {-not $_.Identical}).Count -eq 0 -and $mainMonth -ge 2400 -and $mainMonth -eq $branchMonth) }
$result | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $pairRoot 'result.json') -Encoding UTF8
$rows | Select-Object Name,MainBytes,BranchBytes,Identical | Format-Table -AutoSize
$result | ConvertTo-Json -Compress
if(-not $result.Identical){exit 1}
