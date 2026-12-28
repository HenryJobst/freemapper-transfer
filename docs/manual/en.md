# freemapper-transfer manual

[Deutsche Fassung](de.md)

The app fetches a [freemapper](https://github.com/HenryJobst/freemapper) project to the tablet and sends your changes
back. You draw in [OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), called Mapper below.

## Installing

The app runs on Android 8 and newer. It is not on Google Play; you get it as a file from GitHub:

1. On the tablet, open [freemapper.de/en/app](https://freemapper.de/en/app/) and download the file
   `freemapper-transfer-….apk` of the newest version.
2. Tap the finished download. The first time, Android asks whether your browser may install apps. Allow it; you can take
   this back in the settings afterwards.
3. Tap "Install". If Google Play Protect warns about an unknown app, "More details" leads to installing it anyway.

Install a new version the same way over the old one; your projects stay. If you built the app yourself before, remove it
first. The maps in `OOMapper` stay, but the app no longer knows them, so send your changes back before that.

You also need Mapper on the tablet, and on the computer [freemapper](https://github.com/HenryJobst/freemapper/releases/latest)
0.40.0 or newer.

## Choosing the folder

Mapper looks for maps in the folder `OOMapper` of the tablet. At the first start the app asks for access to this folder.
Tap "Choose folder", open `OOMapper` and confirm. If the folder does not exist yet, create it in that window. The app
sees no other folders.

## Connecting to the computer

On the computer, share the project and keep the command running until everything is transferred:

```sh
freemapper share my-school
```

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
the map in it.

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
