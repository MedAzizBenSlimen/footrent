$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$dossier = Join-Path $PSScriptRoot 'client/src/main/resources/contrat'
New-Item -ItemType Directory -Force -Path $dossier | Out-Null
$adresse = 'http://localhost:8081/footrent/soap'
$contrat = (Invoke-WebRequest -UseBasicParsing "${adresse}?wsdl").Content
Invoke-WebRequest -UseBasicParsing "${adresse}?xsd=1" -OutFile (Join-Path $dossier 'reservation.xsd')
$contrat = $contrat.Replace("${adresse}?xsd=1", 'reservation.xsd')
[IO.File]::WriteAllText((Join-Path $dossier 'reservation.wsdl'), $contrat)
mvn -B -pl client -Pproxy jaxws:wsimport
exit $LASTEXITCODE