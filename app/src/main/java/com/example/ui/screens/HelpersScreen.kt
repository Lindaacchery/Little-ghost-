package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameCatalog
import com.example.model.HelperDef
import com.example.model.ShopProfile
import com.example.ui.theme.CocoaText

@Composable
fun HelpersScreen(
    profile: ShopProfile,
    onHireOrUpgrade: (String) -> Unit,
    onEquipAccessory: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Boutique Helpers",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Hire adorable animal staff, promote their skills, and customize their accessories!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(GameCatalog.helpers, key = { it.id }) { helper ->
            val level = when (helper.id) {
                "mochi" -> profile.mochiLevel
                "matcha" -> profile.matchaLevel
                "berry" -> profile.berryLevel
                else -> 0L
            }
            val accessoryId = when (helper.id) {
                "mochi" -> profile.mochiAccessory
                "matcha" -> profile.matchaAccessory
                "berry" -> profile.berryAccessory
                else -> "pink_bow"
            }
            val imageRes = when (helper.id) {
                "mochi" -> R.drawable.img_helper_mochi
                "matcha" -> R.drawable.img_helper_matcha
                else -> R.drawable.img_helper_berry
            }

            HelperCard(
                helper = helper,
                imageRes = imageRes,
                level = level,
                equippedAccessoryId = accessoryId,
                coinsAvailable = profile.coins,
                onHireOrUpgrade = { onHireOrUpgrade(helper.id) },
                onEquipAccessory = { accId -> onEquipAccessory(helper.id, accId) }
            )
        }
    }
}

@Composable
private fun HelperCard(
    helper: HelperDef,
    imageRes: Int,
    level: Long,
    equippedAccessoryId: String,
    coinsAvailable: Long,
    onHireOrUpgrade: () -> Unit,
    onEquipAccessory: (String) -> Unit
) {
    val isHired = level > 0L
    val isMax = level >= 10L
    val nextCost = if (!isHired) helper.hireCostCoins.toLong() else helper.upgradeBaseCoins * level
    val canAfford = coinsAvailable >= nextCost
    val equippedAcc = GameCatalog.accessories.firstOrNull { it.id == equippedAccessoryId }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isHired) 1.5.dp else 1.dp,
            color = if (isHired) helper.accentColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .widthIn(max = 620.dp)
            .fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = helper.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(3.dp, helper.accentColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = helper.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaText
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = helper.accentColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (isHired) "Lv.$level" else "Available",
                                style = MaterialTheme.typography.labelSmall,
                                color = helper.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = helper.roleTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = helper.accentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = helper.bonusSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (equippedAcc != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = equippedAcc.badgeColor.copy(alpha = 0.12f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = equippedAcc.badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Wearing ${equippedAcc.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CocoaText
                            )
                        }
                    }
                }

                Button(
                    onClick = onHireOrUpgrade,
                    enabled = !isMax && canAfford,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = helper.accentColor),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("helper_action_${helper.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            isMax -> "Max Lv"
                            !isHired -> "Hire ${nextCost}c"
                            else -> "Promote ${nextCost}c"
                        }
                    )
                }
            }

            if (isHired) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Style Accessory",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.accessories, key = { it.id }) { acc ->
                        val selected = equippedAccessoryId == acc.id
                        FilterChip(
                            selected = selected,
                            onClick = { onEquipAccessory(acc.id) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            } else null,
                            label = { Text(acc.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = acc.badgeColor,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}
