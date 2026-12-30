@echo off
setlocal
pushd "%~dp0" || exit /b 1
if not defined JWT_SECRET (
    echo Using a temporary JWT key. Sign in again after restarting.
    for /f "delims=" %%K in ('powershell.exe -NoProfile -Command "$key = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($key); [Convert]::ToBase64String($key)"') do set "JWT_SECRET=%%K"
)
if not defined JWT_SECRET (
    popd
    exit /b 1
)
call mvnw.cmd spring-boot:run
set "result=%errorlevel%"
popd
exit /b %result%
