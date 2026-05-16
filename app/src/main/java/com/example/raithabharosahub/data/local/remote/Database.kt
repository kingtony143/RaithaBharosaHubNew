package com.example.raithabharosahub.data.local.remote

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "farmer_profile")
data class FarmerProfile(
    @PrimaryKey val username: String,
    val primaryCrop: String,
    val location: String = "Bengaluru" // Added location field
)

@Entity(tableName = "crop_history")
data class CropHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val season: String,
    val crop: String,
    val yield: String,
    val nitrogen: Int = 0,
    val phosphorus: Int = 0,
    val potassium: Int = 0
)

@Dao
interface RaithaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registerUser(profile: FarmerProfile)

    @Query("SELECT * FROM farmer_profile WHERE username = :username LIMIT 1")
    suspend fun loginUser(username: String): FarmerProfile?

    @Insert
    suspend fun addHistory(history: CropHistory)

    @Delete
    suspend fun deleteHistory(history: CropHistory)

    @Query("SELECT * FROM crop_history WHERE username = :username ORDER BY id DESC")
    fun getHistory(username: String): Flow<List<CropHistory>>
}

@Database(entities = [FarmerProfile::class, CropHistory::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun raithaDao(): RaithaDao
}
