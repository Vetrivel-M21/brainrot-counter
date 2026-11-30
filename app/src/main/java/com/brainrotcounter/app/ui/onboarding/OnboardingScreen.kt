package com.brainrotcounter.app.ui.onboarding

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.brainrotcounter.app.R
import com.brainrotcounter.app.data.preferences.SettingsStore
import com.brainrotcounter.app.domain.BrainState
import com.brainrotcounter.app.ui.brain.BrainCharacter
import com.brainrotcounter.app.ui.brain.BrainDetailLevel
import com.brainrotcounter.app.ui.components.ClayButton
import com.brainrotcounter.app.ui.components.ClayButtonStyle
import com.brainrotcounter.app.ui.components.ClayCard
import com.brainrotcounter.app.ui.components.ClaySecondaryButton
import com.brainrotcounter.app.ui.components.PermissionGuide
import com.brainrotcounter.app.ui.components.PermissionGuideType
import com.brainrotcounter.app.ui.components.StampBadge
import com.brainrotcounter.app.ui.limit.SetDailyLimitContent
import com.brainrotcounter.app.ui.theme.ClayTheme
import com.brainrotcounter.app.ui.theme.ClayTired
import com.brainrotcounter.app.ui.theme.FredokaFontFamily
import com.brainrotcounter.app.ui.theme.HighlighterYellow
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.WorkSansFontFamily
import com.brainrotcounter.app.util.PermissionChecker
import com.brainrotcounter.app.util.ServiceStatus
import kotlinx.coroutines.launch

/**
 * 4 Non-Swipeable Steps Onboarding:
 * 1. Welcome
 * 2. Set daily limit
 * 3. Prominent disclosure (plain, no jokes)
 * 4. Overlay permission + short battery tip
 *
 * UserScrollEnabled = false. Back press navigates to previous step only.
 */
@Composable
fun OnboardingScreen(
    settingsStore: SettingsStore,
    onFinish: (trackingAgreed: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })
    var chosenLimit by remember { mutableIntStateOf(100) }

    // Back goes to previous step only
    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Page Indicator (4 discrete dots)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(4) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isSelected) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) ClayTheme.colors.ink else ClayTheme.colors.inkMuted.copy(alpha = 0.35f))
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false, // Strictly non-swipeable; disclosure cannot be bypassed
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> WelcomePage(
                    onNext = {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    }
                )
                1 -> SetDailyLimitContent(
                    limit = chosenLimit,
                    onLimitChange = { chosenLimit = it },
                    onConfirm = { finalLimit ->
                        chosenLimit = finalLimit
                        scope.launch {
                            settingsStore.setDailyLimit(finalLimit)
                            pagerState.animateScrollToPage(2)
                        }
                    },
                    onSkip = {
                        chosenLimit = 100
                        scope.launch {
                            settingsStore.setDailyLimit(100)
                            pagerState.animateScrollToPage(2)
                        }
                    }
                )
                2 -> ProminentDisclosurePage(
                    onAgree = {
                        scope.launch { pagerState.animateScrollToPage(3) }
                    },
                    onDecline = {
                        onFinish(false) // Decline keeps tracking off
                    }
                )
                3 -> PermissionSetupPage(
                    settingsStore = settingsStore,
                    onComplete = { trackingAgreed ->
                        onFinish(trackingAgreed)
                    }
                )
            }
        }
    }
}

/**
 * Step 1: Welcome Page
 * - BrainRenderer (Fresh, idle blink/breathing, ~160dp)
 * - One short line without medical wording:
 *   "Short videos are built to keep you scrolling. BrainRot Counter keeps a small brain companion on top of your reels so you can see your daily count."
 * - Button in the lower half.
 */
