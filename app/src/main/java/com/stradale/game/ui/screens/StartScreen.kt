package com.stradale.game.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.R
import com.stradale.game.model.BodyType
import com.stradale.game.model.GameState
import com.stradale.game.model.PlayerGender
import com.stradale.game.ui.components.CarIllustration
import com.stradale.game.ui.components.GreenVerifiedBadge
import com.stradale.game.ui.components.PlayerAvatar
import com.stradale.game.ui.theme.StradaleColors

@Composable
fun StartScreen(
    gameState: GameState,
    isSigningInWithGoogle: Boolean,
    onSelectGender: (PlayerGender) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onCompleteStart: (storeName: String) -> Unit
) {
    val context = LocalContext.current
    var storeName by remember(gameState.playerStoreName) { mutableStateOf(gameState.playerStoreName) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    val isGoogleConnected = !gameState.googleEmail.isNullOrBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF021E17), StradaleColors.DeepEmerald, Color(0xFF063D2F))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand Header
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = StradaleColors.LimeNeon.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StradaleColors.LimeNeon.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "STRADALE · CONCESSIONÁRIA MOBILE",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    color = StradaleColors.LimeNeon,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Configure sua loja",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Text(
                text = "Personalize seu perfil, nome da loja e conecte sua conta",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Studio Car Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                    CarIllustration(
                        modelId = "koenigsegg_jesko_attack",
                        bodyType = BodyType.HIPERCARRO,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Profile Card: Avatar Preview + Male/Female Switch + Pick Gallery Photo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PlayerAvatar(
                        gender = gameState.playerGender,
                        customPhotoPath = gameState.customPhotoPath,
                        isVerified = isGoogleConnected,
                        size = 80.dp,
                        borderColor = StradaleColors.LimeNeon
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isGoogleConnected) gameState.playerName else "Seu Perfil (${gameState.playerGender.label})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        if (isGoogleConnected) {
                            Spacer(modifier = Modifier.width(5.dp))
                            GreenVerifiedBadge(size = 17.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Male / Female Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GenderOptionCard(
                            modifier = Modifier.weight(1f),
                            label = "Homem",
                            drawableRes = R.drawable.avatar_male,
                            selected = gameState.playerGender == PlayerGender.MALE && gameState.customPhotoPath == null,
                            onClick = {
                                onClearPhoto()
                                onSelectGender(PlayerGender.MALE)
                            }
                        )
                        GenderOptionCard(
                            modifier = Modifier.weight(1f),
                            label = "Mulher",
                            drawableRes = R.drawable.avatar_female,
                            selected = gameState.playerGender == PlayerGender.FEMALE && gameState.customPhotoPath == null,
                            onClick = {
                                onClearPhoto()
                                onSelectGender(PlayerGender.FEMALE)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Pick Own Photo from Phone Gallery
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StradaleColors.MintAccent.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StradaleColors.MintAccent)
                    ) {
                        Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (gameState.customPhotoPath != null) "Trocar minha foto" else "Usar minha foto da galeria",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Store Name Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = StradaleColors.RacingGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nome da sua loja", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = StradaleColors.TextPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it.take(28) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Ex: Garagem Paulista Motors") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StradaleColors.RacingGreen,
                            unfocusedBorderColor = StradaleColors.Divider
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Connect Google Account Button (+R$ 100 mil + Verified Badge)
                    if (isGoogleConnected) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, StradaleColors.MintAccent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GreenVerifiedBadge(size = 20.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Conta Google conectada",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = StradaleColors.DeepEmerald
                                    )
                                    Text(
                                        text = gameState.googleEmail ?: "",
                                        fontSize = 11.5.sp,
                                        color = StradaleColors.TextSecondary
                                    )
                                }
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StradaleColors.AcceptGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                val activity = context as? Activity
                                if (activity != null && !isSigningInWithGoogle) {
                                    onGoogleSignIn(activity)
                                }
                            },
                            enabled = !isSigningInWithGoogle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, StradaleColors.Divider),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFF8FAFC),
                                contentColor = StradaleColors.TextPrimary
                            )
                        ) {
                            if (isSigningInWithGoogle) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = StradaleColors.RacingGreen
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Conectando ao Google...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_google_logo),
                                    contentDescription = "Google",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Conectar ao Google (+R$ 100 mil)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Enter Store CTA
            Button(
                onClick = { onCompleteStart(storeName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StradaleColors.LimeNeon,
                    contentColor = StradaleColors.DeepEmerald
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("Entrar na minha loja", fontWeight = FontWeight.Black, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GenderOptionCard(
    modifier: Modifier = Modifier,
    label: String,
    drawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) StradaleColors.LimeNeon.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) StradaleColors.LimeNeon else Color.White.copy(alpha = 0.16f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (selected) StradaleColors.LimeNeon else Color.White
            )
        }
    }
}
