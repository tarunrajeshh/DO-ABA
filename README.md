# Roomly — Room Booking and Seat Reservation

Roomly is a simple web app for browsing rooms, selecting seats, and creating or cancelling reservations. It is built for a local Windows demonstration.

## Features

- Browse room details, capacity, availability, and price per seat.
- Register and sign in with a customer or demo administrator account.
- Select available seats and see the total booking price.
- Create bookings with a reference, view bookings, and cancel them.
- Add, edit, and delete rooms in the admin dashboard.
- Validate seat availability on the backend to reject conflicting bookings.

## Technology

- Java 21, Spring Boot, Spring Data MongoDB
- HTML, CSS, JavaScript, Bootstrap
- MongoDB Community Server
- Gradle Wrapper

## Run locally on Windows

Prerequisites: JDK 21 and MongoDB Community Server. Start the MongoDB service first. Open PowerShell in the project folder, ensure `java -version` reports Java 21, then run:

```powershell
.\gradlew.bat bootRun
```

Open [http://localhost:8080](http://localhost:8080). Keep the PowerShell window open while using the app; press `Ctrl+C` to stop it. MongoDB stores bookings and user accounts between app runs. Demo login sessions expire when the application restarts.

To build and run tests:

```powershell
.\gradlew.bat clean build
```

The executable JAR is generated under `build\libs`.

## Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@roombook.local` | `admin123` |
| Customer | `demo1@roombook.local` | `RoomlyDemo123!` |
| Customer | `demo2@roombook.local` | `RoomlyDemo456!` |

These sample accounts are seeded for local classroom demonstrations only. Do not reuse these passwords.

## DevOps demonstration

The original local pipeline uses:

**Mercurial → TeamCity → PowerShell → Netdata**

- Mercurial tracks the local project revisions.
- TeamCity checks the Mercurial repository, builds and tests with Gradle, and stores the JAR artifact.
- TeamCity runs `deployment/deploy.ps1` to deploy the JAR locally on Windows and verify the application responds.
- Netdata displays host metrics at [http://localhost:19999](http://localhost:19999).

This GitHub repository is a shareable copy. It is not connected to the local TeamCity configuration; commits here do not trigger that local build.

## Project structure

```text
src/                  Spring Boot application and web UI
gradle/wrapper/       Gradle Wrapper files
deployment/           PowerShell deployment script
build.gradle          Gradle build and dependencies
settings.gradle       Gradle project settings
```

## Scope

This is a local academic demonstration, not a production booking service. Login sessions are held in memory, and the app is intended to run on a trusted local machine.
