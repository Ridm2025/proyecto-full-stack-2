$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not $env:JWT_SECRET) {
  $bytes = New-Object byte[] 48
  $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  $rng.GetBytes($bytes)
  $rng.Dispose()
  $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
}
$env:DEMO_DATA = 'true'
if (-not (Get-Command mvn.cmd -ErrorAction SilentlyContinue)) { throw 'Maven no encontrado. Instala Apache Maven o abre pom.xml en tu IDE.' }
mvn.cmd spring-boot:run
