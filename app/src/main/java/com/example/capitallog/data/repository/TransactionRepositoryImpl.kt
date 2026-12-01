package com.example.capitallog.data.repository

import com.example.capitallog.data.remote.TransactionDocument
import com.example.capitallog.data.remote.toDocument
import com.example.capitallog.data.remote.toDomain
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

// SIS7 Step 4. FirebaseFirestore и FirebaseAuth приходят из Koin (firebaseModule).
// Всё «висит» на uid: users/{uid}/transactions.
class TransactionRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : TransactionRepository {

    private fun transactions(uid: String) =
        db.collection("users").document(uid).collection("transactions")

    private fun currentTransactions() =
        transactions(checkNotNull(auth.currentUser) { "User is not signed in" }.uid)

    // uid как поток: меняется при входе/выходе. Нужен, чтобы после смены
    // аккаунта список сам переключился на данные нового пользователя.
    private fun userIdFlow(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeTransactions(): Flow<List<Transaction>> =
        userIdFlow()
            .distinctUntilChanged()
            .flatMapLatest { uid ->
                if (uid == null) {
                    flowOf(emptyList())
                } else {
                    // snapshots() — живой слушатель Firestore в виде Flow.
                    transactions(uid)
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .snapshots()
                        .rethrowFirestoreErrors()
                        .map { snapshot ->
                            snapshot.toObjects(TransactionDocument::class.java).map { it.toDomain() }
                        }
                }
            }

    // Важно: snapshots() сообщает об ошибке (например, PERMISSION_DENIED) через cancel(),
    // то есть как CancellationException. Оператор catch такие исключения не ловит,
    // и экран молча показал бы пустой список. Достаём настоящую ошибку Firestore
    // и бросаем её дальше — тогда catch во ViewModel покажет состояние Error.
    private fun <T> Flow<T>.rethrowFirestoreErrors(): Flow<T> = flow {
        try {
            collect { emit(it) }
        } catch (e: CancellationException) {
            val cause = e.cause
            if (cause is FirebaseFirestoreException) throw cause else throw e
        }
    }

    override suspend fun addTransaction(transaction: Transaction) {
        currentTransactions().add(transaction.toDocument()).await()
    }

    // update() меняет только перечисленные поля — createdAt остаётся прежним,
    // поэтому отредактированная операция не «прыгает» в начало списка.
    override suspend fun updateTransaction(transaction: Transaction) {
        val document = transaction.toDocument()
        currentTransactions().document(transaction.id).update(
            mapOf(
                "title" to document.title,
                "category" to document.category,
                "amount" to document.amount,
                "date" to document.date,
                "note" to document.note,
                "type" to document.type,
            ),
        ).await()
    }

    override suspend fun deleteTransaction(id: String) {
        currentTransactions().document(id).delete().await()
    }
}
