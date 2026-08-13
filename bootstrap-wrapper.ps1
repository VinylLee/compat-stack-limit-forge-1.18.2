$ErrorActionPreference = 'Stop'

$MdkUrl = 'https://maven.minecraftforge.net/net/minecraftforge/forge/1.18.2-40.2.4/forge-1.18.2-40.2.4-mdk.zip'
$ExpectedSha1 = '37e594ac8cd131af312ff55f1bb641e321b127f7'
$TempRoot = Join-Path ([System.IO.Path]::GetTempPath()) ("compatstacklimit-" + [guid]::NewGuid())
$ZipPath = Join-Path $TempRoot 'mdk.zip'
$ExtractPath = Join-Path $TempRoot 'mdk'

New-Item -ItemType Directory -Force -Path $TempRoot | Out-Null
try {
    Write-Host 'Downloading official Forge 1.18.2-40.2.4 MDK...'
    Invoke-WebRequest -Uri $MdkUrl -OutFile $ZipPath

    $ActualSha1 = (Get-FileHash -Path $ZipPath -Algorithm SHA1).Hash.ToLowerInvariant()
    if ($ActualSha1 -ne $ExpectedSha1) {
        throw "MDK SHA1 mismatch. Expected $ExpectedSha1, got $ActualSha1"
    }

    Expand-Archive -Path $ZipPath -DestinationPath $ExtractPath -Force
    New-Item -ItemType Directory -Force -Path '.\gradle\wrapper' | Out-Null

    Copy-Item (Join-Path $ExtractPath 'gradlew') '.\gradlew' -Force
    Copy-Item (Join-Path $ExtractPath 'gradlew.bat') '.\gradlew.bat' -Force
    Copy-Item (Join-Path $ExtractPath 'gradle\wrapper\gradle-wrapper.jar') '.\gradle\wrapper\gradle-wrapper.jar' -Force
    Copy-Item (Join-Path $ExtractPath 'gradle\wrapper\gradle-wrapper.properties') '.\gradle\wrapper\gradle-wrapper.properties' -Force

    Write-Host 'Gradle wrapper installed. Run: .\gradlew.bat build'
}
finally {
    if (Test-Path $TempRoot) {
        Remove-Item $TempRoot -Recurse -Force
    }
}
