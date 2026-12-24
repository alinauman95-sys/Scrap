package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.repository.PreferencesManager
import com.example.service.WhatsAppBubbleScanService
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.util.WhatsAppOverlayHelper

/**
 * Clean 2-step permission dialog for starting the Floating WhatsApp Bubble Scanner:
 * 1) SYSTEM_ALERT_WINDOW ("Display over other apps")
 * 2) MediaProjection ("One-tap screen frame read while over WhatsApp")
 */
class WhatsAppScanPermissionActivity : ComponentActivity() {

    companion object {
        fun launchOrStop(context: Context) {
            if (WhatsAppOverlayHelper.isBubbleRunning.value) {
                val stopIntent = Intent(context, WhatsAppBubbleScanService::class.java).apply {
                    action = WhatsAppBubbleScanService.ACTION_STOP
                }
                runCatching { context.startService(stopIntent) }
                Toast.makeText(context, "WhatsApp Floating Bubble stopped", Toast.LENGTH_SHORT).show()
                return
            }
            val intent = Intent(context, WhatsAppScanPermissionActivity::class.java).apply {
                if (context !is Activity) {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            }
            runCatching { context.startActivity(intent) }
        }
    }

    private var hasOverlayState = mutableStateOf(false)

    override fun onResume() {
        super.onResume()
        hasOverlayState.value = WhatsAppOverlayHelper.canDrawOverlaysCompat(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasOverlayState.value = WhatsAppOverlayHelper.canDrawOverlaysCompat(this)
        val isDark = PreferencesManager.isDarkMode(applicationContext)
        val isUrdu = PreferencesManager.getAppLanguage(applicationContext) == "ur"

        setContent {
            val hasOverlay by hasOverlayState
            val projectionManager = remember {
                getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
            }

            val captureLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { res ->
                if (res.resultCode == Activity.RESULT_OK && res.data != null) {
                    val svcIntent = Intent(this, WhatsAppBubbleScanService::class.java).apply {
                        action = WhatsAppBubbleScanService.ACTION_START_CAPTURE
                        putExtra(WhatsAppBubbleScanService.EXTRA_RESULT_CODE, res.resultCode)
                        putExtra(WhatsAppBubbleScanService.EXTRA_RESULT_DATA, res.data)
                    }
                    val started = runCatching {
                        ContextCompat.startForegroundService(this, svcIntent)
                    }.isSuccess
                    if (!started) {
                        Toast.makeText(
                            this,
                            if (isUrdu) "فلوٹنگ ببل شروع نہیں ہو سکا، دوبارہ کوشش کریں" else "Could not start floating bubble service",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        if (isUrdu) "اسکرین اسکین کی اجازت منسوخ کر دی گئی" else "Screen capture permission cancelled",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val overlaySettingsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                hasOverlayState.value = WhatsAppOverlayHelper.canDrawOverlaysCompat(this)
                if (hasOverlayState.value) {
                    val manager = projectionManager
                    if (manager == null) {
                        Toast.makeText(
                            this,
                            if (isUrdu) "اسکرین کیپچر سروس دستیاب نہیں ہے" else "Screen capture service is unavailable on this device",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        runCatching {
                            captureLauncher.launch(manager.createScreenCaptureIntent())
                        }.onFailure {
                            Toast.makeText(
                                this,
                                if (isUrdu) "اسکرین کیپچر اجازت اسکرین نہیں کھل سکی" else "Could not open screen capture prompt",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            MyApplicationTheme(darkTheme = isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { finish() }
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .testTag("whatsapp_bubble_permission_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    imageVector = if (!hasOverlay) Icons.Default.Layers else Icons.Default.Screenshot,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = if (isUrdu) "واٹس ایپ فلوٹنگ ببل اسکینر" else "WhatsApp Floating GB Scanner",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = if (isUrdu) {
                                    "یہ ببل واٹس ایپ کے اوپر رہے گا۔ جب بورڈ کی تصویر آئے تو صرف 🔍 GB Scan دبائیں — واٹس ایپ چھوڑے بغیر فوراً GB اور ریٹ نظر آ جائے گا۔ (100% آف لائن)"
                                } else {
                                    "A compact bubble stays on top of WhatsApp. Open any board photo & tap 🔍 GB Scan to detect GB and live rate offline without leaving WhatsApp."
                                },
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { finish() },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text(if (isUrdu) "بند کریں" else "Cancel", fontWeight = FontWeight.SemiBold)
                                }

                                Button(
                                    onClick = {
                                        if (!hasOverlay && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            val overlayIntent = Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:$packageName")
                                            )
                                            runCatching {
                                                overlaySettingsLauncher.launch(overlayIntent)
                                            }.onFailure {
                                                Toast.makeText(
                                                    this@WhatsAppScanPermissionActivity,
                                                    if (isUrdu) "اوورلے سیٹنگز نہیں کھل سکیں" else "Could not open overlay permission settings",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } else {
                                            val manager = projectionManager
                                            if (manager == null) {
                                                Toast.makeText(
                                                    this@WhatsAppScanPermissionActivity,
                                                    if (isUrdu) "اسکرین کیپچر سروس دستیاب نہیں ہے" else "Screen capture service is unavailable on this device",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                runCatching {
                                                    captureLauncher.launch(manager.createScreenCaptureIntent())
                                                }.onFailure {
                                                    Toast.makeText(
                                                        this@WhatsAppScanPermissionActivity,
                                                        if (isUrdu) "اسکرین کیپچر اجازت اسکرین نہیں کھل سکی" else "Could not open screen capture prompt",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .heightIn(min = 48.dp)
                                        .testTag("whatsapp_bubble_grant_btn")
                                ) {
                                    Text(
                                        text = when {
                                            !hasOverlay -> if (isUrdu) "1. ببل کی اجازت دیں" else "1. Allow Overlay"
                                            else -> if (isUrdu) "2. ببل شروع کریں" else "2. Start Bubble"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
