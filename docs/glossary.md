# Glossar / Glossary

Verbindliche Begriffe für Code und Dokumentation. Neue Fachbegriffe werden **zuerst hier** ergänzt, dann verwendet.
Code-Bezeichner sind Englisch (Kotlin-Konventionen: `TypeName`, `functionName`, `CONST_NAME`). Begriffe aus dem
[Glossar von freemapper](https://github.com/HenryJobst/freemapper/blob/main/docs/glossary.md) gelten unverändert.

Binding terms for code and documentation. New terms are added **here first**, then used. Code identifiers are English
(Kotlin conventions). Terms of freemapper's glossary keep their meaning.

| Deutsch | English | Bedeutung / meaning | Code |
|---|---|---|---|
| Rechner | computer | das Gerät mit freemapper; in Code und Entwicklerdokumenten auch `desktop` | |
| Freigabe | share | das laufende `freemapper share`, das ein Projekt im lokalen Netz anbietet | |
| Adresse der Freigabe | share address | Rechner, Port und, wenn gescannt, der Zugangsschlüssel | `ShareAddress` |
| Zugangsschlüssel | token | 32 Hexadezimalziffern in der Adresse; gilt, solange die Freigabe läuft | `token` |
| holen | fetch | ein Projekt vom Rechner auf das Tablet laden | |
| zurückschicken | send back | geänderte Dateien vom Tablet an den Rechner geben | |
| Rücklauf | return | die Dateien, die in einem Schritt zurückkommen | |
| Ausgangsstand | base | der Stand einer Datei beim Holen; daran erkennt der Rechner, ob auch dort geändert wurde | `base` |
| ungesendet | unsent | der Stand einer Datei, den der Rechner noch nicht hat | `unsent` |
| Projektordner | project folder | Ordner eines geholten Projekts in `OOMapper` | |
