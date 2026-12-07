package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LeitnerDao {
  @Query("SELECT * FROM leitner_cards")
  fun observeAllCards(): Flow<List<LeitnerCardEntity>>

  @Query("SELECT * FROM leitner_cards WHERE promptId = :promptId LIMIT 1")
  suspend fun getCard(promptId: Int): LeitnerCardEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCard(card: LeitnerCardEntity)

  @Query(
    "UPDATE leitner_cards SET isRemoved = 0, boxLevel = 0, nextReviewAtMillis = 0 WHERE promptId = :promptId"
  )
  suspend fun restoreCard(promptId: Int)

  @Query("DELETE FROM leitner_cards")
  suspend fun clearAll()
}
