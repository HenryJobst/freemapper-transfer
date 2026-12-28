# Architecture of freemapper-transfer

This document follows the [arc42](https://arc42.org) template, version 8, and describes version 0.1.0. Decisions are in the [ADRs](adr/README.md), terms in the [glossary](glossary.md).

## 1. Introduction and goals

A mapper makes a base map with [freemapper](https://github.com/HenryJobst/freemapper) on the desktop, corrects it in the
terrain with OpenOrienteering Mapper (OOM) on an Android tablet and goes on in OOM on the desktop. The app carries the
project to the tablet and the changed files back.

### Requirements

| Requirement |
|---|
| Connect to the desktop by scanning a QR code, or by typing address and six-digit code |
| Fetch a project with all its templates into the folder where OOM finds it |
| Send back only the files that changed |
| Offer to delete an older copy of a project once everything in it is sent |
| Say when a newer release exists |

Drawing, merging parallel edits, a cloud and an iPad version are out of scope.

### Quality goals

| Priority | Goal | Meaning here |
|---|---|---|
| 1 | No work is lost | A map drawn in the terrain survives an aborted transfer, a second fetch and a map changed on both sides. |
| 2 | Comfort | No typing when the scanner works; no unpacking or moving of files. |
| 3 | Privacy | Project data goes only to the person's own desktop, in the local network. |
| 4 | Little upkeep | Few libraries and little code. If the app is given up, the browser way still works. |

### Stakeholders

| Who | Expectation |
|---|---|
| Mappers and coaches | Take a map into the terrain and back without knowing about files and folders. |
| Maintainer of the suite | One protocol, the same rules and gates as in the other repositories. |
| Contributors | Build and test without a device; add a language with one file. |

## 2. Constraints

- OOM's Android build reads maps from the folder `OOMapper` in the shared storage. The app cannot make OOM open a
  certain file; it can only start OOM.
- Android gives apps no direct access to other apps' files. The person grants the folder through the Storage Access
  Framework ([ADR 0007](adr/0007-the-folder-oomapper-through-the-storage-access-framework.md)).
- Android 8 (API 26) or newer, no Google services ([ADR 0002](adr/0002-kotlin-and-material-components.md)).
- The application id `de.freemapper.transfer` and the signing key cannot change after the first release.
- Dependencies are at least two weeks old and verified
  ([ADR 0004](adr/0004-dependencies-two-weeks-old-and-pinned.md)).
- License AGPL-3.0-or-later. Code and technical documents are English, texts for users German and English
  ([ADR 0003](adr/0003-glossary-first-english-code-bilingual-docs.md)).

## 3. Context and scope

```mermaid
flowchart LR
    person([Mapper])
    subgraph tablet[Android tablet]
        app[freemapper-transfer]
        folder[(Folder OOMapper)]
        oom[OpenOrienteering Mapper]
    end
    subgraph desktop[Desktop]
        share[freemapper share]
        project[(Project folder)]
    end
    github[GitHub releases]
    person -->|scans, taps| app
    person -->|draws| oom
    app <-->|HTTP in the local network| share
    app <-->|Storage Access Framework| folder
    oom <-->|reads and saves maps| folder
    share <--> project
    app -.->|is there a newer release?| github
```

| Neighbour | Exchange |
|---|---|
| `freemapper share` | Protocol version 1 over HTTP: `GET info`, `GET file/<path>` and `POST return` below the token, `POST /code` outside it. Its reference is `docs/transfer-protocol.md` in freemapper. |
| Folder `OOMapper` | Files of the project, read and written through the granted folder |
| OOM | Shares only the folder with the app |
| GitHub releases | One question a day for a newer version; can be switched off and sends no project data |
| Camera | Picture of the QR code, read on the device |

## 4. Solution strategy

| Goal | Approach |
|---|---|
| No work is lost | The app writes every fetch into a new folder and never writes into a folder again. The desktop keeps every return before it applies it, and compares checksums before it replaces a file. |
| Comfort | The QR code holds address and token. The scanner is part of the app, because the camera app of the test tablet did not react to the code ([ADR 0006](adr/0006-scanner-in-the-app.md)). |
| Privacy | The app accepts only addresses of the local network. No account, no server on the internet. |
| Little upkeep | Decisions about files are made on the desktop, where freemapper already has project lock, backups and path checks. The app holds as little logic as possible, free of Android classes so that unit tests reach it. |

## 5. Building block view

```mermaid
flowchart TB
    subgraph screens[Android classes]
        main[MainActivity]
        scanner[ScanActivity<br/>zxing-android-embedded]
        model[TransferModel]
        granted[GrantedFolder]
    end
    subgraph logic[Logic without Android]
        address[ShareAddress]
        protocol[Protocol]
        projects[Projects]
        transfer[Transfer]
        folder[Folder<br/>interface]
        releases[Releases]
    end
    main --> scanner
    main --> address
    main --> model
    main -->|addresses of the pages| releases
    model --> address
    model --> protocol
    model --> projects
    model --> granted
    model --> transfer
    model --> releases
    granted -.->|implements| folder
    transfer --> protocol
    transfer --> projects
    transfer --> folder
    protocol --> address
```

| Block | Responsibility |
|---|---|
| `MainActivity` | The one screen: folder, connection, progress, results and the projects on the tablet |
| `TransferModel` | Runs one transfer after the other on a thread of its own and holds what the screen shows, also when the tablet is turned |
| `ScanActivity` | Camera picture and reading of the code with the library |
| `ShareAddress` | Reads a scanned link or a typed address and refuses everything outside a local network |
| `Protocol` | Requests and answers of protocol version 1; its class `Desktop` speaks to one share |
| `Projects` | Fetched projects with base and last content sent per file; decides what is unsent ([ADR 0011](adr/0011-what-counts-as-sent.md)) |
| `Transfer` | The course of a fetch and of a return |
| `Folder` | The interface through which `Transfer` sees `OOMapper`; tests use one in memory |
| `GrantedFolder` | `Folder` on the Storage Access Framework |
| `Releases` | Asks GitHub for the newest release |
| `TransferException` | One failure with its kind, `Problem`; `MainActivity` turns it into a sentence |

All code is in the module `app`, package `de.freemapper.transfer`.

## 6. Runtime view

### Connect

`freemapper share` shows the QR code on its page in the browser and in the terminal. `MainActivity` starts the scanner. `ShareAddress.parse` checks the text of the code. It returns host, port and token,
or nothing when the text is not a link of `freemapper share` in a local network. A typed address goes the same way but
has no token, so the app exchanges the six-digit code for one. Then it asks for the project.

### Fetch

```mermaid
sequenceDiagram
    participant A as App
    participant D as freemapper share
    participant O as Folder OOMapper
    A->>D: GET info
    D-->>A: protocol, project id, files with size and SHA-256
    A->>O: new folder, project or project-2 and so on
    loop every file
        alt already on the tablet, unchanged
            A->>O: copy from the older folder
        else
            A->>D: GET file
            D-->>A: content
            A->>O: write
        end
        A->>A: compare SHA-256
    end
    A->>A: remember the base of every file
```

If the connection breaks, the app removes the unfinished folder and says so. Older folders stay as they are.
A map gets its name only when everything has arrived and the project is in the list of the app. If the app ends before
that, the next start completes or removes the folder.

### Send back

```mermaid
sequenceDiagram
    participant A as App
    participant D as freemapper share
    participant P as Project folder
    A->>D: GET info
    A->>A: find files that differ from base and last sent
    A->>D: POST return, ZIP with return.json
    D->>P: keep all of it in returns/
    D->>P: apply under the project lock
    alt applied
        D-->>A: 200, result per file
    else a map run holds the project
        D-->>A: 202, kept; applied later
    end
    A->>A: remember what was sent and the new bases
```

After a 202 the files count as sent. The app does not ask again; at the next return it sees from `GET info` which files the
desktop has taken over, and makes them the new bases.

A file that also changed on the desktop is not replaced. The desktop stores the version of the tablet beside it, and
the mapper merges the two in OOM.

## 7. Deployment view

The app is one APK. The person installs it once on the tablet; the desktop needs only freemapper. Both must be in the
same network, at home or on a hotspot.

| Where | What |
|---|---|
| Tablet | The APK. Its own storage holds the list of projects with bases and what was sent, the last address with its token, and the settings. It is left out of Android's backups. |
| Tablet, shared storage | The project folders in `OOMapper`. They stay when the app is removed. |
| Desktop | `freemapper share <dir>`, preferred port 8770 or the next free one |
| GitHub | Source, CI, and the signed APK with its SHA-256; [freemapper.de/app](https://freemapper.de/app/) links to it |

CI builds a debug APK and an unsigned release APK on Linux and runs format, lint, unit tests with coverage and the gates of `scripts/check.sh`
([ADR 0005](adr/0005-housekeeping-gates.md)). Releases come from a
workflow that signs after the maintainer's approval ([ADR 0013](adr/0013-releases-are-signed-behind-an-approval.md),
[releasing.md](releasing.md)).

## 8. Crosscutting concepts

### Security

HTTP in the local network is not encrypted, so the manual advises a home network or the person's own hotspot. The
token, 32 hexadecimal digits, is in the address and is valid while the share runs. The app shows host and port and
never the token. Addresses outside the private and link-local ranges are refused, so a foreign QR code cannot send the
app to the internet.

### Checksums

Each file has a base: its SHA-256 at the fetch. The app compares it with the file to find what is unsent. The desktop
compares it with its own file to find what changed there.

### Errors

Logic returns a result or null; the screen turns it into a sentence that says what to do. No text for users stands in
the code. All of them are in `res/values` and `res/values-de`, and `scripts/check.sh languages` compares the two.

### Look

Material 3 decides the structure, the suite's signage look the colours and pictograms
([ADR 0008](adr/0008-the-signage-look-on-material-3.md), [DESIGN.md](../DESIGN.md)).

### Tests

Unit tests run on the desktop without a device, against a small server and a folder in memory; one test talks to
the real `freemapper share` when the environment names the program. `scripts/check.sh coverage` holds the logic to 90 %
of its lines ([ADR 0012](adr/0012-a-limit-for-the-coverage-of-the-logic.md)). Screens are checked by eye in the emulator, in light and dark, with
large type and in both languages. A round trip with a real project on a tablet precedes a release.

## 9. Architecture decisions

The [index of the ADRs](adr/README.md#index) lists them all. Two shape the structure most: the app only transfers
([ADR 0001](adr/0001-a-companion-app-for-the-transfer.md)), and it reaches the maps through the granted folder
([ADR 0007](adr/0007-the-folder-oomapper-through-the-storage-access-framework.md)).

## 10. Quality requirements

| Goal | Scenario | Expected |
|---|---|---|
| No work is lost | The connection breaks in the middle of a fetch. | The unfinished folder is gone, older ones are untouched, the fetch can be repeated. |
| No work is lost | The person fetches again while OOM has the old map open. | The new state is in a folder of its own. OOM saves into the old one. |
| No work is lost | The map changed on the tablet and on the desktop. | Both versions are in the project folder after the return. |
| Comfort | The project is fetched a second time. | Unchanged files are copied on the tablet and not loaded again. |
| Comfort | The tablet has no working camera. | Address and code can be typed. |
| Privacy | A QR code holds an address on the internet. | The app refuses it and sends nothing. |
| Little upkeep | App and desktop have different protocol versions. | Both say which of the two must be updated. |

## 11. Risks and technical debt

| Risk or debt | Effect | What is done |
|---|---|---|
| OOM reaches its files in an old way that Android may close | The app could not help any more | None possible here; it depends on OOM |
| `zxing-android-embedded` had its last release in 2021 | A new Android version may break the scanner | Only one call uses it; typing remains |
| Google asks developers outside Google Play to register, worldwide planned for 2027 | Installing from GitHub may become harder | Open; the maintainer decides before the rule applies |
| Loss of the signing key | No update can be installed over the old app | Two backups kept by the maintainer ([ADR 0013](adr/0013-releases-are-signed-behind-an-approval.md)) |
| Transfer without encryption | Someone in the same network could read along | Token, and advice in the manual |
| No foreground service: Android may cut the connection when the app is in the background | A transfer breaks off and has to be started again | The manual says to keep the app open |
| The desktop's server has no limit on open connections | A device in the same network can keep the share from answering; no work is lost | [freemapper-core#39](https://github.com/HenryJobst/freemapper-core/issues/39) |
| Coverage does not measure the Android classes, and there is no complexity gate | A mistake in the screens or in the granted folder is not reported | A look in the emulator and a round trip on a tablet before a release |

## 12. Glossary

The terms are in [glossary.md](glossary.md), in German and English.
