// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

/** Why a transfer stopped. The screen has a sentence for each. */
enum class Problem {
    /** Nothing listens at the address, or the network is another one. */
    NO_ANSWER,

    /** The connection broke while data was on its way. */
    BROKEN,

    /** A file arrived with other content than announced. */
    CHECKSUM,

    /** The token is not valid any more: the share was started again. */
    EXPIRED,
    WRONG_CODE,
    LOCKED,

    /** The desktop speaks a newer protocol: update the app. */
    OLD_APP,

    /** The desktop speaks an older protocol: update freemapper. */
    OLD_DESKTOP,

    /** The desktop shares another project than the one to send. */
    OTHER_PROJECT,

    /** The desktop said no; the detail is its sentence. */
    REFUSED,

    /** The folder OOMapper is not granted (any more). */
    NOT_GRANTED,
    NOT_READ,

    /** The app's own list of projects was damaged. */
    LIST_LOST,

    /** The tablet could not write, most often because it is full. */
    NOT_WRITTEN,
    CANCELLED,
}

/** Stops a transfer. [detail] is a file name or a sentence of the desktop. */
class TransferException(
    val problem: Problem,
    val detail: String? = null,
    cause: Throwable? = null,
) : Exception("$problem ${detail.orEmpty()}", cause)
