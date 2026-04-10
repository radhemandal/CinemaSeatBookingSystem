@echo off
REM ─────────────────────────────────────────────────────────────────────────────
REM  Cinema Seat Booking System – Build & Run Script (Windows)
REM  Author: Radhe Kumar Mandal | ID: 2541151
REM ─────────────────────────────────────────────────────────────────────────────

REM ── CONFIGURE THESE PATHS ────────────────────────────────────────────────────
SET JAVAFX_SDK=C:\Users\Acer\Downloads\openjfx-26_windows-x64_bin-sdk\javafx-sdk-26
SET MYSQL_JAR=C:\Users\Acer\Downloads\mysql-connector-j-9.5.0\mysql-connector-j-9.5.0\mysql-connector-j-9.5.0.jar
REM ─────────────────────────────────────────────────────────────────────────────

SET OUT_DIR=out
SET MAIN_CLASS=cinema.Main

echo =^> Compiling...
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

setlocal enabledelayedexpansion
set "files="
for /r src %%f in (*.java) do set "files=!files! "%%f""

javac ^
  --module-path "%JAVAFX_SDK%\lib" ^
  --add-modules javafx.controls ^
  -cp "%MYSQL_JAR%" ^
  -d "%OUT_DIR%" ^
  !files!

del sources.txt
echo =^> Compilation successful.

echo =^> Launching application...
java ^
  --module-path "%JAVAFX_SDK%\lib" ^
  --add-modules javafx.controls ^
  --enable-native-access=javafx.graphics ^
  --add-opens javafx.controls/com.sun.javafx.scene.control.behavior=ALL-UNNAMED ^
  --add-opens javafx.base/com.sun.javafx.event=ALL-UNNAMED ^
  -cp "%OUT_DIR%;%MYSQL_JAR%" ^
  %MAIN_CLASS%

pause
