# freemapper-transfer manual

[Deutsche Fassung](de.md)

The app fetches a [freemapper](https://github.com/HenryJobst/freemapper) project to the tablet and sends your changes
back. You draw in [OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), called Mapper below.

Do you map in OCAD? Then use the OCAD App instead of this one; the
[freemapper manual](https://github.com/HenryJobst/freemapper/blob/main/docs/manual/en.md#in-the-terrain-with-the-ocad-app)
describes the way.

## Installing

You need three programs:

| Device | Program | Where from |
|---|---|---|
| tablet with Android 8 or newer | OpenOrienteering Mapper | [Mapper downloads](https://github.com/OpenOrienteering/mapper/releases/latest) |
| the same tablet | freemapper-transfer | [freemapper.de/en/app](https://freemapper.de/en/app/) |
| computer with Windows, macOS or Linux | freemapper 0.40.0 or newer | [freemapper downloads](https://github.com/HenryJobst/freemapper/releases/latest) |

On the computer, `freemapper --version` shows which version you have. `freemapper update` gets the newest.

### Mapper on the tablet

Skip this step if Mapper is on the tablet already. Otherwise open the [Mapper downloads](https://github.com/OpenOrienteering/mapper/releases/latest) on the tablet and
get the file under "Assets" whose name ends in `Android-arm64-v8a.apk`. It fits almost all tablets of today. If Android says
that the app does not fit, take the file with `armeabi-v7a`. You install Mapper the same way as the app in the next section.

### The app on the tablet

The app is not on Google Play; you get it as a file from GitHub. Depending on the maker of the tablet, the windows look a
little different from the ones here.

1. On the tablet, open [freemapper.de/en/app](https://freemapper.de/en/app/) and download the file
   `freemapper-transfer-….apk` of the newest version.
2. Tap the finished file, in the message of the browser or in the Files app under "Downloads".
3. The first time, Android does not allow this yet. Tap "Settings".

   ![Note from Android: unknown apps may not be installed from this source, with the button "Settings"](images/install-blocked-en.webp)

4. Turn on "Allow from this source". If the question of step 5 does not appear by itself, go back once.

   ![Setting "Install unknown apps" with the switch for this source](images/install-allow-en.webp)

5. Tap "Install" and then "Open".

   ![Question from Android whether to install the app freemapper transfer](images/install-ask-en.webp)

If Google Play Protect warns about an unknown app, "More details" leads to installing it anyway. You can take back the
permission of step 4 afterwards.

### Without internet on the tablet

Download the file on the computer and connect the tablet with a USB cable. On the tablet, choose "File transfer" in the
message about the USB connection, copy the file into the folder `Download` and go on there with step 2. macOS needs an
extra program for this.

### Checking the file

To make sure that the file is unchanged, compare its checksum on the computer with the file `.apk.sha256` that lies next
to it on the [page of the release](https://github.com/HenryJobst/freemapper-transfer/releases/latest):

```sh
shasum -a 256 freemapper-transfer-v0.1.0.apk
```

On Linux the command is `sha256sum`, in PowerShell `Get-FileHash freemapper-transfer-v0.1.0.apk`.

### Updating and removing

The app says at its start when there is a new version. Install it the same way over the old one; your projects stay.

Send all changes back before you remove the app. The maps in `OOMapper` stay, but a newly installed app no longer knows
them.

### If the installation fails

| What happens | What you can do |
|---|---|
| Android says that the app was not installed, or that it conflicts with a package. | The tablet has a version you built yourself, with another signature. Send your changes back, remove it and install again. |
| Android cannot read the package. | The download is incomplete, then get the file again. Or the Android of the tablet is older than version 8. |
| The button "Install" is missing or does nothing. | Close apps that lie over others, a blue light filter for example. |
| The switch is locked on a device of a company or school. | Whoever manages the device decided that. Use the way through the browser that the [freemapper manual](https://github.com/HenryJobst/freemapper/blob/main/docs/manual/en.md#going-on-with-an-android-tablet) describes. |

## Choosing the folder

Mapper looks for maps in the folder `OOMapper` of the tablet. At the first start the app asks for access to this folder.
Tap "Choose folder".

![First start of the app with the button "Choose folder"](images/folder-en.webp)

Open `OOMapper`. If the folder does not exist yet, create it with the folder symbol at the top right. Tap "Use this folder"
at the bottom and then "Allow". The app sees no other folders.

![Folder picker of Android in the folder OOMapper, with the button to confirm at the bottom](images/folder-pick-en.webp)

## Connecting to the computer

On the computer, share the project and keep the command running until everything is transferred:

```sh
freemapper share my-school
```

The computer shows a QR code, an address and six digits, in the browser and in the terminal. With `--no-browser` no browser
opens.

The computer and the tablet must be in the same network. In the app, tap "Scan code" and point the camera at the code on
the computer. The first time, Android asks whether the app may use the camera.

![Start screen with the button "Scan code" and the fields for address and code](images/connect-en.webp)

Hold the tablet so that the whole code is inside the bright frame. The app reads it by itself and connects.

![The scanner: the code on the screen of the computer is inside the bright frame](images/scan-en.webp)

Without a camera, type the address and the six digits shown on the computer and tap "Connect".

The transfer is not encrypted. Use it at home or on your own hotspot, not in an open Wi-Fi.

## Fetching a project

The app shows the name of the project and its size. Tap "Fetch project".

![Connected: name and size of the project, below them the button "Fetch project"](images/shared-en.webp)

The project with its map, templates and candidates is then in a folder of its own in `OOMapper`. In Mapper, open this folder and
the map in it. The first time, Android asks whether Mapper may access files; tap "Allow".

![The project is on the tablet, below it the button "Open Mapper"](images/fetched-en.webp)

If you fetch the same project again, the app makes a new folder, such as `my-school-2`. The old one stays as it is.
Files that did not change are copied on the tablet and not loaded again.

## Sending changes back

Save and close the map in Mapper. The app now shows what is only on the tablet.

![A project with changes that are only on the tablet, and the button "Send back"](images/unsent-en.webp)

If the share on the computer has ended, start it again and scan the new code. Then tap "Send back". Keep the app open meanwhile: in the background Android may cut
the connection. The app sends the
changed and the new files, also GPS tracks and photos in the folder of the project. It then shows what the computer did
with each file.

![Message of the computer after sending back](images/sent-en.webp)

- If the map on the computer has not changed since you fetched it, it is replaced. The old one stays there as `.bak`.
- If it has changed, it stays. Your version lies beside it, and you merge the two in Mapper on the computer.
- The computer never replaces templates and candidates that freemapper writes itself.

You can go on drawing on the tablet and send back again later. If the map was open on the computer, close it there
without saving and open it again.

## Deleting from the tablet

"Delete…" appears only once all files of a project are on the computer. While something is only on the tablet, the app
does not offer it. The same holds when a fetched map is missing in the folder or a file cannot be read. Close the map in Mapper
before you delete. If you want to get rid of the folder anyway, delete it with the Files app of Android.

## New versions

Once a day the app asks GitHub whether there is a new version. It sends no data about you or your projects. You can
switch the question off in the menu at the top right.

## Messages

| Message | What you can do |
|---|---|
| This code is not from freemapper. | Scan the code that `freemapper share` shows on the computer. |
| This is not an address in your network. | Check the four numbers and the port after the colon. |
| No code was read. | If the picture stayed dark, allow the camera in the Android settings of the app. |
| The computer does not answer. | Check that `freemapper share` is running and both devices are in the same network. Some guest networks keep devices apart; a hotspot helps then. If the firewall on the computer asks, allow freemapper in private networks. |
| The connection is no longer valid. | Every start of the share has a new code. Scan it. |
| Too many wrong codes. | Start `freemapper share` again. |
| The computer is sharing another project. | Start `freemapper share` with the folder of the project the map came from. |
| The connection broke off. | Repeat the step. The app clears away a half-fetched project itself, and when you send back, everything stays on the tablet. |
| The files are safe on the computer. freemapper is still working on the project there. | Nothing to do. Keep the share running until the computer is done. |
| The computer does not take: … | Files of this kind are not part of the project. The computer takes maps, GPX tracks, PNG and JPG images and their world files. |
