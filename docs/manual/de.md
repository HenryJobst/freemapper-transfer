# Handbuch zu freemapper-transfer

[English version](en.md)

Die App holt ein Projekt von [freemapper](https://github.com/HenryJobst/freemapper) auf das Tablet und schickt deine
Änderungen zurück. Gezeichnet wird in [OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), im
Folgenden kurz Mapper.

## Installieren

Die App läuft ab Android 8. Es gibt sie nicht bei Google Play, sondern als Datei bei GitHub:

1. Öffne auf dem Tablet die Seite [freemapper.de/app](https://freemapper.de/app/) und lade die
   Datei `freemapper-transfer-….apk` der neuesten Version herunter.
2. Tippe auf die fertige Datei. Android fragt beim ersten Mal, ob dein Browser Apps installieren darf. Erlaube es; danach
   kannst du die Erlaubnis in den Einstellungen wieder abschalten.
3. Tippe auf „Installieren“. Warnt Google Play Protect vor einer unbekannten App, zeigt „Weitere Details“ den Weg, sie
   trotzdem zu installieren.

Eine neue Version installierst du genauso über die alte; deine Projekte bleiben. Hast du die App vorher selbst gebaut, musst
du sie erst entfernen. Die Karten in `OOMapper` bleiben dabei liegen, aber die App kennt sie danach nicht mehr. Schicke
Änderungen also vorher zurück.

Auf dem Tablet brauchst du außerdem Mapper, auf dem Rechner [freemapper](https://github.com/HenryJobst/freemapper/releases/latest)
ab Version 0.40.0.

## Den Ordner wählen

Mapper sucht Karten im Ordner `OOMapper` des Tablets. Beim ersten Start bittet die App um Zugriff auf diesen Ordner. Tippe auf
„Ordner wählen“, öffne `OOMapper` und bestätige. Gibt es den Ordner noch nicht, lege ihn in diesem Fenster an. Andere
Ordner sieht die App nicht.

## Mit dem Rechner verbinden

Starte am Rechner die Freigabe des Projekts und lass sie laufen, bis alles übertragen ist:

```sh
freemapper share mein-schulhof
```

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
Ordner und darin die Karte.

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
