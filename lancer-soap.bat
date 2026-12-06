@echo off
setlocal
cd /d "%~dp0"
if not defined FOOTRENT_DB set "FOOTRENT_DB=%~dp0data\footrent.db"
call mvn -B -f soap\pom.xml exec:java
exit /b %errorlevel%