package com.gym.core.database.di

import android.content.Context
import androidx.room.Room
import com.gym.core.database.DefaultTemplates
import com.gym.core.database.GymDatabase
import com.gym.core.database.backup.BackupManager
import com.gym.core.database.dao.CoachClientDao
import com.gym.core.database.entity.CoachClientEntity
import com.gym.core.database.migration.GymDatabaseMigrations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// [START:TASK-024] Thread-safe single-run database seeder with Mutex and one-time demo client flag
private val seedMutex = Mutex()
private val dbInitScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private const val PREFS_NAME = "gym_db_seed_prefs"
private const val KEY_DEMO_CLIENTS_SEEDED = "demo_coach_clients_seeded"

val databaseModule = module {
    single<GymDatabase> {
        val context = androidContext()
        val db = Room.databaseBuilder(
            context,
            GymDatabase::class.java,
            "gym_tracker.db"
        )
            // [AI-TASK:TASK-025] Incremental migrations preserving user history + downgrade protection
            .addMigrations(*GymDatabaseMigrations.ALL_MIGRATIONS)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()

        // Единый потокобезопасный посев базового каталога и стартовых программ (без гонки 3 корутин)
        dbInitScope.launch {
            seedMutex.withLock {
                DefaultTemplates.seedDefaultDataIfEmpty(
                    context = context,
                    exerciseDao = db.exerciseDao(),
                    templateDao = db.templateDao(),
                    workoutPlanDao = db.workoutPlanDao()
                )
                seedDemoCoachClientsOnce(context, db.coachClientDao())
            }
        }

        db
    }

    single { get<GymDatabase>().exerciseDao() }
    single { get<GymDatabase>().templateDao() }
    single { get<GymDatabase>().workoutDao() }
    single { get<GymDatabase>().equipmentSettingsDao() }
    single { get<GymDatabase>().coachAndReviewDao() }
    single { get<GymDatabase>().userProfileDao() }
    single { get<GymDatabase>().coachClientDao() }
    single { get<GymDatabase>().workoutPlanDao() }
    // [AI-TASK:TASK-042] Body measurement DAO provider
    single { get<GymDatabase>().bodyMeasurementDao() }
    // [AI-TASK:TASK-026] Inject exerciseDao into BackupManager for foreign-key validation
    single { BackupManager(get(), get(), get(), get(), get()) }
}

private suspend fun seedDemoCoachClientsOnce(context: Context, dao: CoachClientDao) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    if (prefs.getBoolean(KEY_DEMO_CLIENTS_SEEDED, false)) return

    if (dao.getClientCount() == 0) {
        val now = System.currentTimeMillis()
        dao.insertClients(
            listOf(
                CoachClientEntity(
                    id = "client_1",
                    name = "Алексей Смирнов",
                    phone = "+7 (999) 111-22-33",
                    goal = "Набор массы + Жим 100 кг",
                    notes = "Без резких движений в плече, умеренный RPE",
                    totalSessions = 10,
                    completedSessions = 8,
                    assignedProgramTitle = "Грудь + Трицепс (Push)",
                    createdAt = now - 14 * 86400000L,
                    updatedAt = now - 86400000L
                ),
                CoachClientEntity(
                    id = "client_2",
                    name = "Екатерина Васильева",
                    phone = "+7 (916) 444-55-66",
                    goal = "Снижение жировой массы и рельеф",
                    notes = "Колени здоровы, акцент на ягодичные мосты и присед",
                    totalSessions = 12,
                    completedSessions = 5,
                    assignedProgramTitle = "Сплит Верх / Низ (Upper / Lower)",
                    createdAt = now - 20 * 86400000L,
                    updatedAt = now - 2 * 86400000L
                ),
                CoachClientEntity(
                    id = "client_3",
                    name = "Дмитрий Орлов",
                    phone = "+7 (903) 777-88-99",
                    goal = "Пауэрлифтинг / Силовой прогресс",
                    notes = "Подготовка к нормативам, тяжелая база",
                    totalSessions = 8,
                    completedSessions = 8,
                    assignedProgramTitle = "Силовой фулбоди 3x5",
                    createdAt = now - 30 * 86400000L,
                    updatedAt = now - 3 * 86400000L
                )
            )
        )
    }
    prefs.edit().putBoolean(KEY_DEMO_CLIENTS_SEEDED, true).apply()
}
// [END:TASK-024]
