package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import com.example.ui.theme.FastMotion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonMint
import com.example.ui.theme.RateDownRed
import com.example.ui.theme.RateNeutral
import com.example.ui.theme.RateUpGreen
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ScrapViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppHeader(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val simpleCustomerMode by viewModel.simpleCustomerMode.collectAsStateWithLifecycle()
    val isSimpleView = !isAdminMode && simpleCustomerMode
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()

    val surfaceColor by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFF0F172A) else Color.White,
        animationSpec = FastMotion.easeOutEnter(),
        label = "header_surface_color"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0),
        animationSpec = FastMotion.easeOutEnter(),
        label = "header_border_color"
    )
    val titleColor by animateColorAsState(
        targetValue = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A),
        animationSpec = FastMotion.easeOutEnter(),
        label = "header_title_color"
    )
    val langChipBg by animateColorAsState(
        targetValue = if (isUrdu) EmeraldPrimary else (if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
        animationSpec = FastMotion.easeOutEnter(),
        label = "lang_chip_bg"
    )
    val langChipBorder by animateColorAsState(
        targetValue = if (isUrdu) EmeraldPrimary else (if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)),
        animationSpec = FastMotion.easeOutEnter(),
        label = "lang_chip_border"
    )
    val cloudTint by animateColorAsState(
        targetValue = if (currentTab == AppTab.FIRESTORE_RATES) EmeraldPrimary else (if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)),
        animationSpec = FastMotion.easeOutEnter(),
        label = "cloud_tint"
    )

    Surface(
        color = surfaceColor,
        tonalElevation = 2.dp,
        shadowElevation = if (isDarkMode) 6.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .border(BorderStroke(1.dp, borderColor))
    ) {
        val posQuickBg by animateColorAsState(
            targetValue = if (currentTab == AppTab.CALCULATOR) EmeraldPrimary else (if (isDarkMode) Color(0xFF1E293B) else Color(0xFFECFDF5)),
            animationSpec = FastMotion.easeOutEnter(),
            label = "pos_quick_bg"
        )
        val posQuickBorder by animateColorAsState(
            targetValue = if (currentTab == AppTab.CALCULATOR) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.55f),
            animationSpec = FastMotion.easeOutEnter(),
            label = "pos_quick_border"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Clean Brand (Bilingual) with secret 5-tap / long-press Admin access
            var logoTapCount by remember { mutableIntStateOf(0) }
            var lastLogoTapMs by remember { mutableLongStateOf(0L) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(8.dp))
                    .combinedClickable(
                        onClick = {
                            viewModel.setTab(AppTab.RATES)
                            if (!isAdminMode) {
                                val now = System.currentTimeMillis()
                                logoTapCount = if (now - lastLogoTapMs < 1500L) logoTapCount + 1 else 1
                                lastLogoTapMs = now
                                if (logoTapCount >= 5) {
                                    logoTapCount = 0
                                    viewModel.requestAdminAccess()
                                } else if (logoTapCount in 3..4) {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Admin access: ${5 - logoTapCount} more taps",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onLongClick = {
                            if (isAdminMode) {
                                viewModel.navigateToAdminPanel()
                            } else {
                                viewModel.requestAdminAccess()
                            }
                        }
                    )
                    .testTag("header_brand_logo")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF10B981), Color(0xFF047857))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = "Malik Mobile IC",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = if (isUrdu) "ملک " else "MALIK ",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = if (isUrdu) 0.sp else 0.5.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        color = titleColor
                    )
                    Text(
                        text = if (isUrdu) "آئی سی" else "IC",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = if (isUrdu) 0.sp else 0.5.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        color = EmeraldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Right: Instant POS Billing Toggle + Day/Night + Language + Cloud Rates + Settings + WhatsApp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // 0. 1-Tap Instant Billing POS Toggle (hidden in Simple Customer View; bottom nav already has Calc)
                if (!isSimpleView) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = posQuickBg,
                        border = BorderStroke(1.dp, posQuickBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleQuickBillingScreen() }
                            .testTag("header_pos_quick_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = if (isAdminMode) "Quick Billing POS" else "Quick Lot Calculator",
                                tint = if (currentTab == AppTab.CALCULATOR) Color.White else EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isAdminMode) {
                                    if (isUrdu) "بلنگ" else "POS"
                                } else {
                                    if (isUrdu) "حساب" else "Hisab"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (currentTab == AppTab.CALCULATOR) Color.White else EmeraldPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // 1. Day / Night Toggle Button
                IconButton(
                    onClick = { viewModel.toggleDarkMode(context) },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("header_day_night_toggle")
                ) {
                    AnimatedContent(
                        targetState = isDarkMode,
                        transitionSpec = {
                            (fadeIn(tween(150, easing = EaseOut)) +
                                scaleIn(initialScale = 0.78f, animationSpec = tween(150, easing = EaseOut)))
                                .togetherWith(fadeOut(tween(120, easing = EaseOut)))
                        },
                        label = "theme_icon_anim"
                    ) { dark ->
                        Icon(
                            imageVector = if (dark) Icons.Default.WbSunny else Icons.Default.DarkMode,
                            contentDescription = if (dark) "Day Mode" else "Night Mode",
                            tint = if (dark) Color(0xFFFBBF24) else Color(0xFF64748B),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // 2. Quick Language Toggle Chip (EN / اردو)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = langChipBg,
                    border = BorderStroke(1.dp, langChipBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            viewModel.toggleAppLanguage(context)
                        }
                        .testTag("header_language_toggle")
                ) {
                    Text(
                        text = if (isUrdu) "اردو" else "EN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isUrdu) Color.White else (if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }

                // 3. Live Firestore Cloud Rates Shortcut (hidden in Simple Customer View)
                if (!isSimpleView) {
                    IconButton(
                        onClick = {
                            if (currentTab == AppTab.FIRESTORE_RATES) {
                                viewModel.setTab(AppTab.RATES)
                            } else {
                                viewModel.setTab(AppTab.FIRESTORE_RATES)
                            }
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("header_cloud_rates_button")
                    ) {
                        Icon(
                            imageVector = if (currentTab == AppTab.FIRESTORE_RATES) Icons.Default.CloudDone else Icons.Default.Cloud,
                            contentDescription = "Firestore Cloud Scrap Rates",
                            tint = cloudTint,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // 4. Settings & Customization Button (Opens Settings Modal)
                IconButton(
                    onClick = { viewModel.openSettings() },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("header_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings & Customization",
                        tint = if (isAdminMode) EmeraldPrimary else (if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF334155)),
                        modifier = Modifier.size(19.dp)
                    )
                }

                // 5. WhatsApp Quick Dealer Direct Contact (Uses Preferred Partner)
                IconButton(
                    onClick = { viewModel.contactPreferredDealerWhatsApp(context) },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("header_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp Dealers",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TrendBadge(
    changePkr: Double,
    modifier: Modifier = Modifier
) {
    val isUp = changePkr > 0
    val isDown = changePkr < 0
    val text = when {
        isUp -> "+Rs. ${changePkr.toInt()}"
        isDown -> "-Rs. ${Math.abs(changePkr).toInt()}"
        else -> "Stable"
    }

    val icon = when {
        isUp -> Icons.Default.TrendingUp
        isDown -> Icons.Default.TrendingDown
        else -> Icons.Default.TrendingFlat
    }

    val containerColor by animateColorAsState(
        targetValue = if (isUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = FastMotion.easeOutEnter(),
        label = "trend_badge_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isUp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        animationSpec = FastMotion.easeOutEnter(),
        label = "trend_badge_border"
    )
    val contentTint by animateColorAsState(
        targetValue = if (isUp) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = FastMotion.easeOutEnter(),
        label = "trend_badge_tint"
    )

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            AnimatedContent(
                targetState = text,
                transitionSpec = {
                    (fadeIn(tween(150, easing = EaseOut)) +
                        scaleIn(initialScale = 0.92f, animationSpec = tween(150, easing = EaseOut)))
                        .togetherWith(fadeOut(tween(120, easing = EaseOut)))
                },
                label = "trend_badge_text"
            ) { animatedText ->
                Text(
                    text = animatedText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = contentTint
                )
            }
        }
    }
}

@Composable
fun BgaBallGridPreview(
    bgaType: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = bgaType,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.size(8.dp))

            // Simulated BGA solder matrix grid
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                repeat(5) { rowIndex ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(9) { colIndex ->
                            val isCenterHole = (rowIndex in 1..3) && (colIndex in 3..5)
                            val dotColor = if (isCenterHole) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primary
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Bottom Solder Balls (0.25mm pitch)",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
