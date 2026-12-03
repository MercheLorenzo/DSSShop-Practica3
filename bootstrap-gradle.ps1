$ErrorActionPreference = 'Stop'
$dir = Join-Path $env:USERPROFILE '.gradle\dssshop-bootstrap'
$bin = Join-Path $dir 'gradle-8.9\bin\gradle.bat'
if (!(Test-Path $bin)) {
 New-Item -ItemType Directory -Force $dir | Out-Null
 $url = 'https://services.gradle.org/distributions/gradle-8.9-bin.zip'
 $zip = Join-Path $dir 'gradle-8.9-bin.zip'
 Invoke-WebRequest -UseBasicParsing $url -OutFile $zip
 $expected = (Invoke-RestMethod ($url + '.sha256')).Trim()
 if ((Get-FileHash $zip -Algorithm SHA256).Hash -ne $expected) { Remove-Item $zip; throw 'Gradle SHA256 incorrecto' }
 Expand-Archive $zip -DestinationPath $dir -Force
 Remove-Item $zip
}
