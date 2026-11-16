$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($env:DB_USERNAME)) {
    $env:DB_USERNAME = "postgres"
}

if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
    $env:DB_PASSWORD = Read-Host "Digite a senha do PostgreSQL"
}

$applicationUrl = "http://localhost:8080/api/health"
$process = Start-Process `
    -FilePath "cmd.exe" `
    -ArgumentList "/c .\mvnw.cmd spring-boot:run" `
    -NoNewWindow `
    -PassThru

try {
    $ready = $false

    for ($attempt = 1; $attempt -le 60; $attempt++) {
        Start-Sleep -Seconds 1

        if ($process.HasExited) {
            throw "A aplicação encerrou antes de responder. Verifique o log do Maven."
        }

        try {
            $response = Invoke-WebRequest -Uri $applicationUrl -UseBasicParsing -TimeoutSec 2
            if ($response.StatusCode -eq 200) {
                $ready = $true
                break
            }
        } catch {
            # O servidor ainda está iniciando.
        }
    }

    if (-not $ready) {
        throw "A aplicação não respondeu em até 60 segundos."
    }

    Start-Process $applicationUrl
    Write-Host "GameShelf está disponível em $applicationUrl"
    Write-Host "Pressione Ctrl+C para encerrar a aplicação."

    Wait-Process -Id $process.Id
} finally {
    if (-not $process.HasExited) {
        Stop-Process -Id $process.Id -Force
    }
}
