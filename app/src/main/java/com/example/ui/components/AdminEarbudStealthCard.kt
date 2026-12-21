package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.PreferencesManager
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.util.SpokenIcCodeMatcher

private val QUICK_WAKE_WORDS = listOf("check", "model", "code", "serial")

/**
 * Admin-controlled stealth toggles for the 100% Free, Zero-API Earbud Voice GB Lookup feature.
 * Each filter persists in PreferencesManager and applies live whenever EarbudVoiceGbDialog opens.
 */
@Composable
fun AdminEarbudStealthCard(
    isUrdu: Boolean,
    onAddChipToBill: (DecodedIcChip) -> Unit,
    onSelectDecodedCode: (String) -> Unit
) {
    val context = LocalContext.current

    var wakeEnabled by remember { mutableStateOf(PreferencesManager.isEarbudWakeWordEnabled(context)) }
    var wakeWordInput by remember { mutableStateOf(PreferencesManager.getEarbudWakeWord(context)) }
    var strictPrefix by remember { mutableStateOf(PreferencesManager.isEarbudStrictPrefixEnabled(context)) }
    var silentOnFail by remember { mutableStateOf(PreferencesManager.isEarbudSilentOnFailEnabled(context)) }
    var ultraShortWhisper by remember { mutableStateOf(PreferencesManager.isEarbudUltraShortWhisperEnabled(context)) }
    var volumeTrigger by remember { mutableStateOf(PreferencesManager.isEarbudVolumeTriggerEnabled(context)) }
    var pocketBlack by remember { mutableStateOf(PreferencesManager.isEarbudPocketBlackEnabled(context)) }
    var earbudsOnly by remember { mutableStateOf(PreferencesManager.isEarbudOnlySafetyEnabled(context)) }
    var autoLoop by remember { mutableStateOf(PreferencesManager.isEarbudAutoLoopEnabled(context)) }

    var earbudStatus by remember { mutableStateOf(SpokenIcCodeMatcher.getEarbudConnectionStatus(context)) }
    var showLaunchDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_earbud_stealth_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headset,
                        contentDescription = "Earbud Voice GB Stealth Controls",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = if (isUrdu) "🎧 ایئربڈ وائس GB کنٹرولز" else "🎧 Earbud Voice GB Controls",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isUrdu) "100% مفت • آف لائن • صفر API / بلنگ" else "100% Free • Offline • Zero API / Billing",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldPrimary
                        )
                    }
                }
            }

            // Live earbud badge
            val ebColor = if (earbudStatus.isConnected) EmeraldPrimary else GoldAccent
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ebColor.copy(alpha = 0.12f),
                border = BorderStroke(0.8.dp, ebColor.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { earbudStatus = SpokenIcCodeMatcher.getEarbudConnectionStatus(context) }
                    .testTag("admin_earbud_status_badge")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(ebColor)
                        )
                        Text(
                            text = if (isUrdu) earbudStatus.labelUr else earbudStatus.labelEn,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ebColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (isUrdu) "چیک کریں" else "Refresh",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Secret Wake Word Gate
            StealthToggleRow(
                title = if (isUrdu) "خفیہ ویک ورڈ گیٹ" else "Secret Wake Word Gate",
                subtitle = if (isUrdu) {
                    "عام گفتگو نظر انداز — صرف خفیہ لفظ کے بعد کوڈ سنے گا"
                } else {
                    "Ignores customer talk — only triggers after secret word"
                },
                checked = wakeEnabled,
                onCheckedChange = {
                    wakeEnabled = it
                    PreferencesManager.setEarbudWakeWordEnabled(context, it)
                },
                testTag = "admin_earbud_wake_switch"
            )

            if (wakeEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_WAKE_WORDS.forEach { preset ->
                            FilterChip(
                                selected = wakeWordInput.equals(preset, ignoreCase = true),
                                onClick = {
                                    wakeWordInput = preset
                                    PreferencesManager.setEarbudWakeWord(context, preset)
                                },
                                label = { Text(preset, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary.copy(alpha = 0.16f),
                                    selectedLabelColor = EmeraldPrimary
                                ),
                                modifier = Modifier.testTag("admin_earbud_wake_preset_$preset")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = wakeWordInput,
                            onValueChange = { wakeWordInput = it.take(20) },
                            label = {
                                Text(if (isUrdu) "اپنا خفیہ لفظ" else "Custom wake word", fontSize = 11.5.sp)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_earbud_wake_input")
                        )
                        OutlinedButton(
                            onClick = {
                                PreferencesManager.setEarbudWakeWord(context, wakeWordInput)
                                wakeWordInput = PreferencesManager.getEarbudWakeWord(context)
                                Toast.makeText(
                                    context,
                                    "Wake word saved: \"$wakeWordInput\"",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_earbud_wake_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save wake word", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isUrdu) "محفوظ" else "Save", fontSize = 11.5.sp)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // 2. Strict IC-Prefix Gate
            StealthToggleRow(
                title = if (isUrdu) "سخت IC پریفکس فلٹر" else "Strict IC-Prefix Gate",
                subtitle = if (isUrdu) {
                    "عام الفاظ نظر انداز، صرف KM/KL/H9/SD/MT جیسے کوڈ قبول"
                } else {
                    "Blocks normal words; only matches known IC prefixes (min 4 chars)"
                },
                checked = strictPrefix,
                onCheckedChange = {
                    strictPrefix = it
                    PreferencesManager.setEarbudStrictPrefixEnabled(context, it)
                },
                testTag = "admin_earbud_prefix_switch"
            )

            // 3. Silent-on-Fail
            StealthToggleRow(
                title = if (isUrdu) "غلطی پر خاموش رہیں" else "Silent-on-Fail",
                subtitle = if (isUrdu) {
                    "کوڈ نہ ملنے پر \"Not found\" یا \"دوبارہ بولیں\" نہیں بولے گا"
                } else {
                    "Never speaks \"Not found\" or \"Say code again\" on misses"
                },
                checked = silentOnFail,
                onCheckedChange = {
                    silentOnFail = it
                    PreferencesManager.setEarbudSilentOnFailEnabled(context, it)
                },
                testTag = "admin_earbud_silent_fail_switch"
            )

            // 4. Ultra-Short Number Whisper
            StealthToggleRow(
                title = if (isUrdu) "مختصر نمبر وسپر" else "Ultra-Short Number Whisper",
                subtitle = if (isUrdu) {
                    "صرف \"128\"، \"64\"، \"32\" یا \"zero\" (ریم) بولے گا"
                } else {
                    "Whispers only \"128\", \"64\", \"16 or 32\", or \"zero\" for RAM"
                },
                checked = ultraShortWhisper,
                onCheckedChange = {
                    ultraShortWhisper = it
                    PreferencesManager.setEarbudUltraShortWhisperEnabled(context, it)
                },
                testTag = "admin_earbud_ultra_short_switch"
            )

            // 5. Volume / Earbud Button Trigger
            StealthToggleRow(
                title = if (isUrdu) "والیوم / ایئربڈ بٹن ٹرگر" else "Volume / Earbud Button Trigger",
                subtitle = if (isUrdu) {
                    "اسکرین چھوئے بغیر والیوم یا ہیڈسیٹ بٹن سے مائیک آن/آف"
                } else {
                    "Start/stop mic via Volume keys or earbud play/pause button"
                },
                checked = volumeTrigger,
                onCheckedChange = {
                    volumeTrigger = it
                    PreferencesManager.setEarbudVolumeTriggerEnabled(context, it)
                },
                testTag = "admin_earbud_volume_trigger_switch"
            )

            // 6. Black Pocket Screen Mode
            StealthToggleRow(
                title = if (isUrdu) "بلیک پاکٹ اسکرین موڈ" else "Black Pocket Screen Mode",
                subtitle = if (isUrdu) {
                    "فون کی اسکرین کالی رکھیں (ڈبل ٹیپ یا ہولڈ سے واپس)"
                } else {
                    "Shows pitch-black screen inside voice dialog (double-tap exits)"
                },
                checked = pocketBlack,
                onCheckedChange = {
                    pocketBlack = it
                    PreferencesManager.setEarbudPocketBlackEnabled(context, it)
                },
                testTag = "admin_earbud_pocket_black_switch"
            )

            // 7. Earbuds Only Safety
            StealthToggleRow(
                title = if (isUrdu) "صرف ایئربڈز سیفٹی" else "Earbuds Only Safety",
                subtitle = if (isUrdu) {
                    "ایئربڈز منسلک نہ ہوں تو فون اسپیکر پر آواز بند"
                } else {
                    "Never speaks aloud on phone speaker if earbuds disconnect"
                },
                checked = earbudsOnly,
                onCheckedChange = {
                    earbudsOnly = it
                    PreferencesManager.setEarbudOnlySafetyEnabled(context, it)
                },
                testTag = "admin_earbud_only_safety_switch"
            )

            // 8. Auto-Loop Listening
            StealthToggleRow(
                title = if (isUrdu) "لگاتار سننے کا موڈ" else "Auto-Loop Listening",
                subtitle = if (isUrdu) {
                    "GB بتانے کے بعد خودکار طریقے سے اگلا کوڈ سننے لگے گا"
                } else {
                    "Automatically restarts listening after each GB whisper"
                },
                checked = autoLoop,
                onCheckedChange = {
                    autoLoop = it
                    PreferencesManager.setEarbudAutoLoopEnabled(context, it)
                },
                testTag = "admin_earbud_autoloop_switch"
            )

            // Launch Button
            Button(
                onClick = {
                    earbudStatus = SpokenIcCodeMatcher.getEarbudConnectionStatus(context)
                    showLaunchDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_earbud_launch_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Headset,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) "ایئربڈ وائس GB کھولیں" else "Launch Earbud Voice GB",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    if (showLaunchDialog) {
        val catalog = remember { IcDecoderEngine.getFilteredChips() }
        EarbudVoiceGbDialog(
            icCatalog = catalog,
            isUrdu = isUrdu,
            onDismiss = { showLaunchDialog = false },
            onSelectDecodedCode = { code ->
                onSelectDecodedCode(code)
                Toast.makeText(context, "Loaded IC: $code", Toast.LENGTH_SHORT).show()
            },
            onAddToBill = { chip ->
                onAddChipToBill(chip)
                Toast.makeText(context, "Added ${chip.partNumber} to bill", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun StealthToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 14.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
