package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.StoreRepository
import com.example.model.DecorSlot
import com.example.ui.components.BoutiqueTopHud
import com.example.ui.components.RenameStoreDialog
import com.example.ui.components.SlotCustomizeBottomSheet
import com.example.ui.screens.CustomizeStudioScreen
import com.example.ui.screens.HelpersScreen
import com.example.ui.screens.MergeWorkshopScreen
import com.example.ui.screens.StoreFloorScreen
import com.example.ui.theme.MochiStoreTheme
import com.example.ui.theme.StrawberryMilk
import com.example.ui.theme.StrawberryPink
import com.example.viewmodel.StoreUiState
import com.example.viewmodel.StoreViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MochiStoreTheme {
                MochiStoreApp()
            }
        }
    }
}

private enum class StoreTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    BOUTIQUE(R.string.nav_store, Icons.Rounded.Storefront, Icons.Outlined.Storefront, "tab_boutique"),
    CRAFT(R.string.nav_craft, Icons.Rounded.AutoFixHigh, Icons.Outlined.AutoFixHigh, "tab_craft"),
    CUSTOMIZE(R.string.nav_customize, Icons.Rounded.Palette, Icons.Outlined.Palette, "tab_customize"),
    HELPERS(R.string.nav_helpers, Icons.Rounded.Pets, Icons.Outlined.Pets, "tab_helpers")
}

@Composable
fun MochiStoreApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedBoutiqueShell(currentUserId = uid)
        }
    }
}

@Composable
private fun AuthenticatedBoutiqueShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StoreViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StoreViewModel(StoreRepository(db), currentUserId)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCellIndex by viewModel.selectedCellIndex.collectAsStateWithLifecycle()
    val lastMergedIndex by viewModel.lastMergedCellIndex.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var activeTab by rememberSaveable { mutableStateOf(StoreTab.BOUTIQUE) }
    var editingSlot by remember { mutableStateOf<DecorSlot?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (activeTab != StoreTab.BOUTIQUE) {
        BackHandler {
            activeTab = StoreTab.BOUTIQUE
        }
    }

    when (val state = uiState) {
        is StoreUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = StrawberryPink)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Opening your boutique...",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        is StoreUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Oops! Could not sync your boutique",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { viewModel.retrySetup() },
                        colors = ButtonDefaults.buttonColors(containerColor = StrawberryPink)
                    ) {
                        Text("Retry")
                    }
                }
            }
        }

        is StoreUiState.Ready -> {
            val profile = state.profile

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        BoutiqueTopHud(
                            profile = profile,
                            onRenameClick = { showRenameDialog = true },
                            onSignOutClick = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                StoreTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = StrawberryPink,
                                            selectedTextColor = StrawberryPink,
                                            indicatorColor = StrawberryMilk
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                StoreTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = StrawberryPink,
                                            selectedTextColor = StrawberryPink,
                                            indicatorColor = StrawberryMilk
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (activeTab) {
                                StoreTab.BOUTIQUE -> StoreFloorScreen(
                                    profile = profile,
                                    activeOrders = state.activeOrders,
                                    onSlotClick = { slot -> editingSlot = slot },
                                    onServeOrder = { viewModel.serveOrder(it) },
                                    onDismissOrder = { viewModel.dismissOrder(it) },
                                    onInviteCustomer = { viewModel.inviteCustomerIfNeeded() },
                                    onGoToCraft = { activeTab = StoreTab.CRAFT },
                                    onGoToCustomize = { activeTab = StoreTab.CUSTOMIZE }
                                )
                                StoreTab.CRAFT -> MergeWorkshopScreen(
                                    profile = profile,
                                    activeOrders = state.activeOrders,
                                    selectedIndex = selectedCellIndex,
                                    lastMergedIndex = lastMergedIndex,
                                    onTapGenerator = { viewModel.tapGenerator(it) },
                                    onTapCell = { viewModel.tapBoardCell(it) },
                                    onServeOrder = { viewModel.serveOrder(it) },
                                    onRecycleSelected = { viewModel.recycleSelectedItem() },
                                    onSnackEnergy = { viewModel.claimFreeSnackEnergy() }
                                )
                                StoreTab.CUSTOMIZE -> CustomizeStudioScreen(
                                    profile = profile,
                                    onSelectTheme = { viewModel.selectOrUnlockTheme(it) },
                                    onSelectDecor = { viewModel.selectOrBuyDecor(it) },
                                    onRenameClick = { showRenameDialog = true }
                                )
                                StoreTab.HELPERS -> HelpersScreen(
                                    profile = profile,
                                    onHireOrUpgrade = { viewModel.hireOrUpgradeHelper(it) },
                                    onEquipAccessory = { helperId, accId ->
                                        viewModel.equipHelperAccessory(helperId, accId)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            editingSlot?.let { slot ->
                SlotCustomizeBottomSheet(
                    slot = slot,
                    profile = profile,
                    onSelectOrBuyDecor = { decor ->
                        viewModel.selectOrBuyDecor(decor)
                        editingSlot = null
                    },
                    onDismiss = { editingSlot = null }
                )
            }

            if (showRenameDialog) {
                RenameStoreDialog(
                    currentName = profile.storeName,
                    onConfirm = { newName -> viewModel.updateStoreName(newName) },
                    onDismiss = { showRenameDialog = false }
                )
            }
        }
    }
}
