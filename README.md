# Roomly — Room Booking and Seat Reservation

Roomly is a small Windows web application for browsing rooms, choosing seats, making and cancelling bookings, and viewing bookings as an administrator. Its DevOps demonstration uses Mercurial, TeamCity, PowerShell, and Netdata.

## Technology

- Java 21 and Spring Boot
- Spring Data MongoDB with MongoDB Community Server
- HTML, CSS, JavaScript, and Bootstrap
- Gradle Wrapper (no Maven)
- Mercurial for the TeamCity source repository
- TeamCity for the local CI/CD build chain
- PowerShell for local deployment
- Netdata for Windows host monitoring

## Start Roomly after a cold start

### 1. Start services

Open **PowerShell as Administrator**. MongoDB is required to run Roomly. Start TeamCity, its build agent, and Netdata as well when demonstrating the full pipeline:

```powershell
$services = 'MongoDB', 'TeamCity', 'TCBuildAgent', 'Netdata'
Get-Service -Name $services -ErrorAction SilentlyContinue
foreach ($name in $services) {
    $service = Get-Service -Name $name -ErrorAction SilentlyContinue
    if ($service -and $service.Status -ne 'Running') {
        Start-Service -Name $name
    }
}
```

### 2. Run the web app

Open a regular PowerShell window in the project folder. Check whether port 8080 is already occupied before starting another app process:

```powershell
Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
```

If Roomly is already available at `http://localhost:8080`, use it. If another program owns that port, do not stop an unknown process; run the source copy on port 8081 instead.

When port 8080 is free, set `JAVA_HOME` to the installed JDK 21 under your Windows user profile, then start Roomly:

```powershell
Set-Location '<path-to-your-Roomly-project>'
$env:JAVA_HOME = '<path-to-your-JDK-21>'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat bootRun
```

For port 8081, use:

```powershell
.\gradlew.bat bootRun --args='--server.port=8081'
```

Keep that PowerShell window open while using the app. Press **Ctrl+C** there to stop the foreground app. The project uses MongoDB at `localhost:27017` by default.

### 3. Use TeamCity deployment

For the DevOps demonstration, start TeamCity and its build agent, then trigger the `05 Deploy` configuration as described in [the pipeline guide](docs/TEAMCITY_PIPELINE.md). A successful deployment runs Roomly at `http://localhost:8080`.

## Demo accounts

Copy one of these accounts into the sign-in form:

| Role | Email | Password |
| --- | --- | --- |
| Administrator | `admin@roombook.local` | `admin123` |
| Customer 1 | `demo1@roombook.local` | `RoomlyDemo123!` |
| Customer 2 | `demo2@roombook.local` | `RoomlyDemo456!` |

These are local classroom demonstration accounts, not credentials for real services. The app seeds them when it starts if they are not already present.

## Use the web app

### Customer walkthrough

1. Browse the five sample rooms and review their location, category, capacity, available seats, and price.
2. Choose a room, then select one or more available seats in the visual layout.
3. Review the selected seat numbers and total price, then confirm the booking.
4. Show the generated booking reference and the booking under **My bookings**.
5. Cancel a confirmed booking to release its seats.
6. Log out before switching demo accounts.

### Administrator walkthrough

1. Sign in with the administrator account above.
2. Open the admin dashboard to view room availability and bookings.
3. Add or remove rooms using the dashboard controls.

New customer accounts can be created from the sign-in form. Authentication is intentionally simple for this local academic demo.

## DevOps demonstration

The end-to-end flow is:

**Mercurial commit → TeamCity build chain → Gradle tests and JAR → PowerShell deployment → Roomly → Netdata**

1. Make a small project change and commit it with Mercurial.
2. TeamCity's VCS trigger on `05 Deploy` detects the change and starts the five-stage chain.
3. Confirm Checkout, Compile, Test, and Package pass and the JAR is published.
4. Confirm PowerShell deploys the JAR and the health check passes.
5. Open Roomly at `http://localhost:8080` and Netdata at `http://localhost:19999`.

See [docs/TEAMCITY_PIPELINE.md](docs/TEAMCITY_PIPELINE.md) for the stages, dependencies, artifact rule, and where to view the visual chain. The active TeamCity configurations are stored in the local TeamCity server UI; this repository documents them. GitHub is a sharing mirror only. Mercurial remains the VCS watched by TeamCity.

## Build and tests

From the project folder, use the Gradle Wrapper:

```powershell
.\gradlew.bat clean build
```

The executable JAR is produced under `build\libs`. Meaningful backend tests cover authentication, room retrieval, booking creation and cancellation, seat availability, and double-booking prevention.

## Local addresses

- Roomly: `http://localhost:8080`
- TeamCity: `http://localhost:8111`
- Netdata: `http://localhost:19999`
- MongoDB: `mongodb://localhost:27017/room_booking`

This project is intended for a local academic demonstration, not public production hosting.
