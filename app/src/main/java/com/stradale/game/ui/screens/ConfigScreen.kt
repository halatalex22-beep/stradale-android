package com.stradale.game.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stradale.game.BuildConfig
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import com.stradale.game.ui.theme.StradaleColors
import com.stradale.game.util.CurrencyFormatter
import com.stradale.game.util.UpdateCheckResult

@Composable
fun ConfigScreen(
    gameState: GameState,
    isCheckingUpdate: Boolean,
    updateResult: UpdateCheckResult?,
    isDownloadingUpdate: Boolean,
    downloadProgress: Float,
    hasDownloadedApk: Boolean,
    onUpdateStoreName: (String) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    onRedeemCode: (String) -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadAndInstallUpdate: (String) -> Unit,
    onInstallDownloadedApk: () -> Unit,
    onGenerateBackupKey: () -> String,
    onRestoreBackupKey: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    var showRenameDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var backupKeyInput by remember { mutableStateOf("") }

    val level = StradaleEngine.calculatePlayerLevel(gameState.totalSales)
    val rank = StradaleEngine.playerRank(gameState)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Perfil da Loja (toque para editar perfil, foto, gênero ou Google)
        item {
            val isVerified = !gameState.googleEmail.isNullOrBlank()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onReplayOnboarding),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = StradaleColors.DeepEmerald),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.stradale.game.ui.components.PlayerAvatar(
                        gender = gameState.playerGender,
                        customPhotoPath = gameState.customPhotoPath,
                        isVerified = isVerified,
                        size = 54.dp,
                        borderColor = StradaleColors.LimeNeon
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isVerified) "CONTA VERIFICADA" else "PERFIL DA CONCESSIONÁRIA",
                            style = MaterialTheme.typography.labelSmall,
                            color = StradaleColors.LimeNeon
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = gameState.playerStoreName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                com.stradale.game.ui.components.GreenVerifiedBadge(size = 18.dp)
                            }
                        }
                        Text(
                            text = "${gameState.playerGender.label} · Nível $level · Ranking #$rank",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        IconButton(onClick = onReplayOnboarding, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar perfil", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // 2. Atualizações do App (100% dentro do app!)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE4EAE7))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(Icons.Rounded.SystemUpdate, StradaleColors.RacingGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Atualizações do App",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.TextPrimary
                            )
                            Text(
                                text = "Versão instalada: v${BuildConfig.VERSION_NAME}",
                                fontSize = 12.sp,
                                color = StradaleColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (updateResult) {
                        is UpdateCheckResult.UpdateAvailable -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.dp, StradaleColors.MintAccent)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Nova versão v${updateResult.latestVersion} disponível!",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        color = StradaleColors.DeepEmerald
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (isDownloadingUpdate) {
                                        val pct = (downloadProgress * 100).toInt()
                                        Text(
                                            text = "Baixando atualização dentro do app... $pct%",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StradaleColors.RacingGreen
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(Color(0xFFD1FAE5))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(downloadProgress.coerceAtLeast(0.04f))
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(StradaleColors.RacingGreen)
                                            )
                                        }
                                    } else if (hasDownloadedApk) {
                                        Button(
                                            onClick = onInstallDownloadedApk,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StradaleColors.DeepEmerald,
                                                contentColor = StradaleColors.LimeNeon
                                            )
                                        ) {
                                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Instalar atualização pronta", fontWeight = FontWeight.ExtraBold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onDownloadAndInstallUpdate(updateResult.downloadUrl) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StradaleColors.DeepEmerald,
                                                contentColor = StradaleColors.LimeNeon
                                            )
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Baixar e instalar aqui", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                        is UpdateCheckResult.UpToDate -> {
                            Text(
                                text = "✓ Você já está na versão mais recente (v${updateResult.currentVersion}).",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StradaleColors.AcceptGreen
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        is UpdateCheckResult.Error -> {
                            Text(
                                text = updateResult.message,
                                fontSize = 12.sp,
                                color = StradaleColors.RejectRed
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        null -> Unit
                    }

                    if (updateResult !is UpdateCheckResult.UpdateAvailable) {
                        Button(
                            onClick = onCheckUpdate,
                            enabled = !isCheckingUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verificando no GitHub...", fontWeight = FontWeight.Bold)
                            } else {
                                Text("Verificar atualização", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Chave de Backup (Stradale Key) — Nunca perder dados!
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE4EAE7))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(Icons.Rounded.Key, Color(0xFFB45309))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Chave de Backup (Stradale Key)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = StradaleColors.TextPrimary
                            )
                            Text(
                                text = "Salve sua chave para nunca perder carros, caixa e progresso",
                                fontSize = 11.5.sp,
                                color = StradaleColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val key = onGenerateBackupKey()
                            clipboard.setText(AnnotatedString(key))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StradaleColors.DeepEmerald,
                            contentColor = StradaleColors.LimeNeon
                        )
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gerar e copiar minha Chave", fontWeight = FontWeight.ExtraBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = StradaleColors.Divider)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Restaurar progresso com uma chave salva:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StradaleColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = backupKeyInput,
                        onValueChange = { backupKeyInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cole aqui sua STRADALE-KEY-1:...", fontSize = 12.sp) },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StradaleColors.RacingGreen,
                            unfocusedBorderColor = StradaleColors.Divider
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onRestoreBackupKey(backupKeyInput)
                            backupKeyInput = ""
                        },
                        enabled = backupKeyInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StradaleColors.RacingGreen)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restaurar dados pela Chave", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Resgatar Códigos Promocionais
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE4EAE7))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = StradaleColors.RacingGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Resgatar código",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = StradaleColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Digite um código promocional para ganhar caixa, Pistões ou boosts grátis.",
                        fontSize = 12.sp,
                        color = StradaleColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.uppercase() },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Ex: STRADALE2026", fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StradaleColors.RacingGreen,
                                unfocusedBorderColor = StradaleColors.Divider
                            )
                        )
                        Button(
                            onClick = {
                                onRedeemCode(codeInput)
                                codeInput = ""
                            },
                            modifier = Modifier.height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StradaleColors.RacingGreen)
                        ) {
                            Text("Resgatar", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (gameState.redeemedCodes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Resgatados: ${gameState.redeemedCodes.joinToString(", ")}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StradaleColors.AcceptGreen
                        )
                    }
                }
            }
        }

        // 5. Preferências & Ajuda
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE4EAE7))
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Rounded.VolumeUp, StradaleColors.RacingGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Efeitos Sonoros", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StradaleColors.TextPrimary)
                            Text("Sons de venda, motor, leilão, banco e chat", fontSize = 11.5.sp, color = StradaleColors.TextSecondary)
                        }
                        Switch(
                            checked = gameState.soundEnabled,
                            onCheckedChange = onToggleSound,
                            colors = SwitchDefaults.colors(checkedTrackColor = StradaleColors.RacingGreen)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = StradaleColors.Divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Rounded.Vibration, StradaleColors.RacingGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vibração tátil (Haptics)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StradaleColors.TextPrimary)
                            Text("Feedback ao arrastar cards e fechar vendas", fontSize = 11.5.sp, color = StradaleColors.TextSecondary)
                        }
                        Switch(
                            checked = gameState.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            colors = SwitchDefaults.colors(checkedTrackColor = StradaleColors.RacingGreen)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = StradaleColors.Divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onReplayOnboarding)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.AutoMirrored.Rounded.HelpOutline, Color(0xFF1D4ED8))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Como jogar", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StradaleColors.TextPrimary)
                            Text("Rever tela de boas-vindas e regras iniciais", fontSize = 11.5.sp, color = StradaleColors.TextSecondary)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = StradaleColors.TextSecondary)
                    }
                }
            }
        }

        // 6. Estatísticas & Sobre
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE4EAE7))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(Icons.Rounded.Info, StradaleColors.TextSecondary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Stradale Mobile", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = StradaleColors.TextPrimary)
                            Text("Versão ${BuildConfig.VERSION_NAME} · Kotlin + Jetpack Compose", fontSize = 12.sp, color = StradaleColors.TextSecondary)
                        }
                    }
                    HorizontalDivider(color = StradaleColors.Divider)
                    SummaryInfoRow("Receita acumulada", CurrencyFormatter.formatCompactBrl(gameState.totalRevenue))
                    SummaryInfoRow("Carros na garagem", "${gameState.ownedCars.size} veículos")
                    SummaryInfoRow("IPVA Pago / Super Lucro", "${gameState.ipvaCount}× / ${gameState.superLucroCount}×")
                    SummaryInfoRow("Salvamento", "Local automático + Chave de Backup")
                }
            }
        }

        // 7. Reiniciar Progresso
        item {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, StradaleColors.RejectRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = StradaleColors.RejectRed
                )
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reiniciar progresso da loja", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showRenameDialog) {
        var nameInput by remember { mutableStateOf(gameState.playerStoreName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Nome da sua loja") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text("Nome exibido no Header e Ranking") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateStoreName(nameInput)
                    showRenameDialog = false
                }) {
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reiniciar jogo?") },
            text = { Text("Seu caixa, carros, funcionários e vendas voltarão ao pacote inicial (R$ 125 mil + 6 carros).") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                }) {
                    Text("Reiniciar", color = StradaleColors.RejectRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun SummaryInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.5.sp, color = StradaleColors.TextSecondary)
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = StradaleColors.TextPrimary)
    }
}
