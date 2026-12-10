package com.tavernroulette.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tavernroulette.app.domain.model.DrinkIntensity
import com.tavernroulette.app.domain.model.PartyPrompt
import com.tavernroulette.app.domain.model.PromptCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "custom_dares")
data class CustomDareEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val text: String,
    val shots: Int = 1,
    val intensity: String = DrinkIntensity.PARTY.name,
    val category: String = PromptCategory.LIVE_PENALTY.name
) {
    fun toPartyPrompt(): PartyPrompt = PartyPrompt(
        id = "custom_$id",
        category = runCatching { PromptCategory.valueOf(category) }.getOrDefault(PromptCategory.LIVE_PENALTY),
        actionType = if (shots >= 2) "DOUBLE_SHOT" else "DRINK",
        intensity = runCatching { DrinkIntensity.valueOf(intensity) }.getOrDefault(DrinkIntensity.PARTY),
        shots = shots,
        titleHe = title,
        titleEn = title,
        textHe = text,
        textEn = text,
        isCustom = true
    )
}

@Dao
interface CustomDareDao {
    @Query("SELECT * FROM custom_dares ORDER BY id DESC")
    fun observeAll(): Flow<List<CustomDareEntity>>

    @Query("SELECT * FROM custom_dares ORDER BY id DESC")
    suspend fun getAllOnce(): List<CustomDareEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dare: CustomDareEntity): Long

    @Delete
    suspend fun delete(dare: CustomDareEntity)
}

@Database(entities = [CustomDareEntity::class], version = 1, exportSchema = false)
abstract class TavernDatabase : RoomDatabase() {
    abstract fun customDareDao(): CustomDareDao

    companion object {
        @Volatile
        private var instance: TavernDatabase? = null

        fun getInstance(context: Context): TavernDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TavernDatabase::class.java,
                    "tavern_roulette.db"
                ).build().also { instance = it }
            }
        }
    }
}
