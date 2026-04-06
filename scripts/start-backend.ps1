# 启动后端（需 JDK 17、Maven；MySQL 8、Redis 已运行）
# 密码推荐写在 backend/src/main/resources/application-local.yml（已 gitignore）
# 若未使用 local 文件，可临时设置：$env:MYSQL_PASSWORD = "密码"

$ErrorActionPreference = "Stop"
$backend = Join-Path $PSScriptRoot "..\backend" | Resolve-Path
$localYml = Join-Path $backend "src\main\resources\application-local.yml"
if (-not $env:MYSQL_PASSWORD -and -not (Test-Path $localYml)) {
    Write-Host "未找到 application-local.yml 且未设置 MYSQL_PASSWORD。" -ForegroundColor Yellow
    Write-Host "请复制 application-local.example.yml 为 application-local.yml 并填写密码，或执行：" -ForegroundColor Cyan
    Write-Host '  $env:MYSQL_PASSWORD = "你的MySQL密码"' -ForegroundColor Cyan
    exit 1
}

Set-Location $backend
mvn spring-boot:run
