@echo off
cd /d "%~dp0"
call gradlew.bat build > build-log.txt 2>&1
if errorlevel 1 (
  echo Build failed. Send build-log.txt back to Claude.
) else (
  echo Done. Your mod is build\libs\money-hud-1.0.0.jar
)
pause
