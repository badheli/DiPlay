package com.shilapi.xcertplay.vehicleprobe

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LocalVehicleProfilesTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Test fun bundledVehicleProfileParsesEveryField() {
        val profile = LocalVehicleProfiles.vehicleProfile(context)
        assertEquals("KX11", profile.model)
        assertEquals(VehicleField.entries.size, profile.bindings.size)
    }

    @Test fun bundledSteeringProfileUsesTheLocalSchema() {
        val json = JSONObject(LocalVehicleProfiles.steeringProfileJson(context))
        assertEquals(1, json.getInt("schemaVersion"))
        assertEquals("system_key_events", json.getString("backend"))
        assertEquals("KX11", json.getString("carModel"))
        assertEquals(4, json.getJSONArray("bindings").length())
    }

    @Test fun manifestNamesTheBundledModel() {
        val manifest = LocalVehicleProfiles.manifest(context)
        assertEquals(1, manifest.getInt("schema"))
        assertEquals("KX11", manifest.getString("model"))
        assertEquals("kx11-profile-recovery", manifest.getString("recoveredFrom"))
    }
}
