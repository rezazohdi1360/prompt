package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leitner_cards")
data class LeitnerCardEntity(
  @PrimaryKey val promptId: Int,
  val boxLevel: Int = 0,
  val nextReviewAtMillis: Long = 0L,
  val lastReviewedAtMillis: Long = 0L,
  val reviewCount: Int = 0,
  val isRemoved: Boolean = false,
)
