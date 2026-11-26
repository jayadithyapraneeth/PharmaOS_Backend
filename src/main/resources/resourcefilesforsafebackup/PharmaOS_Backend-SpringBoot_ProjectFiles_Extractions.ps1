<#
.SYNOPSIS
    One-pass extraction of all source files into grouped .txt dumps.

.DESCRIPTION
    Walks the project tree once and writes one .txt per file group:
    HTML, CSS, JavaScript, Config, Entity, Repository, DTO, Service,
    Controller, plus the three singleton files
    (PharmaOsBackendApplication.java, GlobalExceptionHandler.java,
     application.properties).

.PARAMETER Root
    Project root to scan. Defaults to the current working directory.

.PARAMETER OutDir
    Where the .txt files are written. Defaults to the current working directory.
    Create a dedicated folder if you want to keep them out of the source tree,
    e.g. -OutDir C:\PharmaOSDumps

.EXAMPLE
    .\Dump-PharmaOSBackendFiles.ps1 -OutDir C:\PharmaOSBackendDumps

.EXAMPLE
    .\Dump-PharmaOSBackendFiles.ps1 -Root D:\PharmaOSBackend_V2_Springboot -OutDir D:\PharmaOSBackendDumps
#>

param(
    [string]$Root   = (Get-Location).Path,
    [string]$OutDir = (Get-Location).Path
)

$ErrorActionPreference = 'Stop'
if (-not (Test-Path $OutDir)) { New-Item -ItemType Directory -Path $OutDir | Out-Null }

# Folders to skip: build output, dependencies, IDE state.
$excludeDirs = 'node_modules','target','build','dist','out','.git','.idea','.vscode','tomcat-temp'
$excludeRe   = '\\(' + ($excludeDirs -join '|') + ')\\'

# Every file under $Root once. Filter out vendor/build dirs up front.
$all = Get-ChildItem -Path $Root -Recurse -File -ErrorAction SilentlyContinue |
       Where-Object { $_.FullName -notmatch $excludeRe }

if (-not $all) {
    Write-Host "No files found under $Root" -ForegroundColor Red
    exit 1
}

# One entry per output file. Filter is a scriptblock receiving $_ (each FileInfo).
$groups = [ordered]@{
    'HTML' = @{
        Filter     = { $_.Extension -eq '.html' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_HTML_Code.txt'
    }
    'CSS' = @{
        Filter     = { $_.Extension -eq '.css' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_CSS_Code.txt'
    }
    'JavaScript' = @{
        Filter     = { $_.Extension -eq '.js' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_JavaScript_Code.txt'
    }
    'Config' = @{
        Filter     = { $_.Extension -eq '.java' -and $_.FullName -match '\\config\\' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_Config_Code.txt'
    }
    'Entity' = @{
        Filter     = { $_.Extension -eq '.java' -and $_.FullName -match '\\entity\\' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_Entity_Code.txt'
    }
    'Repository' = @{
        Filter     = { $_.Extension -eq '.java' -and $_.FullName -match '\\repository\\' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_Repository_Code.txt'
    }
    'DTO' = @{
        Filter     = { $_.Extension -eq '.java' -and $_.FullName -match '\\dto\\' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_DTO_Code.txt'
    }
    'Service' = @{
        Filter     = { $_.Extension -eq '.java' -and $_.FullName -match '\\service\\' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_Service_Code.txt'
    }
    'Controller' = @{
        Filter     = { $_.Extension -eq '.java' -and $_.FullName -match '\\controller\\' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_Controller_Code.txt'
    }
    'Application' = @{
        Filter     = { $_.Name -eq 'PharmaOsBackendApplication.java' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_PharmaOsBackendApplication_Code.txt'
    }
    'GlobalExceptionHandler' = @{
        Filter     = { $_.Name -eq 'GlobalExceptionHandler.java' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_GlobalExceptionHandler_Code.txt'
    }
    'ApplicationProperties' = @{
        Filter     = { $_.Name -eq 'application.properties' }
        OutputFile = 'SpringBoot_PharmaOS_Backend_Application_Properties_Code.txt'
    }
}

$summary = @()
foreach ($name in $groups.Keys) {
    $g       = $groups[$name]
    $matched = @($all | Where-Object $g.Filter)
    $outPath = Join-Path $OutDir $g.OutputFile

    if ($matched.Count -eq 0) {
        Write-Host ("[SKIP] {0,-25} 0 files found" -f $name) -ForegroundColor Yellow
        $summary += [pscustomobject]@{ Group = $name; Files = 0; Output = '(not written)' }
        continue
    }

    $matched | ForEach-Object {
        "### FILE: " + $_.Name
        Get-Content -LiteralPath $_.FullName
        ""
    } | Set-Content -LiteralPath $outPath -Encoding utf8

    Write-Host ("[OK]   {0,-25} {1,3} file(s) -> {2}" -f $name, $matched.Count, $g.OutputFile) -ForegroundColor Green
    $summary += [pscustomobject]@{ Group = $name; Files = $matched.Count; Output = $g.OutputFile }
}

Write-Host ''
Write-Host 'Summary' -ForegroundColor Cyan
$summary | Format-Table -AutoSize