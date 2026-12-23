package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChamakRepository
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.ui.ChamakViewModel
import com.example.ui.CreatorMilestone
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SaffronCoral
import com.example.ui.theme.WarmWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    viewModel: ChamakViewModel,
    profile: UserProfile?,
    milestones: List<CreatorMilestone>,
    transactions: List<WalletTransaction>,
    modifier: Modifier = Modifier
) {
    var showWithdrawDialog by remember { mutableStateOf(false) }
    val balanceCoins = profile?.coinsBalance ?: 0
    val lifetimeCoins = profile?.lifetimeCoinsEarned ?: 0
    val checkedInToday = profile?.lastCheckInDate == ChamakRepository.todayKey()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Creator Wallet",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Track your Chamak Coins & rewards (100 Coins = ₹10)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero Balance Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, MarigoldGold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_banner),
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xD90E0D14),
                                        Color(0x991E172B)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimated Value",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmWhite.copy(alpha = 0.8f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MintEmerald.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "$balanceCoins Coins",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MintEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "₹${ChamakRepository.formatRupees(balanceCoins)}",
                            style = MaterialTheme.typography.displayLarge,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Lifetime Earned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "₹${ChamakRepository.formatRupees(lifetimeCoins)} ($lifetimeCoins coins)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarmWhite
                                )
                            }
                            Button(
                                onClick = { showWithdrawDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MarigoldGold,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier.testTag("wallet_redeem_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Redeem", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Payout threshold progress
                        val progress = (balanceCoins / 500f).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MintEmerald,
                                trackColor = Color.White.copy(alpha = 0.16f)
                            )
                            Text(
                                text = if (balanceCoins >= 500) "Ready to submit redemption request!"
                                else "${500 - balanceCoins} more coins to unlock ₹50 payout threshold",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmWhite.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }

            // Local demo transparency notice
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Local preview wallet: Coins and withdrawal requests are tracked on this device. Real bank payouts require a live server.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Daily Check-in Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SaffronCoral.copy(alpha = 0.2f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarToday,
                                        contentDescription = null,
                                        tint = SaffronCoral,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Daily Check-in",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmWhite
                                )
                                Text(
                                    text = if (checkedInToday) "Claimed today • Come back tomorrow"
                                    else "Earn +30 coins every day",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.claimDailyCheckIn() },
                            enabled = !checkedInToday,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronCoral),
                            modifier = Modifier.testTag("daily_checkin_button")
                        ) {
                            Text(if (checkedInToday) "Done" else "Claim +30")
                        }
                    }
                }
            }

            // Milestones Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stars,
                        contentDescription = null,
                        tint = MarigoldGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Creator Milestones",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmWhite
                    )
                }
            }

            items(milestones, key = { it.key }) { milestone ->
                MilestoneCard(
                    milestone = milestone,
                    onClaim = { viewModel.claimMilestone(milestone) }
                )
            }

            // Transactions Header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Earnings History",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite
                )
            }

            if (transactions.isEmpty()) {
                item {
                    Text(
                        text = "No transactions yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    TransactionRow(tx = tx)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            maxCoins = balanceCoins,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { coins, upi ->
                viewModel.requestWithdraw(coins, upi) { ok ->
                    if (ok) showWithdrawDialog = false
                }
            }
        )
    }
}

@Composable
private fun MilestoneCard(
    milestone: CreatorMilestone,
    onClaim: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (milestone.isClaimed) Icons.Filled.CheckCircle else Icons.Filled.MonetizationOn,
                contentDescription = null,
                tint = when {
                    milestone.isClaimed -> MintEmerald
                    milestone.isUnlocked -> MarigoldGold
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmWhite
                )
                Text(
                    text = milestone.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            when {
                milestone.isClaimed -> {
                    Text(
                        text = "Claimed",
                        style = MaterialTheme.typography.labelMedium,
                        color = MintEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
                milestone.isUnlocked -> {
                    Button(
                        onClick = onClaim,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintEmerald,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier.testTag("claim_milestone_${milestone.key}")
                    ) {
                        Text("+${milestone.rewardCoins}", fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Text(
                        text = "+${milestone.rewardCoins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: WalletTransaction) {
    val isPositive = tx.coinsDelta >= 0
    val accent = if (isPositive) MintEmerald else SaffronCoral

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPositive) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tx.subtitle} • ${SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(Date(tx.createdAt))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isPositive) "+" else ""}${tx.coinsDelta} coins",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${tx.rupeesDisplay} • ${tx.status}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WithdrawDialog(
    maxCoins: Int,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var coinsText by remember { mutableStateOf(maxCoins.coerceAtLeast(500).toString()) }
    var destination by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Redeem Coins (Demo)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Minimum 500 coins (₹50.00). Requests are stored locally for demonstration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = coinsText,
                    onValueChange = { coinsText = it.filter(Char::isDigit) },
                    label = { Text("Coins to redeem") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("UPI ID or Account Label") },
                    placeholder = { Text("name@upi") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val coins = coinsText.toIntOrNull() ?: 0
                    onSubmit(coins, destination)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MarigoldGold,
                    contentColor = ObsidianBg
                )
            ) {
                Text("Submit Request", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
