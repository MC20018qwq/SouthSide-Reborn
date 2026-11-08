param(
    [string]$SwiftRoot = 'F:\CodexToolchains\swift-6.1.3\toolchain',
    [string]$VcVars = 'F:\VisualStudio\18\BuildTools\VC\Auxiliary\Build\vcvars64.bat'
)
$ErrorActionPreference = 'Stop'
$veilRoot = Split-Path $PSScriptRoot -Parent
$veilCompiler = Join-Path $SwiftRoot 'LocalApp\Programs\Swift\Toolchains\6.1.3+Asserts\usr\bin\swiftc.exe'
$veilSdk = Join-Path $SwiftRoot 'LocalApp\Programs\Swift\Platforms\6.1.3\Windows.platform\Developer\SDKs\Windows.sdk'
foreach ($veilPath in @($veilCompiler, $veilSdk, $VcVars)) {
    if (-not (Test-Path -LiteralPath $veilPath)) { throw "Missing toolchain path: $veilPath" }
    if ($veilPath.Contains('"') -or $veilPath.Contains("`n") -or $veilPath.Contains('%')) { throw 'Unsupported command-file path characters' }
}
$veilScript = Join-Path $veilRoot 'build\native-check.cmd'
New-Item -ItemType Directory -Force -Path (Split-Path $veilScript -Parent) | Out-Null
$veilLines = @(
    '@echo off',
    "call `"$VcVars`" >nul",
    "set `"VEIL_TEST_SWIFTC=$veilCompiler`"",
    "set `"VEIL_TEST_SWIFT_RUNTIME=$SwiftRoot`"",
    "set `"VEIL_TEST_SWIFT_SDK=$veilSdk`"",
    'set "PATH=%VEIL_TEST_SWIFT_RUNTIME%;%PATH%"',
    "cd /d `"$veilRoot`"",
    'call gradlew.bat test validatePlugins --console=plain',
    'if errorlevel 1 exit /b 1',
    'call gradlew.bat -p examples/demo build --console=plain'
)
Set-Content -LiteralPath $veilScript -Value $veilLines -Encoding utf8
& cmd.exe /d /c $veilScript
if ($LASTEXITCODE -ne 0) { throw "Native verification failed: exit $LASTEXITCODE" }
