package com.internship.quotesapp

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Button
import android.widget.TextView
import androidx.core.content.IntentCompat
import com.google.android.material.chip.Chip
import com.internship.quotesapp.ui.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QuotesEndToEndRobolectricTest {

    @Test
    fun allButtonsAndShareIntentWorkEndToEnd() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()

        val tvIndex = activity.findViewById<TextView>(R.id.tvQuoteIndex)
        val tvQuote = activity.findViewById<TextView>(R.id.tvQuoteText)
        assertEquals("1 / 30", tvIndex.text.toString())

        // Next button
        activity.findViewById<Button>(R.id.btnNext).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        assertEquals("2 / 30", tvIndex.text.toString())

        // Previous button
        activity.findViewById<Button>(R.id.btnPrevious).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        assertEquals("1 / 30", tvIndex.text.toString())

        // Random button
        val beforeRandom = tvQuote.text.toString()
        activity.findViewById<Button>(R.id.btnRandom).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        assertNotEquals(beforeRandom, tvQuote.text.toString())

        // Favorite toggle & Favorites chip filter
        activity.findViewById<Button>(R.id.btnFavorite).performClick()
        activity.findViewById<Chip>(R.id.chipFavorites).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        assertEquals("1 / 1", tvIndex.text.toString())

        // Copy to clipboard
        activity.findViewById<Button>(R.id.btnCopy).performClick()
        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        assertTrue(copied.contains("—"))

        // Share intent via createChooser
        activity.findViewById<Button>(R.id.btnShare).performClick()
        val chooserIntent = shadowOf(activity).nextStartedActivity
        assertNotNull(chooserIntent)
        assertEquals(Intent.ACTION_CHOOSER, chooserIntent.action)
        val sendIntent = IntentCompat.getParcelableExtra(
            chooserIntent,
            Intent.EXTRA_INTENT,
            Intent::class.java
        )
        assertEquals(Intent.ACTION_SEND, sendIntent?.action)
        assertEquals("text/plain", sendIntent?.type)
        assertTrue(sendIntent?.getStringExtra(Intent.EXTRA_TEXT)?.isNotBlank() == true)
    }
}
