package com.spendo.setupstick

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiManager
import android.os.Bundle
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

        // Probeer huidige WiFi te tonen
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
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val info = wifiManager.connectionInfo
        if (info != null && info.ssid != null && info.ssid != "<unknown ssid>") {
            etSsid.setText(info.ssid.replace("\"", ""))
            tvStatus.text = "Huidige WiFi gedetecteerd"
        }
    }

    private fun checkPermissions(): Boolean {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
    }

    private fun performSetup() {
        val ssid = etSsid.text.toString().trim()
        val password = etPassword.text.toString()
        val server = etServer.text.toString().trim()
        val deviceId = etDeviceId.text.toString().trim()

        if (ssid.isEmpty()) {
            Toast.makeText(this, "Vul een SSID in", Toast.LENGTH_SHORT).show()
            return
        }

        tvStatus.text = "WiFi verbinden..."

        // WiFi configureren (legacy methode, werkt op de meeste POS-Android)
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val conf = WifiConfiguration()
        conf.SSID = "\"$ssid\""
        conf.preSharedKey = "\"$password\""

        val netId = wifiManager.addNetwork(conf)
        if (netId != -1) {
            wifiManager.disconnect()
            wifiManager.enableNetwork(netId, true)
            wifiManager.reconnect()
            tvStatus.text = "WiFi ingesteld. Registreren bij Spendo..."
        } else {
            tvStatus.text = "WiFi toevoegen mislukt (controleer rechten)"
            return
        }

        // Registratie (eenvoudige HTTP POST — pas endpoint aan naar jullie API)
        Thread {
            try {
                val url = URL("$server/api/register")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                val body = """{"deviceId":"$deviceId","model":"Z100","ssid":"$ssid"}"""
                conn.outputStream.write(body.toByteArray())
                val code = conn.responseCode
                runOnUiThread {
                    if (code in 200..299) {
                        tvStatus.text = "Succes! Minimale setup klaar. Upgrade nu via Windows-programma."
                    } else {
                        tvStatus.text = "WiFi OK, maar registratie gaf code $code. Controleer server."
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    tvStatus.text = "WiFi OK. Registratie mislukt: ${e.message}"
                }
            }
        }.start()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            performSetup()
        }
    }
}
