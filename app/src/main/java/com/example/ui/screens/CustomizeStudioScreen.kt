package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DecorItemDef
import com.example.model.DecorSlot
import com.example.model.GameCatalog
import com.example.model.ShopProfile
import com.example.model.StoreThemeDef
import com.example.ui.components.DecorFurnitureIcon
import com.example.ui.theme.CocoaText
import com.example.ui.theme.MintAccent
import com.example.ui.theme.StrawberryPink

@Composable
fun CustomizeStudioScreen(
    profile: ShopProfile,
    onSelectTheme: (StoreThemeDef) -> Unit,
    onSelectDecor: (DecorItemDef) -> Unit,
    onRenameClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSlotFilter by remember { mutableStateOf<DecorSlot?>(null) }

    val filteredDecor = remember(selectedSlotFilter) {
        if (selectedSlotFilter == null) GameCatalog.decorItems
        else GameCatalog.decorItems.filter { it.slot == selectedSlotFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        // Store Sign Customization Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Boutique Sign",
                            style = MaterialTheme.typography.labelMedium,
                            color = StrawberryPink
                        )
                        Text(
                            text = profile.storeName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = CocoaText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onRenameClick,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("rename_store_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rename")
                    }
                }
            }
        }

        // Atmosphere Themes Carousel
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Atmosphere Themes",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(GameCatalog.themes, key = { it.id }) { theme ->
                        val isUnlocked = profile.unlockedThemes.contains(theme.id)
                        val isEquipped = profile.themeId == theme.id

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = theme.wallTop),
                            border = BorderStroke(
                                width = if (isEquipped) 2.5.dp else 1.2.dp,
                                color = if (isEquipped) theme.trimColor else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .width(200.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onSelectTheme(theme) }
                                .testTag("theme_${theme.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(theme.awningPrimary)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(theme.floorAccent)
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (isEquipped) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Equipped",
                                            tint = theme.trimColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else if (!isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Locked",
                                            tint = CocoaText.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = theme.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CocoaText
                                )
                                Text(
                                    text = theme.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CocoaText.copy(alpha = 0.78f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.88f)
                                ) {
                                    Text(
                                        text = when {
                                            isEquipped -> "Equipped"
                                            isUnlocked -> "Tap to Equip"
                                            else -> "Unlock ${theme.costCoins}c"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = theme.trimColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Furniture & Decor Catalog Filter Chips
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Furniture & Decor Catalog",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSlotFilter == null,
                            onClick = { selectedSlotFilter = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StrawberryPink,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(DecorSlot.entries, key = { it.id }) { slot ->
                        FilterChip(
                            selected = selectedSlotFilter == slot,
                            onClick = { selectedSlotFilter = slot },
                            label = { Text(slot.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StrawberryPink,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        items(filteredDecor, key = { it.id }) { decor ->
            val equippedId = when (decor.slot) {
                DecorSlot.COUNTER -> profile.slotCounter
                DecorSlot.SHELF -> profile.slotShelf
                DecorSlot.SEATING -> profile.slotSeating
                DecorSlot.WINDOW -> profile.slotWindow
                DecorSlot.PLUSH -> profile.slotPlush
                DecorSlot.LIGHTING -> profile.slotLighting
            }
            val isEquipped = equippedId == decor.id
            val isUnlocked = profile.unlockedDecorIds.contains(decor.id)

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isEquipped) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    width = if (isEquipped) 2.dp else 1.dp,
                    color = if (isEquipped) StrawberryPink else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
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
                            text = "${decor.slot.label} • ${decor.description}",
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
                                Text(
                                    text = "Placed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MintAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        isUnlocked -> {
                            OutlinedButton(
                                onClick = { onSelectDecor(decor) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Equip")
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onSelectDecor(decor) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("buy_decor_${decor.id}")
                            ) {
                                Text("Buy ${decor.costCoins}c")
                            }
                        }
                    }
                }
            }
        }
    }
}
