@echo off
setlocal
set MAVEN_PROJECTBASEDIR=%~dp0
set WRAPPER_DIR=%MAVEN_PROJECTBASEDIR%apache-maven-3.9.6
if exist "%WRAPPER_DIR%\bin\mvn.cmd" (
  call "%WRAPPER_DIR%\bin\mvn.cmd" %*
) else (
  echo Maven not found. Install Maven or ensure apache-maven-3.9.6 exists in the project root.
  exit /b 1
)
