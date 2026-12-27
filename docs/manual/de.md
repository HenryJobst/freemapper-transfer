# Handbuch zu freemapper-transfer

[English version](en.md)

Die App ist in Entwicklung. Dieses Handbuch beschreibt nur, was sie schon kann.

## Installieren

Eine Veröffentlichung gibt es noch nicht. Wie du die App selbst baust, steht in der [README](../../README.md#bauen).
Sie läuft ab Android 8.

## Mit dem Rechner verbinden

Rechner und Tablet müssen im selben Netz sein. Tippe auf „Code scannen“ und richte die Kamera auf den Code am Rechner.
Beim ersten Mal fragt Android, ob die App die Kamera benutzen darf.

![Startseite mit dem Knopf „Code scannen“ und dem Feld „Adresse vom Rechner“](images/connect-de.webp)

Ohne Kamera gibst du die Adresse ein, die am Rechner steht, zum Beispiel `192.168.178.23:8770`, und tippst auf
„Adresse prüfen“. Stimmt die Form der Adresse, nennt die App sie noch einmal. Ob der Rechner antwortet, prüft sie noch nicht.

![Die eingetippte Adresse ist gültig](images/address-valid-de.webp)

## Meldungen

Fehler an der eingetippten Adresse stehen direkt unter dem Feld:

![Fehlermeldung unter dem Feld: Das ist keine Adresse in deinem Netz](images/address-invalid-de.webp)

| Meldung | Was du tun kannst |
|---|---|
| Dieser Code stammt nicht von freemapper. | Scanne den Code, den freemapper am Rechner zeigt. |
| Das ist keine Adresse in deinem Netz. | Prüfe die vier Zahlen und den Port hinter dem Doppelpunkt. |
| Es wurde kein Code gelesen. | Blieb das Bild dunkel, erlaube die Kamera in den Android-Einstellungen der App. |
