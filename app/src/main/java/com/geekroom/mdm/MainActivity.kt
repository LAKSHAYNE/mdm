package com.geekroom.mdm

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geekroom.mdm.ui.theme.MdmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MdmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MDMScreen()
                }
            }
        }
    }
}

@Composable
fun MDMScreen() {
    val context = LocalContext.current
    val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val adminComponent = ComponentName(context, MyDeviceAdminReceiver::class.java)

    var statusText by remember { mutableStateOf("Checking status...") }

    LaunchedEffect(Unit) {
        statusText = checkDeviceOwnerStatus(devicePolicyManager, context.packageName, adminComponent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "MDM Device Manager",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Text(
                text = statusText,
                fontSize = 16.sp,
                color = Color(0xFF666666),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }

        Button(
            onClick = {
                statusText = checkDeviceOwnerStatus(devicePolicyManager, context.packageName, adminComponent)
                Toast.makeText(context, statusText, Toast.LENGTH_LONG).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("Check Device Status", fontSize = 16.sp)
        }

        Button(
            onClick = {
                lockDevice(devicePolicyManager, context.packageName, adminComponent, context)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF5722)
            )
        ) {
            Text("🔒 LOCK DEVICE", fontSize = 16.sp)
        }
    }
}

fun checkDeviceOwnerStatus(
    devicePolicyManager: DevicePolicyManager,
    packageName: String,
    adminComponent: ComponentName
): String {
    return when {
        devicePolicyManager.isDeviceOwnerApp(packageName) ->
            "✅ Device Owner Active\nFully Managed Device"
        devicePolicyManager.isAdminActive(adminComponent) ->
            "⚠️ Device Admin Active\n(Not Device Owner)"
        else ->
            "❌ Not Activated\nUse QR code to provision"
    }
}

fun lockDevice(
    devicePolicyManager: DevicePolicyManager,
    packageName: String,
    adminComponent: ComponentName,
    context: Context
) {
    when {
        devicePolicyManager.isDeviceOwnerApp(packageName) -> {
            devicePolicyManager.lockNow()
            Toast.makeText(context, "Device Locked!", Toast.LENGTH_SHORT).show()
        }
        devicePolicyManager.isAdminActive(adminComponent) -> {
            devicePolicyManager.lockNow()
            Toast.makeText(context, "Device Locked (Admin mode)", Toast.LENGTH_SHORT).show()
        }
        else -> {
            Toast.makeText(
                context,
                "Cannot lock - Not Device Owner or Admin",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}