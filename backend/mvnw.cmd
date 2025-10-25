@REM Maven wrapper script for Windows

@echo off

set MAVEN_PROJECTBASEDIR=%~dp0
if "%MAVEN_PROJECTBASEDIR%"=="" set MAVEN_PROJECTBASEDIR=.

set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

java %JAVA_OPTS% -cp .mvn\wrapper\maven-wrapper.jar %WRAPPER_LAUNCHER% %*