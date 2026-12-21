@echo off
setlocal

rem Construit l'application sans nettoyer target, car Tomcat peut verrouiller ses archives.
set "PROJECT_ROOT=%~dp0"
set "MAVEN_REPO=%PROJECT_ROOT%.tools\maven-repo-cache"

call "%PROJECT_ROOT%.tools\apache-maven-3.9.9\bin\mvn.cmd" -o "-Dmaven.repo.local=%MAVEN_REPO%" "-Dmaven.test.skip=true" -f "%PROJECT_ROOT%backend\pom.xml" package
if errorlevel 1 exit /b %errorlevel%

echo.
echo Build reussi. Fichier a deployer : %PROJECT_ROOT%backend\target\gymflow.war
