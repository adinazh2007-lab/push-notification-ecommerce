@echo off
cd /d "%~dp0web-app"
echo Installing packages...
call npm install
echo.
echo Starting web app on http://localhost:3001 (keep this window open)
node server.js
pause
