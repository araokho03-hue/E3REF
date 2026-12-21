package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DiscoveryDao {

    @Query("SELECT * FROM discoveries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DiscoveryEntity>>

    @Query("SELECT * FROM discoveries WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<DiscoveryEntity>>

    @Query("SELECT * FROM discoveries WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<DiscoveryEntity?>

    @Query("SELECT * FROM discoveries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DiscoveryEntity?

    @Query("SELECT COUNT(*) FROM discoveries")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DiscoveryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DiscoveryEntity>)

    @Query("UPDATE discoveries SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM discoveries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM discoveries")
    suspend fun deleteAll()

    @Query("SELECT * FROM chat_messages WHERE discoveryId = :discoveryId ORDER BY timestamp ASC")
    fun observeChatForDiscovery(discoveryId: Long): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE discoveryId = :discoveryId")
    suspend fun clearChatForDiscovery(discoveryId: Long)
}
