# 本地一键构建脚本（Windows PowerShell）
# 功能：
#   1. 构建买家端、卖家端（npm run build）
#   2. 把两个 dist 复制进后端 static 目录，打成单 Jar（一个 8080 端口同时提供页面 + 接口 + WebSocket）
#   3. 生成 deploy/dist/second-hand-backend.jar 以及可直接上传服务器的部署包
$ErrorActionPreference = 'Stop'

$Root = Split-Path -Parent $PSScriptRoot
$Backend = Join-Path $Root 'backend'
$Static = Join-Path $Backend 'src\main\resources\static'
$DistDir = Join-Path $PSScriptRoot 'dist'
$BundleDir = Join-Path $DistDir 'second-hand-deploy'

function Invoke-Step([string]$name, [scriptblock]$block) {
    Write-Host "`n===== $name =====" -ForegroundColor Cyan
    & $block
    if ($LASTEXITCODE -and $LASTEXITCODE -ne 0) {
        throw "$name 失败，退出码 $LASTEXITCODE"
    }
}

if (-not (Test-Path (Join-Path $Root 'frontend-buyer\node_modules'))) {
    Invoke-Step '安装买家端依赖' { Push-Location (Join-Path $Root 'frontend-buyer'); try { npm install } finally { Pop-Location } }
}
if (-not (Test-Path (Join-Path $Root 'frontend-seller\node_modules'))) {
    Invoke-Step '安装卖家端依赖' { Push-Location (Join-Path $Root 'frontend-seller'); try { npm install } finally { Pop-Location } }
}

Invoke-Step '构建买家端 H5' { Push-Location (Join-Path $Root 'frontend-buyer'); try { npm run build } finally { Pop-Location } }
Invoke-Step '构建卖家端后台' { Push-Location (Join-Path $Root 'frontend-seller'); try { npm run build } finally { Pop-Location } }

Write-Host "`n===== 复制前端产物到后端 static 目录 =====" -ForegroundColor Cyan
if (Test-Path $Static) { Remove-Item -LiteralPath $Static -Recurse -Force }
New-Item -ItemType Directory -Path (Join-Path $Static 'buyer'), (Join-Path $Static 'seller') -Force | Out-Null
Copy-Item -Path (Join-Path $Root 'frontend-buyer\dist\*') -Destination (Join-Path $Static 'buyer') -Recurse -Force
Copy-Item -Path (Join-Path $Root 'frontend-seller\dist\*') -Destination (Join-Path $Static 'seller') -Recurse -Force

Invoke-Step 'Maven 打包单 Jar' { Push-Location $Backend; try { mvn -q -DskipTests clean package } finally { Pop-Location } }

$Jar = Join-Path $Backend 'target\second-hand-backend.jar'
if (-not (Test-Path $Jar)) { throw "未找到打包结果 $Jar" }

if (Test-Path $DistDir) { Remove-Item -LiteralPath $DistDir -Recurse -Force }
New-Item -ItemType Directory -Path (Join-Path $BundleDir 'app'), (Join-Path $BundleDir 'sql'), (Join-Path $BundleDir 'nginx') -Force | Out-Null

Copy-Item -LiteralPath $Jar -Destination (Join-Path $DistDir 'second-hand-backend.jar')
Copy-Item -LiteralPath $Jar -Destination (Join-Path $BundleDir 'app\second-hand-backend.jar')
Copy-Item -LiteralPath (Join-Path $Root 'sql\init.sql') -Destination (Join-Path $BundleDir 'sql\init.sql')
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'nginx\second-hand.conf') -Destination (Join-Path $BundleDir 'nginx\second-hand.conf')
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'second-hand-backend.service') -Destination (Join-Path $BundleDir 'second-hand-backend.service')
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'env.example') -Destination (Join-Path $BundleDir 'env.example')
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'install.sh') -Destination (Join-Path $BundleDir 'install.sh')

# 保证 Linux 脚本为 LF 换行
$installPath = Join-Path $BundleDir 'install.sh'
$content = [System.IO.File]::ReadAllText($installPath) -replace "`r`n", "`n"
[System.IO.File]::WriteAllText($installPath, $content, (New-Object System.Text.UTF8Encoding($false)))

$Tar = Join-Path $DistDir 'second-hand-trade-deploy.tar.gz'
Invoke-Step '生成部署压缩包' { & tar.exe -czf $Tar -C $DistDir 'second-hand-deploy' }
Write-Host "`n构建完成：" -ForegroundColor Green
Write-Host "  单 Jar     : $(Join-Path $DistDir 'second-hand-backend.jar')"
Write-Host "  部署包     : $Tar"
Write-Host "  本地启动   : java -jar second-hand-backend.jar --spring.profiles.active=prod"
Write-Host "  浏览器访问 : http://localhost:8080/buyer/  和  http://localhost:8080/seller/"