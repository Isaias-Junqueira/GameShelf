$ErrorActionPreference = "Stop"

$consoleOutputEncoding = [System.Text.UTF8Encoding]::new($false)
[Console]::InputEncoding = $consoleOutputEncoding
[Console]::OutputEncoding = $consoleOutputEncoding
$OutputEncoding = $consoleOutputEncoding
chcp 65001 | Out-Null

$env:JDK_JAVA_OPTIONS = "-Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US"
Set-Location $PSScriptRoot/..

if ([string]::IsNullOrWhiteSpace($env:DB_USERNAME)) {
    $env:DB_USERNAME = "postgres"
}

if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
    $securePassword = Read-Host "Enter the PostgreSQL password" -AsSecureString
    $env:DB_PASSWORD =
        [System.Net.NetworkCredential]::new("", $securePassword).Password
}

if ([string]::IsNullOrWhiteSpace($env:GAMESHELF_DEMO_PASSWORD)) {
    do {
        $secureDemoPassword = Read-Host "Set the demo account password (12 to 72 characters; username: demo)" -AsSecureString
        if ($secureDemoPassword.Length -lt 12 -or $secureDemoPassword.Length -gt 72) {
            Write-Host "The demo account password must contain between 12 and 72 characters."
        }
    } while ($secureDemoPassword.Length -lt 12 -or $secureDemoPassword.Length -gt 72)

    $env:GAMESHELF_DEMO_PASSWORD =
        [System.Net.NetworkCredential]::new("", $secureDemoPassword).Password
}

Write-Host "Starting GameShelf at http://localhost:8080"
Write-Host "Demo account username: demo"
Write-Host "Press Ctrl+C to stop the application."

try {
    & .\mvnw.cmd spring-boot:run
}
finally {
    Write-Host "GameShelf has stopped."
}
