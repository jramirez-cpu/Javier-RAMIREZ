package com.example.room

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- ENTITIES ---

@Entity(tableName = "sesiones")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val dateString: String,
    val xpGained: Int,
    val totalVolumeKg: Double,
    val totalSeries: Int,
    val musclesWorked: String // Saving as comma-separated string: "pecho,triceps"
)

@Entity(tableName = "peso")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String,
    val weightKg: Double
)

@Entity(tableName = "snapshots_mensuales")
data class MonthlySnapshotEntity(
    @PrimaryKey val monthString: String, // Prefix: "2026-05"
    val totalSessions: Int,
    val totalSets: Int,
    val totalVolume: Double,
    val totalXp: Int,
    val weightDelta: Double,
    val mostTrainedMuscle: String,
    val leastTrainedMuscle: String,
    val recommendation: String
)

@Entity(tableName = "volumen_muscular_por_mes")
data class MonthlyMuscleVolumeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val monthString: String, // e.g., "2026-05"
    val muscle: String,      // e.g., "pecho"
    val seriesCount: Int
)

// --- DAO ---

@Dao
interface FitTrackDao {
    // Sesiones
    @Query("SELECT * FROM sesiones ORDER BY id DESC")
    fun getAllSessionsFlow(): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM sesiones")
    suspend fun clearSessions()

    // Peso
    @Query("SELECT * FROM peso ORDER BY id ASC")
    fun getAllWeightLogsFlow(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(weight: WeightLogEntity)

    @Query("DELETE FROM peso")
    suspend fun clearWeightLogs()

    // Snapshots Mensuales
    @Query("SELECT * FROM snapshots_mensuales ORDER BY monthString DESC")
    fun getAllSnapshotsFlow(): Flow<List<MonthlySnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: MonthlySnapshotEntity)

    @Query("DELETE FROM snapshots_mensuales")
    suspend fun clearSnapshots()

    // Volumen Muscular por Mes
    @Query("SELECT * FROM volumen_muscular_por_mes ORDER BY id DESC")
    fun getAllMuscleVolumesFlow(): Flow<List<MonthlyMuscleVolumeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMuscleVolume(vol: MonthlyMuscleVolumeEntity)

    @Query("DELETE FROM volumen_muscular_por_mes")
    suspend fun clearMuscleVolumes()
}

// --- DATABASE ---

@Database(
    entities = [
        WorkoutSessionEntity::class,
        WeightLogEntity::class,
        MonthlySnapshotEntity::class,
        MonthlyMuscleVolumeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FitTrackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fittrack_sqlite_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
