$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$mariaDbHome = 'C:\Program Files\MariaDB 11.4'
$mariaDbServer = Join-Path $mariaDbHome 'bin\mariadbd.exe'
$mariaDbClient = Join-Path $mariaDbHome 'bin\mariadb.exe'
$dataDir = Join-Path $root 'runtime\mariadb-data'
$config = Join-Path $dataDir 'my.ini'

if (-not (Test-Path $mariaDbServer)) {
    throw "MariaDB server not found: $mariaDbServer"
}

if (-not (Test-Path $config)) {
    throw "Project MariaDB config not found: $config"
}

Write-Host 'Starting project MariaDB on 127.0.0.1:3307...'
Write-Host 'Keep this terminal open while running the Spring Boot app.'

& $mariaDbServer "--defaults-file=$config" "--log-error=$(Join-Path $dataDir 'project-mariadb.err')"
