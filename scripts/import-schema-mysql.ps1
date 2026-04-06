# 可选：使用 MySQL 官方客户端手动执行完整 schema.sql（与 Spring 自动建表二选一即可）
# 默认客户端路径（可按本机安装目录修改）：
$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if (-not (Test-Path $mysql)) {
    Write-Host "未找到 mysql.exe，请修改本脚本中的路径，或将 MySQL bin 加入 PATH。" -ForegroundColor Red
    exit 1
}
$pwd = $env:MYSQL_PASSWORD
if (-not $pwd) {
    $pwd = Read-Host "请输入 MySQL root 密码"
}
$sql = Join-Path $PSScriptRoot "..\backend\src\main\resources\db\schema.sql" | Resolve-Path
Write-Host "正在执行: $sql"
Get-Content -LiteralPath $sql -Raw -Encoding UTF8 | & $mysql -u root -p$pwd
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host "完成。若已用本脚本导入，可将 application.yml 中 spring.sql.init.mode 改为 never 避免重复执行初始化 SQL。" -ForegroundColor Green