@Composable
private fun WelcomePage(
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "LABORATORY SPECIMEN LOG",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = LabGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "BrainRot Counter",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = ClayTheme.colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Code-drawn living Fresh Brain (~160dp) with idle blink & breathing
            BrainCharacter(
                brainState = BrainState.FRESH,
                detailLevel = BrainDetailLevel.HIGH,
                contentDescription = "Fresh brain mascot",
                stateDescription = "Brain: fresh",
                modifier = Modifier.size(160.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            ClayCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Short videos are built to keep you scrolling. BrainRot Counter keeps a small brain companion on top of your reels so you can see your daily count.",
                    fontFamily = WorkSansFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = ClayTheme.colors.ink
                )
            }
        }

        // Button in the lower half
        ClayButton(
            onClick = onNext,
            style = ClayButtonStyle.PRIMARY,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = "GET STARTED →",
                fontFamily = FredokaFontFamily,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * Step 3: Prominent Statutory Disclosure Page
 * Plain and clear per Google Play policy:
 * Soft clay card and big clay buttons only, zero jokes or extraneous motion.
 */
@Composable
fun ProminentDisclosurePage(
    onAgree: () -> Unit,
    onDecline: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "PROMINENT DISCLOSURE",
            fontFamily = WorkSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = ClayTheme.colors.inkMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Accessibility Permission",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = ClayTheme.colors.ink
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Plain Statutory Clay Card
        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            elevation = 4.dp
        ) {
            Text(
                text = "BrainRot Counter uses the Android Accessibility Service solely to detect when you scroll through short-video reels in Instagram so it can count them.",
                fontFamily = WorkSansFontFamily,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = ClayTheme.colors.ink
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "It does NOT read, store, or share your messages, captions, comments, passwords, or personal content. All counts remain strictly on your phone.",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = ClayTheme.colors.ink
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Big Clay Buttons
        ClayButton(
            onClick = onAgree,
            style = ClayButtonStyle.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "AGREE & ENABLE",
                fontFamily = FredokaFontFamily,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        ClaySecondaryButton(
            onClick = onDecline,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "DECLINE (KEEP TRACKING OFF)",
                fontFamily = FredokaFontFamily,
                fontSize = 15.sp
            )
        }
    }
}

/**
 * Step 4: Permission Setup Flow (Accessibility Guide -> Overlay Guide -> Active State)
 * - Shown ONLY after user agrees on Prominent Disclosure.
 * - Never auto-opens Settings without user tap.
 * - Re-checks on ON_RESUME and AccessibilityStateChangeListener.
 * - Shows calm card with Replay & Open Settings if not yet on.
 * - Shows restart / battery guide if ENABLED_NOT_CONNECTED.
 * - Includes visible neutral "Not now" button at all steps (no dark patterns).
 * - Displays manufacturer-specific OEM settings text path.
 * - Displays hardcoded banking/payment warning note.
 */
@Composable
private fun PermissionSetupPage(
    settingsStore: SettingsStore,
    onComplete: (trackingAgreed: Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = ClayTheme.colors
    val isPlayInstall = remember { PermissionChecker.isInstalledFromPlayStore(context) }
    val reducedMotion by settingsStore.reducedMotionFlow.collectAsState(initial = false)

    var accessibilityStatus by remember { mutableStateOf(PermissionChecker.getAccessibilityStatus(context)) }
    var overlayGranted by remember { mutableStateOf(PermissionChecker.canDrawOverlays(context)) }
    var hasAttemptedOpenAccessibility by remember { mutableStateOf(false) }
    var showBatteryGuide by remember { mutableStateOf(false) }
    var showRestrictedSettingsGuide by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityStatus = PermissionChecker.getAccessibilityStatus(context)
                overlayGranted = PermissionChecker.canDrawOverlays(context)
            }
        }
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        val listener = AccessibilityManager.AccessibilityStateChangeListener { _ ->
            accessibilityStatus = PermissionChecker.getAccessibilityStatus(context)
        }
        am?.addAccessibilityStateChangeListener(listener)
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            am?.removeAccessibilityStateChangeListener(listener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        if (showRestrictedSettingsGuide) {
            Text(
                text = "RESTRICTED SETTINGS",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = palette.green
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Allow Restricted Settings",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(10.dp))
            PermissionGuide(
                type = PermissionGuideType.RESTRICTED_SETTINGS,
                reduceMotion = reducedMotion
            )
            Spacer(modifier = Modifier.height(12.dp))
            ClayButton(
                onClick = { PermissionChecker.openAppInfoSettings(context) },
                style = ClayButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "OPEN APP INFO", fontFamily = FredokaFontFamily, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            ClaySecondaryButton(
                onClick = { showRestrictedSettingsGuide = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "BACK TO ACCESSIBILITY SETUP", fontFamily = FredokaFontFamily, fontSize = 14.sp)
            }
        } else if (showBatteryGuide) {
            Text(
                text = "BACKGROUND BATTERY USAGE",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = palette.green
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Unrestricted Battery",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(10.dp))
            PermissionGuide(
                type = PermissionGuideType.BATTERY,
                reduceMotion = reducedMotion
            )
            Spacer(modifier = Modifier.height(12.dp))
            ClayButton(
                onClick = { PermissionChecker.openBatterySettings(context) },
                style = ClayButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "BATTERY SETTINGS", fontFamily = FredokaFontFamily, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            ClaySecondaryButton(
                onClick = { showBatteryGuide = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "BACK TO SETUP", fontFamily = FredokaFontFamily, fontSize = 14.sp)
            }
        } else if (accessibilityStatus != ServiceStatus.RUNNING) {
            Text(
                text = "ACCESSIBILITY SERVICE",
                fontFamily = WorkSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = palette.green
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Enable Reel Counter",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (hasAttemptedOpenAccessibility && accessibilityStatus == ServiceStatus.OFF) {
                // Calm Card: Not on yet
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 3.dp,
                    withBorder = true
                ) {
                    Text(
                        text = "Not on yet. Show the steps again?",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Android requires turning BrainRot Counter ON under Installed apps in Accessibility settings.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
                        color = palette.inkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClaySecondaryButton(
                            onClick = { hasAttemptedOpenAccessibility = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "REPLAY STEPS", fontFamily = FredokaFontFamily, fontSize = 13.sp)
                        }
                        ClayButton(
                            onClick = {
                                PermissionChecker.openAccessibilitySettings(context, showToast = true)
                            },
                            style = ClayButtonStyle.PRIMARY,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "OPEN SETTINGS", fontFamily = FredokaFontFamily, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            } else if (accessibilityStatus == ServiceStatus.ENABLED_NOT_CONNECTED) {
                // Calm Card: Enabled but Stalled
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 3.dp,
                    withBorder = true
                ) {
                    Text(
                        text = "Service Paused by Android",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "BrainRot Counter is switched ON, but Android background optimization paused its process. Toggle the switch OFF and back ON in Settings, then check battery usage.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
                        color = palette.inkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ClayButton(
                            onClick = {
                                PermissionChecker.openAccessibilitySettings(context, showToast = true)
                            },
                            style = ClayButtonStyle.PRIMARY,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "TOGGLE OFF/ON", fontFamily = FredokaFontFamily, fontSize = 13.sp)
                        }
                        ClaySecondaryButton(
                            onClick = { showBatteryGuide = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "BATTERY GUIDE", fontFamily = FredokaFontFamily, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Animated Permission Guide
            ClayCard(modifier = Modifier.fillMaxWidth()) {
                PermissionGuide(
                    type = PermissionGuideType.ACCESSIBILITY,
                    reduceMotion = reducedMotion
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // OEM Path Banner
            val oemPath = remember { PermissionChecker.getOemAccessibilityPath(context) }
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = palette.cardSecondary
            ) {
                Text(
                    text = "DEVICE NAVIGATION PATH:",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = palette.green
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = oemPath,
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.oem_wording_disclaimer),
                    fontFamily = WorkSansFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkMuted
                )
            }

            if (!isPlayInstall) {
                Spacer(modifier = Modifier.height(10.dp))
                ClayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRestrictedSettingsGuide = true },
                    backgroundColor = palette.cardSecondary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SIDELOADED INSTALL NOTICE",
                                fontFamily = WorkSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = StampRed
                            )
                            Text(
                                text = "If accessibility switch is greyed out, tap three dots (⋮) in App Info > Allow restricted settings.",
                                fontFamily = WorkSansFontFamily,
                                fontSize = 12.sp,
                                color = palette.inkMuted
                            )
                        }
                        Text(
                            text = "STEPS →",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = palette.green
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ClayButton(
                onClick = {
                    hasAttemptedOpenAccessibility = true
                    PermissionChecker.openAccessibilitySettings(context, showToast = true)
                },
                style = ClayButtonStyle.PRIMARY,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "OPEN SETTINGS", fontFamily = FredokaFontFamily, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            ClaySecondaryButton(
                onClick = { onComplete(false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.not_now), fontFamily = FredokaFontFamily, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Banking / Payment Safety Note
            ClayCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "BANKING & PAYMENT SAFETY",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = palette.green
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.payment_app_warning),
                    fontFamily = WorkSansFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkMuted
                )
            }
        } else {
            // Accessibility is RUNNING
            if (!overlayGranted) {
                Text(
                    text = "DISPLAY PERMISSION",
                    fontFamily = WorkSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = palette.green
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Floating Brain Pill",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = palette.ink
                    )
                    StampBadge(text = "TRACKING ACTIVE", color = palette.green)
                }
                Spacer(modifier = Modifier.height(12.dp))

                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    PermissionGuide(
                        type = PermissionGuideType.OVERLAY,
                        reduceMotion = reducedMotion
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "To display the floating brain hospital-tag companion pill on top of reels, Android requires 'Display over other apps'.",
                        fontFamily = WorkSansFontFamily,
                        fontSize = 13.sp,
                        color = palette.inkMuted
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Short Battery Tip Card
                ClayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showBatteryGuide = true },
                    backgroundColor = palette.cardSecondary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BATTERY OPTIMIZATION TIP",
                                fontFamily = WorkSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = palette.green
                            )
                            Text(
                                text = "Choose 'Unrestricted' battery usage in App Info to keep the companion alive.",
                                fontFamily = WorkSansFontFamily,
                                fontSize = 12.sp,
                                color = palette.inkMuted
                            )
                        }
                        Text(
                            text = "GUIDE →",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = palette.green
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                ClayButton(
                    onClick = { PermissionChecker.openOverlaySettings(context) },
                    style = ClayButtonStyle.PRIMARY,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "GRANT OVERLAY PERMISSION", fontFamily = FredokaFontFamily, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                ClaySecondaryButton(
                    onClick = { onComplete(true) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.not_now), fontFamily = FredokaFontFamily, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Banking / Payment Safety Note
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "BANKING & PAYMENT SAFETY",
                        fontFamily = WorkSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = palette.green
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.payment_app_warning),
                        fontFamily = WorkSansFontFamily,
                        fontSize = 12.sp,
                        color = palette.inkMuted
                    )
                }
            } else {
                // Both permissions are ACTIVE
                Spacer(modifier = Modifier.height(30.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StampBadge(text = "OBSERVATION READY", color = palette.green)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Laboratory Companion Active",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = palette.ink,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ClayCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Accessibility detection and floating companion overlay are fully active and verified on this device. You are ready to start observing reels.",
                            fontFamily = WorkSansFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = palette.inkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    ClayButton(
                        onClick = { onComplete(true) },
                        style = ClayButtonStyle.PRIMARY,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "START OBSERVATION", fontFamily = FredokaFontFamily, fontSize = 16.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
