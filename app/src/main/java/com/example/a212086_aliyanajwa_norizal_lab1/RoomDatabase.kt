package com.example.a212086_aliyanajwa_norizal_project1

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val title: String,
    val subtitle: String,
    val amount: String
)

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY id DESC")
    fun getAllActivities(): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertActivity(activity: ActivityEntity)

    @Delete
    fun deleteActivity(activity: ActivityEntity)
}

@Database(entities = [ActivityEntity::class], version = 1, exportSchema = false)
abstract class GrabKampusDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile
        private var INSTANCE: GrabKampusDatabase? = null

        fun getDatabase(context: Context): GrabKampusDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GrabKampusDatabase::class.java,
                    "grabkampus_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}