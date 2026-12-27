package com.mybridge.app

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.Telephony
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.DateFormat
import java.util.Date

private val Ink = Color(0xFF101522)
private val Blue = Color(0xFF0A84FF)
private val SurfaceDark = Color(0xFF1B2332)

private data class SmsItem(val address: String, val body: String, val date: String)

class MainActivity : ComponentActivity() {
    private val smsPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) loadInbox()
        else smsStatus = "مجوز پیامک داده نشد"
    }

    private var smsStatus by mutableStateOf("برای نمایش پیامک‌ها مجوز لازم است")
    private var smsItems by mutableStateOf<List<SmsItem>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyBridgeScreen(
            smsStatus = smsStatus,
            smsItems = smsItems,
            onLoadSms = {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                    == PackageManager.PERMISSION_GRANTED
                ) loadInbox()
                else smsPermission.launch(Manifest.permission.READ_SMS)
            }
        ) }
    }

    private fun loadInbox() {
        val result = mutableListOf<SmsItem>()
        try {
            val projection = arrayOf(
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
            )
            val cursor: Cursor? = contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )
            cursor?.use {
                val addressIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
                while (it.moveToNext() && result.size < 100) {
                    val timestamp = it.getLong(dateIndex)
                    result += SmsItem(
                        address = it.getString(addressIndex) ?: "ناشناس",
                        body = it.getString(bodyIndex) ?: "",
                        date = DateFormat.getDateTimeInstance(
                            DateFormat.SHORT, DateFormat.SHORT
                        ).format(Date(timestamp))
                    )
                }
            }
            smsItems = result
            smsStatus = if (result.isEmpty()) "پیامکی در صندوق ورودی پیدا نشد"
                else "${result.size} پیامک آخر خوانده شد"
        } catch (_: SecurityException) {
            smsStatus = "دسترسی به پیامک‌ها مجاز نیست"
        } catch (_: Exception) {
            smsStatus = "خواندن پیامک‌ها با خطا روبه‌رو شد"
        }
    }
}

@Composable
private fun MyBridgeScreen(
    smsStatus: String,
    smsItems: List<SmsItem>,
    onLoadSms: () -> Unit
) {
    var isPersian by remember { mutableStateOf(true) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Blue, background = Ink, surface = SurfaceDark
    )) {
        CompositionLocalProvider(LocalLayoutDirection provides
            if (isPersian) androidx.compose.ui.unit.LayoutDirection.Rtl
            else androidx.compose.ui.unit.LayoutDirection.Ltr
        ) {
            Column(
                modifier = Modifier.fillMaxSize().background(Ink).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("MyBridge", fontSize = 30.sp,
                            fontWeight = FontWeight.Bold, color = Color.White)
                        Text(if (isPersian) "پل امن بین دو گوشی تو" else "Your private phone bridge",
                            color = Color.LightGray, fontSize = 14.sp)
                    }
                    TextButton(onClick = { isPersian = !isPersian }) {
                        Text(if (isPersian) "EN" else "فا", color = Blue)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isPersian) "مرحله اول: پیامک‌های گوشی" else "Step 1: Phone SMS",
                            color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (isPersian) smsStatus else "SMS access status: $smsStatus",
                            color = Color.LightGray)
                        Button(onClick = onLoadSms, modifier = Modifier.fillMaxWidth()) {
                            Text(if (isPersian) "اجازه دسترسی و خواندن پیامک‌ها"
                                else "Grant access and read SMS")
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusTile(Icons.Default.Phone, if (isPersian) "تماس‌ها" else "Calls",
                        if (isPersian) "مرحله بعد" else "Next stage", Modifier.weight(1f))
                    StatusTile(Icons.Default.Bluetooth, if (isPersian) "بلوتوث" else "Bluetooth",
                        if (isPersian) "در حال توسعه" else "Planned", Modifier.weight(1f))
                    StatusTile(Icons.Default.Wifi, if (isPersian) "وای‌فای" else "Wi-Fi",
                        if (isPersian) "در حال توسعه" else "Planned", Modifier.weight(1f))
                }

                Text(if (isPersian) "صندوق پیامک" else "SMS inbox",
                    color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (smsItems.isEmpty()) {
                    Text(if (isPersian) "بعد از دادن مجوز، پیامک‌های دریافتی اینجا نمایش داده می‌شوند."
                        else "Incoming messages will appear here after permission is granted.",
                        color = Color.LightGray)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(smsItems) { item ->
                            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                                shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.fillMaxWidth().padding(13.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(item.address, color = Color.White,
                                            fontWeight = FontWeight.SemiBold)
                                        Text(item.date, color = Color.Gray, fontSize = 11.sp)
                                    }
                                    Text(item.body, color = Color.LightGray, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(if (isPersian)
                    "نسخه آزمایشی: پیامک‌ها فعلاً فقط روی گوشی اندروید نمایش داده می‌شوند."
                    else "Prototype: SMS are currently shown on this Android phone only.",
                    color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun StatusTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    modifier: Modifier = Modifier
) {
    Column(modifier.background(SurfaceDark, RoundedCornerShape(14.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = Blue)
        Text(title, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        Text(detail, color = Color.LightGray, fontSize = 10.sp)
    }
}
