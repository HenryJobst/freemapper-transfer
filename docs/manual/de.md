# Handbuch zu freemapper-transfer

[English version](en.md)

Die App holt ein Projekt von [freemapper](https://github.com/HenryJobst/freemapper) auf das Tablet und schickt deine
Änderungen zurück. Gezeichnet wird in [OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), im
Folgenden kurz Mapper.

Kartierst du in OCAD? Dann nimm statt dieser App die OCAD App; das
[Handbuch von freemapper](https://github.com/HenryJobst/freemapper/blob/main/docs/manual/de.md#im-gelände-mit-der-ocad-app)
beschreibt den Weg.

## Installieren

Du brauchst drei Programme:

| Gerät | Programm | Woher |
|---|---|---|
| Tablet mit Android 8 oder neuer | OpenOrienteering Mapper | [Downloads von Mapper](https://github.com/OpenOrienteering/mapper/releases/latest) |
| dasselbe Tablet | freemapper-transfer | [freemapper.de/app](https://freemapper.de/app/) |
| Rechner mit Windows, macOS oder Linux | freemapper ab Version 0.40.0 | [Downloads von freemapper](https://github.com/HenryJobst/freemapper/releases/latest) |

Auf dem Rechner zeigt `freemapper --version`, welche Version du hast. `freemapper update` holt die neueste.

### Mapper auf dem Tablet

Ist Mapper schon auf dem Tablet, überspringe diesen Schritt. Sonst öffne die [Downloads von Mapper](https://github.com/OpenOrienteering/mapper/releases/latest) auf
dem Tablet und lade unter „Assets“ die Datei, deren Name auf `Android-arm64-v8a.apk` endet. Sie passt auf fast alle heutigen
Tablets. Meldet Android, dass die App nicht passt, nimm die Datei mit `armeabi-v7a`. Installiert wird Mapper genauso wie
die App im nächsten Abschnitt.

### Die App auf dem Tablet

Die App gibt es nicht bei Google Play, sondern als Datei bei GitHub. Je nach Hersteller sehen die Fenster etwas anders aus
als hier.

1. Öffne auf dem Tablet [freemapper.de/app](https://freemapper.de/app/) und lade die Datei `freemapper-transfer-….apk` der
   neuesten Version herunter.
2. Tippe auf die fertige Datei, in der Meldung des Browsers oder in der Datei-App unter „Downloads“.
3. Beim ersten Mal lässt Android das noch nicht zu. Tippe auf „Einstellungen“.

   ![Hinweis von Android: Aus dieser Quelle dürfen keine unbekannten Apps installiert werden, mit dem Knopf „Einstellungen“](images/install-blocked-de.webp)

4. Schalte „Dieser Quelle vertrauen“ ein. Kommt die Frage aus Schritt 5 nicht von selbst, gehe einmal zurück.

   ![Einstellung „Installieren unbekannter Apps“ mit dem Schalter für diese Quelle](images/install-allow-de.webp)

5. Tippe auf „Installieren“ und danach auf „Öffnen“.

   ![Frage von Android, ob die App freemapper transfer installiert werden soll](images/install-ask-de.webp)

Warnt Google Play Protect vor einer unbekannten App, zeigt „Weitere Details“ den Weg, sie trotzdem zu installieren. Die
Erlaubnis aus Schritt 4 kannst du danach wieder abschalten.

### Ohne Internet auf dem Tablet

Lade die Datei am Rechner herunter und verbinde das Tablet per USB-Kabel. Wähle auf dem Tablet in der Meldung zur
USB-Verbindung „Dateiübertragung“, kopiere die Datei in den Ordner `Download` und mache dort bei Schritt 2 weiter. Unter macOS braucht
es dafür ein Zusatzprogramm.

### Die Datei prüfen

Wer sichergehen will, dass die Datei unverändert ist, vergleicht am Rechner ihre Prüfsumme mit der Datei `.apk.sha256`, die
auf der [Seite der Version](https://github.com/HenryJobst/freemapper-transfer/releases/latest) daneben liegt:

```sh
shasum -a 256 freemapper-transfer-v0.1.0.apk
```

Unter Linux heißt der Befehl `sha256sum`, in der PowerShell `Get-FileHash freemapper-transfer-v0.1.0.apk`.

### Aktualisieren und entfernen

Gibt es eine neue Version, sagt die App es beim Start. Installiere sie genauso über die alte; deine Projekte bleiben.

Schicke alle Änderungen zurück, bevor du die App entfernst. Die Karten in `OOMapper` bleiben zwar liegen, aber eine neu
installierte App kennt sie nicht mehr.

### Wenn die Installation nicht klappt

| Was geschieht | Was du tun kannst |
|---|---|
| Android nennt die App nicht installiert oder spricht von einem Konflikt mit einem Paket. | Auf dem Tablet ist eine selbst gebaute Fassung mit einer anderen Signatur. Schicke die Änderungen zurück, entferne sie und installiere neu. |
| Android kann das Paket nicht lesen. | Der Download ist unvollständig, dann lade die Datei noch einmal. Oder das Tablet hat ein Android vor Version 8. |
| Der Knopf „Installieren“ fehlt oder tut nichts. | Schließe Apps, die sich über andere legen, zum Beispiel einen Blaulichtfilter. |
| Auf einem Firmen- oder Schulgerät ist der Schalter gesperrt. | Das hat die Verwaltung des Geräts festgelegt. Nimm den Weg über den Browser, den das [Handbuch von freemapper](https://github.com/HenryJobst/freemapper/blob/main/docs/manual/de.md#auf-dem-android-tablet-weiterzeichnen) beschreibt. |

## Den Ordner wählen

Mapper sucht Karten im Ordner `OOMapper` des Tablets. Beim ersten Start bittet die App um Zugriff auf diesen Ordner. Tippe auf
„Ordner wählen“.

![Erster Start der App mit dem Knopf „Ordner wählen“](images/folder-de.webp)

Öffne `OOMapper`. Gibt es den Ordner noch nicht, lege ihn mit dem Ordnersymbol oben rechts an. Tippe unten auf „Diesen Ordner
verwenden“ und dann auf „Zulassen“. Andere Ordner sieht die App nicht.

![Ordnerauswahl von Android im Ordner OOMapper, unten der Knopf zum Bestätigen](images/folder-pick-de.webp)

## Mit dem Rechner verbinden

Starte am Rechner die Freigabe des Projekts und lass sie laufen, bis alles übertragen ist:

```sh
freemapper share mein-schulhof
```

Der Rechner zeigt einen QR-Code, eine Adresse und sechs Ziffern, im Browser und im Terminal. Mit `--no-browser` öffnet sich
kein Browser.

Rechner und Tablet müssen im selben Netz sein. Tippe in der App auf „Code scannen“ und richte die Kamera auf den Code am
Rechner. Beim ersten Mal fragt Android, ob die App die Kamera benutzen darf.

![Startseite mit dem Knopf „Code scannen“ und den Feldern für Adresse und Code](images/connect-de.webp)

Halte das Tablet so, dass der ganze Code im hellen Rahmen liegt. Die App liest ihn von selbst und verbindet sich.

![Der Scanner: Der Code auf dem Bildschirm des Rechners liegt im hellen Rahmen](images/scan-de.webp)

Ohne Kamera gibst du die Adresse und die sechs Ziffern ein, die am Rechner stehen, und tippst auf „Verbinden“.

Die Übertragung ist nicht verschlüsselt. Nutze sie zu Hause oder über deinen eigenen Hotspot, nicht in einem offenen
WLAN.

## Ein Projekt holen

Die App zeigt den Namen des Projekts und seine Größe. Tippe auf „Projekt holen“.

![Verbunden: Name und Größe des Projekts, darunter der Knopf „Projekt holen“](images/shared-de.webp)

Danach liegt das Projekt mit Karte, Vorlagen und Kandidaten in einem eigenen Ordner in `OOMapper`. Öffne in Mapper diesen
Ordner und darin die Karte. Beim ersten Mal fragt Android, ob Mapper auf Dateien zugreifen darf; tippe auf „Zulassen“.

![Das Projekt ist auf dem Tablet, darunter der Knopf „Mapper öffnen“](images/fetched-de.webp)

Holst du dasselbe Projekt noch einmal, legt die App einen neuen Ordner an, zum Beispiel `mein-schulhof-2`. Der alte bleibt, wie er
ist. Dateien, die sich nicht geändert haben, kopiert sie auf dem Tablet und lädt sie nicht noch einmal.

## Änderungen zurückschicken

Speichere und schließe die Karte in Mapper. In der App steht nun, was nur auf dem Tablet ist.

![Ein Projekt mit Änderungen, die nur auf dem Tablet sind, und der Knopf „Zurückschicken“](images/unsent-de.webp)

Läuft die Freigabe am Rechner nicht mehr, starte sie wieder und scanne den neuen Code. Tippe dann auf „Zurückschicken“.
Lass die App dabei offen: Im Hintergrund kann Android die Verbindung kappen. Die App schickt die geänderten und die neuen Dateien, auch GPS-Tracks und Fotos im Ordner des Projekts. Danach steht für jede
Datei da, was der Rechner damit gemacht hat.

![Meldung des Rechners nach dem Zurückschicken](images/sent-de.webp)

- Hat sich die Karte am Rechner seit dem Holen nicht geändert, wird sie ersetzt. Die alte bleibt dort als `.bak`.
- Hat sie sich geändert, bleibt sie. Deine Fassung liegt daneben, und du führst beide in Mapper am Rechner zusammen.
- Vorlagen und Kandidaten, die freemapper selbst schreibt, ersetzt der Rechner nie.

Du kannst auf dem Tablet weiterzeichnen und später noch einmal zurückschicken. War die Karte am Rechner offen,
schließe sie dort ohne Speichern und öffne sie neu.

## Vom Tablet löschen

„Löschen…“ erscheint erst, wenn alle Dateien eines Projekts auf dem Rechner sind. Solange etwas nur auf dem Tablet ist, bietet
die App das Löschen nicht an. Fehlt eine geholte Karte im Ordner oder lässt sich eine Datei nicht lesen, ebenso. Schließe die Karte in Mapper, bevor du löschst. Willst du den Ordner trotzdem loswerden, lösche ihn mit der Datei-App von Android.

## Neue Versionen

Einmal am Tag fragt die App bei GitHub, ob es eine neue Version gibt. Daten über dich oder deine Projekte schickt sie
dabei nicht mit. Im Menü oben rechts schaltest du die Frage ab.

## Meldungen

| Meldung | Was du tun kannst |
|---|---|
| Dieser Code stammt nicht von freemapper. | Scanne den Code, den `freemapper share` am Rechner zeigt. |
| Das ist keine Adresse in deinem Netz. | Prüfe die vier Zahlen und den Port hinter dem Doppelpunkt. |
| Es wurde kein Code gelesen. | Blieb das Bild dunkel, erlaube die Kamera in den Android-Einstellungen der App. |
| Der Rechner antwortet nicht. | Prüfe, ob `freemapper share` läuft und beide Geräte im selben Netz sind. Manche Gäste-WLANs trennen die Geräte voneinander; dann hilft ein Hotspot. Fragt die Firewall am Rechner, erlaube freemapper den Zugriff im privaten Netz. |
| Die Verbindung gilt nicht mehr. | Jeder Start der Freigabe hat einen neuen Code. Scanne ihn. |
| Zu viele falsche Codes. | Starte `freemapper share` neu. |
| Der Rechner gibt ein anderes Projekt frei. | Starte `freemapper share` mit dem Ordner des Projekts, aus dem die Karte stammt. |
| Die Verbindung ist abgebrochen. | Wiederhole den Schritt. Ein halb geholtes Projekt räumt die App selbst weg, beim Zurückschicken bleibt alles auf dem Tablet. |
| Die Dateien liegen sicher auf dem Rechner. freemapper arbeitet dort noch am Projekt. | Du musst nichts tun. Lass die Freigabe laufen, bis der Rechner fertig ist. |
| Der Rechner nimmt nicht an: … | Dateien dieser Art gehören nicht zum Projekt. Der Rechner nimmt Karten, GPX-Tracks, PNG- und JPG-Bilder und ihre Weltdateien. |
