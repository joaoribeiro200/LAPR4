@ECHO OFF

REM Checking if the JAVA_HOME is defined
IF EXIST "%JAVA_HOME%" (
  GOTO CheckJavaHome
) ELSE (
  ECHO Error: The JAVA_HOME environment variable isn't defined.
  EXIT /B 1
)

:CheckJavaHome

REM Checking if the MAVEN_HOME is defined
IF EXIST "%MAVEN_HOME%" (
  GOTO CheckMavenHome
) ELSE (
  ECHO Error: The MAVEN_HOME environment variable isn't defined.
  EXIT /B 1
)

:CheckMavenHome

REM Execute Maven commands with desired lifecycle phase (e.g., package, clean, test, etc.)
mvn %1 -DskipTests dependency:copy-dependencies package

IF NOT %ERRORLEVEL% EQU 0 (
  ECHO Error: Maven build failed.
  EXIT /B 1
)

ECHO Maven build completed successfully!

