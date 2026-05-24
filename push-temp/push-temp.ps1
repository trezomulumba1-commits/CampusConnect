$dest = 'C:\Users\TREASURE\Documents\CampusConnect\push-temp'
if (Test-Path $dest) { Remove-Item -LiteralPath $dest -Recurse -Force }
New-Item -ItemType Directory -Path $dest | Out-Null
robocopy . $dest /E /XD .git .idea .vs node_modules .git* /XF '*.lock' '*.tmp' '*.log' '*.user' /NFL /NDL /NJH /NJS /nc /ns /np | Out-Null
Set-Location $dest
git init --initial-branch landing/demo-polish
git remote add myfork https://github.com/trezomulumba1-commits/CampusConnect.git
git config core.compression 0
git config http.version HTTP/1.1
git config http.postBuffer 524288000
git add .
git commit -m 'landing(demo): push fresh branch to user fork'
git push --set-upstream myfork landing/demo-polish
