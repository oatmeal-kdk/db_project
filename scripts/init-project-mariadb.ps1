$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$mariaDbClient = 'C:\Program Files\MariaDB 11.4\bin\mariadb.exe'
$initSql = Join-Path $root 'database\mariadb-init.sql'

if (-not (Test-Path $mariaDbClient)) {
    throw "MariaDB client not found: $mariaDbClient"
}

if (-not (Test-Path $initSql)) {
    throw "Init SQL not found: $initSql"
}

& $mariaDbClient --skip-ssl -h 127.0.0.1 -P 3307 -u root -p1234 -e "source $($initSql.Replace('\', '/'))"
& $mariaDbClient --skip-ssl -h 127.0.0.1 -P 3307 -u tournament_user -p1234 -e "SHOW DATABASES;"
