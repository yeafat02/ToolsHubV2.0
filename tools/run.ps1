$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$javaFxLib = Join-Path $projectRoot 'lib\javafx21\lib'
$javaFxBin = Join-Path $projectRoot 'lib\javafx21\bin'
$pdfBoxJar = Join-Path $projectRoot 'lib\pdfbox-app-3.0.5.jar'
$classes = Join-Path $projectRoot 'out\classes'

if (-not (Test-Path -LiteralPath (Join-Path $classes 'app\Launcher.class') -PathType Leaf)) {
    throw "Compiled Launcher.class was not found. Run tools/build.ps1 first."
}

& java `
    --module-path $javaFxLib `
    --add-modules javafx.controls,javafx.fxml,javafx.swing `
    "-Djava.library.path=$javaFxBin" `
    -cp "$classes;$pdfBoxJar" `
    app.Launcher
