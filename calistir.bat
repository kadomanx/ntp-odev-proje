@echo off
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
(for /r src %%f in (*.java) do @echo "%%f") > sources.tmp
javac -encoding UTF-8 -cp "lib/*" -d out @sources.tmp
set DERLEME_KODU=%errorlevel%
del sources.tmp
if not %DERLEME_KODU%==0 (
    echo Derleme sirasinda hata olustu!
    pause
    exit /b %DERLEME_KODU%
)
java -cp "out;lib/*" com.milyoner.Main
