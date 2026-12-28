# freemapper-transfer manual

[Deutsche Fassung](de.md)

The app is in development. This manual describes only what it can do already.

## Installing

There is no release yet. The [README](../../README.en.md#building) says how to build the app yourself. It runs on
Android 8 and newer.

## Connecting to the computer

The computer and the tablet must be in the same network. Tap "Scan code" and point the camera at the code on the
computer. The first time, Android asks whether the app may use the camera.

![Start screen with the button "Scan code" and the field "Address shown on the computer"](images/connect-en.webp)

Without a camera, type the address shown on the computer, such as `192.168.178.23:8770`, and tap "Check address".
If the address has the right form, the app repeats it. It does not check yet whether the computer answers.

![The typed address is valid](images/address-valid-en.webp)

## Messages

A mistake in the typed address is shown right below the field:

![Error below the field: This is not an address in your network](images/address-invalid-en.webp)

| Message | What you can do |
|---|---|
| This code is not from freemapper. | Scan the code that freemapper shows on the computer. |
| This is not an address in your network. | Check the four numbers and the port after the colon. |
| No code was read. | If the picture stayed dark, allow the camera in the Android settings of the app. |
