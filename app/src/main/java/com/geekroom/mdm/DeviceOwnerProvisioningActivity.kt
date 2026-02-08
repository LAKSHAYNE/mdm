package com.geekroom.mdm

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.UserManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geekroom.mdm.ui.theme.MdmTheme
import kotlinx.coroutines.delay

class DeviceOwnerProvisioningActivity : ComponentActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, MyDeviceAdminReceiver::class.java)

        setContent {
            MdmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    ProvisioningScreen()
                }
            }
        }
    }

    @Composable
    fun ProvisioningScreen() {
        var statusText by remember { mutableStateOf("Setting up device...") }

        LaunchedEffect(Unit) {
            try {
                if (devicePolicyManager.isDeviceOwnerApp(packageName)) {
                    applyDevicePolicies()
                    statusText = "✅ Device Setup Complete!\n\nFully Managed Device\n\nYou can now lock this device remotely."
                    Toast.makeText(this@DeviceOwnerProvisioningActivity, "Device Owner setup successful!", Toast.LENGTH_LONG).show()

                    delay(3000)
                    startActivity(Intent(this@DeviceOwnerProvisioningActivity, MainActivity::class.java))
                    finish()
                } else {
                    statusText = "❌ Setup Failed\n\nDevice Owner not set.\nPlease contact support."
                }
            } catch (e: Exception) {
                statusText = "❌ Error: ${e.message}"
                e.printStackTrace()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🔧",
                fontSize = 72.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Text(
                text = statusText,
                fontSize = 18.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }

    private fun applyDevicePolicies() {
        devicePolicyManager.addUserRestriction(
            adminComponent,
            UserManager.DISALLOW_FACTORY_RESET
        )

        devicePolicyManager.addUserRestriction(
            adminComponent,
            UserManager.DISALLOW_SAFE_BOOT
        )

        Toast.makeText(this, "Security policies applied", Toast.LENGTH_SHORT).show()
    }
}