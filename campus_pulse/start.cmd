@echo off
cd /d "%~dp0"
where java >nul 2>nul || (echo Install Java JDK 17 or 21 first. & exit /b 1)
if not exist data mkdir data
if not exist uploads mkdir uploads
call mvnw.cmd spring-boot:run %*
