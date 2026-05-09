@echo off
setlocal

set "JAVA_HOME=C:\Program Files\Java\jdk-20.0.1"
set "MAVEN_HOME=C:\_programas\apache-maven-3.8.1"
set "PATH=%MAVEN_HOME%\bin;%PATH%"

if "%~1"=="" (
  set "REPO_URL=https://github.com/xoseportasfer/xestor_reputacion_dixital"
) else (
  set "REPO_URL=%~1"
)

echo ==========================================
echo Spring AI Onboarding Multiagente
echo JAVA_HOME: %JAVA_HOME%
echo MAVEN_HOME: %MAVEN_HOME%
echo REPO_URL: %REPO_URL%
echo ==========================================

call "%MAVEN_HOME%\bin\mvn.cmd" spring-boot:run "-Dspring-boot.run.arguments=%REPO_URL%"

endlocal
