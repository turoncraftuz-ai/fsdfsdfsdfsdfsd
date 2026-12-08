@echo off
java -version
call mvn clean package
if %ERRORLEVEL% NEQ 0 (
  echo Build failed. Make sure JDK 21 and Maven are installed.
  pause
  exit /b 1
)
echo Built successfully: target\TuronCraftCosmetics-1.0.0.jar
pause
