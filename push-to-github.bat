@echo off
cd /d "%~dp0"
echo Uploading project to GitHub... > push-log.txt
if not exist .git git init >> push-log.txt 2>&1
git config user.name "Adina Zhantassova"
git config user.email "adinazh2007-lab@users.noreply.github.com"
git add -A >> push-log.txt 2>&1
git commit -m "Creative exam project: Push Notification in an E-Commerce System" >> push-log.txt 2>&1
git branch -M main >> push-log.txt 2>&1
git remote remove origin >nul 2>&1
git remote add origin https://github.com/adinazh2007-lab/push-notification-ecommerce.git >> push-log.txt 2>&1
echo If a GitHub sign-in window opens, sign in to Adinas account.
git push -u origin main >> push-log.txt 2>&1
echo ---- DONE ---- >> push-log.txt
type push-log.txt
pause
