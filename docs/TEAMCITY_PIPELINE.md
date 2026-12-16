# TeamCity CI/CD Pipeline

Roomly's working pipeline is configured in the local TeamCity server under **Roomly Booking**. The TeamCity build configurations are currently maintained in TeamCity's UI; this file documents their working configuration for sharing and demonstration.

## Pipeline view

```text
Mercurial repository
        |
        v
01 Checkout → 02 Compile → 03 Test → 04 Package → JAR artifact → 05 Deploy
                                                               |
                                                               v
                                                       Roomly on localhost:8080
                                                               |
                                                               v
                                                     Netdata localhost:19999
```

The successful chain view shows each stage as a node connected in execution order. A green **Success** status indicates that stage passed for that run.

## Build configurations

| Configuration | Runner and task | Result |
| --- | --- | --- |
| `01 Checkout` | PowerShell: `hg log -r .` | TeamCity has automatically checked out the Mercurial revision. |
| `02 Compile` | Gradle: `compileJava` | Compiled Java application code with JDK 21. |
| `03 Test` | Gradle: `test` | Ran the backend test suite. |
| `04 Package` | Gradle: `bootJar` | Published `room-booking-1.0.0.jar` as a TeamCity artifact. |
| `05 Deploy` | PowerShell: `deployment/deploy.ps1 -Artifact "%teamcity.build.checkoutDir%\room-booking-1.0.0.jar"` | Replaced the local app JAR, started Roomly, and checked `/api/rooms`. |

All five configurations use the `Roomly Mercurial` VCS root. Gradle stages use the installed JDK 21 path configured in the TeamCity build runner.

## Build chain and artifact transfer

Snapshot dependencies connect the stages in order:

- Compile depends on Checkout.
- Test depends on Compile.
- Package depends on Test.
- Deploy depends on Package.

The Deploy configuration has an artifact dependency on `04 Package`, with this rule:

```text
+:room-booking-1.0.0.jar => .
```

The JAR is published at the artifact root by Package, so the dependency downloads it into the checkout directory where the PowerShell step expects it. Revision synchronization keeps each stage on the same Mercurial revision.

## Automatic triggering

The VCS trigger is enabled only on `05 Deploy`. A Mercurial commit that TeamCity detects starts the chain; the upstream configurations run through their snapshot dependencies. The original `Roomly CI` configuration is retained as a backup and its VCS trigger is disabled.

GitHub is used to share the project files. A GitHub push does not trigger this TeamCity chain; TeamCity watches the Mercurial repository.

## How to show the pipeline

1. Open TeamCity at `http://localhost:8111`.
2. Go to **Projects → Roomly Booking → 05 Deploy**.
3. Open the latest successful build.
4. Select **Dependencies → Chain**.
5. Expand the chain view if needed. Show the five green nodes from `01 Checkout` through `05 Deploy`.
6. Open **Build Log** to show Gradle and the PowerShell deployment step. Open **Artifacts** on `04 Package` to show the generated JAR.

The chain view for the demonstrated successful build showed all five stages as **Success**.
