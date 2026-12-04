@echo off
rem Builds the library. Pass --with-examples to also build the example applications.
setlocal

cd /d "%~dp0.."

echo ==^> Library
call mvnw.cmd -B clean verify
if errorlevel 1 exit /b 1

if /I "%~1"=="--with-examples" (
    echo ==^> Installing library for the examples
    call mvnw.cmd -B -DskipTests install
    if errorlevel 1 exit /b 1

    for /d %%d in (examples\*) do (
        if exist "%%d\pom.xml" (
            echo ==^> %%d
            if exist "%%d\package.json" (
                pushd "%%d"
                call npm ci
                if errorlevel 1 (popd & exit /b 1)
                call npm run build
                if errorlevel 1 (popd & exit /b 1)
                popd
            )
            call mvnw.cmd -B -f "%%d\pom.xml" verify
            if errorlevel 1 exit /b 1
        )
    )
)

echo Done.
