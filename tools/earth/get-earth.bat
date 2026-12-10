@echo off
rem Verified immutable data releases for Civic Ledger: earth-2 by default.
rem Second argument earth-1 fetches the old bake input, world-1 the LC3
rem nations, world-2 WD1's production world. Older assets remain available.
rem Each version has its own data file, SHA and GitHub release tag.
rem Play CityBuilderSim.bat asks for Earth; Build EXE.bat also asks for world-2.
rem
rem Run from another script: call "tools\earth\get-earth.bat" nopause world-2
rem With no download needed, only the SHA-256 is checked. Exit 0 means verified
rem data, 1 failure: packaging stops without its data. Downloads use a partial
rem file and are checked before replacing the requested local version.
setlocal
pushd "%~dp0..\.."
if not exist "tools\earth\get-earth.bat" (
  echo Earth: cannot find the project folder from %~dp0
  popd
  exit /b 1
)
set "FILE=data\earth-2.bin"
set "HASHFILE=tools\earth\earth-2.sha256"
set "URL=https://github.com/2048Israel/CityBuilderSim/releases/download/earth-2/earth-2.bin"
set "TAG=earth-2"
set "SIZE=about 282 MB"
rem "earth-1" as the second argument fetches earth-1.bin instead, the bake's input (bake-earth-2.bat).
if /i "%~2"=="earth-1" (
    set "FILE=data\earth-1.bin"
    set "HASHFILE=tools\earth\earth-1.sha256"
    set "URL=https://github.com/2048Israel/CityBuilderSim/releases/download/earth-1/earth-1.bin"
    set "TAG=earth-1"
    set "SIZE=about 53 MB"
)
rem "world-1" as the second argument fetches world-1.bin, the nations' world (WN0), against tools\world\world-1.sha256.
if /i "%~2"=="world-1" (
    set "FILE=data\world-1.bin"
    set "HASHFILE=tools\world\world-1.sha256"
    set "URL=https://github.com/2048Israel/CityBuilderSim/releases/download/world-1/world-1.bin"
    set "TAG=world-1"
    set "SIZE=the nations' world"
)
rem WD1 uses a new immutable release; the world-1 option above still fetches LC3.
if /i "%~2"=="world-2" (
    set "FILE=data\world-2.bin"
    set "HASHFILE=tools\world\world-2.sha256"
    set "URL=https://github.com/2048Israel/CityBuilderSim/releases/download/world-2/world-2.bin"
    set "TAG=world-2"
    set "SIZE=the nations world"
)
set "PART=%FILE%.download"
set "RC=1"

if not exist "%HASHFILE%" (
  echo Earth: %HASHFILE% is missing - this copy is older than the Earth.
  goto done
)
for /f "usebackq tokens=1" %%h in ("%HASHFILE%") do set "WANT=%%h"

if not exist "%FILE%" goto fetch
call :hash "%FILE%"
if /i "%GOT%"=="%WANT%" (
  echo Earth: %FILE% is in place.
  set "RC=0"
  goto done
)
echo Earth: %FILE% does not match %HASHFILE%, so it is fetched again.

:fetch
echo Earth: downloading %FILE% from GitHub (%SIZE%)...
if not exist data md data
if exist "%PART%" del /q "%PART%"
set "GOTIT="
where curl >nul 2>&1
if errorlevel 1 goto powershell
curl -L --fail --retry 3 --retry-delay 5 --progress-bar -o "%PART%" "%URL%"
if not errorlevel 1 set "GOTIT=1"
if defined GOTIT goto downloaded
:powershell
if exist "%PART%" del /q "%PART%"
powershell -NoProfile -Command "$ProgressPreference = 'SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol = 'Tls12'; try { Invoke-WebRequest -UseBasicParsing -Uri $env:URL -OutFile $env:PART } catch { exit 1 }"
if not errorlevel 1 set "GOTIT=1"
:downloaded
if not defined GOTIT goto nodownload
if not exist "%PART%" goto nodownload

call :hash "%PART%"
if /i not "%GOT%"=="%WANT%" (
  echo Earth: the download does not match %HASHFILE%, so it was thrown away.
  del /q "%PART%"
  goto done
)
move /y "%PART%" "%FILE%" >nul
if errorlevel 1 (
  echo Earth: could not move the download to %FILE% - is the game open?
  goto done
)
echo Earth: %FILE% is in place.
set "RC=0"
goto done

:nodownload
if exist "%PART%" del /q "%PART%"
echo Earth: could not download it. Check the connection, or put %TAG%.bin
echo in the data folder by hand from
echo     https://github.com/2048Israel/CityBuilderSim/releases/tag/%TAG%

:done
popd
if /i not "%~1"=="nopause" (
  echo.
  pause
)
exit /b %RC%

rem Sets GOT to the SHA-256 of the file named, in lower-case hex, no spaces.
:hash
set "GOT="
for /f "skip=1 delims=" %%h in ('certutil -hashfile "%~1" SHA256') do if not defined GOT set "GOT=%%h"
if defined GOT set "GOT=%GOT: =%"
exit /b 0
