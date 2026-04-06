# 启动前端开发服务器
$ErrorActionPreference = "Stop"
$frontend = Join-Path $PSScriptRoot "..\frontend" | Resolve-Path
Set-Location $frontend
if (-not (Test-Path "node_modules")) {
    npm install
}
npm run dev
