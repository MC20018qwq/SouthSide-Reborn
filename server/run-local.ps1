$ErrorActionPreference = 'Stop'
$application = Join-Path $PSScriptRoot 'build/install/southside-service/bin/southside-service.bat'
if (-not (Test-Path -LiteralPath $application)) {
    & (Join-Path $PSScriptRoot 'gradlew.bat') -p $PSScriptRoot installDist --no-daemon --max-workers=1
    if ($LASTEXITCODE -ne 0) { throw 'Server build failed' }
}
& $application local
exit $LASTEXITCODE
