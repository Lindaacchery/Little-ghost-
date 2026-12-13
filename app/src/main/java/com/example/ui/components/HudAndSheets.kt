package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DecorItemDef
import com.example.model.DecorSlot
import com.example.model.GameCatalog
import com.example.model.ShopProfile
import com.example.ui.theme.CocoaText
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.MintAccent
import com.example.ui.theme.StrawberryPink

@Composable
fun BoutiqueTopHud(
    profile: ShopProfile,
    onRenameClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val xpTarget = GameCatalog.xpRequiredForLevel(profile.storeLevel).coerceAtLeast(1L)
    val xpProgress = (profile.storeXp.toFloat() / xpTarget.toFloat()).coerceIn(0f, 1f)

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = StrawberryPink,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Lv.${profile.storeLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onRenameClick() }
                    ) {
                        Text(
                            text = profile.storeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Rename boutique",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        color = StrawberryPink,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ResourcePill(
                    icon = Icons.Rounded.MonetizationOn,
                    value = "${profile.coins}",
                    tint = HoneyGold,
                    modifier = Modifier.weight(1f)
                )
                ResourcePill(
                    icon = Icons.Rounded.Bolt,
                    value = "${profile.energy}/${ShopProfile.MAX_ENERGY}",
                    tint = MintAccent,
                    modifier = Modifier.weight(1f)
                )
                ResourcePill(
                    icon = Icons.Rounded.AutoAwesome,
                    value = "${profile.charmScore}★",
                    tint = StrawberryPink,
                    modifier = Modifier.weight(1f)
                )
                ResourcePill(
                    icon = Icons.Rounded.Diamond,
                    value = "${profile.gems}",
                    tint = LavenderAccent,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun ResourcePill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotCustomizeBottomSheet(
    slot: DecorSlot,
    profile: ShopProfile,
    onSelectOrBuyDecor: (DecorItemDef) -> Unit,
    onDismiss: () -> Unit
) {
    val slotItems = remember(slot) { GameCatalog.decorItems.filter { it.slot == slot } }
    val equippedId = when (slot) {
        DecorSlot.COUNTER -> profile.slotCounter
        DecorSlot.SHELF -> profile.slotShelf
        DecorSlot.SEATING -> profile.slotSeating
        DecorSlot.WINDOW -> profile.slotWindow
        DecorSlot.PLUSH -> profile.slotPlush
        DecorSlot.LIGHTING -> profile.slotLighting
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Customize ${slot.label}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Place cute furniture to boost your Charm ★ and customer tips!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                items(slotItems, key = { it.id }) { decor ->
                    val isUnlocked = profile.unlockedDecorIds.contains(decor.id)
                    val isEquipped = equippedId == decor.id

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isEquipped) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.background
                            }
                        ),
                        border = BorderStroke(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) StrawberryPink else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(decor.primaryColor.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                DecorFurnitureIcon(decor = decor, size = 44.dp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = decor.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CocoaText
                                )
                                Text(
                                    text = decor.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "+${decor.charmBonus}★ Charm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StrawberryPink
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            when {
                                isEquipped -> {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MintAccent.copy(alpha = 0.16f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MintAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Placed",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MintAccent
                                            )
                                        }
                                    }
                                }
                                isUnlocked -> {
                                    OutlinedButton(
                                        onClick = { onSelectOrBuyDecor(decor) },
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text("Equip")
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onSelectOrBuyDecor(decor) },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink)
                                    ) {
                                        Text("${decor.costCoins}c")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RenameStoreDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }
    val trimmed = nameInput.trim()
    val validLength = trimmed.length in 3..30

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Name Your Boutique",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                Text(
                    text = "Choose a sweet name (3–30 characters) for your storefront sign.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 30) nameInput = it },
                    singleLine = true,
                    label = { Text("Store Name") },
                    isError = !validLength,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(trimmed)
                    onDismiss()
                },
                enabled = validLength,
                colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink),
                modifier = Modifier.testTag("confirm_rename_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
