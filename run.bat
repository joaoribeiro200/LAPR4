@echo off
set JAR_NAME=shodrone.app1-0.1.0.jar
set DEPLOY_DIR=deploy
set MAIN_CLASS=shodrone.app1/src/main/java/hello/HelloWorld.java

cd %DEPLOY_DIR%

echo Running Java application...

:: Use dependencies in classpath
start java -cp "%JAR_NAME%;dependency/*" %MAIN_CLASS%

echo Application started.
pause
