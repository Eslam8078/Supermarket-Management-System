@echo off
setlocal
if not exist out mkdir out
if exist sources.txt del sources.txt
for /r src %%F in (*.java) do echo %%F>>sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  echo Build failed.
  del sources.txt
  exit /b 1
)
del sources.txt
echo Build completed successfully.
