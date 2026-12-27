// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : ComponentActivity() {
    private lateinit var result: TextView

    private val scan = registerForActivityResult(ScanContract()) { answer ->
        val text = answer.contents
        if (text == null) result.setText(R.string.cancelled) else show(text)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val address = EditText(this).apply {
            setHint(R.string.address_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        }
        result = TextView(this).apply { textSize = 20f; setTextIsSelectable(true) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(button(R.string.scan) { scan.launch(options()) })
            addView(address)
            addView(button(R.string.check) { show(address.text.toString()) })
            addView(result)
        }
        val margin = (16 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(page) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left + margin, bars.top + margin, bars.right + margin, bars.bottom + margin)
            insets
        }
        setContentView(page)
    }

    private fun button(text: Int, action: () -> Unit) = Button(this).apply {
        setText(text)
        setOnClickListener { action() }
    }

    private fun options() = ScanOptions()
        .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        .setPrompt(getString(R.string.scan_prompt))
        .setBeepEnabled(false)
        .setOrientationLocked(false)
        // Terminals draw the code light on dark: look for both.
        .addExtra(Intents.Scan.SCAN_TYPE, Intents.Scan.MIXED_SCAN)

    private fun show(text: String) {
        val found = ShareAddress.parse(text)
        result.text = when {
            found == null -> getString(R.string.not_freemapper, text)
            found.token == null -> getString(R.string.found_no_token, found.host, found.port)
            else -> getString(R.string.found, found.host, found.port)
        }
    }
}
