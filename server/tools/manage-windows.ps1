param(
    [ValidateSet('status','start','stop','restart','logs','web-logs','users','issue-card')]
    [string]$Action = 'status',
    [string]$Root = 'C:\Southside',
    [string]$Days = 'forever',
    [ValidateRange(1,10000)][int]$Count = 1,
    [string]$OutputFile
)
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$config = Get-Content -LiteralPath "$Root\config\auth.json" -Raw | ConvertFrom-Json
$ingress = @()
if ([string]$config.SOUTHSIDE_REVERSE_PROXY -eq 'true') { $ingress += 'SouthsideWeb' }
$tunnel = Get-Service SouthsideTunnel -ErrorAction SilentlyContinue
if ($null -ne $tunnel -and $tunnel.StartType -ne 'Disabled') { $ingress += 'SouthsideTunnel' }
switch ($Action) {
    'status' { Get-Service SouthsidePostgreSQL,SouthsideAuth,SouthsideWeb,SouthsideTunnel,EasyTier | Format-Table Name,Status,StartType; return }
    'start' {
        Start-Service SouthsidePostgreSQL
        Start-Service SouthsideAuth
        foreach ($serviceName in $ingress) { Start-Service $serviceName }
        return
    }
    'stop' {
        Stop-Service SouthsideTunnel
        Stop-Service SouthsideWeb
        Stop-Service SouthsideAuth
        return
    }
    'restart' {
        Stop-Service SouthsideTunnel
        Stop-Service SouthsideWeb
        Restart-Service SouthsideAuth
        foreach ($serviceName in $ingress) { Start-Service $serviceName }
        return
    }
    'web-logs' { Get-Content -LiteralPath "$Root\logs\southside-web.err.log" -Tail 100; return }
    'logs' { Get-Content -LiteralPath "$Root\logs\southside-auth.err.log" -Tail 100; return }
}
$previous = @{}
try {
    foreach ($property in $config.PSObject.Properties) {
        $previous[$property.Name] = [Environment]::GetEnvironmentVariable($property.Name, 'Process')
        [Environment]::SetEnvironmentVariable($property.Name, [string]$property.Value, 'Process')
    }
    [xml]$service = Get-Content -LiteralPath "$Root\services\southside-auth.xml" -Raw
    $java = $service.service.executable
    if ($Action -eq 'users') {
        & $java -cp "$Root\app\lib\*" dev.southside.server.ServerMain list-users
        if ($LASTEXITCODE -ne 0) { throw 'Could not list users' }
    } else {
        if ($Days -ne 'forever' -and $Days -notmatch '^[1-9][0-9]{0,4}$') { throw 'Days must be forever or a positive number' }
        if ($OutputFile) {
            $OutputFile = [IO.Path]::GetFullPath($OutputFile)
            if (Test-Path -LiteralPath $OutputFile) { throw 'Output file already exists; choose a new file' }
            $outputDirectory = Split-Path -Parent $OutputFile
            if (-not (Test-Path -LiteralPath $outputDirectory -PathType Container)) { throw 'Output directory must exist before issuing cards' }
        }
        $cards = @(& $java -cp "$Root\app\lib\*" dev.southside.server.ServerMain issue-card $Days $Count)
        if ($LASTEXITCODE -ne 0) { throw 'Card issuance failed; inspect the database before retrying' }
        if ($OutputFile) { $cards | Set-Content -LiteralPath $OutputFile -Encoding UTF8 }
        else { $cards }
    }
} finally {
    foreach ($name in $previous.Keys) { [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process') }
}
