$ErrorActionPreference = 'Stop'

$maven = Join-Path $PSScriptRoot '.tools\apache-maven-3.9.9\bin\mvn.cmd'

if (-not (Test-Path $maven)) {
    Write-Error "Local Maven was not found at $maven"
}

& $maven spring-boot:run '-Dspring-boot.run.profiles=local'
