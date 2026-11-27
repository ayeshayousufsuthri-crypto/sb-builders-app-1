package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PwaAssetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("S&B Builders", appName)
    }

    @Test
    fun `load bundled pwa manifest and service worker`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PwaAssetRepository(context)
        val bundle = repo.loadPwaBundle()

        assertNotNull(bundle.summary)
        assertEquals("S&B Builders", bundle.summary?.appName)
        assertEquals("#1E3851", bundle.summary?.themeColor)
        assertTrue(bundle.summary?.hasServiceWorkerHooks == true)
        assertTrue((bundle.summary?.iconSpecs?.size ?: 0) >= 3)
    }
}
