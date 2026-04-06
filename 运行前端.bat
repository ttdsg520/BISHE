@echo off
chcp 65001 >nul
cd /d "%~dp0frontend"
if not exist "node_modules\" (
  echo 首次运行，正在 npm install ...
  call npm install
)
echo ========================================
echo   前端开发服务 (默认 http://localhost:5173)
echo ========================================
call npm run dev
pause
