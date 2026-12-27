@echo off
rem Starts the React client on http://localhost:5173 (the server must run too)
cd /d "%~dp0client"

rem Node.js that was installed with fnm is not on PATH, so it is called through fnm.
set "RUN="
where node >nul 2>nul || set "RUN=fnm exec --using=default cmd /c"

if not exist node_modules call %RUN% npm install

rem The site is useless without the server, so wait until it answers.
curl -s -o nul http://localhost:8081/api/auth/me && goto ready
echo.
echo Waiting for the server. If you did not start it yet, double-click start-server-demo.cmd
:wait
ping -n 3 127.0.0.1 >nul
curl -s -o nul http://localhost:8081/api/auth/me || goto wait
:ready
echo The server is running. Opening the site...
call %RUN% npm run dev -- --open
pause
