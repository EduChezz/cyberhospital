$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$buildDir = Join-Path ([System.IO.Path]::GetTempPath()) ("cyberhospital-tests-" + [guid]::NewGuid().ToString('N'))

try {
    New-Item -ItemType Directory -Path $buildDir | Out-Null
    $sourceRoots = @(
        (Join-Path $projectRoot 'src'),
        (Join-Path $projectRoot 'pruebas')
    )
    $javaFiles = @(
        Get-ChildItem -Path $sourceRoots -Recurse -File -Filter '*.java' |
            Where-Object {
                $_.FullName -notmatch '\\com\\cyberhospital\\(ui\\javafx|web)\\' -and
                $_.FullName -notmatch '\\com\\cyberhospital\\Main\.java$'
            } |
            ForEach-Object { $_.FullName }
    )

    if ($javaFiles.Count -eq 0) {
        throw 'No se encontraron archivos Java para compilar.'
    }

    & javac -encoding UTF-8 -Xlint:all -d $buildDir @javaFiles
    if ($LASTEXITCODE -ne 0) {
        throw "La compilación falló (código $LASTEXITCODE)."
    }

    & java -cp $buildDir Pruebas
    if ($LASTEXITCODE -ne 0) {
        throw "Las pruebas principales fallaron (código $LASTEXITCODE)."
    }

    & java -cp $buildDir Pasivo
    if ($LASTEXITCODE -ne 0) {
        throw "Las pruebas de juego pasivo fallaron (código $LASTEXITCODE)."
    }
}
finally {
    if (Test-Path -LiteralPath $buildDir) {
        Remove-Item -LiteralPath $buildDir -Recurse -Force
    }
}
