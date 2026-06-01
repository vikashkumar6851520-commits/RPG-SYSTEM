package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InventoryItem
import com.example.ui.components.TacticalPanel
import com.example.ui.theme.*

@Composable
fun InventoryScreen(
    itemsList: List<InventoryItem>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Titles
        Text(
            text = "INVENTORY MATRIX",
            color = PureWhite,
            fontSize = 24.sp,
            letterSpacing = 2.sp,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "REAL-LIFE ACHIEVEMENTS & UNLOCKED EMOTIONAL MEMORIES",
            color = SilverText,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        if (itemsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "INVENTORY SLOTS EMPTIED",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Execute difficult quests, night reflections, or level up to unlock historic evolution badges.",
                        color = Color.DarkGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("inventory_grid"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(itemsList) { item ->
                    InventoryItemCard(item = item)
                }
            }
        }
    }
}

@Composable
fun InventoryItemCard(item: InventoryItem) {
    val (rarityColor, glowBg) = when (item.rarity.lowercase()) {
        "divine" -> Pair(Color(0xFFE5C158), Color(0x11E5C158))
        "legendary" -> Pair(AbilityPointGold, Color(0x11FFD700))
        "epic" -> Pair(PurpleEvolution, Color(0x119151FF))
        "rare" -> Pair(CyanGlow, Color(0x1100E5FF))
        else -> Pair(Color(0xFF8C96AC), Color(0x118C96AC))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(CutCornerShape(8.dp))
            .background(PanelBg)
            .border(
                width = 1.dp,
                color = rarityColor.copy(alpha = 0.4f),
                shape = CutCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(glowBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.rarity.uppercase(),
                            color = rarityColor,
                            fontSize = 8.sp,
                            letterSpacing = 0.5.sp,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Text(
                        text = item.dateAcquired,
                        color = Color.Gray,
                        fontSize = 8.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.name,
                    color = PureWhite,
                    fontSize = 13.sp,
                    maxLines = 1,
                    style = MaterialTheme.typography.titleSmall
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.description,
                    color = SilverText,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 3,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = item.category.uppercase(),
                color = Color.DarkGray,
                fontSize = 8.sp,
                letterSpacing = 1.sp
            )
        }
    }
}
