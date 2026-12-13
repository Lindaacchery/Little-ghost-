package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StoreRepository
import com.example.model.BoardToken
import com.example.model.DecorItemDef
import com.example.model.DecorSlot
import com.example.model.GameCatalog
import com.example.model.ItemChain
import com.example.model.ShopProfile
import com.example.model.StoreOrder
import com.example.model.StoreThemeDef
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StoreUiState {
    data object Loading : StoreUiState
    data class Ready(
        val profile: ShopProfile,
        val activeOrders: List<StoreOrder>
    ) : StoreUiState
    data class Error(val message: String) : StoreUiState
}

class StoreViewModel(
    private val repository: StoreRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedCellIndex = MutableStateFlow<Int?>(null)
    val selectedCellIndex: StateFlow<Int?> = _selectedCellIndex.asStateFlow()

    private val _lastMergedCellIndex = MutableStateFlow<Int?>(null)
    val lastMergedCellIndex: StateFlow<Int?> = _lastMergedCellIndex.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val uiState: StateFlow<StoreUiState> = combine(
        repository.observeProfile(currentUserId),
        repository.observeActiveOrders(currentUserId)
    ) { profile, orders ->
        if (profile == null) {
            StoreUiState.Loading
        } else {
            StoreUiState.Ready(
                profile = normalizeProfile(profile),
                activeOrders = orders
            )
        }
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing store state", rootError)
            emit(StoreUiState.Error(rootError.localizedMessage ?: "Failed to load your boutique"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StoreUiState.Loading
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureInitialStoreSetup(currentUserId)
            result.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Could not initialize store"
            }
        }
        startEnergyRegenLoop()
    }

    private fun normalizeProfile(profile: ShopProfile): ShopProfile {
        val paddedCells = if (profile.boardCells.size == ShopProfile.BOARD_SIZE) {
            profile.boardCells
        } else {
            MutableList(ShopProfile.BOARD_SIZE) { index ->
                profile.boardCells.getOrNull(index) ?: "EMPTY"
            }
        }
        return profile.copy(boardCells = paddedCells)
    }

    private fun startEnergyRegenLoop() {
        viewModelScope.launch {
            while (true) {
                delay(12_000L)
                val ready = uiState.value as? StoreUiState.Ready ?: continue
                val profile = ready.profile
                if (profile.energy < ShopProfile.MAX_ENERGY) {
                    val regenAmount = 1L + (profile.matchaLevel / 2L)
                    val nextEnergy = (profile.energy + regenAmount).coerceAtMost(ShopProfile.MAX_ENERGY)
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf("energy" to nextEnergy)
                    )
                }
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun retrySetup() {
        viewModelScope.launch {
            repository.ensureInitialStoreSetup(currentUserId)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Retry failed" }
        }
    }

    fun tapGenerator(chain: ItemChain) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        if (profile.energy <= 0L) {
            _toastMessage.value = "Out of energy! Grab a Snack Break below."
            return
        }
        val emptyIndices = profile.boardCells.mapIndexedNotNull { idx, raw ->
            if (raw == "EMPTY" || BoardToken.parse(raw) == null) idx else null
        }
        if (emptyIndices.isEmpty()) {
            _toastMessage.value = "Board is full! Merge matching items or recycle one."
            return
        }

        val targetIdx = emptyIndices.random()
        // Matcha Bear grants a chance at spawning Tier 2 directly!
        val luckyTier2 = profile.matchaLevel >= 1L && (0..99).random() < (8 + profile.matchaLevel * 5)
        val spawned = BoardToken(chain, if (luckyTier2) 2 else 1)

        val updatedCells = profile.boardCells.toMutableList()
        updatedCells[targetIdx] = spawned.encode()
        _selectedCellIndex.value = targetIdx

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "boardCells" to updatedCells,
                    "energy" to (profile.energy - 1L).coerceAtLeast(0L)
                )
            ).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to craft item"
            }
        }
    }

    fun tapBoardCell(index: Int) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        if (index !in 0 until ShopProfile.BOARD_SIZE) return

        val currentSel = _selectedCellIndex.value
        val tappedToken = BoardToken.parse(profile.boardCells[index])

        if (currentSel == null) {
            if (tappedToken != null) {
                _selectedCellIndex.value = index
            }
            return
        }

        if (currentSel == index) {
            _selectedCellIndex.value = null
            return
        }

        val selectedToken = BoardToken.parse(profile.boardCells[currentSel])
        if (selectedToken == null) {
            _selectedCellIndex.value = if (tappedToken != null) index else null
            return
        }

        val updatedCells = profile.boardCells.toMutableList()
        if (tappedToken == null) {
            // Move item to empty cell
            updatedCells[index] = selectedToken.encode()
            updatedCells[currentSel] = "EMPTY"
            _selectedCellIndex.value = index
            persistBoard(updatedCells)
        } else if (tappedToken.chain == selectedToken.chain &&
            tappedToken.tier == selectedToken.tier &&
            tappedToken.tier < BoardToken.MAX_TIER
        ) {
            // Merge two matching items into next tier!
            val nextTier = tappedToken.tier + 1
            val merged = BoardToken(tappedToken.chain, nextTier)
            updatedCells[index] = merged.encode()
            updatedCells[currentSel] = "EMPTY"
            _selectedCellIndex.value = index
            _lastMergedCellIndex.value = index
            val craftedDef = GameCatalog.getCraftItem(merged.chain, merged.tier)
            _toastMessage.value = "Merged ${craftedDef.name} (Tier $nextTier)!"
            persistBoard(updatedCells)
            viewModelScope.launch {
                delay(700L)
                if (_lastMergedCellIndex.value == index) {
                    _lastMergedCellIndex.value = null
                }
            }
        } else {
            // Select the newly tapped item
            _selectedCellIndex.value = index
        }
    }

    private fun persistBoard(updatedCells: List<String>) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("boardCells" to updatedCells)
            ).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not save board"
            }
        }
    }

    fun recycleSelectedItem() {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        val idx = _selectedCellIndex.value ?: return
        val token = BoardToken.parse(profile.boardCells.getOrNull(idx) ?: "") ?: return

        val refundCoins = (token.tier * 4L).coerceAtLeast(2L)
        val updatedCells = profile.boardCells.toMutableList()
        updatedCells[idx] = "EMPTY"
        _selectedCellIndex.value = null

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "boardCells" to updatedCells,
                    "coins" to (profile.coins + refundCoins).coerceAtMost(9_999_999L)
                )
            ).onSuccess {
                _toastMessage.value = "Recycled for +$refundCoins coins"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to recycle"
            }
        }
    }

    fun claimFreeSnackEnergy() {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        if (profile.energy >= ShopProfile.MAX_ENERGY) {
            _toastMessage.value = "Energy is already full!"
            return
        }
        val nextEnergy = (profile.energy + 15L).coerceAtMost(ShopProfile.MAX_ENERGY)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("energy" to nextEnergy)
            ).onSuccess {
                _toastMessage.value = "Snack break! +15 Energy"
            }
        }
    }

    fun serveOrder(order: StoreOrder) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        val targetChain = ItemChain.fromId(order.itemChain)
        val targetTier = order.itemTier.toInt()
        val matchIndex = profile.boardCells.indexOfFirst { raw ->
            val token = BoardToken.parse(raw)
            token != null && token.chain == targetChain && token.tier == targetTier
        }
        if (matchIndex == -1) {
            val needed = GameCatalog.getCraftItem(targetChain, targetTier)
            _toastMessage.value = "Craft a ${needed.name} (Tier $targetTier) first!"
            return
        }

        val updatedCells = profile.boardCells.toMutableList()
        updatedCells[matchIndex] = "EMPTY"
        if (_selectedCellIndex.value == matchIndex) {
            _selectedCellIndex.value = null
        }

        // Apply helper + charm bonuses
        val tipMultiplier = 1.0 + (profile.mochiLevel * 0.15) + (profile.charmScore * 0.002)
        val earnedCoins = (order.rewardCoins * tipMultiplier).toLong().coerceAtLeast(order.rewardCoins)
        val xpMultiplier = 1.0 + (profile.berryLevel * 0.20)
        val earnedXp = (order.rewardXp * xpMultiplier).toLong().coerceAtLeast(order.rewardXp)

        var nextLevel = profile.storeLevel
        var nextXp = profile.storeXp + earnedXp
        var bonusGems = 0L
        while (nextXp >= GameCatalog.xpRequiredForLevel(nextLevel) && nextLevel < 99L) {
            nextXp -= GameCatalog.xpRequiredForLevel(nextLevel)
            nextLevel += 1L
            bonusGems += 5L
        }

        viewModelScope.launch {
            val transitionResult = repository.transitionOrderStatus(
                userId = currentUserId,
                orderId = order.id,
                newStatus = "COMPLETED"
            )
            if (transitionResult.isFailure) {
                _toastMessage.value = transitionResult.exceptionOrNull()?.localizedMessage ?: "Failed to serve order"
                return@launch
            }

            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "boardCells" to updatedCells,
                    "coins" to (profile.coins + earnedCoins).coerceAtMost(9_999_999L),
                    "gems" to (profile.gems + bonusGems).coerceAtMost(999_999L),
                    "storeLevel" to nextLevel,
                    "storeXp" to nextXp,
                    "ordersCompleted" to (profile.ordersCompleted + 1L)
                )
            )

            // Invite a fresh customer right away
            val freshOrder = GameCatalog.generateOrderCandidate(currentUserId, nextLevel)
            repository.createOrder(currentUserId, freshOrder)

            _toastMessage.value = if (bonusGems > 0L) {
                "Level Up! Lv.$nextLevel (+${earnedCoins} coins, +$bonusGems gems)"
            } else {
                "Served ${order.customerName}! +$earnedCoins coins, +$earnedXp XP"
            }
        }
    }

    fun dismissOrder(order: StoreOrder) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        viewModelScope.launch {
            repository.transitionOrderStatus(currentUserId, order.id, "DISMISSED")
                .onSuccess {
                    val freshOrder = GameCatalog.generateOrderCandidate(currentUserId, profile.storeLevel)
                    repository.createOrder(currentUserId, freshOrder)
                    _toastMessage.value = "New customer arrived!"
                }
        }
    }

    fun inviteCustomerIfNeeded() {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        if (ready.activeOrders.size >= 3) {
            _toastMessage.value = "Counter is full! Serve a regular first."
            return
        }
        viewModelScope.launch {
            val freshOrder = GameCatalog.generateOrderCandidate(currentUserId, ready.profile.storeLevel)
            repository.createOrder(currentUserId, freshOrder)
                .onSuccess { _toastMessage.value = "${freshOrder.customerName} walked in!" }
        }
    }

    fun updateStoreName(rawName: String) {
        val trimmed = rawName.trim()
        if (trimmed.length !in 3..30) {
            _toastMessage.value = "Store name must be 3 to 30 characters."
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("storeName" to trimmed)
            ).onSuccess {
                _toastMessage.value = "Renamed boutique to $trimmed!"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to rename boutique"
            }
        }
    }

    fun selectOrUnlockTheme(theme: StoreThemeDef) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        val unlocked = profile.unlockedThemes.toMutableList()
        var nextCoins = profile.coins

        if (!unlocked.contains(theme.id)) {
            if (profile.coins < theme.costCoins) {
                _toastMessage.value = "Need ${theme.costCoins - profile.coins} more coins for ${theme.name}!"
                return
            }
            nextCoins -= theme.costCoins
            unlocked.add(theme.id)
        }

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "themeId" to theme.id,
                    "unlockedThemes" to unlocked.take(10),
                    "coins" to nextCoins
                )
            ).onSuccess {
                _toastMessage.value = "${theme.name} theme equipped!"
            }
        }
    }

    fun selectOrBuyDecor(decor: DecorItemDef) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        val unlocked = profile.unlockedDecorIds.toMutableList()
        var nextCoins = profile.coins

        if (!unlocked.contains(decor.id)) {
            if (profile.coins < decor.costCoins) {
                _toastMessage.value = "Need ${decor.costCoins - profile.coins} more coins for ${decor.name}!"
                return
            }
            nextCoins -= decor.costCoins
            unlocked.add(decor.id)
        }

        val slotField = when (decor.slot) {
            DecorSlot.COUNTER -> "slotCounter"
            DecorSlot.SHELF -> "slotShelf"
            DecorSlot.SEATING -> "slotSeating"
            DecorSlot.WINDOW -> "slotWindow"
            DecorSlot.PLUSH -> "slotPlush"
            DecorSlot.LIGHTING -> "slotLighting"
        }

        val updatedProfile = when (decor.slot) {
            DecorSlot.COUNTER -> profile.copy(slotCounter = decor.id)
            DecorSlot.SHELF -> profile.copy(slotShelf = decor.id)
            DecorSlot.SEATING -> profile.copy(slotSeating = decor.id)
            DecorSlot.WINDOW -> profile.copy(slotWindow = decor.id)
            DecorSlot.PLUSH -> profile.copy(slotPlush = decor.id)
            DecorSlot.LIGHTING -> profile.copy(slotLighting = decor.id)
        }
        val nextCharm = GameCatalog.calculateCharmScore(updatedProfile)

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    slotField to decor.id,
                    "unlockedDecorIds" to unlocked.take(40),
                    "coins" to nextCoins,
                    "charmScore" to nextCharm
                )
            ).onSuccess {
                _toastMessage.value = "Placed ${decor.name} (Charm $nextCharm★)!"
            }
        }
    }

    fun hireOrUpgradeHelper(helperId: String) {
        val ready = uiState.value as? StoreUiState.Ready ?: return
        val profile = ready.profile
        val helperDef = GameCatalog.helpers.firstOrNull { it.id == helperId } ?: return
        val currentLevel = when (helperId) {
            "mochi" -> profile.mochiLevel
            "matcha" -> profile.matchaLevel
            "berry" -> profile.berryLevel
            else -> 0L
        }
        if (currentLevel >= 10L) {
            _toastMessage.value = "${helperDef.name} is already Max Level!"
            return
        }
        val cost = if (currentLevel == 0L) {
            helperDef.hireCostCoins.toLong()
        } else {
            helperDef.upgradeBaseCoins * currentLevel
        }
        if (profile.coins < cost) {
            _toastMessage.value = "Need ${cost - profile.coins} more coins to train ${helperDef.name}!"
            return
        }

        val nextLevel = currentLevel + 1L
        val fieldName = when (helperId) {
            "mochi" -> "mochiLevel"
            "matcha" -> "matchaLevel"
            "berry" -> "berryLevel"
            else -> return
        }
        val updatedProfile = when (helperId) {
            "mochi" -> profile.copy(mochiLevel = nextLevel)
            "matcha" -> profile.copy(matchaLevel = nextLevel)
            "berry" -> profile.copy(berryLevel = nextLevel)
            else -> profile
        }
        val nextCharm = GameCatalog.calculateCharmScore(updatedProfile)

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    fieldName to nextLevel,
                    "coins" to (profile.coins - cost),
                    "charmScore" to nextCharm
                )
            ).onSuccess {
                val verb = if (currentLevel == 0L) "Hired" else "Promoted"
                _toastMessage.value = "$verb ${helperDef.name} to Lv.$nextLevel!"
            }
        }
    }

    fun equipHelperAccessory(helperId: String, accessoryId: String) {
        val field = when (helperId) {
            "mochi" -> "mochiAccessory"
            "matcha" -> "matchaAccessory"
            "berry" -> "berryAccessory"
            else -> return
        }
        val accName = GameCatalog.accessories.firstOrNull { it.id == accessoryId }?.label ?: accessoryId
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(field to accessoryId)
            ).onSuccess {
                _toastMessage.value = "Equipped $accName!"
            }
        }
    }

    private companion object {
        const val TAG = "StoreVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
