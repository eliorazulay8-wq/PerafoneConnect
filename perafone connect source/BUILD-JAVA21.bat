@echo off
setlocal EnableExtensions DisableDelayedExpansion
cd /d "%~dp0"
set "PF_BUILD_SCRIPT=%~f0"
powershell.exe -NoProfile -Command "$lines=Get-Content -LiteralPath $env:PF_BUILD_SCRIPT; $i=[Array]::IndexOf($lines,'# POWERSHELL'); if($i -lt 0){exit 1}; & ([ScriptBlock]::Create(($lines[($i+1)..($lines.Length-1)] -join [Environment]::NewLine)))"
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" echo Build failed. Please share the full output above.
pause
exit /b %RESULT%
# POWERSHELL
$ErrorActionPreference = 'Stop'
if (!(Test-Path -LiteralPath '.\gradlew.bat')) {
    throw 'Put this BAT inside the port folder next to gradlew.bat and build.gradle.'
}
function Test-Jdk21([string]$p) {
    if ([string]::IsNullOrWhiteSpace($p)) { return $false }
    $p = $p.Trim('"')
    if (!(Test-Path -LiteralPath (Join-Path $p 'bin\java.exe'))) { return $false }
    if (!(Test-Path -LiteralPath (Join-Path $p 'bin\javac.exe'))) { return $false }
    $release = Join-Path $p 'release'
    if (!(Test-Path -LiteralPath $release)) { return $false }
    return (Get-Content -LiteralPath $release -Raw) -match '(?m)^JAVA_VERSION=\x2221(?:\.|\x22)'
}
$candidates = @($env:JAVA_HOME)
$candidates += @(Get-Command java.exe -All -ErrorAction SilentlyContinue | ForEach-Object {
    Split-Path (Split-Path $_.Source -Parent) -Parent
})
$portable = Join-Path (Get-Location).Path '.jdk21'
$downloads = Join-Path $env:USERPROFILE 'Downloads'
$roots = @($portable, $downloads, (Join-Path $env:LOCALAPPDATA 'Programs\Eclipse Adoptium'), (Join-Path $env:USERPROFILE '.jdks'))
foreach ($pf in @($env:ProgramFiles, ${env:ProgramFiles(x86)})) {
    if ($pf) {
        foreach ($vendor in @('Java','Eclipse Adoptium','Microsoft','Amazon Corretto','Zulu','BellSoft','Semeru','OpenJDK')) {
            $roots += Join-Path $pf $vendor
        }
    }
}
foreach ($root in $roots) {
    if (Test-Path -LiteralPath $root -PathType Container) {
        $candidates += $root
        $candidates += @(Get-ChildItem -LiteralPath $root -Directory -ErrorAction SilentlyContinue | ForEach-Object FullName)
    }
}
$jdk = $candidates | Where-Object { Test-Jdk21 $_ } | Select-Object -First 1
if (!$jdk) {
    Write-Host 'Java 21 JDK not found. Setting up a portable copy (no administrator needed).' -ForegroundColor Yellow
    $name = 'OpenJDK21U-jdk_x64_windows_hotspot_21.0.13.1_2.zip'
    $hash = 'bbebea1469996b276683c9299c227b294f85c847039c82633218186a4ad4fbf2'
    $url = 'https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/' + $name
    $zip = Join-Path $downloads $name
    if (!(Test-Path -LiteralPath $zip) -or ((Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash -ne $hash)) {
        New-Item -ItemType Directory -Force -Path $portable | Out-Null
        $zip = Join-Path $portable $name
        if (!(Test-Path -LiteralPath $zip) -or ((Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash -ne $hash)) {
            Write-Host 'Downloading official Temurin Java 21...'
            $temp = $zip + '.download'
            $ProgressPreference = 'SilentlyContinue'
            Invoke-WebRequest -Uri $url -OutFile $temp -UseBasicParsing
            if ((Get-FileHash -LiteralPath $temp -Algorithm SHA256).Hash -ne $hash) {
                Remove-Item -LiteralPath $temp -Force
                throw 'Java ZIP checksum mismatch. Download Java 21 from Adoptium manually.'
            }
            Move-Item -LiteralPath $temp -Destination $zip -Force
        }
    }
    New-Item -ItemType Directory -Force -Path $portable | Out-Null
    Write-Host 'Extracting Java 21...'
    Expand-Archive -LiteralPath $zip -DestinationPath $portable -Force
    $jdk = Get-ChildItem -LiteralPath $portable -Directory | Where-Object { Test-Jdk21 $_.FullName } | Select-Object -First 1 -ExpandProperty FullName
}
if (!$jdk) { throw 'Could not find a valid Java 21 JDK.' }
$env:JAVA_HOME = $jdk.Trim('"')
$env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path
Write-Host ('Using Java: ' + $env:JAVA_HOME) -ForegroundColor Green
& (Join-Path $env:JAVA_HOME 'bin\java.exe') -version
if ($LASTEXITCODE -ne 0) { throw 'Java 21 could not start.' }
& '.\gradlew.bat' ("-Dorg.gradle.java.home=" + $env:JAVA_HOME) clean build --console=plain
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host 'Build successful. Check build\libs.' -ForegroundColor Green
exit 0
