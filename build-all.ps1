# Baut die Mod fuer alle Minecraft-Versionen in versions/ und sammelt die Jars in dist/
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

New-Item -ItemType Directory -Force dist | Out-Null
$versions = Get-ChildItem versions -Filter *.properties | ForEach-Object { $_.BaseName } | Sort-Object
$failed = @()

foreach ($mc in $versions) {
    Write-Host "=== Minecraft $mc ===" -ForegroundColor Cyan
    Remove-Item -Recurse -Force build\libs -ErrorAction SilentlyContinue
    & .\gradlew.bat build "-Pmc=$mc"
    if ($LASTEXITCODE -ne 0) { $failed += $mc; continue }
    Get-ChildItem build\libs\*.jar | Where-Object { $_.Name -notmatch '-sources' } |
        Copy-Item -Destination dist -Force
}

Write-Host ""
Get-ChildItem dist\*.jar | ForEach-Object { Write-Host "  $($_.Name)" }
if ($failed.Count -gt 0) {
    Write-Host "Fehlgeschlagen: $($failed -join ', ')" -ForegroundColor Red
    exit 1
}
Write-Host "Alle Versionen gebaut." -ForegroundColor Green
