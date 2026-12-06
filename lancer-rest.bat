@echo off
setlocal
cd /d "%~dp0"
if not defined CATALINA_HOME (
  echo Definir CATALINA_HOME vers Tomcat 10.1.
  exit /b 1
)
if not defined FOOTRENT_DB set "FOOTRENT_DB=%~dp0data\footrent.db"
copy /Y "rest\target\footrent.war" "%CATALINA_HOME%\webapps\footrent.war" >nul
if errorlevel 1 exit /b 1
call "%CATALINA_HOME%\bin\catalina.bat" run
exit /b %errorlevel%