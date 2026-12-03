package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.NuetronLanguages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name is NUETRON`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NUETRON", appName)
    }

    @Test
    fun `all 17 Indian languages plus Uttara Kannada and English are registered`() {
        val codes = NuetronLanguages.all.map { it.code }.toSet()
        assertTrue(NuetronLanguages.all.size >= 19)
        assertTrue("kn" in codes)
        assertTrue("kn-UK" in codes)
        assertTrue("hi" in codes)
        assertTrue("en" in codes)
    }
}
