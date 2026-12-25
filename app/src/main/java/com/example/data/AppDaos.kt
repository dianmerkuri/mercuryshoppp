package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users WHERE isAdmin = 0 ORDER BY name ASC")
    fun getAllMembers(): Flow<List<User>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersList(): List<User>

    @Query("UPDATE users SET passwordHash = :newHash WHERE email = :email")
    suspend fun updatePassword(email: String, newHash: String)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products")
    suspend fun getAllProductsList(): List<Product>

    @Query("SELECT * FROM products WHERE name = :name LIMIT 1")
    suspend fun getProductByName(name: String): Product?

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Int)

    @Query("DELETE FROM products")
    suspend fun clearAllProducts()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders")
    suspend fun getAllOrdersList(): List<Order>

    @Query("SELECT * FROM orders WHERE userEmail = :userEmail ORDER BY createdAt DESC")
    fun getOrdersForUser(userEmail: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: String): Order?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Update
    suspend fun updateOrder(order: Order)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrderById(id: String)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments ORDER BY timestamp DESC")
    fun getAllComments(): Flow<List<Comment>>

    @Query("SELECT * FROM comments WHERE isApproved = 1 ORDER BY timestamp DESC")
    fun getApprovedComments(): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Update
    suspend fun updateComment(comment: Comment)

    @Query("DELETE FROM comments WHERE id = :id")
    suspend fun deleteCommentById(id: Int)

    @Query("DELETE FROM comments")
    suspend fun clearAllComments()
}

@Dao
interface AppContentDao {
    @Query("SELECT * FROM app_content WHERE id = 1 LIMIT 1")
    fun getAppContent(): Flow<AppContent?>

    @Query("SELECT * FROM app_content WHERE id = 1 LIMIT 1")
    suspend fun getAppContentSync(): AppContent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppContent(content: AppContent)
}

@Dao
interface EmailLogDao {
    @Query("SELECT * FROM email_logs ORDER BY timestamp DESC")
    fun getEmailLogs(): Flow<List<EmailLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmailLog(log: EmailLog)
}

@Dao
interface BankChannelDao {
    @Query("SELECT * FROM bank_channels ORDER BY id ASC")
    fun getAllBankChannels(): Flow<List<BankChannel>>

    @Query("SELECT * FROM bank_channels ORDER BY id ASC")
    suspend fun getAllBankChannelsSync(): List<BankChannel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankChannel(channel: BankChannel)

    @Query("DELETE FROM bank_channels WHERE id = :id")
    suspend fun deleteBankChannelById(id: Int)
}
