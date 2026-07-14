@echo off
setlocal

cd /d "%~dp0"

if not exist "certs\cert.pem" (
    powershell -ExecutionPolicy Bypass -File "scripts\generate_tls_cert.ps1"
)

if not exist "certs\key.pem" (
    powershell -ExecutionPolicy Bypass -File "scripts\generate_tls_cert.ps1"
)

venv\Scripts\python.exe -m uvicorn app.main:app --reload --host 127.0.0.1 --port 8443 --ssl-certfile certs\cert.pem --ssl-keyfile certs\key.pem
