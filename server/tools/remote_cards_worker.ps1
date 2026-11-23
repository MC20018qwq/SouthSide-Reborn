param([Parameter(Mandatory=$true)][string]$Directory, [switch]$VerifyOnly)
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$utf8 = [Text.UTF8Encoding]::new($false)
$Directory = [IO.Path]::GetFullPath($Directory)
# The scheduler and exclusive marker make recover safe after SSH disconnects.
try {
    $markerName = if ($VerifyOnly) { 'verification.lock' } else { 'started' }
    if ($VerifyOnly -and !(Test-Path -LiteralPath (Join-Path $Directory 'cards.txt') -PathType Leaf)) { throw 'No existing cards to verify' }
    $markerMode = if ($VerifyOnly) { [IO.FileMode]::OpenOrCreate } else { [IO.FileMode]::CreateNew }
    $marker = [IO.File]::Open((Join-Path $Directory $markerName), $markerMode, [IO.FileAccess]::Write, [IO.FileShare]::None)
    if (!$VerifyOnly) { $marker.Dispose() }
} catch { exit 1 }
$report = @{state='running'; issued=$false; verified=$false}
$previous = @{}
function Save-Status {
    $path = Join-Path $Directory 'status.json'
    $temporary = "$path.tmp"
    [IO.File]::WriteAllText($temporary, ($report | ConvertTo-Json -Depth 8), $utf8)
    if ([IO.File]::Exists($path)) { [IO.File]::Replace($temporary, $path, "$path.previous") }
    else { [IO.File]::Move($temporary, $path) }
}
function Set-ProcessEnvironment([string]$Name, [string]$Value) {
    if (!$previous.ContainsKey($Name)) { $previous[$Name] = [Environment]::GetEnvironmentVariable($Name, 'Process') }
    [Environment]::SetEnvironmentVariable($Name, $Value, 'Process')
}
function Quoted-Argument([string]$Value) {
    if ($Value.Contains('"') -or $Value.Contains([char]10) -or $Value.Contains([char]13)) { throw 'Invalid command argument' }
    return '"' + $Value + '"'
}
function Run-Command([string]$Executable, [string[]]$Arguments, [string]$Prefix, [int]$Timeout) {
    $info = [Diagnostics.ProcessStartInfo]::new()
    $info.FileName = $Executable
    $info.Arguments = $Arguments -join ' '
    $info.WorkingDirectory = $Directory
    $info.UseShellExecute = $false
    $info.CreateNoWindow = $true
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $process = [Diagnostics.Process]::new()
    $process.StartInfo = $info
    $output = [IO.File]::Open((Join-Path $Directory "$Prefix.stdout"), [IO.FileMode]::CreateNew)
    $errors = [IO.File]::Open((Join-Path $Directory "$Prefix.stderr"), [IO.FileMode]::CreateNew)
    try {
        if (!$process.Start()) { throw "Could not start $Prefix" }
        $stdoutCopy = $process.StandardOutput.BaseStream.CopyToAsync($output)
        $stderrCopy = $process.StandardError.BaseStream.CopyToAsync($errors)
        $finished = $process.WaitForExit($Timeout * 1000)
        if (!$finished) { $process.Kill(); $process.WaitForExit() }
        [void]$stdoutCopy.GetAwaiter().GetResult()
        [void]$stderrCopy.GetAwaiter().GetResult()
        $output.Flush($true)
        $errors.Flush($true)
        if (!$finished) { throw "$Prefix timed out; retain this batch and inspect its output before issuing again" }
        return $process.ExitCode
    } finally { $output.Dispose(); $errors.Dispose(); $process.Dispose() }
}
Save-Status
try {
    $request = Get-Content -LiteralPath (Join-Path $Directory 'request.json') -Raw | ConvertFrom-Json
    $count = [int]$request.count
    $duration = [string]$request.duration
    if ($count -lt 1 -or $count -gt 10000) { throw 'Invalid card count' }
    if ($duration -ne 'forever' -and ($duration -notmatch '^[1-9][0-9]{0,4}$' -or [int]$duration -gt 36500)) { throw 'Invalid card duration' }
    $service = Get-Service -Name ([string]$request.service)
    if ($service.Status -ne 'Running') { throw 'Auth service must be running' }
    $installRoot = [IO.Path]::GetFullPath([string]$request.root)
    $config = Get-Content -LiteralPath "$installRoot\config\auth.json" -Raw | ConvertFrom-Json
    [xml]$serviceXml = Get-Content -LiteralPath "$installRoot\services\southside-auth.xml" -Raw
    foreach ($name in @('SOUTHSIDE_DB_URL','SOUTHSIDE_DB_USER','SOUTHSIDE_DB_PASSWORD')) {
        $entry = @($serviceXml.service.env | Where-Object { $_.name -eq $name })
        if ($entry.Count -ne 1 -or [string]$entry[0].value -cne [string]$config.$name) { throw 'Database settings differ between the service XML and auth.json' }
    }
    foreach ($property in $config.PSObject.Properties) { Set-ProcessEnvironment $property.Name ([string]$property.Value) }
    $java = [string]$serviceXml.service.executable
    $psql = "$installRoot\runtime\pgsql\bin\psql.exe"
    if (!(Test-Path -LiteralPath $java -PathType Leaf) -or !(Test-Path -LiteralPath $psql -PathType Leaf)) { throw 'The service Java runtime and PostgreSQL psql are required' }
    $url = [string]$config.SOUTHSIDE_DB_URL
    if (!$url.StartsWith('jdbc:postgresql://')) { throw 'Expected a PostgreSQL JDBC URL' }
    $database = [Uri]$url.Substring(5)
    if ($database.Query -or $database.Fragment -or $database.UserInfo -or !$database.Host -or $database.AbsolutePath.Length -le 1) { throw 'Expected a single-host PostgreSQL JDBC URL without extra options' }
    $port = if ($database.Port -lt 1) { '5432' } else { [string]$database.Port }
    $pg = @{PGHOST=$database.Host; PGPORT=$port; PGDATABASE=[Uri]::UnescapeDataString($database.AbsolutePath.TrimStart('/')); PGUSER=[string]$config.SOUTHSIDE_DB_USER; PGPASSWORD=[string]$config.SOUTHSIDE_DB_PASSWORD; PGCONNECT_TIMEOUT='10'; PGOPTIONS='-c statement_timeout=30000'}
    foreach ($name in $pg.Keys) { Set-ProcessEnvironment $name $pg[$name] }
    $arguments = @('-cp', (Quoted-Argument "$installRoot\app\lib\*"), 'dev.southside.server.ServerMain', 'issue-card', $duration, [string]$count)
    $code = $null
    if (!$VerifyOnly) { $code = Run-Command $java $arguments 'issuance' 120 }
    $sourceName = if ($VerifyOnly) { 'cards.txt' } else { 'issuance.stdout' }
    $cards = @([IO.File]::ReadAllLines((Join-Path $Directory $sourceName), $utf8) | ForEach-Object { $_.Trim() } | Where-Object { $_ -cmatch '^SS-[0-9A-F]{32}$' })
    if ($cards.Count -gt 0 -and !$VerifyOnly) {
        $content = $utf8.GetBytes(($cards -join [string][char]10) + [char]10)
        $stream = [IO.File]::Open((Join-Path $Directory 'cards.txt'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::Read)
        try { $stream.Write($content, 0, $content.Length); $stream.Flush($true) } finally { $stream.Dispose() }
    }
    $report.issued = $cards.Count -gt 0
    $report.count = $cards.Count
    $report.duration = $duration
    $report.returncode = $code
    $report.verification_only = [bool]$VerifyOnly
    Save-Status
    if ((!$VerifyOnly -and $code -ne 0) -or $cards.Count -ne $count -or @($cards | Select-Object -Unique).Count -ne $count) { throw 'Issuance did not return the expected unique cards; inspect issuance.stdout/stderr without reissuing' }
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        $values = @($cards | ForEach-Object { "('" + ([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($_))).Replace('-','').ToLowerInvariant()) + "')" }) -join ','
    } finally { $sha.Dispose() }
    $durationSql = if ($duration -eq 'forever') { 'c.duration_days IS NULL' } else { 'c.duration_days=' + $duration }
    $query = 'WITH batch(digest) AS (VALUES ' + $values + ') SELECT COUNT(c.digest), COUNT(*) FILTER (WHERE c.digest IS NOT NULL AND ' + $durationSql + '), COUNT(*) FILTER (WHERE c.digest IS NOT NULL AND c.used_by IS NULL AND c.redeemed_at IS NULL) FROM batch b LEFT JOIN activation_cards c ON c.digest=b.digest;'
    $queryFile = Join-Path $Directory 'verification.sql'
    [IO.File]::WriteAllText($queryFile, $query, $utf8)
    $verificationPrefix = if ($VerifyOnly) { 'verification-' + [Guid]::NewGuid().ToString('N') } else { 'verification' }
    $report.verification_output = $verificationPrefix
    $code = Run-Command $psql @('-X','-A','-t','-w','-v','ON_ERROR_STOP=1','-f',(Quoted-Argument $queryFile)) $verificationPrefix 40
    if ($code -ne 0) { throw 'Cards were saved but database verification failed; inspect verification.stderr' }
    $result = [IO.File]::ReadAllText((Join-Path $Directory "$verificationPrefix.stdout"), $utf8).Trim()
    if ($result -notmatch '^(\d+)\|(\d+)\|(\d+)$') { throw 'Unexpected database verification output' }
    $report.matched = [int]$Matches[1]
    $report.correct_duration = [int]$Matches[2]
    $report.unused = [int]$Matches[3]
    if ($report.matched -ne $count -or $report.correct_duration -ne $count -or $report.unused -ne $count) { throw 'Card count, duration or redemption state did not match' }
    $report.state = 'complete'
    $report.verified = $true
} catch {
    $report.state = 'failed'
    $report.error = $_.Exception.Message
} finally {
    if ($VerifyOnly) { $marker.Dispose() }
    foreach ($name in $previous.Keys) { [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process') }
    Save-Status
    $taskName = 'SouthsideCards-' + [IO.Path]::GetFileName($Directory)
    Unregister-ScheduledTask -TaskName $taskName -Confirm:$false -ErrorAction SilentlyContinue
}
if (!$report.verified) { exit 1 }
