package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoardToken
import com.example.model.CustomerSpecies
import com.example.model.DecorSlot
import com.example.model.GameCatalog
import com.example.model.ItemChain
import com.example.model.ShopProfile
import com.example.model.StoreOrder
import com.example.model.StoreThemeDef
import com.example.ui.components.CraftItemIcon
import com.example.ui.components.CustomerAvatar
import com.example.ui.components.DecorFurnitureIcon
import com.example.ui.theme.CocoaText
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintAccent
import com.example.ui.theme.StrawberryPink

@Composable
fun StoreFloorScreen(
    profile: ShopProfile,
    activeOrders: List<StoreOrder>,
    onSlotClick: (DecorSlot) -> Unit,
    onServeOrder: (StoreOrder) -> Unit,
    onDismissOrder: (StoreOrder) -> Unit,
    onInviteCustomer: () -> Unit,
    onGoToCraft: () -> Unit,
    onGoToCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = remember(profile.themeId) { GameCatalog.getTheme(profile.themeId) }
    val boardTokens = remember(profile.boardCells) {
        profile.boardCells.mapNotNull { BoardToken.parse(it) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        item {
            BoutiqueDioramaCard(
                profile = profile,
                theme = theme,
                onSlotClick = onSlotClick,
                onGoToCustomize = onGoToCustomize
            )
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Customer Counter",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${profile.ordersCompleted} happy guests served",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onInviteCustomer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("invite_customer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Invite")
                }
            }
        }

        if (activeOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = StrawberryPink,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No guests at the counter yet!",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onInviteCustomer,
                            colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text("Ring Shop Bell")
                        }
                    }
                }
            }
        } else {
            items(activeOrders, key = { it.id }) { order ->
                val chain = ItemChain.fromId(order.itemChain)
                val tier = order.itemTier.toInt()
                val canServe = boardTokens.any { it.chain == chain && it.tier == tier }

                CustomerOrderCard(
                    order = order,
                    chain = chain,
                    tier = tier,
                    canServe = canServe,
                    onServe = { onServeOrder(order) },
                    onDismiss = { onDismissOrder(order) },
                    onCraft = onGoToCraft
                )
            }
        }
    }
}

