package com.example.data

import android.content.Context
import com.example.R
import com.example.model.GameCatalog
import com.example.model.ShopProfile
import com.example.model.StoreOrder
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<ShopProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        ShopProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeActiveOrders(userId: String): Flow<List<StoreOrder>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .whereEqualTo("status", "ACTIVE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoreOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitialStoreSetup(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val userDocRef = db.collection("users").document(uid)
            val snapshot = userDocRef.get().await()
            if (!snapshot.exists()) {
                val starter = ShopProfile(userId = uid)
                val payload = mapOf(
                    "userId" to uid,
                    "storeName" to starter.storeName,
                    "themeId" to starter.themeId,
                    "coins" to starter.coins,
                    "gems" to starter.gems,
                    "charmScore" to GameCatalog.calculateCharmScore(starter),
                    "storeLevel" to starter.storeLevel,
                    "storeXp" to starter.storeXp,
                    "energy" to starter.energy,
                    "ordersCompleted" to starter.ordersCompleted,
                    "boardCells" to starter.boardCells,
                    "unlockedThemes" to starter.unlockedThemes,
                    "unlockedDecorIds" to starter.unlockedDecorIds,
                    "slotCounter" to starter.slotCounter,
                    "slotShelf" to starter.slotShelf,
                    "slotSeating" to starter.slotSeating,
                    "slotWindow" to starter.slotWindow,
                    "slotPlush" to starter.slotPlush,
                    "slotLighting" to starter.slotLighting,
                    "mochiLevel" to starter.mochiLevel,
                    "matchaLevel" to starter.matchaLevel,
                    "berryLevel" to starter.berryLevel,
                    "mochiAccessory" to starter.mochiAccessory,
                    "matchaAccessory" to starter.matchaAccessory,
                    "berryAccessory" to starter.berryAccessory,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(payload).await()

                // Seed 3 cozy starter orders
                val starterOrders = listOf(
                    StoreOrder(
                        userId = uid,
                        customerName = "Mimi",
                        customerSpecies = "BUNNY",
                        itemChain = "PATISSERIE",
                        itemTier = 2L,
                        rewardCoins = 46L,
                        rewardXp = 22L,
                        status = "ACTIVE"
                    ),
                    StoreOrder(
                        userId = uid,
                        customerName = "Pippin",
                        customerSpecies = "BEAR",
                        itemChain = "TEA",
                        itemTier = 2L,
                        rewardCoins = 46L,
                        rewardXp = 22L,
                        status = "ACTIVE"
                    ),
                    StoreOrder(
                        userId = uid,
                        customerName = "Latte",
                        customerSpecies = "KITTY",
                        itemChain = "GIFT",
                        itemTier = 2L,
                        rewardCoins = 48L,
                        rewardXp = 24L,
                        status = "ACTIVE"
                    )
                )
                starterOrders.forEach { order ->
                    createOrder(uid, order).getOrThrow()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrder(userId: String, order: StoreOrder): Result<Unit> {
        var docPath = "users/$userId/orders"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid).collection("orders").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "customerName" to order.customerName.trim().take(30),
                "customerSpecies" to order.customerSpecies,
                "itemChain" to order.itemChain,
                "itemTier" to order.itemTier.coerceIn(1L, 5L),
                "rewardCoins" to order.rewardCoins.coerceIn(5L, 5000L),
                "rewardXp" to order.rewardXp.coerceIn(5L, 1000L),
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun transitionOrderStatus(
        userId: String,
        orderId: String,
        newStatus: String
    ): Result<Unit> {
        val docPath = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(orderId.isNotBlank()) { "Order ID must not be blank" }
            require(newStatus == "COMPLETED" || newStatus == "DISMISSED") {
                "Unsupported terminal order status: $newStatus"
            }
            db.collection("users").document(uid)
                .collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
