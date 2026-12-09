// carlito | Bundled KX11 profiles. The bridge keeps its private file; this client calls saveProfile.
package com.shilapi.xcertplay.vehicleprobe

import android.content.Context
import org.json.JSONObject

object LocalVehicleProfiles {
    const val MODEL = "KX11"
    const val ASSET_DIR = "diplay-data"
    const val VEHICLE_ASSET = "$ASSET_DIR/kx11_vehicle_profile.json"
    const val STEERING_ASSET = "$ASSET_DIR/kx11_steering_profile.json"
    const val MANIFEST_ASSET = "$ASSET_DIR/manifest.json"

    fun manifest(context: Context): JSONObject = JSONObject(read(context, MANIFEST_ASSET))

    /** Parses the bundled vehicle profile with the same schema used by reports and presets. */
    internal fun vehicleProfile(context: Context): VehiclePropertyProfile =
        VehiclePropertyProfiles.decode(read(context, VEHICLE_ASSET))

    /** The steering parser lives in the host module; validate the shared keys here. */
    fun steeringProfileJson(context: Context): String = read(context, STEERING_ASSET).also { text ->
        val json = JSONObject(text)
        require(json.getInt("schemaVersion") == 1) { "Unsupported steering profile schema" }
        require(json.getString("backend") == "system_key_events") { "Unsupported steering backend" }
        require(json.getString("carModel").equals(MODEL, ignoreCase = true)) { "Steering profile is not for KX11" }
        require(json.getString("headUnitModel").isNotBlank()) { "Steering profile has no head unit" }
        val bindings = json.getJSONArray("bindings")
        require(bindings.length() in 1..4) { "Steering profile has an invalid binding count" }
        for (index in 0 until bindings.length()) {
            val binding = bindings.getJSONObject(index)
            require(binding.getString("operation").isNotBlank() && binding.getInt("keyCode") > 0)
        }
    }

    /**
     * Seeds the bridge only when it has no profile or a profile for another model.
     * Returns true when the bundled profile was written.
     */
    fun ensureVehicleProfile(context: Context): Boolean {
        val profile = vehicleProfile(context)
        VehicleBridgeClient(context).use { client ->
            val active = client.activeProfile()
            if (active?.model?.trim()?.equals(MODEL, ignoreCase = true) == true) return false
            client.saveProfile(profile)
        }
        runCatching { VehiclePropertyProfiles.save(context, profile) }
        return true
    }

    internal fun read(context: Context, path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
