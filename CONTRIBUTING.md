# Contributing

[Deutsche Fassung](CONTRIBUTING.de.md)

Report bugs and wishes in the [issues](https://github.com/HenryJobst/freemapper-transfer/issues), in German or English.
For a bug, the version of the app, the device with its Android version and the exact text of the message help. Leave out
the address with the access key.

## Sending a change

The [architecture](docs/architecture.md) describes how the app is built.

Discuss a larger change in an issue first. Then:

1. Make a branch and keep the change small.
2. Write tests for the logic. They run without a device with `./gradlew testDebugUnitTest`.
3. Look at every screen you changed in light and dark, with large type and in both languages.
   [DESIGN.md](DESIGN.md) describes the design.
4. Add the change to `CHANGELOG.md` and `CHANGELOG.de.md`.
5. Run the checks and open a pull request:

```sh
./gradlew ktlintFormat ktlintCheck lintDebug createDebugUnitTestCoverageReport
scripts/check.sh
scripts/check.sh coverage
```

`scripts/check.sh` needs [typos](https://github.com/crate-ci/typos) and [lychee](https://lychee.cli.rs). After
`lefthook install` the checks run before every commit.

## Languages

Code, comments and the [decisions](docs/adr/README.md) are in English. README, manual, changelog and the texts of the
app exist in German and English. If you know only one of them, say so in the pull request and we add the other. New
terms go into the [glossary](docs/glossary.md) first.

Another language for the app is one file: copy `app/src/main/res/values/strings.xml` to
`values-<language code>/strings.xml` and translate the texts.

## License of your contributions

Contributions are under the license of the project, [AGPL-3.0-or-later](LICENSE). Take over only code whose license
fits, and name its source.
