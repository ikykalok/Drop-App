<#
.SYNOPSIS
    Automated APK-only GitHub Release publisher for Drop.
.DESCRIPTION
    Reads versionName from app/build.gradle.kts, builds the signed Release APK
    (unless -SkipBuild is passed), copies it to dist/Drop-v<version>.apk,
    creates a GitHub Release on ikykalok/Drop-Website-And-Apk, and uploads ONLY
    the APK binary as a release asset. Never pushes source code.
#>
param(
    [string]$Token = $env:GITHUB_TOKEN,
    [string]$Repo = "ikykalok/Drop-Website-And-Apk",
    [switch]$SkipBuild,
    [string]$ReleaseNotesPath = ""
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($Token)) {
    throw "GitHub token is required. Set `$env:GITHUB_TOKEN or pass -Token <PAT>."
}

$gradleFile = Join-Path $PSScriptRoot "app\build.gradle.kts"
if (-not (Test-Path $gradleFile)) {
    throw "Could not find $gradleFile"
}

$gradleContent = Get-Content $gradleFile -Raw
if ($gradleContent -match 'versionName\s*=\s*"([^"]+)"') {
    $versionName = $Matches[1]
} else {
    throw "Could not parse versionName from app/build.gradle.kts"
}

if ($gradleContent -match 'versionCode\s*=\s*(\d+)') {
    $versionCode = $Matches[1]
} else {
    $versionCode = "1"
}

$tagName = "v$versionName"
$releaseTitle = "Drop $tagName"
$apkFileName = "Drop-$tagName.apk"

if (-not $SkipBuild) {
    Write-Host "Building signed Release APK for $releaseTitle..." -ForegroundColor Cyan
    & "$PSScriptRoot\gradlew.bat" clean assembleRelease --console=plain --no-daemon
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle assembleRelease failed with exit code $LASTEXITCODE"
    }
}

$builtApk = Join-Path $PSScriptRoot "app\build\outputs\apk\release\app-release.apk"
if (-not (Test-Path $builtApk)) {
    throw "Release APK not found at $builtApk"
}

$distDir = Join-Path $PSScriptRoot "dist"
if (-not (Test-Path $distDir)) {
    New-Item -ItemType Directory -Path $distDir -Force | Out-Null
}
$finalApk = Join-Path $distDir $apkFileName
Copy-Item -Path $builtApk -Destination $finalApk -Force
$apkSizeMB = [math]::Round((Get-Item $finalApk).Length / 1MB, 2)
Write-Host "Prepared $finalApk ($apkSizeMB MB)" -ForegroundColor Green

if (-not [string]::IsNullOrWhiteSpace($ReleaseNotesPath) -and (Test-Path $ReleaseNotesPath)) {
    $releaseBody = Get-Content $ReleaseNotesPath -Raw
} else {
    $releaseBody = @"
## Drop $tagName

**Drop** is a modern, 100% offline Android file converter & toolkit built for privacy. Convert & process PDFs, documents, audio, archives, spreadsheets & images with on-device batch OCR, compression, audio trimming, native editor & Glance widgets. Fast, private & beautifully animated. *Drop. Transform. Done.*

---

### What's New in $tagName
- **Rebranded to Drop**: Updated app identity, package ID (``com.ikykalok.Drop``), output directory (``Downloads/Drop``), and uncropped Drop launcher & in-app logo.
- **Flat Bordered UI**: Removed all drop/offset shadows and 3D elevations globally while preserving crisp black borders and smooth animations.
- **Locked Light Theme**: Permanently locked to the clean Light Neo-Brutalist design style across all screens and system dark mode states.
- **Redesigned About & Support**: Added a dedicated About screen with contributor profile, developer links, Buy Me a Coffee, direct UPI support, and feedback email integration.
- **GitHub Auto-Updater**: Re-wired in-app update checking directly to ``$Repo`` releases.

### Key Features
- **100% Offline & Private**: Zero cloud uploads, zero telemetry, zero tracking.
- **Document & PDF Toolkit**: Convert, merge, split, compress, rotate, watermark, number pages, sign PDFs, and view/edit Markdown.
- **On-Device Batch OCR**: Extract text from images and documents locally using ML Kit.
- **Media & Archives**: Image format/quality conversion, Photo Studio, QR Studio, audio trimming/transcoding, spreadsheets, and archive tools.
- **Home Screen Glance Widgets**: Quick-launch tools and recent conversion history.

### Installation Info
- **Package ID**: ``com.ikykalok.Drop``
- **Version**: ``$tagName`` (Build $versionCode)
- **APK Asset**: ``$apkFileName`` ($apkSizeMB MB)
"@
}

$headers = @{
    "Authorization"        = "Bearer $Token"
    "Accept"               = "application/vnd.github+json"
    "X-GitHub-Api-Version" = "2022-11-28"
    "User-Agent"           = "Drop-Release-Publisher"
}

$apiBase = "https://api.github.com/repos/$Repo"

# Check if release for tag already exists
$releaseObj = $null
try {
    $releaseObj = Invoke-RestMethod -Uri "$apiBase/releases/tags/$tagName" -Headers $headers -Method Get
    Write-Host "Release $tagName already exists (ID: $($releaseObj.id)). Updating metadata..." -ForegroundColor Yellow
    $patchPayload = @{
        tag_name = $tagName
        name     = $releaseTitle
        body     = $releaseBody
        draft    = $false
        prerelease = $false
    } | ConvertTo-Json -Depth 4
    $releaseObj = Invoke-RestMethod -Uri "$apiBase/releases/$($releaseObj.id)" -Headers $headers -Method Patch -Body $patchPayload -ContentType "application/json; charset=utf-8"
} catch {
    Write-Host "Creating new GitHub Release $releaseTitle ($tagName)..." -ForegroundColor Cyan
    $createPayload = @{
        tag_name   = $tagName
        name       = $releaseTitle
        body       = $releaseBody
        draft      = $false
        prerelease = $false
    } | ConvertTo-Json -Depth 4
    $releaseObj = Invoke-RestMethod -Uri "$apiBase/releases" -Headers $headers -Method Post -Body $createPayload -ContentType "application/json; charset=utf-8"
}

# Remove existing asset with the same name if re-uploading
foreach ($asset in $releaseObj.assets) {
    if ($asset.name -eq $apkFileName) {
        Write-Host "Replacing existing asset $apkFileName..." -ForegroundColor Yellow
        Invoke-RestMethod -Uri "$apiBase/releases/assets/$($asset.id)" -Headers $headers -Method Delete | Out-Null
    }
}

$uploadUrl = ($releaseObj.upload_url -replace '\{\?name,label\}', '') + "?name=$([uri]::EscapeDataString($apkFileName))"
Write-Host "Uploading $apkFileName to GitHub Release..." -ForegroundColor Cyan
$uploadHeaders = @{
    "Authorization"        = "Bearer $Token"
    "Accept"               = "application/vnd.github+json"
    "X-GitHub-Api-Version" = "2022-11-28"
    "User-Agent"           = "Drop-Release-Publisher"
    "Content-Type"         = "application/vnd.android.package-archive"
}
$uploadedAsset = Invoke-RestMethod -Uri $uploadUrl -Headers $uploadHeaders -Method Post -InFile $finalApk

Write-Host ""
Write-Host "Release published successfully!" -ForegroundColor Green
Write-Host "Release URL : $($releaseObj.html_url)" -ForegroundColor Green
Write-Host "Asset URL   : $($uploadedAsset.browser_download_url)" -ForegroundColor Green
