@echo off
rem Starts the Spring Boot server on http://localhost:8081
rem   start-server.cmd        normal start, the data is kept
rem   start-server.cmd demo   deletes the college_equipment database and loads the demo data
cd /d "%~dp0server"

if not defined DB_PASSWORD if not exist .env (
  copy .env.example .env >nul
  echo Write your MySQL password after DB_PASSWORD= , save, and start this file again.
  notepad .env
  exit /b 1
)

if /i "%~1"=="demo" (
  call .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
) else (
  call .\mvnw.cmd spring-boot:run
)
pause
