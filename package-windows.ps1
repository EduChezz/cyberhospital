$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$targetDir = Join-Path $projectRoot 'target'
$appImageDir = Join-Path $targetDir 'windows-app'
$appDir = Join-Path $appImageDir 'CyberHospital'
$jarName = 'cyberhospital-1.0-SNAPSHOT.jar'
$mainClass = 'com.cyberhospital.Main'
$tempInputDir = Join-Path ([System.IO.Path]::GetTempPath()) ("cyberhospital-package-" + [guid]::NewGuid().ToString('N'))

try {
    Push-Location $projectRoot

    if (-not (Get-Command jpackage -ErrorAction SilentlyContinue)) {
        throw 'No se encontró jpackage. Instala un JDK que incluya la herramienta jpackage.'
    }

    & mvn -DskipTests package
    if ($LASTEXITCODE -ne 0) {
        throw "La compilación Maven falló (código $LASTEXITCODE)."
    }

    New-Item -ItemType Directory -Path $tempInputDir | Out-Null
    & mvn dependency:copy-dependencies -DincludeScope=runtime "-DoutputDirectory=$tempInputDir"
    if ($LASTEXITCODE -ne 0) {
        throw "No se pudieron copiar las dependencias (código $LASTEXITCODE)."
    }

    Copy-Item -LiteralPath (Join-Path $targetDir $jarName) -Destination $tempInputDir
    $modulePath = (Get-ChildItem -LiteralPath $tempInputDir -Filter '*-win.jar' -File |
        ForEach-Object { $_.FullName }) -join ';'
    if ([string]::IsNullOrWhiteSpace($modulePath)) {
        throw 'No se encontraron las bibliotecas JavaFX para Windows.'
    }

    New-Item -ItemType Directory -Path $appImageDir -Force | Out-Null
    if (Test-Path -LiteralPath $appDir) {
        Remove-Item -LiteralPath $appDir -Recurse -Force
    }

    $jpackageArguments = @(
        '--type', 'app-image',
        '--name', 'CyberHospital',
        '--app-version', '1.0.0',
        '--input', $tempInputDir,
        '--dest', $appImageDir,
        '--main-jar', $jarName,
        '--main-class', $mainClass,
        '--module-path', $modulePath,
        '--add-modules', 'javafx.controls,javafx.media,jdk.httpserver',
        '--java-options', '--add-modules=javafx.controls,javafx.media,jdk.httpserver',
        '--java-options', '--enable-native-access=javafx.graphics'
    )
    & jpackage @jpackageArguments
    if ($LASTEXITCODE -ne 0) {
        throw "jpackage falló (código $LASTEXITCODE)."
    }

    $launcher = Join-Path $appDir 'CyberHospital.exe'
    if (-not (Test-Path -LiteralPath $launcher)) {
        throw "jpackage terminó, pero no se encontró el ejecutable esperado: $launcher"
    }

    Write-Output "Aplicacion portable creada: $launcher"
    Write-Output 'Conserva y copia toda la carpeta CyberHospital, no solo el archivo EXE.'
}
finally {
    Pop-Location
    if (Test-Path -LiteralPath $tempInputDir) {
        Remove-Item -LiteralPath $tempInputDir -Recurse -Force
    }
}
