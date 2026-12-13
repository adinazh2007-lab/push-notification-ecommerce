@echo off
cd /d "%~dp0"
echo Starting PostgreSQL and MongoDB...
docker compose up -d > setup-log.txt 2>&1
echo ---- docker ps ---- >> setup-log.txt
docker ps >> setup-log.txt 2>&1
type setup-log.txt
echo.
echo Done. You can close this window.
pause
