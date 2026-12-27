// SPDX-License-Identifier: AGPL-3.0-or-later
package de.freemapper.transfer

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.textfield.TextInputLayout
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

/** Connects to the desktop: reads its address from a code or from the keyboard. */
class MainActivity : AppCompatActivity() {
    private var notice: String? = null
    private var good = false

    private val scan =
        registerForActivityResult(ScanContract()) { answer ->
            val text = answer.contents
            val found = text?.let(ShareAddress::parse)
            when {
                text == null -> show(getString(R.string.cancelled), false)
                found?.token == null -> show(getString(R.string.not_scanned), false)
                else -> show(getString(R.string.found, found.host, found.port), true)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        setContentView(R.layout.connect)
        val head = findViewById<View>(R.id.head)
        val scroll = findViewById<View>(R.id.scroll)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keys = insets.getInsets(WindowInsetsCompat.Type.ime())
            head.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            scroll.updatePadding(left = bars.left, right = bars.right, bottom = maxOf(bars.bottom, keys.bottom))
            insets
        }
        findViewById<View>(R.id.scan).setOnClickListener { scan.launch(options()) }
        findViewById<View>(R.id.check).setOnClickListener { check() }
        findViewById<EditText>(R.id.address).setOnEditorActionListener { _, action, _ ->
            (action == EditorInfo.IME_ACTION_DONE).also { if (it) check() }
        }
        savedInstanceState?.getString("notice")?.let { show(it, savedInstanceState.getBoolean("good")) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("notice", notice)
        outState.putBoolean("good", good)
    }

    private fun check() {
        // The keyboard would cover the answer.
        WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.ime())
        val found = ShareAddress.parse(findViewById<EditText>(R.id.address).text.toString())
        findViewById<TextInputLayout>(R.id.address_box).error =
            if (found == null) getString(R.string.not_typed) else null
        if (found != null) show(getString(R.string.found_typed, found.host, found.port), true) else hide()
    }

    private fun options() = ScanOptions()
        .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        .setPrompt(getString(R.string.scan_prompt))
        .setBeepEnabled(false)
        .setOrientationLocked(false)
        // Terminals draw the code light on dark: look for both.
        .addExtra(Intents.Scan.SCAN_TYPE, Intents.Scan.MIXED_SCAN)

    private fun hide() {
        notice = null
        findViewById<View>(R.id.notice).visibility = View.GONE
    }

    private fun show(
        text: String,
        isGood: Boolean,
    ) {
        notice = text
        good = isGood
        findViewById<TextView>(R.id.notice_text).text = text
        findViewById<ImageView>(R.id.notice_icon).apply {
            setImageResource(if (isGood) R.drawable.ic_done else R.drawable.ic_error)
            setColorFilter(getColor(if (isGood) R.color.info else R.color.error))
        }
        findViewById<View>(R.id.notice).visibility = View.VISIBLE
    }
}
