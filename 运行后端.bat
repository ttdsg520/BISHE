@echo off
chcp 65001 >nul
cd /d "%~dp0backend"
echo ========================================
echo   杨树种质系统 - 后端 (端口 8080)
echo   请先启动 MySQL 8 与 Redis
echo   API 文档: http://localhost:8080/swagger-ui/index.html
echo   健康检查: http://localhost:8080/api/health
echo ========================================
mvn spring-boot:run
pause
