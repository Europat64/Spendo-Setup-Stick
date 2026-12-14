package com.spendo.setupstick

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var etSsid: EditText
    private lateinit var etPassword: EditText
    private lateinit var etServer: EditText
    private lateinit var etDeviceId: EditText
    private lateinit var tvStatus: TextView
    private lateinit var btnSetup: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etSsid = findViewById(R.id.etSsid)
        etPassword = findViewById(R.id.etPassword)
        etServer = findViewById(R.id.etServer)
        etDeviceId = findViewById(R.id.etDeviceId)
        tvStatus = findViewById(R.id.tvStatus)
        btnSetup = findViewById(R.id.btnSetup)

        // Auto-vul device ID met Android ID
        val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        etDeviceId.setText("AE100-$androidId")

        tryDetectCurrentWifi()

        btnSetup.setOnClickListener {
            if (checkPermissions()) {
                performSetup()
            } else {
                requestPermissions()
            }
        }
    }

    private fun tryDetectCurrentWifi() {
        try {
            val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val info = wifiManager.connectionInfo
            if (info != null && !info.ssid.isNullOrEmpty() && info.ssid != "<unknown ssid>") {
                etSsid.setText(info.ssid.replace("\"", ""))
                tvStatus.text = "Huidige WiFi overgenomen. Vul wachtwoord in als nodig."
            }
        } catch (_: Exception) {}
    }

    private fun checkPermissions(): Boolean {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            100
        )
    }

    private fun performSetup() {
        val ssid = etSsid.text.toString().trim()
        val password = etPassword.text.toString()
        val server = etServer.text.toString().trim().removeSuffix("/")
        val deviceId = etDeviceId.text.toString().trim()

        if (ssid.isEmpty()) {
            Toast.makeText(this, "Vul een WiFi SSID in", Toast.LENGTH_SHORT).show()
            return
        }
        if (server.isEmpty()) {
            Toast.makeText(this, "Vul de Spendo server URL in", Toast.LENGTH_SHORT).show()
            return
        }

        btnSetup.isEnabled = false
        tvStatus.text = "1/3 WiFi instellen..."

        Thread {
            val wifiOk = configureWifi(ssid, password)
            runOnUiThread {
                if (!wifiOk) {
                    tvStatus.text = "WiFi instellen mislukt. Controleer SSID/wachtwoord of rechten."
                    btnSetup.isEnabled = true
                    return@runOnUiThread
                }
                tvStatus.text = "2/3 WiFi OK. Registreren bij Spendo..."
            }

            if (wifiOk) {
                // Korte wachttijd zodat WiFi kan verbinden
                Thread.sleep(3000)
                val regOk = registerDevice(server, deviceId, ssid)
                runOnUiThread {
                    if (regOk) {
                        tvStatus.text = "✅ Klaar!\nMinimale setup voltooid.\n\nUpgrade nu via het Windows Spendo Cashgenic programma."
                    } else {
                        tvStatus.text = "WiFi OK, maar aanmelding mislukt.\nControleer server-URL en netwerk.\nJe kunt later handmatig aanmelden."
                    }
                    btnSetup.isEnabled = true
                }
            }
        }.start()
    }

    private fun configureWifi(ssid: String, password: String): Boolean {
        return try {
            val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            if (!wifiManager.isWifiEnabled) wifiManager.isWifiEnabled = true

            val conf = WifiConfiguration().apply {
                SSID = "\"$ssid\""
                if (password.isNotEmpty()) {
                    preSharedKey = "\"$password\""
                    allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK)
                } else {
                    allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
                }
            }

            val netId = wifiManager.addNetwork(conf)
            if (netId == -1) return false

            wifiManager.disconnect()
            wifiManager.enableNetwork(netId, true)
            wifiManager.reconnect()
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun registerDevice(server: String, deviceId: String, ssid: String): Boolean {
        return try {
            val url = URL("$server/api/register")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.doOutput = true

            val body = """{
                "deviceId": "$deviceId",
                "model": "Z100",
                "manufacturer": "ZCS",
                "androidVersion": "${Build.VERSION.RELEASE}",
                "ssid": "$ssid",
                "readyForUpgrade": true
            }""".trimIndent()

            conn.outputStream.use { it.write(body.toByteArray()) }
            val code = conn.responseCode
            code in 200..299
        } catch (e: Exception) {
            false
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            performSetup()
        } else {
            tvStatus.text = "Locatie-recht nodig voor WiFi-scan. Sta toe en probeer opnieuw."
        }
    }
}
