@echo off
setlocal

set "PROJECT_ROOT=%~dp0"

set "MVNW=%PROJECT_ROOT%\mvnw.cmd"
set "JAR=%PROJECT_ROOT%\spring\target\gioscito.jar"

if not exist "%MVNW%" (
    echo Error: Maven Wrapper not found: "%MVNW%"
    exit /b 1
)

where java >nul 2>&1
if errorlevel 1 (
    echo Error: Java not found in PATH.
    exit /b 1
)

echo Building Gioscito...

call "%MVNW%" -f "%PROJECT_ROOT%\pom.xml" -pl spring -am package
if errorlevel 1 (
    echo Error while building Gioscito.
    exit /b 1
)

if not exist "%JAR%" (
    echo Error: Executable JAR not found: "%JAR%"
    echo Check the Spring Boot packaging configuration.
    exit /b 1
)

echo Starting Gioscito...

java -jar "%JAR%" %*
exit /b %ERRORLEVEL%
