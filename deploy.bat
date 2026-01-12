@echo off
set JAR_NAME=shodrone.app1-0.1.0.jar
set SOURCE_DIR=shodrone.app1\target
set DEPLOY_DIR=deploy

echo Deploying Java application...

if not exist %DEPLOY_DIR% (
    mkdir %DEPLOY_DIR%
)

:: Copy the main JAR
copy /Y "%SOURCE_DIR%\%JAR_NAME%" "%DEPLOY_DIR%"

:: Optional: copy dependencies
if exist "%SOURCE_DIR%\dependency" (
    xcopy /Y /E /I "%SOURCE_DIR%\dependency" "%DEPLOY_DIR%\dependency"
)

echo Deployment complete.
pause
