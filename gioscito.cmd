
@echo off

setlocal

set "PROJECT_ROOT=%~dp0"

set "MVNW=%PROJECT_ROOT%\mvnw.cmd"

set "JAR=%PROJECT_ROOT%\spring\target\gioscito.jar"

set "BUILD=false"

set "RUN_TESTS=false"

:parse_args

if "%~1"=="" goto args_done

if "%~1"=="-b" (
    set "BUILD=true"
    shift
    goto parse_args
)

if "%~1"=="-t" (
    set "RUN_TESTS=true"
    shift
    goto parse_args
)

goto args_done

:args_done

if not exist "%JAR%" (
    set "BUILD=true"
)

if "%BUILD%"=="true" (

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

    if "%RUN_TESTS%"=="true" (
        call "%MVNW%" -f "%PROJECT_ROOT%\pom.xml" -pl spring -am package
    ) else (
        call "%MVNW%" -f "%PROJECT_ROOT%\pom.xml" -pl spring -am package -DskipTests
    )

    if errorlevel 1 (
        echo Error while building Gioscito.
        exit /b 1
    )

) else (

    if "%RUN_TESTS%"=="true" (
        echo Warning: -t has no effect when building is not required.
    )

)

if not exist "%JAR%" (
    echo Error: Executable JAR not found: "%JAR%"
    exit /b 1
)

echo Starting Gioscito...

java -jar "%JAR%" --spring.profiles.active=inMemoryData %*

exit /b %ERRORLEVEL%