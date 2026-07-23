$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$sourceRoot = Join-Path $projectRoot 'src'
$javaFxLib = Join-Path $projectRoot 'lib\javafx21\lib'
$pdfBoxJar = Join-Path $projectRoot 'lib\pdfbox-app-3.0.5.jar'
$outputRoot = Join-Path $projectRoot 'out\classes'

if (-not (Test-Path -LiteralPath $javaFxLib -PathType Container)) {
    throw "JavaFX 21 library directory not found: $javaFxLib"
}
if (-not (Test-Path -LiteralPath $pdfBoxJar -PathType Leaf)) {
    throw "PDFBox JAR not found: $pdfBoxJar"
}

New-Item -ItemType Directory -Path $outputRoot -Force | Out-Null
$sourceFiles = Get-ChildItem -LiteralPath $sourceRoot -Recurse -Filter '*.java' -File |
    Select-Object -ExpandProperty FullName

if ($sourceFiles.Count -eq 0) {
    throw "No Java source files found under $sourceRoot"
}

& javac `
    --release 21 `
    --module-path $javaFxLib `
    --add-modules javafx.controls,javafx.fxml,javafx.swing `
    -cp $pdfBoxJar `
    -d $outputRoot `
    $sourceFiles

if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$iconSource = Join-Path $projectRoot 'icons'
$iconOutput = Join-Path $outputRoot 'icons'
if (Test-Path -LiteralPath $iconSource -PathType Container) {
    New-Item -ItemType Directory -Path $iconOutput -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $iconSource 'app-16.png') -Destination $iconOutput -Force
    Copy-Item -LiteralPath (Join-Path $iconSource 'app-32.png') -Destination $iconOutput -Force
    Copy-Item -LiteralPath (Join-Path $iconSource 'app-48.png') -Destination $iconOutput -Force
    Copy-Item -LiteralPath (Join-Path $iconSource 'app-64.png') -Destination $iconOutput -Force
    Copy-Item -LiteralPath (Join-Path $iconSource 'app-128.png') -Destination $iconOutput -Force
    Copy-Item -LiteralPath (Join-Path $iconSource 'app-256.png') -Destination $iconOutput -Force
}

Write-Host "Build completed: $outputRoot"
