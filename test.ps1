# Scenarios 1 to 4 of the workshop. All services must be running.
$api = "http://localhost:8085/mic3/candidature/applications"

function Call($method, $url, $body) {
    try {
        $r = Invoke-WebRequest -UseBasicParsing -Method $method -Uri $url -ContentType "application/json" -Body $body
        Write-Host "$method $url -> $($r.StatusCode)"
        Write-Host $r.Content
    } catch {
        Write-Host "$method $url -> $([int]$_.Exception.Response.StatusCode)"
    }
}

$email = "test$(Get-Random)@example.com"
$c = Invoke-RestMethod -Method Post -Uri "http://localhost:8081/mic1/candidates" -ContentType "application/json" -Body "{`"firstname`":`"Test`",`"lastname`":`"User`",`"email`":`"$email`"}"
$job = 1
Call PATCH "http://localhost:8082/mic2/jobs/$job/availability?available=true"
$body = "{`"candidateId`":$($c.id),`"jobId`":$job,`"motivation`":`"I am motivated`"}"

Write-Host "`n1) expected 201"; Call POST $api $body
Write-Host "`n2) expected 409"; Call POST $api $body
Write-Host "`n3) expected 409"
Call PATCH "http://localhost:8082/mic2/jobs/2/availability?available=false"
Call POST $api "{`"candidateId`":$($c.id),`"jobId`":2,`"motivation`":`"x`"}"
Call PATCH "http://localhost:8082/mic2/jobs/2/availability?available=true"
Write-Host "`n4) expected 404"; Call POST $api "{`"candidateId`":999999,`"jobId`":1,`"motivation`":`"x`"}"
Write-Host "`n5) Stop candidat, wait about 60 s, then run the POST again: expected 503"
