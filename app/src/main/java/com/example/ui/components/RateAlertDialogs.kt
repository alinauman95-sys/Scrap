package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScrapRateItem
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RateDownRed
import com.example.ui.viewmodel.ScrapViewModel
import kotlin.math.roundToInt

@Composable
fun SetRateAlertDialog(
    item: ScrapRateItem,
    isUrdu: Boolean,
    onConfirm: (targetPricePkr: Double, triggerWhenAbove: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var triggerAbove by remember { mutableStateOf(true) }
    var targetInput by remember(item) {
        mutableStateOf(((item.pricePkr * 1.05).roundToInt()).toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isUrdu) "ٹارگٹ ریٹ الرٹ لگائیں" else "Set Target Rate Alert",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${item.name} • Current: Rs. ${item.pricePkr.roundToInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isUrdu) "جب ریٹ آپ کے ہدف تک پہنچے تو اطلاع ملے گی:" else "Notify me when Mandi price crosses target:",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = triggerAbove,
                        onClick = {
                            triggerAbove = true
                            targetInput = (item.pricePkr * 1.05).roundToInt().toString()
                        },
                        label = { Text(if (isUrdu) "📈 اس سے اوپر (>=)" else "📈 Reaches >= Target", fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = !triggerAbove,
                        onClick = {
                            triggerAbove = false
                            targetInput = (item.pricePkr * 0.95).roundToInt().toString()
                        },
                        label = { Text(if (isUrdu) "📉 اس سے نیچے (<=)" else "📉 Drops <= Target", fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it },
                    label = { Text("Target Price (PKR per ${item.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alert_target_price_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetInput.toDoubleOrNull()
                    if (target == null || !target.isFinite() || target <= 0.0 || target > 100_000_000.0) {
                        Toast.makeText(context, "Enter a valid target PKR amount.", Toast.LENGTH_SHORT).show()
                    } else {
                        onConfirm(target, triggerAbove)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_save_rate_alert_button")
            ) {
                Text(if (isUrdu) "الرٹ محفوظ کریں" else "Save Alert", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ManageRateAlertsDialog(
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val alerts by viewModel.rateAlerts.collectAsState()
    val triggeredAlerts by viewModel.triggeredAlerts.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    val triggeredMap = remember(triggeredAlerts) {
        triggeredAlerts.associateBy { it.rule.id }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isUrdu) "میرے ریٹ الرٹس (${alerts.size})" else "My Rate Watchlist (${alerts.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${triggeredAlerts.size} target(s) hit right now",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (triggeredAlerts.isNotEmpty()) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Rate Alerts")
                }
            }
        },
        text = {
            if (alerts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isUrdu) {
                            "ابھی کوئی ریٹ الرٹ نہیں۔ کسی بھی ریٹ کارڈ پر گھنٹی (🔔) کے بٹن کو دبائیں۔"
                        } else {
                            "No target alerts yet. Tap the bell icon (🔔) on any item card to set your target price."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(alerts, key = { it.id }) { rule ->
                        val hit = triggeredMap[rule.id]
                        Surface(
                            color = if (hit != null) EmeraldPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (hit != null) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rule.itemName,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                        val dir = if (rule.triggerWhenAbove) ">=" else "<="
                                        Text(
                                            text = "Target: $dir Rs. ${rule.targetPricePkr.roundToInt()} PKR" +
                                                if (hit != null) " • HIT (Now Rs. ${hit.currentPricePkr.roundToInt()})" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (hit != null) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = rule.isActive,
                                        onCheckedChange = { viewModel.toggleRateAlertRule(context, rule.id) }
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteRateAlertRule(context, rule.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Alert",
                                            tint = RateDownRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (hit != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.bookTriggeredAlertWhatsApp(context, hit) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Book Deal Now on WhatsApp", fontSize = 11.5.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Close")
            }
        }
    )
}
