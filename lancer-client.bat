@echo off
setlocal
cd /d "%~dp0"
call mvn -B -pl client javafx:run
exit /b %errorlevel%