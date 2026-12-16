param(
    [string]$Artifact = (Join-Path $PSScriptRoot '..\build\libs\room-booking-1.0.0.jar'),
    [string]$DeployDirectory = (Join-Path $env:ProgramData 'Roomly\app'),
    [int]$Port = 8080,
    [string]$MongoUri = 'mongodb://localhost:27017/room_booking'
)
$ErrorActionPreference = 'Stop'
$Artifact = (Resolve-Path -LiteralPath $Artifact).Path
New-Item -ItemType Directory -Force -Path $DeployDirectory | Out-Null
$target = Join-Path $DeployDirectory 'room-booking.jar'
$old = Get-CimInstance Win32_Process | Where-Object { $_.Name -eq 'java.exe' -and $_.CommandLine -like '*room-booking.jar*' }
foreach ($proc in $old) { Stop-Process -Id $proc.ProcessId -Force }
Copy-Item -LiteralPath $Artifact -Destination $target -Force
$jdk = Join-Path $env:LOCALAPPDATA 'Programs\Temurin\jdk-21.0.13.1\jdk-21.0.13.1+2\bin\java.exe'
if (-not (Test-Path $jdk)) { $jdk = (Get-Command java.exe).Source }
$out = Join-Path $DeployDirectory 'app.out.log'; $err = Join-Path $DeployDirectory 'app.err.log'
$p = Start-Process -FilePath $jdk -ArgumentList @('-jar', $target, "--server.port=$Port", "--spring.data.mongodb.uri=$MongoUri") -PassThru -RedirectStandardOutput $out -RedirectStandardError $err -WorkingDirectory $DeployDirectory
$deadline = (Get-Date).AddSeconds(60)
do {
    Start-Sleep -Seconds 2
    if ($p.HasExited) { Get-Content $err -Tail 50; throw "Application process exited with code $($p.ExitCode)." }
    try { $response = Invoke-WebRequest -Uri "http://localhost:$Port/api/rooms" -TimeoutSec 3 -UseBasicParsing; if ($response.StatusCode -eq 200) { Write-Host "Roomly deployed successfully on port $Port (PID $($p.Id))."; exit 0 } } catch {}
} while ((Get-Date) -lt $deadline)
Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue
throw "Roomly did not become healthy within 60 seconds. See $err"
