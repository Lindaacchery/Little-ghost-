package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BoardToken
import com.example.model.GameCatalog
import com.example.model.ItemChain
import com.example.model.ShopProfile
import com.example.model.StoreOrder
import com.example.ui.components.CraftItemIcon
import com.example.ui.theme.CocoaText
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintAccent
import com.example.ui.theme.StrawberryPink

@Composable
fun MergeWorkshopScreen(
    profile: ShopProfile,
    activeOrders: List<StoreOrder>,
    selectedIndex: Int?,
    lastMergedIndex: Int?,
    onTapGenerator: (ItemChain) -> Unit,
    onTapCell: (Int) -> Unit,
    onServeOrder: (StoreOrder) -> Unit,
    onRecycleSelected: () -> Unit,
    onSnackEnergy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedTokens = remember(profile.boardCells) {
        profile.boardCells.map { BoardToken.parse(it) }
    }
    val selectedToken = selectedIndex?.let { parsedTokens.getOrNull(it) }
    val activeOrderTargets = remember(activeOrders) {
        activeOrders.map { ItemChain.fromId(it.itemChain) to it.itemTier.toInt() }.toSet()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        // Active Orders Strip (Quick Serve right from the Craft tab!)
        if (activeOrders.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                items(activeOrders, key = { it.id }) { order ->
                    val chain = ItemChain.fromId(order.itemChain)
                    val tier = order.itemTier.toInt()
                    val isReady = parsedTokens.any { it != null && it.chain == chain && it.tier == tier }
                    val itemDef = GameCatalog.getCraftItem(chain, tier)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isReady) Color(0xFFE7FFF3) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isReady) 2.dp else 1.dp,
                            color = if (isReady) MintAccent else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = isReady) { onServeOrder(order) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            CraftItemIcon(chain = chain, tier = tier, size = 32.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${order.customerName}: ${itemDef.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CocoaText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isReady) "Tap to Serve (+${order.rewardCoins}c)" else "Tier $tier needed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isReady) MintAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 3 Cute Craft Generators
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
        ) {
            GeneratorButton(
                chain = ItemChain.PATISSERIE,
                icon = Icons.Rounded.Storefront,
                energyAvailable = profile.energy > 0L,
                onClick = { onTapGenerator(ItemChain.PATISSERIE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gen_patisserie")
            )
            GeneratorButton(
                chain = ItemChain.TEA,
                icon = Icons.Rounded.LocalCafe,
                energyAvailable = profile.energy > 0L,
                onClick = { onTapGenerator(ItemChain.TEA) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gen_tea")
            )
            GeneratorButton(
                chain = ItemChain.GIFT,
                icon = Icons.Rounded.CardGiftcard,
                energyAvailable = profile.energy > 0L,
                onClick = { onTapGenerator(ItemChain.GIFT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gen_gift")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5 x 6 Pastel Merge Board
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(10.dp)
            ) {
                for (row in 0 until 6) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (col in 0 until 5) {
                            val idx = row * 5 + col
                            val token = parsedTokens[idx]
                            val isSelected = selectedIndex == idx
                            val isPairHint = selectedToken != null &&
                                selectedIndex != idx &&
                                token != null &&
                                token.chain == selectedToken.chain &&
                                token.tier == selectedToken.tier &&
                                token.tier < BoardToken.MAX_TIER
                            val isJustMerged = lastMergedIndex == idx
                            val matchesOrder = token != null && activeOrderTargets.contains(token.chain to token.tier)

                            MergeBoardCell(
                                token = token,
                                isSelected = isSelected,
                                isPairHint = isPairHint,
                                isJustMerged = isJustMerged,
                                matchesOrder = matchesOrder,
                                onClick = { onTapCell(idx) },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("board_cell_$idx")
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selected Item Inspector + Energy Snack Break Bar
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (selectedToken != null) {
                    val def = GameCatalog.getCraftItem(selectedToken.chain, selectedToken.tier)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        CraftItemIcon(chain = selectedToken.chain, tier = selectedToken.tier, size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${def.name} (Tier ${selectedToken.tier}/5)",
                                style = MaterialTheme.typography.titleSmall,
                                color = CocoaText
                            )
                            Text(
                                text = if (selectedToken.tier < 5) {
                                    "Tap another matching item to merge!"
                                } else {
                                    "Max Tier! Ready for royal orders."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onRecycleSelected,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("recycle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Recycle item",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+${selectedToken.tier * 4}c")
                    }
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tap an Oven, Kettle, or Basket above!",
                            style = MaterialTheme.typography.titleSmall,
                            color = CocoaText
                        )
                        Text(
                            text = "Match two identical items to level them up.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onSnackEnergy,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("snack_energy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Coffee,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+15⚡")
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneratorButton(
    chain: ItemChain,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    energyAvailable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = chain.bgTint,
        border = BorderStroke(1.5.dp, chain.accentColor.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(chain.accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = chain.generatorName,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = chain.generatorName,
                style = MaterialTheme.typography.labelMedium,
                color = CocoaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = if (energyAvailable) MintAccent else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "-1 Energy",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (energyAvailable) CocoaText else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun MergeBoardCell(
    token: BoardToken?,
    isSelected: Boolean,
    isPairHint: Boolean,
    isJustMerged: Boolean,
    matchesOrder: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isJustMerged -> 1.16f
            isSelected -> 1.07f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cellScale"
    )

    val bgColor = when {
        token == null -> Color(0xFFFFF5F8)
        isSelected -> token.chain.accentColor.copy(alpha = 0.24f)
        isPairHint -> HoneyGold.copy(alpha = 0.25f)
        else -> token.chain.bgTint
    }

    val borderStroke = when {
        isSelected -> BorderStroke(2.5.dp, StrawberryPink)
        isPairHint -> BorderStroke(2.dp, HoneyGold)
        matchesOrder -> BorderStroke(2.dp, MintAccent)
        else -> BorderStroke(1.dp, Color(0xFFF3DCE4))
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = borderStroke,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (token != null) {
                CraftItemIcon(
                    chain = token.chain,
                    tier = token.tier,
                    size = 40.dp
                )
                // Tier pill badge in bottom-right
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp)
                ) {
                    Text(
                        text = "${token.tier}",
                        style = MaterialTheme.typography.labelSmall,
                        color = token.chain.accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                // Ready star in top-right if needed for active customer order
                if (matchesOrder) {
                    Surface(
                        shape = CircleShape,
                        color = MintAccent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Order match",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
