param(
    [Parameter(Mandatory=$true)][string]$RequestFile,
    [Parameter(Mandatory=$true)][string]$OutputFile
)
$ErrorActionPreference = 'Stop'
$application = Join-Path $PSScriptRoot 'build/install/southside-service/bin/southside-service.bat'
if (-not (Test-Path -LiteralPath $application)) { throw 'Run server/gradlew.bat installDist first' }
& $application local-admin ([IO.Path]::GetFullPath($RequestFile)) ([IO.Path]::GetFullPath($OutputFile))
exit $LASTEXITCODE
