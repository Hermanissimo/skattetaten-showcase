param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

Write-Host "1. Checking /actuator/health..."
$health = Invoke-RestMethod -Uri "$BaseUrl/actuator/health" -Method Get
if ($health.status -ne "UP") { throw "Health check failed: $($health | ConvertTo-Json)" }

Write-Host "2. Checking /actuator/prometheus..."
$prom = Invoke-WebRequest -Uri "$BaseUrl/actuator/prometheus" -Method Get -UseBasicParsing
if ($prom.StatusCode -ne 200) { throw "Prometheus check failed" }

Write-Host "3. Checking /actuator/env is 404..."
try {
    Invoke-WebRequest -Uri "$BaseUrl/actuator/env" -Method Get -UseBasicParsing | Out-Null
    throw "/actuator/env should return 404!"
} catch {
    if ($_.Exception.Response.StatusCode.value__ -ne 404) { throw $_ }
}

Write-Host "4. Checking POST /api/v1/soek (KQL)..."
$soek = Invoke-RestMethod -Uri "$BaseUrl/api/v1/soek" -Method Post -ContentType "application/json" -Body '{"kql":"sivilstand:GIFT","stoerrelse":3}'
if ($soek.totaltAntall -lt 1) { throw "Search returned 0 results" }

Write-Host "5. Checking POST /api/v1/anonymiser..."
$anon = Invoke-RestMethod -Uri "$BaseUrl/api/v1/anonymiser" -Method Post -ContentType "application/json" -Body '{"oppfoeringer":[{"fnr":"01018012345","orgnr":"987654321","fornavn":"Ola","etternavn":"Nordmann","epost":"ola@test.no","gateadresse":"Gate 1"}]}'
if ($anon.unikePersonerBevart -ne 1) { throw "Anonymizer check failed" }

Write-Host "6. Checking POST /api/v1/verdikjede/simuler..."
$vk = Invoke-RestMethod -Uri "$BaseUrl/api/v1/verdikjede/simuler" -Method Post -ContentType "application/json" -Body '{"kql":"ansatt:true","maanedsloenNok":55000}'
if ($vk.status -ne "FULLFOERT" -or $vk.steg.Count -ne 3) { throw "Value-chain simulation failed: $($vk | ConvertTo-Json)" }

Write-Host "7. Checking POST /mcp (tools/list)..."
$mcpHeaders = @{ "Accept" = "application/json, text/event-stream" }
$mcp = Invoke-RestMethod -Uri "$BaseUrl/mcp" -Method Post -ContentType "application/json" -Headers $mcpHeaders -Body '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}'
if (-not ($mcp | ConvertTo-Json -Depth 5).Contains("soek_syntetiske_personer")) { throw "MCP tools/list failed" }

Write-Host "All smoke checks passed!"
