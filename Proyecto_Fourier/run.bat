@echo off
title Ejecutor Directo de JavaFX - ITESS
cd /d "%~dp0"
cls
echo ===================================================
echo     COMPILANDO PROYECTO DIRECTAMENTE CON JAVA
echo ===================================================
echo.

:: 1. Ruta de los archivos fuente en base a tu jerarquia
set "SOURCES_DIR=proyecto_series\src\main\java\mx\edu\itess\tics"

:: 2. Localizar las librerias de JavaFX en tu cache local de Maven (.m2)
set "FX_PATH=%USERPROFILE%\.m2\repository\org\openjfx"

echo [1/3] Verificando entorno grafico...
if not exist "%FX_PATH%" (
    echo [ERROR] No se encontro la cache de JavaFX en la ruta esperada.
    goto error_fin
)

:: Definimos explicitamente los jars necesarios que pide tu modulo
set "FX_MODULES=%FX_PATH%\javafx-controls\17.0.2\javafx-controls-17.0.2-win.jar;%FX_PATH%\javafx-graphics\17.0.2\javafx-graphics-17.0.2-win.jar;%FX_PATH%\javafx-base\17.0.2\javafx-base-17.0.2-win.jar"

echo [2/3] Compilando clases de Java...
if not exist "bin_out" mkdir "bin_out"

:: Compilamos todos los archivos .java incluyendo el nuevo Launcher
javac -d bin_out -cp "%FX_MODULES%" "%SOURCES_DIR%\*.java"
if %errorlevel% neq 0 (
    echo [ERROR] Hubo un problema al compilar el codigo. Revisa la sintaxis.
    goto error_fin
)

echo [3/3] Lanzando la interfaz grafica de la evaluacion...
echo.
:: LLAMAMOS AL LAUNCHER EN LUGAR DE MAINAPP PARA EVITAR EL BLOQUEO DE ENTORNO
java -cp "bin_out;%FX_MODULES%" mx.edu.itess.tics.Launcher

goto fin

:error_fin
echo.
echo Ejecucion cancelada debido a un error.
:fin
echo.
echo ===================================================
pause