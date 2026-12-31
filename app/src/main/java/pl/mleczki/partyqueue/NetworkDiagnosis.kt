package pl.mleczki.partyqueue

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.PowerManager

/** Works out, in words the host can act on, why a song is not loading. */
class NetworkDiagnosis(private val context: Context) {

    fun reason(loadError: String? = null): String {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val pm = context.getSystemService(PowerManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        return when {
            caps == null ->
                context.getString(R.string.diag_no_network)
            !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ->
                context.getString(R.string.diag_no_internet)
            cm.restrictBackgroundStatus == ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED ->
                context.getString(R.string.diag_data_saver)
            pm.isDeviceIdleMode && !pm.isIgnoringBatteryOptimizations(context.packageName) ->
                context.getString(R.string.diag_doze)
            loadError != null ->
                context.getString(R.string.diag_youtube_failed, loadError)
            pm.isPowerSaveMode ->
                context.getString(R.string.diag_battery_saver)
            else ->
                context.getString(R.string.diag_slow_load)
        }
    }
}
