package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ShopProfile(
    val userId: String = "",
    val storeName: String = "Mochi Dream Store",
    val themeId: String = "strawberry_cream",
    val coins: Long = 150L,
    val gems: Long = 10L,
    val charmScore: Long = 30L,
    val storeLevel: Long = 1L,
    val storeXp: Long = 0L,
    val energy: Long = 40L,
    val ordersCompleted: Long = 0L,
    val boardCells: List<String> = defaultBoardCells(),
    val unlockedThemes: List<String> = listOf("strawberry_cream"),
    val unlockedDecorIds: List<String> = defaultUnlockedDecorIds(),
    val slotCounter: String = "counter_pastel_wood",
    val slotShelf: String = "shelf_berry_stand",
    val slotSeating: String = "seating_cloud_bistro",
    val slotWindow: String = "window_scallop_awning",
    val slotPlush: String = "plush_bunny_basket",
    val slotLighting: String = "lighting_warm_pendant",
    val mochiLevel: Long = 1L,
    val matchaLevel: Long = 0L,
    val berryLevel: Long = 0L,
    val mochiAccessory: String = "pink_bow",
    val matchaAccessory: String = "mint_bowtie",
    val berryAccessory: String = "berry_beret",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val BOARD_SIZE = 30
        const val MAX_ENERGY = 50L

        fun defaultBoardCells(): List<String> {
            val cells = MutableList(BOARD_SIZE) { "EMPTY" }
            cells[0] = "PATISSERIE:1"
            cells[1] = "PATISSERIE:1"
            cells[5] = "PATISSERIE:2"
            cells[6] = "TEA:1"
            cells[7] = "TEA:1"
            cells[12] = "GIFT:1"
            cells[13] = "GIFT:1"
            return cells
        }

        fun defaultUnlockedDecorIds(): List<String> = listOf(
            "counter_pastel_wood",
            "shelf_berry_stand",
            "seating_cloud_bistro",
            "window_scallop_awning",
            "plush_bunny_basket",
            "lighting_warm_pendant"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class StoreOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "Mimi",
    val customerSpecies: String = "BUNNY",
    val itemChain: String = "PATISSERIE",
    val itemTier: Long = 1L,
    val rewardCoins: Long = 35L,
    val rewardXp: Long = 15L,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ItemChain(
    val id: String,
    val displayName: String,
    val generatorName: String,
    val accentColor: Color,
    val bgTint: Color
) {
    PATISSERIE(
        id = "PATISSERIE",
        displayName = "Patisserie",
        generatorName = "Pink Oven",
        accentColor = Color(0xFFFF6B9D),
        bgTint = Color(0xFFFFE7F0)
    ),
    TEA(
        id = "TEA",
        displayName = "Tea & Boba",
        generatorName = "Matcha Kettle",
        accentColor = Color(0xFF38A87C),
        bgTint = Color(0xFFE5F9F0)
    ),
    GIFT(
        id = "GIFT",
        displayName = "Boutique Gifts",
        generatorName = "Ribbon Basket",
        accentColor = Color(0xFF7D5FD3),
        bgTint = Color(0xFFF0EAFF)
    );

    companion object {
        fun fromId(raw: String): ItemChain =
            entries.firstOrNull { it.id == raw } ?: PATISSERIE
    }
}

data class BoardToken(
    val chain: ItemChain,
    val tier: Int
) {
    fun encode(): String = "${chain.id}:$tier"

    companion object {
        const val MAX_TIER = 5

        fun parse(raw: String): BoardToken? {
            if (raw.isBlank() || raw == "EMPTY") return null
            val parts = raw.split(":")
            if (parts.size != 2) return null
            val chain = ItemChain.entries.firstOrNull { it.id == parts[0] } ?: return null
            val tier = parts[1].toIntOrNull()?.coerceIn(1, MAX_TIER) ?: return null
            return BoardToken(chain, tier)
        }
    }
}

data class CraftItemDef(
    val chain: ItemChain,
    val tier: Int,
    val name: String,
    val subtitle: String,
    val coinValue: Int
)

enum class CustomerSpecies(
    val id: String,
    val label: String,
    val furColor: Color,
    val earAccent: Color
) {
    BUNNY("BUNNY", "Bunny", Color(0xFFFFF8FA), Color(0xFFFFB7CF)),
    BEAR("BEAR", "Bear", Color(0xFFF7DFC2), Color(0xFFE0B489)),
    KITTY("KITTY", "Kitty", Color(0xFFFFF3E0), Color(0xFFFF9E7D)),
    PUPPY("PUPPY", "Puppy", Color(0xFFEED8C5), Color(0xFFB58263)),
    DUCKLING("DUCKLING", "Duckling", Color(0xFFFFF0A8), Color(0xFFFFAA4C)),
    FOX("FOX", "Fox", Color(0xFFFFC196), Color(0xFFE67A45));

    companion object {
        fun fromId(raw: String): CustomerSpecies =
            entries.firstOrNull { it.id == raw } ?: BUNNY
    }
}

enum class DecorSlot(
    val id: String,
    val label: String
) {
    COUNTER("counter", "Counter"),
    SHELF("shelf", "Display Shelf"),
    SEATING("seating", "Cafe Table"),
    WINDOW("window", "Storefront"),
    PLUSH("plush", "Plush Corner"),
    LIGHTING("lighting", "Lighting")
}

data class DecorItemDef(
    val id: String,
    val slot: DecorSlot,
    val name: String,
    val description: String,
    val costCoins: Int,
    val charmBonus: Int,
    val primaryColor: Color,
    val accentColor: Color
)

data class StoreThemeDef(
    val id: String,
    val name: String,
    val tagline: String,
    val costCoins: Int,
    val wallTop: Color,
    val wallBottom: Color,
    val floorLight: Color,
    val floorAccent: Color,
    val awningPrimary: Color,
    val awningSecondary: Color,
    val trimColor: Color
)

data class HelperDef(
    val id: String,
    val name: String,
    val roleTitle: String,
    val bonusSummary: String,
    val hireCostCoins: Int,
    val upgradeBaseCoins: Int,
    val accentColor: Color
)

data class HelperAccessoryDef(
    val id: String,
    val label: String,
    val badgeColor: Color
)

object GameCatalog {
    val craftItems: List<CraftItemDef> = listOf(
        // Patisserie
        CraftItemDef(ItemChain.PATISSERIE, 1, "Sugar Brioche", "Warm glazed pastry", 6),
        CraftItemDef(ItemChain.PATISSERIE, 2, "Berry Cupcake", "Swirled strawberry icing", 14),
        CraftItemDef(ItemChain.PATISSERIE, 3, "Strawberry Tart", "Crisp crust & fresh fruit", 30),
        CraftItemDef(ItemChain.PATISSERIE, 4, "Macaron Tower", "Pastel rainbow shells", 64),
        CraftItemDef(ItemChain.PATISSERIE, 5, "Royal Mochi Cake", "Signature celebration dessert", 130),
        // Tea & Boba
        CraftItemDef(ItemChain.TEA, 1, "Matcha Sprout", "Fragrant Uji tea leaves", 6),
        CraftItemDef(ItemChain.TEA, 2, "Honey Boba", "Creamy milk tea & pearls", 14),
        CraftItemDef(ItemChain.TEA, 3, "Matcha Parfait", "Layered cream & red bean", 30),
        CraftItemDef(ItemChain.TEA, 4, "Rose Teapot Set", "Porcelain pot for two", 64),
        CraftItemDef(ItemChain.TEA, 5, "Cloud Float", "Cotton-candy sky soda", 130),
        // Boutique Gifts
        CraftItemDef(ItemChain.GIFT, 1, "Satin Ribbon", "Silky pastel bow spool", 6),
        CraftItemDef(ItemChain.GIFT, 2, "Bow Hairpin", "Pearl-studded hair clip", 14),
        CraftItemDef(ItemChain.GIFT, 3, "Velvet Gift Box", "Wrapped with gold twine", 30),
        CraftItemDef(ItemChain.GIFT, 4, "Bunny Plushie", "Huggable boutique mascot", 64),
        CraftItemDef(ItemChain.GIFT, 5, "Starlight Tiara", "Sparkling royal crown", 130)
    )

    fun getCraftItem(chain: ItemChain, tier: Int): CraftItemDef =
        craftItems.firstOrNull { it.chain == chain && it.tier == tier }
            ?: craftItems.first()

    val themes: List<StoreThemeDef> = listOf(
        StoreThemeDef(
            id = "strawberry_cream",
            name = "Strawberry Cream",
            tagline = "Sweet pink gingham & vanilla frosting",
            costCoins = 0,
            wallTop = Color(0xFFFFEDF3),
            wallBottom = Color(0xFFFFDCE8),
            floorLight = Color(0xFFFFFAF5),
            floorAccent = Color(0xFFFFD5E3),
            awningPrimary = Color(0xFFFF7AA8),
            awningSecondary = Color(0xFFFFF8FA),
            trimColor = Color(0xFFE05784)
        ),
        StoreThemeDef(
            id = "matcha_garden",
            name = "Matcha Garden",
            tagline = "Soothing pistachio tea house & blossom wood",
            costCoins = 120,
            wallTop = Color(0xFFECFBF4),
            wallBottom = Color(0xFFD6F5E7),
            floorLight = Color(0xFFFAFDF8),
            floorAccent = Color(0xFFC5EED9),
            awningPrimary = Color(0xFF4FB88A),
            awningSecondary = Color(0xFFF6FFF9),
            trimColor = Color(0xFF2F8F66)
        ),
        StoreThemeDef(
            id = "lavender_cloud",
            name = "Lavender Cloud",
            tagline = "Dreamy lilac sky & starlight velvet",
            costCoins = 220,
            wallTop = Color(0xFFF3EEFF),
            wallBottom = Color(0xFFE4D8FF),
            floorLight = Color(0xFFFDFBFF),
            floorAccent = Color(0xFFD9CAFF),
            awningPrimary = Color(0xFF8C70E6),
            awningSecondary = Color(0xFFFAF7FF),
            trimColor = Color(0xFF694BC2)
        ),
        StoreThemeDef(
            id = "caramel_bakery",
            name = "Caramel Bakery",
            tagline = "Toasted biscuit warmth & honey butter",
            costCoins = 320,
            wallTop = Color(0xFFFFF5E8),
            wallBottom = Color(0xFFFFE4C4),
            floorLight = Color(0xFFFFFCF7),
            floorAccent = Color(0xFFF7D6AE),
            awningPrimary = Color(0xFFE88D48),
            awningSecondary = Color(0xFFFFFBF4),
            trimColor = Color(0xFFB86327)
        )
    )

    fun getTheme(id: String): StoreThemeDef =
        themes.firstOrNull { it.id == id } ?: themes.first()

    val decorItems: List<DecorItemDef> = listOf(
        // Counter
        DecorItemDef("counter_pastel_wood", DecorSlot.COUNTER, "Blossom Counter", "Warm birch checkout bar", 0, 5, Color(0xFFF2C6A0), Color(0xFFFF85AE)),
        DecorItemDef("counter_ribbon_marble", DecorSlot.COUNTER, "Ribbon Marble Bar", "Gold-trimmed pastel register", 110, 14, Color(0xFFFFE5EE), Color(0xFFFFB84D)),
        DecorItemDef("counter_royal_patisserie", DecorSlot.COUNTER, "Royal Glass Case", "Illuminated jewel pastry bar", 240, 26, Color(0xFFCEF6E6), Color(0xFFFF6B9D)),
        // Shelf
        DecorItemDef("shelf_berry_stand", DecorSlot.SHELF, "Berry Display Rack", "Tiered sweet jar shelf", 0, 5, Color(0xFFFFD1DF), Color(0xFF8D5B4C)),
        DecorItemDef("shelf_macaron_arch", DecorSlot.SHELF, "Macaron Rainbow Arch", "Curved pastel showcase", 120, 15, Color(0xFFE7DBFF), Color(0xFFFF85AE)),
        DecorItemDef("shelf_crown_vitrine", DecorSlot.SHELF, "Starlight Vitrine", "Crystal gift & tea cabinet", 260, 28, Color(0xFFFFF0B8), Color(0xFF7D5FD3)),
        // Seating
        DecorItemDef("seating_cloud_bistro", DecorSlot.SEATING, "Cloud Bistro Set", "Cozy round table for two", 0, 5, Color(0xFFFFF5F8), Color(0xFFFF96B9)),
        DecorItemDef("seating_strawberry_booth", DecorSlot.SEATING, "Berry Velvet Booth", "Plush scalloped sofa nook", 130, 16, Color(0xFFFF8CB3), Color(0xFFFFE9F1)),
        DecorItemDef("seating_garden_teaset", DecorSlot.SEATING, "Teacup Garden Table", "Mint parasol tea lounge", 250, 27, Color(0xFF89D9B8), Color(0xFFFFE599)),
        // Window
        DecorItemDef("window_scallop_awning", DecorSlot.WINDOW, "Gingham Cafe Window", "Lace curtains & flower box", 0, 5, Color(0xFFFFD8E6), Color(0xFF74C69D)),
        DecorItemDef("window_heart_neon", DecorSlot.WINDOW, "Heart Bakery Sign", "Glowing pastel window neon", 140, 16, Color(0xFFFF72A1), Color(0xFFFFF2B2)),
        DecorItemDef("window_rose_trellis", DecorSlot.WINDOW, "Rose Arch Trellis", "Blooming garden conservatory", 270, 29, Color(0xFFF6A6C1), Color(0xFF52B788)),
        // Plush
        DecorItemDef("plush_bunny_basket", DecorSlot.PLUSH, "Bunny Toy Basket", "Woven basket of mini friends", 0, 5, Color(0xFFE6C29F), Color(0xFFFFB3C9)),
        DecorItemDef("plush_pastel_tower", DecorSlot.PLUSH, "Plushie Pyramid", "Stack of giant squishy buddies", 150, 18, Color(0xFFDFD1FF), Color(0xFF9CD8FF)),
        DecorItemDef("plush_royal_castle", DecorSlot.PLUSH, "Kawaii Mascot Stage", "Mini velvet photo booth", 290, 32, Color(0xFFFFD166), Color(0xFFFF6B9D)),
        // Lighting
        DecorItemDef("lighting_warm_pendant", DecorSlot.LIGHTING, "Cream Bell Lamp", "Soft warm cafe glow", 0, 5, Color(0xFFFFE8A3), Color(0xFFE8B490)),
        DecorItemDef("lighting_fairy_garland", DecorSlot.LIGHTING, "Star Fairy Garlands", "Twinkling bunting lights", 100, 14, Color(0xFFFFF1A8), Color(0xFFFF9EC0)),
        DecorItemDef("lighting_crystal_chandelier", DecorSlot.LIGHTING, "Berry Chandelier", "Sparkling heart droplets", 230, 25, Color(0xFFFFC2D9), Color(0xFFB8A2FF))
    )

    fun getDecor(id: String): DecorItemDef =
        decorItems.firstOrNull { it.id == id } ?: decorItems.first()

    val helpers: List<HelperDef> = listOf(
        HelperDef(
            id = "mochi",
            name = "Mochi Bunny",
            roleTitle = "Head Shopkeeper",
            bonusSummary = "+15% coin tips per level on every served order",
            hireCostCoins = 0,
            upgradeBaseCoins = 90,
            accentColor = Color(0xFFFF6B9D)
        ),
        HelperDef(
            id = "matcha",
            name = "Matcha Bear",
            roleTitle = "Pastry & Tea Whisk",
            bonusSummary = "Refills extra crafting energy & grants lucky Tier-2 spawns",
            hireCostCoins = 140,
            upgradeBaseCoins = 120,
            accentColor = Color(0xFF38A87C)
        ),
        HelperDef(
            id = "berry",
            name = "Berry Kitty",
            roleTitle = "Gift & Charm Stylist",
            bonusSummary = "+20% Store XP per level & +12 Charm Stars per level",
            hireCostCoins = 200,
            upgradeBaseCoins = 150,
            accentColor = Color(0xFF7D5FD3)
        )
    )

    val accessories: List<HelperAccessoryDef> = listOf(
        HelperAccessoryDef("pink_bow", "Satin Bow", Color(0xFFFF6B9D)),
        HelperAccessoryDef("mint_bowtie", "Mint Bowtie", Color(0xFF38A87C)),
        HelperAccessoryDef("berry_beret", "Berry Beret", Color(0xFFE04868)),
        HelperAccessoryDef("star_crown", "Star Crown", Color(0xFFE69F00)),
        HelperAccessoryDef("lavender_scarf", "Cloud Scarf", Color(0xFF7D5FD3))
    )

    fun calculateCharmScore(profile: ShopProfile): Long {
        val equipped = listOf(
            profile.slotCounter,
            profile.slotShelf,
            profile.slotSeating,
            profile.slotWindow,
            profile.slotPlush,
            profile.slotLighting
        )
        val decorCharm = equipped.sumOf { getDecor(it).charmBonus.toLong() }
        val helperCharm = (profile.mochiLevel * 6L) + (profile.matchaLevel * 8L) + (profile.berryLevel * 12L)
        return decorCharm + helperCharm
    }

    fun xpRequiredForLevel(level: Long): Long = 60L + (level - 1L) * 40L

    private val customerNames = listOf(
        "Mimi" to CustomerSpecies.BUNNY,
        "Pippin" to CustomerSpecies.BEAR,
        "Latte" to CustomerSpecies.KITTY,
        "Biscuit" to CustomerSpecies.PUPPY,
        "Peachy" to CustomerSpecies.DUCKLING,
        "Maple" to CustomerSpecies.FOX
    )

    fun generateOrderCandidate(userId: String, storeLevel: Long): StoreOrder {
        val (name, species) = customerNames.random()
        val chain = ItemChain.entries.random()
        val maxAllowedTier = when {
            storeLevel >= 4L -> 5
            storeLevel >= 2L -> 4
            else -> 3
        }
        val tier = (1..maxAllowedTier).random()
        val baseItem = getCraftItem(chain, tier)
        val rewardCoins = (baseItem.coinValue * 2 + 18).toLong()
        val rewardXp = (tier * 12 + 8).toLong()
        return StoreOrder(
            userId = userId,
            customerName = name,
            customerSpecies = species.id,
            itemChain = chain.id,
            itemTier = tier.toLong(),
            rewardCoins = rewardCoins,
            rewardXp = rewardXp,
            status = "ACTIVE"
        )
    }
}
