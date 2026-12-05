# Stop immediately if any command fails (like a merge conflict)
$ErrorActionPreference = "Stop"

Write-Host "1. Fetching latest changes from upstream..." -ForegroundColor Cyan
git fetch upstream

Write-Host "2. Updating local and origin main..." -ForegroundColor Cyan
git checkout main
git merge --ff-only upstream/main
git push origin main

Write-Host "3. Rebasing tasker-slots onto updated main..." -ForegroundColor Cyan
git checkout tasker-slots
git rebase main

Write-Host "4. Force-pushing updated tasker-slots to GitHub..." -ForegroundColor Cyan
git push --force-with-lease origin tasker-slots

Write-Host "Done! Ready to build in Android Studio." -ForegroundColor Green