@echo off
:: =============================================================
:: MiniSpotify - Script de compilation et lancement (Windows)
:: =============================================================
:: Usage : run.bat [serveur|client|admin]
:: Sans argument : affiche le menu interactif

setlocal enabledelayedexpansion
set ROOT=%~dp0

:: Couleurs ANSI (Windows 10+)
for /f %%a in ('echo prompt $E^| cmd /q') do set ESC=%%a
set GREEN=%ESC%[92m
set BLUE=%ESC%[94m
set YELLOW=%ESC%[93m
set RED=%ESC%[91m
set RESET=%ESC%[0m

echo.
echo %GREEN%============================================%RESET%
echo %GREEN%      Mini Spotify - Launcher Windows      %RESET%
echo %GREEN%============================================%RESET%
echo.

:: ===== SERVEUR =====
:compile_server
set SERV_SRC=%ROOT%SpotifyServeur\src
set SERV_BIN=%ROOT%SpotifyServeur\bin
set SERV_LIB=%ROOT%SpotifyServeur\lib\jlayer-1.0.1.jar

if not exist "%SERV_BIN%" mkdir "%SERV_BIN%"

echo %BLUE%[1/3] Compilation du Serveur...%RESET%
javac -cp "%SERV_LIB%" -d "%SERV_BIN%" "%SERV_SRC%\MainServer.java" "%SERV_SRC%\ClientHandler.java" "%SERV_SRC%\AdminHandler.java" "%SERV_SRC%\MusiqueService.java"
if errorlevel 1 (
    echo %RED%Erreur compilation serveur !%RESET%
    goto end
)
echo %GREEN%Serveur compilé !%RESET%

:: ===== CLIENT =====
:compile_client
set CLI_SRC=%ROOT%SpotifyClient\src
set CLI_BIN=%ROOT%SpotifyClient\bin
set CLI_LIB=%ROOT%SpotifyClient\lib

:: Cherche jlayer dans le dossier lib client (ou dans serveur)
set CLI_JLAYER=%CLI_LIB%\jlayer-1.0.1.jar
if not exist "%CLI_JLAYER%" set CLI_JLAYER=%SERV_LIB%

:: Cherche FlatLaf
set FLAT_JAR=
for %%f in ("%CLI_LIB%\flatlaf*.jar") do set FLAT_JAR=%%f

set CLI_CP=%CLI_JLAYER%
if defined FLAT_JAR set CLI_CP=%CLI_CP%;%FLAT_JAR%

if not exist "%CLI_BIN%" mkdir "%CLI_BIN%"

echo %BLUE%[2/3] Compilation du Client...%RESET%
javac -cp "%CLI_CP%" -d "%CLI_BIN%" ^
  "%CLI_SRC%\client\ServerConnection.java" ^
  "%CLI_SRC%\client\AudioPlayer.java" ^
  "%CLI_SRC%\client\ui\SpotifyColors.java" ^
  "%CLI_SRC%\client\ui\WrapLayout.java" ^
  "%CLI_SRC%\client\ui\RoundedButton.java" ^
  "%CLI_SRC%\client\ui\ProgressSlider.java" ^
  "%CLI_SRC%\client\ui\VolumeSlider.java" ^
  "%CLI_SRC%\client\ui\MusicCard.java" ^
  "%CLI_SRC%\client\ui\PlayerBar.java" ^
  "%CLI_SRC%\client\ui\Sidebar.java" ^
  "%CLI_SRC%\client\ui\MainPanel.java" ^
  "%CLI_SRC%\client\ui\ConnectDialog.java" ^
  "%CLI_SRC%\client\SpotifyClientApp.java"
if errorlevel 1 (
    echo %RED%Erreur compilation client !%RESET%
    goto end
)
echo %GREEN%Client compilé !%RESET%

:: ===== ADMIN =====
:compile_admin
set ADM_SRC=%ROOT%SpotifyAdmin\src
set ADM_BIN=%ROOT%SpotifyAdmin\bin
set ADM_LIB=%ROOT%SpotifyAdmin\lib

set ADM_JLAYER=%ADM_LIB%\jlayer-1.0.1.jar
if not exist "%ADM_JLAYER%" set ADM_JLAYER=%SERV_LIB%

set ADM_CP=%ADM_JLAYER%
set FLAT_JAR_ADM=
for %%f in ("%ADM_LIB%\flatlaf*.jar") do set FLAT_JAR_ADM=%%f
if defined FLAT_JAR_ADM set ADM_CP=%ADM_CP%;%FLAT_JAR_ADM%

if not exist "%ADM_BIN%" mkdir "%ADM_BIN%"

echo %BLUE%[3/3] Compilation de l'Admin...%RESET%
javac -cp "%ADM_CP%" -d "%ADM_BIN%" ^
  "%ADM_SRC%\admin\ui\AdminColors.java" ^
  "%ADM_SRC%\admin\AdminConnection.java" ^
  "%ADM_SRC%\admin\SpotifyAdminApp.java"
if errorlevel 1 (
    echo %RED%Erreur compilation admin !%RESET%
    goto end
)
echo %GREEN%Admin compilé !%RESET%

echo.
echo %GREEN%=====================================%RESET%
echo %GREEN%  Compilation terminée avec succès ! %RESET%
echo %GREEN%=====================================%RESET%
echo.

:: Si argument passé, lancer directement
if "%1"=="serveur" goto run_serveur
if "%1"=="client"  goto run_client
if "%1"=="admin"   goto run_admin

:: Menu interactif
:menu
echo Que voulez-vous lancer ?
echo   [1] Serveur
echo   [2] Client (interface Spotify)
echo   [3] Admin  (gestion musiques)
echo   [4] Quitter
echo.
set /p choice=Votre choix : 

if "%choice%"=="1" goto run_serveur
if "%choice%"=="2" goto run_client
if "%choice%"=="3" goto run_admin
if "%choice%"=="4" goto end
goto menu

:run_serveur
echo.
echo %GREEN%Lancement du Serveur (port 5000 clients, 5001 admins)...%RESET%
cd "%ROOT%SpotifyServeur"
java -cp "bin;lib\jlayer-1.0.1.jar" MainServer
goto end

:run_client
echo.
echo %GREEN%Lancement du Client Mini Spotify...%RESET%
cd "%ROOT%SpotifyClient"
set RUN_CP="%ROOT%SpotifyClient\bin;%CLI_JLAYER%"
if defined FLAT_JAR set RUN_CP="%ROOT%SpotifyClient\bin;%CLI_JLAYER%;%FLAT_JAR%"
java -cp %RUN_CP% client.SpotifyClientApp
goto end

:run_admin
echo.
echo %GREEN%Lancement de l'interface Admin...%RESET%
cd "%ROOT%SpotifyAdmin"
set RUN_CP_ADM="%ROOT%SpotifyAdmin\bin;%ADM_JLAYER%"
if defined FLAT_JAR_ADM set RUN_CP_ADM="%ROOT%SpotifyAdmin\bin;%ADM_JLAYER%;%FLAT_JAR_ADM%"
java -cp %RUN_CP_ADM% admin.SpotifyAdminApp
goto end

:end
endlocal
pause
