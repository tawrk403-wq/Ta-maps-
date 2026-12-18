package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.model.PakistanProvince
import com.example.data.model.SheruState
import com.example.ui.components.GlassPanel
import com.example.ui.components.SheruBhaiAvatar
import com.example.ui.components.TaMapsBadge
import com.example.ui.components.TaMapsGoldButton
import com.example.ui.components.TaMapsPrimaryButton
import com.example.ui.components.TaMapsSecondaryButton
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DividerNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCardBorder
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TaMapsGradients
import com.example.ui.theme.TaMapsRadii
import com.example.ui.theme.TaMapsSpacing
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onInitializationComplete: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var progress by remember { mutableFloatStateOf(0.18f) }
    var statusLabel by remember { mutableStateOf("Loading Maps…") }

    val animProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420),
        label = "splash_progress",
    )

    LaunchedEffect(Unit) {
        delay(420)
        progress = 0.48f
        statusLabel = "Loading Pakistan Gazetteer & Offline Index…"
        delay(480)
        progress = 0.82f
        statusLabel = "Verifying Security & Session…"
        delay(420)
        progress = 1.0f
        statusLabel = "Ready — Explore More. Discover Everything."
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onInitializationComplete(true) },
            onUnauthenticated = { onInitializationComplete(false) },
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_pakistan_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.36f),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepNavy.copy(alpha = 0.6f),
                            DeepNavy.copy(alpha = 0.78f),
                            DeepNavy.copy(alpha = 0.96f),
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = TaMapsSpacing.lg, vertical = TaMapsSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(TaMapsRadii.pill),
                color = MidnightBlue.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "PAKISTAN'S FREE MAPPING PLATFORM",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .clip(RoundedCornerShape(34.dp))
                            .border(2.dp, NeonCardBorder, RoundedCornerShape(34.dp))
                            .background(Color.Black)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_tamaps_logo),
                            contentDescription = "TA MAPS Official Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    SheruBhaiAvatar(
                        state = SheruState.WAVING,
                        size = 64.dp,
                    )
                }

                Spacer(Modifier.height(TaMapsSpacing.md))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) { append("TA ") }
                        withStyle(SpanStyle(color = GoldAccent, fontWeight = FontWeight.Bold)) { append("MAPS") }
                    },
                    style = MaterialTheme.typography.displayLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Explore More. Discover Everything.",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(TaMapsRadii.pill),
                    color = GoldAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = "★  By Taha Ali Brothers  ★",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(TaMapsRadii.large),
                    color = MidnightBlue.copy(alpha = 0.88f),
                    border = BorderStroke(1.2.dp, NeonCardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
                        FeatureHighlightsRow()
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LinearProgressIndicator(
                        progress = { animProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = GoldAccent,
                        trackColor = MidnightBlue,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${(animProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureHighlightsRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        FeatureMiniIcon(Icons.Default.Download, "Offline", Modifier.weight(1f))
        FeatureMiniIcon(Icons.Default.SatelliteAlt, "Satellite", Modifier.weight(1f))
        FeatureMiniIcon(Icons.Default.Navigation, "GPS Nav", Modifier.weight(1f))
        FeatureMiniIcon(Icons.Default.ViewInAr, "3D Maps", Modifier.weight(1f))
        FeatureMiniIcon(Icons.Default.CloudQueue, "Weather", Modifier.weight(1f))
    }
}

@Composable
private fun FeatureMiniIcon(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DeepNavy)
                .border(1.dp, NeonBlue.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = NeonBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextWhite,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
) {
    var showLearnMoreDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_pakistan_hero),
            contentDescription = "Pakistan Orbital Satellite View",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .alpha(0.68f),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, DeepNavy.copy(alpha = 0.8f), DeepNavy)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(TaMapsSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(110.dp))
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SheruBhaiAvatar(state = SheruState.WAVING, size = 108.dp)
                Spacer(Modifier.height(TaMapsSpacing.md))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextWhite)) { append("Welcome to ") }
                        withStyle(SpanStyle(color = GoldAccent, fontWeight = FontWeight.Bold)) { append("TA MAPS") }
                    },
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your Ultimate Mapping & Navigation Partner",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(TaMapsSpacing.md))
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonCardBorder,
                ) {
                    Text(
                        text = "Assalam-o-Alaikum! I'm Sheru Bhai.",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldAccent,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Navigate across Pakistan with real OpenStreetMap vectors, satellite & 3D views, downloadable offline city maps, live weather, and English & Urdu voice guidance — 100% free by Taha Ali Brothers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(14.dp))
                    FeatureHighlightsRow()
                }

                Spacer(Modifier.height(TaMapsSpacing.lg))
                TaMapsGoldButton(
                    text = "Get Started — Create Account",
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_get_started_button"),
                )
                Spacer(Modifier.height(TaMapsSpacing.sm))
                TaMapsSecondaryButton(
                    text = "Sign In to Existing Account",
                    onClick = onSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_sign_in_button"),
                )
                Spacer(Modifier.height(TaMapsSpacing.sm))
                TextButton(
                    onClick = { showLearnMoreDialog = true },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Learn More About TA MAPS", color = NeonBlue, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(TaMapsSpacing.sm))
                Text(
                    text = "Completely Free • Built for Pakistan • Taha Ali Brothers",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (showLearnMoreDialog) {
        AlertDialog(
            onDismissRequest = { showLearnMoreDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextWhite,
            title = { Text("About TA MAPS Pakistan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Full coverage of Islamabad, Punjab, Sindh, KPK, Balochistan, Gilgit-Baltistan & AJK.")
                    Text("• Offline City Packs so GPS and turn-by-turn directions keep working without mobile data.")
                    Text("• Built-in Sheru Guidance for step-by-step instructions on every screen.")
                    Text("• Completely free with zero ads by Taha Ali Brothers.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showLearnMoreDialog = false }) {
                    Text("Close", color = GoldAccent)
                }
            },
        )
    }
}

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var emailHint by remember { mutableStateOf("") }
    var passphraseCheck by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(TaMapsSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("login_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Text("Sign In", style = MaterialTheme.typography.titleLarge, color = TextWhite)
            }

            Spacer(Modifier.height(TaMapsSpacing.md))
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, NeonCardBorder, RoundedCornerShape(22.dp))
                        .background(Color.Black)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tamaps_logo),
                        contentDescription = "TA MAPS Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.height(TaMapsSpacing.sm))
                Text(
                    text = "Welcome Back Explorer",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextWhite,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sign in securely with Google to sync your saved places, offline maps, and travel preferences.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(TaMapsSpacing.lg))

                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonCardBorder,
                ) {
                    OutlinedTextField(
                        value = emailHint,
                        onValueChange = { emailHint = it },
                        label = { Text("Account Email (Optional Hint)") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NeonBlue) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
                        colors = taTextFieldColors(),
                    )
                    Spacer(Modifier.height(TaMapsSpacing.sm))
                    OutlinedTextField(
                        value = passphraseCheck,
                        onValueChange = { passphraseCheck = it },
                        label = { Text("Quick Local Unlock Note (Optional)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Hide text" else "Show text",
                                    tint = TextSecondary,
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                        colors = taTextFieldColors(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = { showRecoveryDialog = true },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) {
                            Text("Forgot Password / Recovery?", color = GoldAccent)
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = ErrorRed.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(TaMapsRadii.small),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = TextWhite,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    if (isLoading) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        TaMapsGoldButton(
                            text = "Sign In with Google",
                            icon = Icons.Default.Security,
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    },
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_google_button"),
                        )
                    }
                }

                Spacer(Modifier.height(TaMapsSpacing.md))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text("New to TA MAPS?", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onNavigateToRegister) {
                        Text("Create Account", color = NeonBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = TextWhite,
            textContentColor = TextSecondary,
            title = { Text("Account & Password Recovery") },
            text = {
                Text(
                    "TA MAPS uses Google Credential Manager for phishing-resistant sign-in. To recover your Google account password or passkey, use Google Account Recovery on your device, then tap 'Sign In with Google' here."
                )
            },
            confirmButton = {
                TextButton(onClick = { showRecoveryDialog = false }) {
                    Text("Got It", color = GoldAccent)
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistrationScreen(
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var passphrase by remember { mutableStateOf("") }
    var confirmPassphrase by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var selectedProvince by remember { mutableStateOf(PakistanProvince.PUNJAB) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val strengthScore = remember(passphrase) {
        var s = 0
        if (passphrase.length >= 8) s++
        if (passphrase.any { it.isUpperCase() } && passphrase.any { it.isLowerCase() }) s++
        if (passphrase.any { it.isDigit() }) s++
        if (passphrase.any { !it.isLetterOrDigit() }) s++
        s
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TaMapsGradients.navyBackdrop),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(TaMapsSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("register_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Text("Create TA MAPS Account", style = MaterialTheme.typography.titleLarge, color = TextWhite)
            }

            Spacer(Modifier.height(TaMapsSpacing.sm))
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SheruBhaiAvatar(state = SheruState.POINTING, size = 60.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Join TA MAPS Pakistan", style = MaterialTheme.typography.headlineMedium, color = TextWhite)
                        Text("Set your home province & create your Google-secured profile.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                Spacer(Modifier.height(TaMapsSpacing.md))

                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonCardBorder,
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NeonBlue) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_fullname_input"),
                        colors = taTextFieldColors(),
                    )
                    Spacer(Modifier.height(TaMapsSpacing.sm))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NeonBlue) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
                        colors = taTextFieldColors(),
                    )
                    Spacer(Modifier.height(TaMapsSpacing.sm))
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text("Recovery Pin / Security Passphrase") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = TextSecondary,
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
                        colors = taTextFieldColors(),
                    )

                    if (passphrase.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        val strengthLabel = when (strengthScore) {
                            0, 1 -> "Weak" to ErrorRed
                            2 -> "Moderate" to WarningAmber
                            3 -> "Strong" to NeonBlue
                            else -> "Excellent" to SuccessGreen
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LinearProgressIndicator(
                                progress = { (strengthScore / 4f).coerceAtLeast(0.15f) },
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = strengthLabel.second,
                                trackColor = DividerNavy,
                            )
                            Text(strengthLabel.first, style = MaterialTheme.typography.labelSmall, color = strengthLabel.second)
                        }
                    }

                    Spacer(Modifier.height(TaMapsSpacing.sm))
                    OutlinedTextField(
                        value = confirmPassphrase,
                        onValueChange = { confirmPassphrase = it },
                        label = { Text("Confirm Passphrase") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_confirm_input"),
                        colors = taTextFieldColors(),
                    )

                    Spacer(Modifier.height(TaMapsSpacing.md))
                    Text("Home Province / Territory", style = MaterialTheme.typography.labelLarge, color = TextWhite)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PakistanProvince.entries.filter { it != PakistanProvince.ALL }.forEach { prov ->
                            FilterChip(
                                selected = selectedProvince == prov,
                                onClick = { selectedProvince = prov },
                                label = { Text(prov.displayName, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = TextWhite,
                                    containerColor = DeepNavy,
                                    labelColor = TextSecondary,
                                ),
                            )
                        }
                    }

                    Spacer(Modifier.height(TaMapsSpacing.md))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { acceptedTerms = !acceptedTerms }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = acceptedTerms,
                            onCheckedChange = { acceptedTerms = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = GoldAccent,
                                checkmarkColor = DeepNavy,
                                uncheckedColor = TextSecondary,
                            ),
                            modifier = Modifier.testTag("register_terms_checkbox"),
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "I agree to the TA MAPS Terms of Service & Location Privacy Policy (Taha Ali Brothers).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "Read Terms & Privacy Policy",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonBlue,
                                modifier = Modifier
                                    .clickable { showTermsDialog = true }
                                    .padding(vertical = 4.dp),
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(errorMessage!!, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(Modifier.height(TaMapsSpacing.md))
                    if (isLoading) {
                        Box(Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        TaMapsPrimaryButton(
                            text = "Create Account with Google",
                            icon = Icons.Default.Public,
                            onClick = {
                                when {
                                    fullName.trim().length < 2 -> errorMessage = "Please enter your full name."
                                    passphrase.isNotEmpty() && passphrase != confirmPassphrase ->
                                        errorMessage = "Passphrases do not match."
                                    !acceptedTerms -> errorMessage = "Please accept the Terms & Privacy Policy."
                                    else -> {
                                        errorMessage = null
                                        isLoading = true
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isLoading = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isLoading = false
                                                errorMessage = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = { isLoading = false },
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_submit_button"),
                        )
                    }
                }

                Spacer(Modifier.height(TaMapsSpacing.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Already have an account?", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onNavigateToLogin) {
                        Text("Sign In", color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = MidnightBlue,
            titleContentColor = GoldAccent,
            textContentColor = TextSecondary,
            title = { Text("Terms & Privacy Policy") },
            text = {
                Text(
                    "TA MAPS by Taha Ali Brothers collects only the account and location records needed to display your GPS position, save places, and store optional location history. You can pause recording or delete your data anytime."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    acceptedTerms = true
                    showTermsDialog = false
                }) {
                    Text("Accept", color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
fun taTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonBlue,
    unfocusedBorderColor = DividerNavy,
    focusedLabelColor = NeonBlue,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    cursorColor = GoldAccent,
    focusedContainerColor = DeepNavy.copy(alpha = 0.6f),
    unfocusedContainerColor = DeepNavy.copy(alpha = 0.45f),
)
