Push-Location $PSScriptRoot
$previousSecret = $env:JWT_SECRET
try {
    if ([string]::IsNullOrWhiteSpace($previousSecret)) {
        $key = New-Object byte[] 32
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($key) } finally { $rng.Dispose() }
        $env:JWT_SECRET = [Convert]::ToBase64String($key)
        Write-Host 'Using a temporary JWT key. Sign in again after restarting.'
    }
    & .\mvnw.cmd spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'Backend launch failed.' }
} finally {
    $env:JWT_SECRET = $previousSecret
    Pop-Location
}