@Composable
private fun BoutiqueDioramaCard(
    profile: ShopProfile,
    theme: StoreThemeDef,
    onSlotClick: (DecorSlot) -> Unit,
    onGoToCustomize: () -> Unit
) {
    val counterDecor = remember(profile.slotCounter) { GameCatalog.getDecor(profile.slotCounter) }
    val shelfDecor = remember(profile.slotShelf) { GameCatalog.getDecor(profile.slotShelf) }
    val seatingDecor = remember(profile.slotSeating) { GameCatalog.getDecor(profile.slotSeating) }
    val windowDecor = remember(profile.slotWindow) { GameCatalog.getDecor(profile.slotWindow) }
    val plushDecor = remember(profile.slotPlush) { GameCatalog.getDecor(profile.slotPlush) }
    val lightingDecor = remember(profile.slotLighting) { GameCatalog.getDecor(profile.slotLighting) }

    Card(
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(2.dp, Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .widthIn(max = 620.dp)
            .fillMaxWidth()
    ) {
        Column {
            // Scalloped Awning + Store Sign
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stripes = 10
                    val stripeW = size.width / stripes
                    for (i in 0 until stripes) {
                        val col = if (i % 2 == 0) theme.awningPrimary else theme.awningSecondary
                        drawRect(
                            color = col,
                            topLeft = Offset(i * stripeW, 0f),
                            size = Size(stripeW + 1f, size.height * 0.78f)
                        )
                        drawCircle(
                            color = col,
                            radius = stripeW / 2f,
                            center = Offset(i * stripeW + stripeW / 2f, size.height * 0.78f)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 3.dp,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = profile.storeName,
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.trimColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }

            // Boutique Wall & Interactive 6-Slot Floor
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(theme.wallTop, theme.wallBottom)
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Top Row: Lighting, Storefront Window, Display Shelf
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DioramaSlotTile(
                            slot = DecorSlot.LIGHTING,
                            decor = lightingDecor,
                            trimColor = theme.trimColor,
                            onClick = { onSlotClick(DecorSlot.LIGHTING) },
                            modifier = Modifier.weight(1f)
                        )
                        DioramaSlotTile(
                            slot = DecorSlot.WINDOW,
                            decor = windowDecor,
                            trimColor = theme.trimColor,
                            onClick = { onSlotClick(DecorSlot.WINDOW) },
                            modifier = Modifier.weight(1f)
                        )
                        DioramaSlotTile(
                            slot = DecorSlot.SHELF,
                            decor = shelfDecor,
                            trimColor = theme.trimColor,
                            onClick = { onSlotClick(DecorSlot.SHELF) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Active Helpers Standing Behind the Boutique Floor!
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = theme.floorLight.copy(alpha = 0.92f),
                        border = BorderStroke(1.5.dp, theme.floorAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            HelperFloorBadge(
                                imageRes = R.drawable.img_helper_mochi,
                                name = "Mochi",
                                level = profile.mochiLevel,
                                accent = StrawberryPink
                            )
                            if (profile.matchaLevel > 0L) {
                                HelperFloorBadge(
                                    imageRes = R.drawable.img_helper_matcha,
                                    name = "Matcha",
                                    level = profile.matchaLevel,
                                    accent = MintAccent
                                )
                            }
                            if (profile.berryLevel > 0L) {
                                HelperFloorBadge(
                                    imageRes = R.drawable.img_helper_berry,
                                    name = "Berry",
                                    level = profile.berryLevel,
                                    accent = Color(0xFF7D5FD3)
                                )
                            }
                        }
                    }

                    // Bottom Row: Plush Corner, Counter, Cafe Seating
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DioramaSlotTile(
                            slot = DecorSlot.PLUSH,
                            decor = plushDecor,
                            trimColor = theme.trimColor,
                            onClick = { onSlotClick(DecorSlot.PLUSH) },
                            modifier = Modifier.weight(1f)
                        )
                        DioramaSlotTile(
                            slot = DecorSlot.COUNTER,
                            decor = counterDecor,
                            trimColor = theme.trimColor,
                            onClick = { onSlotClick(DecorSlot.COUNTER) },
                            modifier = Modifier.weight(1f)
                        )
                        DioramaSlotTile(
                            slot = DecorSlot.SEATING,
                            decor = seatingDecor,
                            trimColor = theme.trimColor,
                            onClick = { onSlotClick(DecorSlot.SEATING) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = theme.trimColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Tap any zone to customize",
                                style = MaterialTheme.typography.labelSmall,
                                color = CocoaText
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onGoToCustomize() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = theme.trimColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = theme.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CocoaText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DioramaSlotTile(
    slot: DecorSlot,
    decor: com.example.model.DecorItemDef,
    trimColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.88f),
        border = BorderStroke(1.2.dp, trimColor.copy(alpha = 0.28f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("slot_${slot.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            DecorFurnitureIcon(decor = decor, size = 40.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = decor.name,
                style = MaterialTheme.typography.labelSmall,
                color = CocoaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = slot.label,
                style = MaterialTheme.typography.bodySmall,
                color = trimColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HelperFloorBadge(
    imageRes: Int,
    name: String,
    level: Long,
    accent: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "$name helper",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(2.dp, accent, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = CocoaText
            )
            Text(
                text = "Lv.$level",
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: StoreOrder,
    chain: ItemChain,
    tier: Int,
    canServe: Boolean,
    onServe: () -> Unit,
    onDismiss: () -> Unit,
    onCraft: () -> Unit
) {
    val species = CustomerSpecies.fromId(order.customerSpecies)
    val itemDef = GameCatalog.getCraftItem(chain, tier)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (canServe) Color(0xFFF3FFF9) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (canServe) 2.dp else 1.2.dp,
            color = if (canServe) MintAccent else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(chain.bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    CustomerAvatar(species = species, size = 46.dp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = order.customerName,
                    style = MaterialTheme.typography.labelSmall,
                    color = CocoaText
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(chain.bgTint),
                        contentAlignment = Alignment.Center
                    ) {
                        CraftItemIcon(chain = chain, tier = tier, size = 34.dp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = itemDef.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tier $tier • ${chain.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = chain.accentColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HoneyGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "+${order.rewardCoins} coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = CocoaText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StrawberryPink.copy(alpha = 0.14f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = StrawberryPink,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "+${order.rewardXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = CocoaText
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (canServe) {
                    Button(
                        onClick = onServe,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("serve_order_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Serve")
                    }
                } else {
                    OutlinedButton(
                        onClick = onCraft,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("craft_order_button")
                    ) {
                        Text("Craft")
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Skip customer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
