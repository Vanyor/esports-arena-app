package com.example.data

import android.content.Context
import com.example.model.FirestoreMatch
import com.example.model.JoinedMatchRecord
import com.example.model.PaymentRecord
import com.example.model.UserProfile
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.wallet.UpiPaymentHelper
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ArenaFirestoreRepository(
    private val db: FirebaseFirestore? = null,
    private val auth: FirebaseAuth? = null,
) {
    constructor(context: Context) : this(
        db = FirebaseBackendConfig.firestoreOrNull(context),
        auth = FirebaseBackendConfig.authOrNull(context),
    )

    val isConfigured: Boolean
        get() = db != null && auth != null

    private fun requireDb(): FirebaseFirestore {
        return db ?: throw IllegalStateException(DETACHED_BACKEND_MESSAGE)
    }

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = callbackFlow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val activeDb = db
        if (activeDb == null) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }
        val path = "users/$userId"
        val registration = activeDb.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    close(FirestoreStreamException(path, error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toUserProfileSafe(userId))
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeMatches(userId: String): Flow<List<FirestoreMatch>> = callbackFlow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val activeDb = db
        if (activeDb == null) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val path = "matches"
        val registration = activeDb.collection(path)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    close(FirestoreStreamException(path, error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val matches = snapshot.documents
                        .mapNotNull { it.toFirestoreMatchSafe() }
                        .sortedWith(
                            compareBy<FirestoreMatch> { it.sortOrder }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                    trySend(matches)
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeJoinedMatches(userId: String): Flow<List<JoinedMatchRecord>> = callbackFlow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val activeDb = db
        if (activeDb == null) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val path = "joined_matches"
        val registration = activeDb.collection(path)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    close(FirestoreStreamException(path, error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val joinedRecords = snapshot.documents.mapNotNull { it.toJoinedMatchRecordSafe() }
                    trySend(joinedRecords)
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeTransactions(userId: String): Flow<List<WalletTransaction>> = callbackFlow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val activeDb = db
        if (activeDb == null) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val path = "users/$userId/transactions"
        val registration = activeDb.collection("users").document(userId).collection("transactions")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    close(FirestoreStreamException(path, error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val transactions = snapshot.documents
                        .mapNotNull { it.toWalletTransactionSafe(userId) }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    trySend(transactions)
                }
            }
        awaitClose { registration.remove() }
    }

    fun observeWithdrawalRequests(userId: String): Flow<List<WithdrawalRequest>> = callbackFlow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val activeDb = db
        if (activeDb == null) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val path = "withdrawal_requests"
        val registration = activeDb.collection(path)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    close(FirestoreStreamException(path, error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val requests = snapshot.documents
                        .mapNotNull { it.toWithdrawalRequestSafe(userId) }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    trySend(requests)
                }
            }
        awaitClose { registration.remove() }
    }

    fun observePayments(userId: String): Flow<List<PaymentRecord>> = callbackFlow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val activeDb = db
        if (activeDb == null) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val path = "payments"
        val registration = activeDb.collection(path)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    close(FirestoreStreamException(path, error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val payments = snapshot.documents
                        .mapNotNull { it.toPaymentRecordSafe(userId) }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    trySend(payments)
                }
            }
        awaitClose { registration.remove() }
    }

    suspend fun seedInitialMatchesIfEmpty(): Result<Unit> {
        return try {
            val activeDb = requireDb()
            requireUserId()
            val existing = activeDb.collection("matches")
                .whereIn("status", listOf("upcoming", "live"))
                .limit(1)
                .get()
                .await()

            if (existing.isEmpty) {
                val batch = activeDb.batch()
                ArenaSeedData.matches.forEach { seed ->
                    val docRef = activeDb.collection("matches").document(seed.id)
                    val payload = mapOf(
                        "gameType" to seed.game.displayName,
                        "title" to seed.title,
                        "map" to seed.mapName,
                        "mode" to seed.mode.label,
                        "perspective" to seed.perspective,
                        "dateTime" to seed.dateTimeLabel,
                        "entryFee" to seed.entryFeeInr.toLong(),
                        "prizePool" to seed.prizePoolInr.toLong(),
                        "perKill" to seed.perKillInr.toLong(),
                        "totalSlots" to seed.totalSlots.toLong(),
                        "filledSlots" to seed.filledSlots.toLong(),
                        "adminInGameId" to seed.adminInGameId,
                        "adminInGameName" to seed.adminInGameName,
                        "status" to seed.status,
                        "sortOrder" to seed.sortOrder.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    batch.set(docRef, payload)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "matches", auth?.currentUser)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(
        name: String,
        email: String,
        ffUid: String,
        bgmiId: String,
        fcmToken: String? = null,
    ): Result<Unit> {
        val activeDb = db ?: return Result.failure(IllegalStateException(DETACHED_BACKEND_MESSAGE))
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in before saving profile."))
        val docPath = "users/$uid"
        return try {
            val cleanName = name.trim().take(60)
            val cleanEmail = email.trim().take(120)
            val cleanFfUid = ffUid.trim().take(30)
            val cleanBgmiId = bgmiId.trim().take(30)
            val cleanToken = fcmToken?.trim()?.takeIf { it.isNotEmpty() }?.take(512)
            require(cleanName.isNotEmpty()) { "Player name is required." }

            val userRef = activeDb.collection("users").document(uid)
            val snapshot = userRef.get().await()
            if (!snapshot.exists()) {
                val batch = activeDb.batch()
                val userPayload = mutableMapOf<String, Any>(
                    "uid" to uid,
                    "name" to cleanName,
                    "email" to cleanEmail,
                    "ffUid" to cleanFfUid,
                    "bgmiId" to cleanBgmiId,
                    "depositedBalance" to 150L,
                    "winningBalance" to 100L,
                    "walletBalance" to 250L,
                    "profileCompleted" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanToken != null) {
                    userPayload["fcmToken"] = cleanToken
                }
                batch.set(userRef, userPayload)
                val bonusTxRef = userRef.collection("transactions").document()
                batch.set(
                    bonusTxRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "bonus",
                        "title" to "Arena Welcome Bonus",
                        "subtitle" to "Instant Starter Wallet Credit",
                        "amountInr" to 250L,
                        "credit" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.commit().await()
            } else {
                userRef.update(
                    mapOf(
                        "name" to cleanName,
                        "ffUid" to cleanFfUid,
                        "bgmiId" to cleanBgmiId,
                        "profileCompleted" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath, auth.currentUser)
            Result.failure(e)
        }
    }

    suspend fun updateFcmToken(token: String): Result<Unit> {
        val activeDb = db ?: return Result.failure(IllegalStateException(DETACHED_BACKEND_MESSAGE))
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in to update FCM token."))
        val cleanToken = token.trim().take(512)
        if (cleanToken.isEmpty()) {
            return Result.failure(IllegalArgumentException("FCM token must not be empty."))
        }
        val docPath = "users/$uid"
        return try {
            val userRef = activeDb.collection("users").document(uid)
            val snapshot = userRef.get().await()
            if (snapshot.exists()) {
                userRef.update(
                    mapOf(
                        "fcmToken" to cleanToken,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath, auth.currentUser)
            Result.failure(e)
        }
    }

    suspend fun joinMatchTransaction(
        matchId: String,
        inGameName: String,
        inGameId: String,
    ): Result<String> {
        val activeDb = db ?: return Result.failure(IllegalStateException(DETACHED_BACKEND_MESSAGE))
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in to join a match."))
        val cleanInGameName = inGameName.trim()
        val cleanInGameId = inGameId.trim()
        if (cleanInGameName.length !in 2..30) {
            return Result.failure(IllegalArgumentException("In-Game Name (IGN) must be between 2 and 30 characters."))
        }
        if (cleanInGameId.length !in 2..30) {
            return Result.failure(IllegalArgumentException("In-Game UID / Character ID must be between 2 and 30 characters."))
        }

        val userRef = activeDb.collection("users").document(uid)
        val matchRef = activeDb.collection("matches").document(matchId)
        val joinId = "${matchId}_${uid}"
        val joinRef = activeDb.collection("joined_matches").document(joinId)
        val txRef = userRef.collection("transactions").document()

        return try {
            val joinedMatchTitle = activeDb.runTransaction { transaction ->
                // All Firestore transaction reads MUST precede writes
                val userSnap = transaction.get(userRef)
                val matchSnap = transaction.get(matchRef)
                val joinSnap = transaction.get(joinRef)

                if (!userSnap.exists()) {
                    throw IllegalStateException("Please complete your player profile first.")
                }
                if (userSnap.getBoolean("isBlocked") == true || userSnap.getBoolean("blocked") == true) {
                    throw IllegalStateException("Your account has been blocked by the Admin.")
                }
                if (!matchSnap.exists()) {
                    throw IllegalStateException("Match is no longer available.")
                }
                if (joinSnap.exists()) {
                    throw IllegalStateException("You have already joined this match.")
                }

                val status = matchSnap.getString("status") ?: "upcoming"
                if (status != "upcoming") {
                    throw IllegalStateException("Match registration is closed.")
                }

                val filledSlots = matchSnap.getLong("filledSlots") ?: 0L
                val totalSlots = matchSnap.getLong("totalSlots") ?: 0L
                if (filledSlots >= totalSlots) {
                    throw IllegalStateException("All slots in this room are full.")
                }

                val entryFee = matchSnap.getLong("entryFee") ?: 0L
                val (deposited, winning, totalBalance) = userSnap.resolveBalances()
                if (totalBalance < entryFee) {
                    val shortfall = entryFee - totalBalance
                    throw InsufficientBalanceException(shortfallInr = shortfall.toInt())
                }

                val deductFromDeposit = minOf(deposited, entryFee)
                val remainingFee = entryFee - deductFromDeposit
                val newDeposited = deposited - deductFromDeposit
                val newWinning = (winning - remainingFee).coerceAtLeast(0L)
                val newWalletBalance = newDeposited + newWinning
                val newSlotNumber = filledSlots + 1L

                val title = matchSnap.getString("title") ?: "Custom Match"
                val gameType = matchSnap.getString("gameType") ?: "Free Fire"
                val mapName = matchSnap.getString("map") ?: ""

                // All writes AFTER all reads
                if (entryFee > 0L) {
                    transaction.update(
                        userRef,
                        mapOf(
                            "depositedBalance" to newDeposited,
                            "winningBalance" to newWinning,
                            "walletBalance" to newWalletBalance,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }

                transaction.update(
                    matchRef,
                    mapOf(
                        "filledSlots" to newSlotNumber,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                transaction.set(
                    joinRef,
                    mapOf(
                        "userId" to uid,
                        "matchId" to matchId,
                        "gameType" to gameType,
                        "matchTitle" to title,
                        "ign" to cleanInGameName,
                        "inGameName" to cleanInGameName,
                        "inGameId" to cleanInGameId,
                        "slotNumber" to newSlotNumber,
                        "entryFeePaid" to entryFee,
                        "joinedAt" to FieldValue.serverTimestamp(),
                    )
                )

                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "match_entry",
                        "title" to if (entryFee == 0L) "Free Entry: $title" else "Joined $title",
                        "subtitle" to "$gameType • $mapName • Slot #$newSlotNumber",
                        "amountInr" to entryFee,
                        "credit" to (entryFee == 0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )

                title
            }.await()

            Result.success(joinedMatchTitle)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "joined_matches/$joinId", auth.currentUser)
            Result.failure(e)
        }
    }

    suspend fun leaveMatchTransaction(matchId: String): Result<Unit> {
        val activeDb = db ?: return Result.failure(IllegalStateException(DETACHED_BACKEND_MESSAGE))
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val userRef = activeDb.collection("users").document(uid)
        val matchRef = activeDb.collection("matches").document(matchId)
        val joinId = "${matchId}_${uid}"
        val joinRef = activeDb.collection("joined_matches").document(joinId)
        val txRef = userRef.collection("transactions").document()

        return try {
            activeDb.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                val matchSnap = transaction.get(matchRef)
                val joinSnap = transaction.get(joinRef)

                if (!joinSnap.exists() || !matchSnap.exists() || !userSnap.exists()) {
                    throw IllegalStateException("Registration record not found.")
                }
                if (userSnap.getBoolean("isBlocked") == true || userSnap.getBoolean("blocked") == true) {
                    throw IllegalStateException("Your account has been blocked by the Admin.")
                }

                val status = matchSnap.getString("status") ?: "upcoming"
                if (status != "upcoming") {
                    throw IllegalStateException("Cannot leave a live or completed match.")
                }

                val entryFeePaid = joinSnap.getLong("entryFeePaid") ?: 0L
                val filledSlots = matchSnap.getLong("filledSlots") ?: 0L
                val newFilled = (filledSlots - 1L).coerceAtLeast(0L)
                val (deposited, winning, _) = userSnap.resolveBalances()
                val title = matchSnap.getString("title") ?: "Custom Match"
                val gameType = matchSnap.getString("gameType") ?: "Free Fire"

                transaction.delete(joinRef)
                transaction.update(
                    matchRef,
                    mapOf(
                        "filledSlots" to newFilled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                if (entryFeePaid > 0L) {
                    val newDeposited = deposited + entryFeePaid
                    transaction.update(
                        userRef,
                        mapOf(
                            "depositedBalance" to newDeposited,
                            "winningBalance" to winning,
                            "walletBalance" to (newDeposited + winning),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    transaction.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "match_refund",
                            "title" to "Slot Refund: $title",
                            "subtitle" to "$gameType • Cancelled before start",
                            "amountInr" to entryFeePaid,
                            "credit" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "joined_matches/$joinId", auth.currentUser)
            Result.failure(e)
        }
    }

    suspend fun createPaymentRecord(
        transactionId: String,
        amountInr: Int,
        qrCodeUrl: String? = null,
    ): Result<String> {
        val activeDb = db ?: return Result.failure(IllegalStateException(DETACHED_BACKEND_MESSAGE))
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in before creating a payment."))
        val cleanTxnId = transactionId.trim().take(100)
        val cleanQrUrl = qrCodeUrl?.trim()?.take(1024)?.takeIf { it.isNotEmpty() }
        if (cleanTxnId.length < 3) {
            return Result.failure(IllegalArgumentException("Transaction ID / UTR must be at least 3 characters."))
        }
        if (amountInr !in UpiPaymentHelper.MIN_DEPOSIT_INR..UpiPaymentHelper.MAX_DEPOSIT_INR) {
            return Result.failure(
                IllegalArgumentException(
                    "Payment amount must be between ₹${UpiPaymentHelper.MIN_DEPOSIT_INR} and ₹${UpiPaymentHelper.MAX_DEPOSIT_INR}."
                )
            )
        }
        if (cleanQrUrl != null &&
            !cleanQrUrl.startsWith("https://") &&
            !cleanQrUrl.startsWith("upi://") &&
            !cleanQrUrl.startsWith("gs://")
        ) {
            return Result.failure(IllegalArgumentException("QR code URL must start with https://, upi://, or gs://."))
        }

        val paymentRef = activeDb.collection("payments").document()
        val docPath = "payments/${paymentRef.id}"
        return try {
            val payload = mutableMapOf<String, Any>(
                "transactionId" to cleanTxnId,
                "userId" to uid,
                "amount" to amountInr.toLong(),
                "verificationStatus" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanQrUrl != null) {
                payload["qrCodeUrl"] = cleanQrUrl
            }
            paymentRef.set(payload).await()
            Result.success(paymentRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath, auth.currentUser)
            Result.failure(e)
        }
    }

    suspend fun withdrawWinnings(amountInr: Int, upiId: String): Result<Unit> {
        val activeDb = db ?: return Result.failure(IllegalStateException(DETACHED_BACKEND_MESSAGE))
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val cleanUpi = upiId.trim().take(100)
        if (amountInr < UpiPaymentHelper.MIN_WITHDRAWAL_INR) {
            return Result.failure(
                IllegalArgumentException("Minimum withdrawal amount is ₹${UpiPaymentHelper.MIN_WITHDRAWAL_INR}.")
            )
        }
        if (amountInr > UpiPaymentHelper.MAX_WITHDRAWAL_INR) {
            return Result.failure(
                IllegalArgumentException("Maximum withdrawal per request is ₹${UpiPaymentHelper.MAX_WITHDRAWAL_INR}.")
            )
        }
        if (!UpiPaymentHelper.isValidUpiId(cleanUpi)) {
            return Result.failure(IllegalArgumentException("Enter a valid UPI ID (e.g. username@paytm)."))
        }

        val userRef = activeDb.collection("users").document(uid)
        val withdrawalRef = activeDb.collection("withdrawal_requests").document()
        val txRef = userRef.collection("transactions").document()

        return try {
            activeDb.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                if (!userSnap.exists()) {
                    throw IllegalStateException("Please complete your player profile first.")
                }
                if (userSnap.getBoolean("isBlocked") == true || userSnap.getBoolean("blocked") == true) {
                    throw IllegalStateException("Your account has been blocked by the Admin.")
                }
                val (currentDeposit, currentWinning, totalBalance) = userSnap.resolveBalances()
                val requestedAmount = amountInr.toLong()
                if (totalBalance < requestedAmount) {
                    throw IllegalStateException("Insufficient wallet balance for withdrawal.")
                }

                val deductFromWinning = minOf(currentWinning, requestedAmount)
                val remainingDeduction = requestedAmount - deductFromWinning
                val newWinning = currentWinning - deductFromWinning
                val newDeposited = (currentDeposit - remainingDeduction).coerceAtLeast(0L)
                val newWalletBalance = newDeposited + newWinning

                transaction.update(
                    userRef,
                    mapOf(
                        "depositedBalance" to newDeposited,
                        "winningBalance" to newWinning,
                        "walletBalance" to newWalletBalance,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                transaction.set(
                    withdrawalRef,
                    mapOf(
                        "userId" to uid,
                        "amount" to requestedAmount,
                        "upiId" to cleanUpi,
                        "status" to "pending",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                transaction.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "withdrawal",
                        "title" to "Withdrawal Request",
                        "subtitle" to "UPI: $cleanUpi • Pending Admin Approval",
                        "amountInr" to requestedAmount,
                        "credit" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "withdrawal_requests/${withdrawalRef.id}", auth.currentUser)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth?.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path, auth.currentUser)
        }
    }

    private fun DocumentSnapshot.toFirestoreMatchSafe(): FirestoreMatch? {
        if (!exists()) return null
        return try {
            FirestoreMatch(
                matchId = id,
                gameType = readStringFallback("gameType", "game", "gameName") ?: "Free Fire",
                title = readStringFallback("title", "matchTitle", "name") ?: "Custom Room",
                map = readStringFallback("map", "mapName") ?: "Bermuda",
                mode = readStringFallback("mode", "matchMode") ?: "Solo",
                perspective = readStringFallback("perspective", "format") ?: "Classic",
                dateTime = readStringFallback("dateTime", "schedule", "matchTime") ?: "TBA",
                entryFee = readLongFallback("entryFee", "entry_fee", "fee"),
                prizePool = readLongFallback("prizePool", "prize_pool", "prize"),
                perKill = readLongFallback("perKill", "per_kill", "killReward"),
                totalSlots = readLongFallback("totalSlots", "total_slots", "maxSlots").takeIf { it > 0L } ?: 100L,
                filledSlots = readLongFallback("filledSlots", "filled_slots", "joinedCount"),
                status = (readStringFallback("status") ?: "upcoming").trim().lowercase(Locale.US),
                sortOrder = readLongFallback("sortOrder", "sort_order"),
                winnerId = readCredentialFallback("winnerId", "winner_id", "winnerUid", "winner_uid") ?: "",
                winnerName = readStringFallback("winnerName", "winner_name", "winnerIgn", "winner_ign", "winner") ?: "",
                winnerPrize = readLongFallback("winnerPrize", "winner_prize", "prizeWon", "prize_won", "winningAmount"),
                adminInGameId = readCredentialFallback(
                    "adminInGameId",
                    "admin_in_game_id",
                    "hostInGameId",
                    "host_in_game_id",
                    "adminGameId",
                    "adminUid",
                    "hostUid",
                    "hostId",
                ) ?: "",
                adminInGameName = readStringFallback(
                    "adminInGameName",
                    "admin_in_game_name",
                    "hostInGameName",
                    "host_in_game_name",
                    "adminIgn",
                    "hostIgn",
                    "adminName",
                    "hostName",
                ) ?: "",
                matchStartTime = readMatchStartTimeSafe("matchStartTime", "match_start_time", "startTime", "start_time"),
                createdAt = readTimestampSafe("createdAt"),
                updatedAt = readTimestampSafe("updatedAt"),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.readCredentialFallback(vararg keys: String): String? {
        for (key in keys) {
            when (val value = get(key)) {
                is String -> if (value.isNotBlank()) return value.trim()
                is Long -> return value.toString()
                is Int -> return value.toString()
                is Double -> {
                    val asLong = value.toLong()
                    return if (value == asLong.toDouble()) asLong.toString() else value.toString()
                }
                is Number -> return value.toLong().toString()
            }
        }
        return null
    }

    private fun DocumentSnapshot.readStringFallback(vararg keys: String): String? {
        for (key in keys) {
            val value = get(key)
            if (value is String && value.isNotBlank()) {
                return value.trim()
            }
        }
        return null
    }

    private fun DocumentSnapshot.readLongFallback(vararg keys: String): Long {
        for (key in keys) {
            when (val raw = get(key)) {
                is Number -> return raw.toLong()
                is String -> {
                    val digits = raw.filter { it.isDigit() }
                    val parsed = digits.toLongOrNull()
                    if (parsed != null) return parsed
                }
            }
        }
        return 0L
    }

    private fun DocumentSnapshot.readLongNullable(key: String): Long? {
        return when (val raw = get(key)) {
            is Number -> raw.toLong()
            is String -> raw.filter { it.isDigit() }.toLongOrNull()
            else -> null
        }
    }

    private fun DocumentSnapshot.resolveBalances(): Triple<Long, Long, Long> {
        val rawWallet = readLongNullable("walletBalance")?.coerceAtLeast(0L)
        val rawDeposited = readLongNullable("depositedBalance")?.coerceAtLeast(0L)
        val rawWinning = readLongNullable("winningBalance")?.coerceAtLeast(0L)

        return if (rawWallet != null) {
            if (rawDeposited == null && rawWinning == null) {
                Triple(rawWallet, 0L, rawWallet)
            } else {
                val dep = rawDeposited ?: 0L
                val win = rawWinning ?: 0L
                if (dep + win == rawWallet) {
                    Triple(dep, win, rawWallet)
                } else {
                    // Admin updated walletBalance directly; reflect it as the authoritative balance.
                    val reconciledWinning = minOf(win, rawWallet)
                    val reconciledDeposited = (rawWallet - reconciledWinning).coerceAtLeast(0L)
                    Triple(reconciledDeposited, reconciledWinning, rawWallet)
                }
            }
        } else {
            val dep = rawDeposited ?: 0L
            val win = rawWinning ?: 0L
            Triple(dep, win, dep + win)
        }
    }

    private fun DocumentSnapshot.toUserProfileSafe(fallbackUid: String): UserProfile? {
        if (!exists()) return null
        return try {
            val fcm = readStringFallback("fcmToken")
            val (deposited, winning, total) = resolveBalances()
            UserProfile(
                uid = readStringFallback("uid") ?: fallbackUid,
                name = readStringFallback("name") ?: "",
                email = readStringFallback("email") ?: "",
                ffUid = readStringFallback("ffUid") ?: "",
                bgmiId = readStringFallback("bgmiId") ?: "",
                depositedBalance = deposited,
                winningBalance = winning,
                walletBalance = total,
                profileCompleted = getBoolean("profileCompleted") ?: false,
                fcmToken = fcm,
                isBlocked = getBoolean("isBlocked") ?: (getBoolean("blocked") ?: false),
                createdAt = readTimestampSafe("createdAt"),
                updatedAt = readTimestampSafe("updatedAt"),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.toJoinedMatchRecordSafe(): JoinedMatchRecord? {
        if (!exists()) return null
        return try {
            val resolvedName = readStringFallback("inGameName", "in_game_name", "ign") ?: ""
            val resolvedId = readCredentialFallback(
                "inGameId",
                "in_game_id",
                "gameUid",
                "game_uid",
                "characterId",
                "character_id",
                "playerUid",
                "player_uid",
            ) ?: ""
            JoinedMatchRecord(
                joinId = id,
                userId = readStringFallback("userId") ?: "",
                matchId = readStringFallback("matchId") ?: "",
                gameType = readStringFallback("gameType", "game") ?: "Free Fire",
                matchTitle = readStringFallback("matchTitle", "title") ?: "Custom Room",
                ign = resolvedName,
                inGameName = resolvedName,
                inGameId = resolvedId,
                slotNumber = readLongFallback("slotNumber", "slot"),
                entryFeePaid = readLongFallback("entryFeePaid", "entryFee"),
                joinedAt = readTimestampSafe("joinedAt"),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.toWalletTransactionSafe(fallbackUid: String): WalletTransaction? {
        if (!exists()) return null
        return try {
            val rawType = readStringFallback("type") ?: "general"
            val normalizedType = rawType.trim().lowercase(Locale.US)
            val isPrizeType = normalizedType in setOf(
                "winnings",
                "prize",
                "match_winnings",
                "match_prize",
                "reward",
                "win",
            )
            val defaultTitle = if (isPrizeType) "Match Winnings / Prize" else "Transaction"
            val defaultSubtitle = if (isPrizeType) "Tournament Prize Credited by Admin" else ""
            val defaultCredit = normalizedType !in setOf("withdrawal", "match_entry", "debit")

            WalletTransaction(
                id = id,
                userId = readStringFallback("userId") ?: fallbackUid,
                type = rawType,
                title = readStringFallback("title") ?: defaultTitle,
                subtitle = readStringFallback("subtitle", "description", "matchTitle") ?: defaultSubtitle,
                referenceId = readStringFallback("referenceId", "matchId"),
                amountInr = readLongFallback("amountInr", "amount"),
                credit = getBoolean("credit") ?: defaultCredit,
                createdAt = readTimestampSafe("createdAt"),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.toWithdrawalRequestSafe(fallbackUid: String): WithdrawalRequest? {
        if (!exists()) return null
        return try {
            val amt = readLongFallback("amount", "amountInr")
            WithdrawalRequest(
                id = id,
                userId = readStringFallback("userId") ?: fallbackUid,
                userName = readStringFallback("userName") ?: "",
                upiId = readStringFallback("upiId") ?: "",
                amount = amt,
                amountInr = amt,
                status = (readStringFallback("status") ?: "pending").trim().lowercase(Locale.US),
                createdAt = readTimestampSafe("createdAt"),
                updatedAt = readTimestampSafe("updatedAt"),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.toPaymentRecordSafe(fallbackUid: String): PaymentRecord? {
        if (!exists()) return null
        return try {
            PaymentRecord(
                id = id,
                transactionId = readStringFallback("transactionId") ?: "",
                userId = readStringFallback("userId") ?: fallbackUid,
                amount = readLongFallback("amount"),
                qrCodeUrl = readStringFallback("qrCodeUrl") ?: "",
                verificationStatus = (readStringFallback("verificationStatus") ?: "pending").trim().lowercase(Locale.US),
                createdAt = readTimestampSafe("createdAt"),
                updatedAt = readTimestampSafe("updatedAt"),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.readMatchStartTimeSafe(vararg keys: String): Timestamp? {
        for (key in keys) {
            val parsed = try {
                when (val raw = get(key, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)) {
                    is Timestamp -> raw
                    is Date -> Timestamp(raw)
                    is Number -> {
                        val value = raw.toLong()
                        if (value > 0L) {
                            val millis = if (value < 10_000_000_000L) value * 1000L else value
                            Timestamp(Date(millis))
                        } else {
                            null
                        }
                    }
                    is String -> {
                        val trimmed = raw.trim()
                        val asLong = trimmed.toLongOrNull()
                        if (asLong != null && asLong > 0L) {
                            val millis = if (asLong < 10_000_000_000L) asLong * 1000L else asLong
                            Timestamp(Date(millis))
                        } else {
                            parseIsoTimestamp(trimmed)
                        }
                    }
                    else -> null
                }
            } catch (_: Exception) {
                null
            }
            if (parsed != null) return parsed
        }
        return null
    }

    private fun parseIsoTimestamp(raw: String): Timestamp? {
        if (raw.isBlank()) return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = sdf.parse(raw)
                if (date != null) return Timestamp(date)
            } catch (_: Exception) {
                // Try next format
            }
        }
        return null
    }

    private fun DocumentSnapshot.readTimestampSafe(key: String): Timestamp? {
        return try {
            when (val raw = get(key, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)) {
                is Timestamp -> raw
                is Number -> Timestamp(raw.toLong() / 1000L, 0)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val DETACHED_BACKEND_MESSAGE =
            "Firebase backend is currently detached. Add a new google-services.json configuration to reconnect."
    }
}

class FirestoreStreamException(
    val collectionPath: String,
    cause: Throwable,
) : RuntimeException(cause.localizedMessage ?: "Firestore stream failed at $collectionPath", cause)

class InsufficientBalanceException(val shortfallInr: Int) :
    IllegalStateException("Need ₹$shortfallInr more in your wallet to join.")
