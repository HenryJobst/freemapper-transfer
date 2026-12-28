// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.view.ViewGroup.MarginLayoutParams
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.DecoratedBarcodeView

/** The scanner of the library, with its prompt above the navigation bar and in the direction of the tablet. */
class ScanActivity : CaptureActivity() {
    override fun initializeContent(): DecoratedBarcodeView {
        val view = super.initializeContent()
        ViewCompat.setOnApplyWindowInsetsListener(view) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.statusView.updateLayoutParams<MarginLayoutParams> { setMargins(bars.left, 0, bars.right, bars.bottom) }
            insets
        }
        // On a bar: white letters alone vanish on a bright picture.
        view.statusView.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium)
        view.statusView.setTextColor(getColor(android.R.color.white))
        view.statusView.setBackgroundColor(getColor(R.color.head))
        val space = resources.getDimensionPixelSize(R.dimen.prompt_space)
        view.statusView.setPadding(space, space, space, space)
        return view
    }
}
