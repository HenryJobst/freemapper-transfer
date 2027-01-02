# Änderungen

[English version](CHANGELOG.md)

Hier stehen alle wichtigen Änderungen an freemapper-transfer, die neueste zuerst. Das Format folgt
[Keep a Changelog](https://keepachangelog.com/de/1.1.0/).

## [Unveröffentlicht]

### Dokumentation

- Die READMEs verlinken die freemapper-Konten auf Instagram und Facebook.
- Die beiden Badges für GitHub Sponsors und Ko-fi in der README sind jetzt einer: „Unterstützen: GitHub Sponsors · Ko-fi“.
- Unterstützen geht jetzt auch über [Ko-fi](https://ko-fi.com/freemapper), ohne GitHub-Konto.
- README und Handbuch sagen jetzt, dass die App nur für die Weiterbearbeitung mit OpenOrienteering Mapper gedacht ist.

### Geändert

- Englisch steht vorn: `README.md`, `CHANGELOG.md` und die übrigen Dokumente sind englisch, Deutsch steht in `X.de.md`.

## [0.1.0] - 2026-12-28

Die erste Version.

### Hinzugefügt

- Die App holt ein Projekt vom Rechner in den Ordner `OOMapper`, jedes Mal in einen neuen Unterordner, und prüft jede Datei.
- Sie schickt die geänderten und neuen Dateien zurück und sagt, was der Rechner damit gemacht hat.
- Ein Projekt lässt sich vom Tablet löschen, sobald alles davon auf dem Rechner ist.
- Einmal am Tag fragt sie bei GitHub nach einer neuen Version. Das lässt sich im Menü abschalten.
- Die App liest die Adresse des Rechners aus einem QR-Code, mit eingebautem Scanner. Ohne Kamera lässt sie sich
  eintippen, zusammen mit dem sechsstelligen Code. Angenommen werden nur Adressen aus dem lokalen Netz.
- README und Handbuch zeigen Bilder der App, die README außerdem Downloads, Codezeilen und KI-Aufwand.
