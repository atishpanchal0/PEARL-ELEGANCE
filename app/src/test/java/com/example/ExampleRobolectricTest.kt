package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SocietyDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pearl Elegance", appName)
    }

    @Test
    fun `verify exactly 140 flats distribution across 3 blocks`() {
        // Total flats must be exactly 140
        assertEquals(140, SocietyDirectory.ALL_FLATS.size)

        // Block A: 101 to 706 (7 floors * 6 = 42 flats)
        assertEquals(42, SocietyDirectory.BLOCK_A_FLATS.size)
        assertTrue(SocietyDirectory.BLOCK_A_FLATS.contains("A-101"))
        assertTrue(SocietyDirectory.BLOCK_A_FLATS.contains("A-106"))
        assertTrue(SocietyDirectory.BLOCK_A_FLATS.contains("A-706"))
        assertFalse(SocietyDirectory.BLOCK_A_FLATS.contains("A-107"))

        // Block B: 101 to 707 (7 floors * 7 = 49 flats)
        assertEquals(49, SocietyDirectory.BLOCK_B_FLATS.size)
        assertTrue(SocietyDirectory.BLOCK_B_FLATS.contains("B-101"))
        assertTrue(SocietyDirectory.BLOCK_B_FLATS.contains("B-107"))
        assertTrue(SocietyDirectory.BLOCK_B_FLATS.contains("B-707"))
        assertFalse(SocietyDirectory.BLOCK_B_FLATS.contains("B-108"))

        // Block C: 101 to 707 (7 floors * 7 = 49 flats)
        assertEquals(49, SocietyDirectory.BLOCK_C_FLATS.size)
        assertTrue(SocietyDirectory.BLOCK_C_FLATS.contains("C-101"))
        assertTrue(SocietyDirectory.BLOCK_C_FLATS.contains("C-107"))
        assertTrue(SocietyDirectory.BLOCK_C_FLATS.contains("C-707"))
        assertFalse(SocietyDirectory.BLOCK_C_FLATS.contains("C-108"))
    }
}
