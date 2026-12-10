@echo off
rem WD1: each immutable version keeps its own file, SHA and release; older builds keep theirs.
setlocal
pushd "%~dp0..\.."
set "CBS_DATA_TAG=earth-2"
for %%T in (earth-1 world-1 world-2) do if /i "%~2"=="%%T" set "CBS_DATA_TAG=%%T"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "tools\earth\get-data.ps1"
set "RC=%ERRORLEVEL%"
popd
if /i not "%~1"=="nopause" pause
exit /b %RC%
