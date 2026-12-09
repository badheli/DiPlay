// carlito | First-use seeding of the bundled KX11 profiles. Runs off the UI thread.
package com.shilapi.xcertplay

import android.content.Context
import android.os.Build
import android.util.Log
import com.shilapi.xcertplay.vehicleprobe.LocalVehicleProfiles
import com.shilapi.xcertplay.vehicleprobe.VehicleBridgeClient
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicBoolean

internal object LocalProfileSeed {
    private const val TAG = "DiPlay-LocalProfiles"
    private val started = AtomicBoolean(false)

    fun ensureStarted(context: Context) {
        // The bundled profiles are KX11-only; other head units keep their own user profile.
        if (!isKx11Device()) return
        if (!started.compareAndSet(false, true)) return
        val app = context.applicationContext
        Thread({
            runCatching {
                seedSteering(app)
                if (bridgeInstalled(app)) LocalVehicleProfiles.ensureVehicleProfile(app)
            }.onFailure { Log.w(TAG, "Could not seed the KX11 profiles", it) }
        }, "diplay-local-profiles").start()
    }

    internal fun isKx11Device(model: String? = Build.MODEL, device: String? = Build.DEVICE): Boolean =
        model?.contains("kx11", ignoreCase = true) == true ||
            device?.contains("kx11", ignoreCase = true) == true

    private fun seedSteering(context: Context) {
        if (SteeringProfiles.load(context) != null) return
        runCatching {
            val profile = SteeringProfile.fromJson(JSONObject(LocalVehicleProfiles.steeringProfileJson(context)))
            SteeringProfiles.save(context, profile)
        }.onFailure { Log.w(TAG, "Could not seed the steering profile", it) }
    }

    private fun bridgeInstalled(context: Context) = runCatching {
        context.packageManager.getPackageInfo(VehicleBridgeClient.BRIDGE_PACKAGE, 0)
    }.isSuccess
}
