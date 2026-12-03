@echo off
rem Starts the Smart Parking backend (Spring Boot) and frontend (Vite)
rem in two separate windows, then opens the app in the browser.
rem MySQL must already be running on localhost:3306.

setlocal
set "ROOT=%~dp0"

where java >nul 2>nul || (echo [ERROR] Java was not found. Install Java 17 and add it to PATH. & pause & exit /b 1)
where npm  >nul 2>nul || (echo [ERROR] npm was not found. Install Node.js and add it to PATH. & pause & exit /b 1)

rem The backend reads DB_PASSWORD etc. from backend\.env (VS Code loads it via
rem launch.json; here we load it ourselves so the server windows inherit it).
if exist "%ROOT%backend\.env" (
    for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%ROOT%backend\.env") do set "%%A=%%B"
) else (
    echo [WARN] backend\.env not found - the backend may not be able to log in to MySQL.
)

echo Starting backend on http://localhost:8080 ...
start "Smart Parking - Backend" /D "%ROOT%backend" cmd /k ""%ROOT%backend\mvnw.cmd" spring-boot:run"

echo Starting frontend on http://localhost:5173 ...
if not exist "%ROOT%frontend\node_modules" (
    start "Smart Parking - Frontend" /D "%ROOT%frontend" cmd /k "npm install && npm run dev"
) else (
    start "Smart Parking - Frontend" /D "%ROOT%frontend" cmd /k "npm run dev"
)

echo Waiting for the frontend to come up...
timeout /t 8 /nobreak >nul
start "" http://localhost:5173

echo.
echo Both servers are running in their own windows.
echo Close those windows (or press Ctrl+C in them) to stop the app.
timeout /t 5 >nul
endlocal
