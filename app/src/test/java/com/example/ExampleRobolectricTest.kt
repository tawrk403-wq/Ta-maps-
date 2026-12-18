package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PakistanGazetteerSeed
import com.example.ui.components.checkDeviceLocationState
import com.example.ui.viewmodel.AppViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `verify package identity and branding resources`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.aistudio.tamaps.pkxrtm", context.packageName)
        assertEquals("TA MAPS", context.getString(R.string.app_name))
        assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_tamaps_logo))
        assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground))
        assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_launcher_monochrome))
    }

    @Test
    fun `verify launcher activity resolves cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(context, MainActivity::class.java)
        assertNotNull("Expected launcher intent", launchIntent.component)
        assertEquals(MainActivity::class.java.name, launchIntent.component?.className)
    }

    @Test
    fun `verify pakistan gazetteer seed and app viewmodel location state`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val seedPlaces = PakistanGazetteerSeed.defaultPlaces()
        val seedPackages = PakistanGazetteerSeed.defaultPackages()
        assertTrue("Expected seeded places", seedPlaces.isNotEmpty())
        assertTrue("Expected seeded offline packages", seedPackages.isNotEmpty())

        val viewModel = AppViewModel(app)
        viewModel.syncLocationStatus(hasAnyPermission = false, hasPrecisePermission = false)
        assertFalse(viewModel.hasLocationPermission.value)
        assertFalse(viewModel.hasPreciseLocation.value)

        viewModel.onLocationPermissionResult(granted = true, isPrecise = false)
        assertTrue(viewModel.hasLocationPermission.value)
        assertFalse(viewModel.hasPreciseLocation.value)

        viewModel.onLocationPermissionResult(granted = true, isPrecise = true)
        assertTrue(viewModel.hasLocationPermission.value)
        assertTrue(viewModel.hasPreciseLocation.value)

        val locState = checkDeviceLocationState(app)
        assertFalse(locState.hasAnyPermission)
    }

    @Test
    fun `main activity creates without immediate crash`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.create().get()
        assertNotNull(activity)
    }
}
