package com.filipnone.dashglanceclock

import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.filipnone.dashglanceclock.clock.ClockDesigns
import com.filipnone.dashglanceclock.clock.ClockFace
import com.filipnone.dashglanceclock.clock.ClockPalette
import com.filipnone.dashglanceclock.clock.ClockPreferences
import com.filipnone.dashglanceclock.clock.GlucoseData
import com.filipnone.dashglanceclock.clock.GlucoseReceiver
import com.filipnone.dashglanceclock.clock.GlucoseRepository
import com.filipnone.dashglanceclock.ui.ClockView
import com.filipnone.dashglanceclock.ui.DesignPicker
import com.filipnone.dashglanceclock.ui.DesignSheet
import com.filipnone.dashglanceclock.ui.SheetHandle
import com.filipnone.dashglanceclock.ui.showCredit

class MainActivity : ComponentActivity() {

    private lateinit var clock: ClockView
    private lateinit var glucoseToggle: CompoundButton
    private lateinit var glucoseStatus: TextView
    private lateinit var glucoseReceiver: GlucoseReceiver
    private lateinit var preferences: ClockPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.root)
        val content = findViewById<View>(R.id.content)
        clock = findViewById(R.id.clock)
        val hint = findViewById<TextView>(R.id.hint)
        glucoseToggle = findViewById(R.id.glucose_header_toggle)
        glucoseStatus = findViewById(R.id.glucose_status)
        glucoseReceiver = GlucoseReceiver {
            clock.invalidate()
            updateGlucoseStatus()
        }
        val panel = findViewById<View>(R.id.design_panel)
        val designTitle = findViewById<TextView>(R.id.design_title)
        val designs = findViewById<DesignPicker>(R.id.designs)
        val footer = findViewById<View>(R.id.footer)
        val credit = findViewById<TextView>(R.id.credit)
        // Only the portrait layout has the sheet's header and handle.
        val sheetHeader: View? = findViewById(R.id.design_sheet_header)
        val sheetHandle: SheetHandle? = findViewById(R.id.design_sheet_handle)

        val isDarkMode = resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val palette = ClockPalette.forDarkMode(isDarkMode)
        val density = resources.displayMetrics.density
        root.setBackgroundColor(palette.background)
        hint.setTextColor(palette.secondaryText)
        glucoseToggle.setTextColor(palette.primaryText)
        glucoseStatus.setTextColor(palette.secondaryText)
        designTitle.setTextColor(palette.primaryText)

        val corner = PANEL_CORNER_DP * density
        panel.background = GradientDrawable().apply {
            setColor(palette.dial)
            if (sheetHeader != null) {
                cornerRadii = floatArrayOf(corner, corner, corner, corner, 0f, 0f, 0f, 0f)
            } else {
                // A single radius, not an array, so the outline stays a rounded rectangle
                // that clipToOutline can clip to on every Android version.
                cornerRadius = corner
            }
        }
        val designSheet = if (sheetHeader != null && sheetHandle != null) {
            sheetHandle.color = ColorUtils.setAlphaComponent(palette.secondaryText, HANDLE_ALPHA)
            footer.setBackgroundColor(palette.dial)
            DesignSheet(this, panel, sheetHeader, sheetHandle, designs, content, clock)
        } else {
            // The side panel's rows scroll under its rounded corners, so it clips them.
            panel.clipToOutline = true
            ViewCompat.setAccessibilityHeading(designTitle, true)
            null
        }

        credit.showCredit(palette.accent)

        preferences = ClockPreferences(this)
        glucoseToggle.isChecked = preferences.glucoseHeaderEnabled
        clock.showGlucoseHeader = preferences.glucoseHeaderEnabled
        updateGlucoseStatus()
        // Switching faces, from the phone or the car, makes the sheet hop again. Picking a
        // design and the first call here don't.
        var shownFace: ClockFace? = null
        fun showChosenDesign() {
            val face = preferences.face
            if (shownFace != null && face != shownFace) designSheet?.hint()
            shownFace = face
            clock.design = preferences.designFor(face)
            designTitle.setText(
                when (face) {
                    ClockFace.ANALOG -> R.string.design_title_analog
                    ClockFace.DIGITAL -> R.string.design_title_digital
                },
            )
            designs.show(ClockDesigns.forFace(face), clock.design, palette)
        }
        showChosenDesign()
        clock.setOnClickListener { preferences.face = preferences.face.toggled() }
        glucoseToggle.setOnCheckedChangeListener { _, isChecked ->
            preferences.glucoseHeaderEnabled = isChecked
            clock.showGlucoseHeader = isChecked
        }
        designs.onPick = { preferences.select(it) }
        preferences.observe(lifecycle) { showChosenDesign() }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            if (sheetHeader != null) {
                view.updatePadding(left = bars.left, top = bars.top, right = bars.right)
                // The footer shares the sheet's color and fills in behind the navigation bar,
                // so the sheet looks like it runs to the bottom of the screen.
                footer.updatePadding(bottom = bars.bottom)
            } else {
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            }
            insets
        }
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            glucoseReceiver,
            IntentFilter(GlucoseData.ACTION_MINUTE),
            ContextCompat.RECEIVER_EXPORTED,
        )
        updateGlucoseStatus()
    }

    override fun onStop() {
        unregisterReceiver(glucoseReceiver)
        super.onStop()
    }

    private fun updateGlucoseStatus() {
        if (!::glucoseStatus.isInitialized) return
        val reading = GlucoseRepository.latest.value
        glucoseStatus.text = if (reading.timestampMs <= 0L) {
            getString(R.string.glucose_waiting_status)
        } else {
            val age = reading.relativeTime(System.currentTimeMillis())
            val ageText = age.takeIf(String::isNotEmpty)
                ?.let { getString(R.string.glucose_status_time, it) }
                .orEmpty()
            getString(R.string.glucose_latest_status, reading.headerText, ageText)
        }
    }

    private companion object {
        const val PANEL_CORNER_DP = 24f
        const val HANDLE_ALPHA = 0x99
    }
}
