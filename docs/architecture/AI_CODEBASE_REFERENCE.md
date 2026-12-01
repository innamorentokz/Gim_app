# Gym Workout Tracker — AI Codebase Symbol & API Reference

> **Auto-Generated AI Architecture & Symbol Index (TASK-032)**  
> **Total Analyzed Kotlin Files:** 132 across 11 modules.  
> **Rule Policy:** Must be regenerated via `scripts/generate_ai_codebase_reference.py` after each release and architectural change.

## 1. Architectural Module Overview

| Module | Target Layer | Primary Responsibilities & Key Contracts |
|---|---|---|
| `:core:model` | Pure Domain (No Android SDK) | Domain entities (`UserProfile`, `Workout`, `Exercise`, `Set`, `Template`), repository interfaces (`com.gym.core.model.repository.*`), `SmartProgressionEngine`, `AnalyticsCalculator` |
| `:core:database` | Data Persistence | Room Database v10 (`GymDatabase`), `@Entity`, `@Dao`, TypeConverters, Transactional Seeds (`DefaultTemplates`, `DefaultExercises`) |
| `:core:data` | Data Implementation | Repository implementations (`OfflineFirstWorkoutRepository`, `OfflineFirstTemplateRepository`, etc.), DI `dataModule` |
| `:core:ui` | Design System & Theme | Tactical Iron Hex UI theme, `GymIcons`, `GymVectors`, dialogs (`PlateCalculatorDialog`, `ExerciseDetailSheet`, `SetEditDialog`), reusable components |
| `:feature:onboarding` | Feature | 3-step athlete onboarding (`OnboardingViewModel`), auth & password hashing (`AuthViewModel`), equipment calibration (`SettingsViewModel`) |
| `:feature:templates` | Feature | Workout template builder & superset editor (`TemplatesViewModel`, `TemplateEditorScreen`) |
| `:feature:exercises` | Feature | Exercise catalog, filters & custom exercise creation (`ExercisesViewModel`, `ExercisesScreen`, `CreateExerciseDialog`) |
| `:feature:workout` | Feature | Live workout tracking (`WorkoutViewModel`, `LiveWorkoutScreen`), Foreground timer service (`RestTimerService`), history & summaries |
| `:feature:analytics` | Feature | 1RM Epley charts, tonnage distribution, PPL balance, PR trophy wall (`AnalyticsViewModel`, `AnalyticsScreen`) |
| `:feature:coach` | Feature | Coach CRM portal, student athlete review, Media3 ExoPlayer video technique audit (`CoachViewModel`, `CoachReviewScreen`) |
| `:app` | Application Root | DI orchestration (`appModule`, `dataModule`), Navigation host (`GymNavHost`), activity lifecycle & WorkManager reminders |

---

## 2. Table of Contents by Module

- [:app](#module-app) (5 files)
- [:core:data](#module-coredata) (10 files)
- [:core:database](#module-coredatabase) (20 files)
- [:core:model](#module-coremodel) (35 files)
- [:core:ui](#module-coreui) (11 files)
- [:feature:analytics](#module-featureanalytics) (8 files)
- [:feature:coach](#module-featurecoach) (6 files)
- [:feature:exercises](#module-featureexercises) (4 files)
- [:feature:onboarding](#module-featureonboarding) (15 files)
- [:feature:templates](#module-featuretemplates) (7 files)
- [:feature:workout](#module-featureworkout) (11 files)

## Module `:app` <a id="module-app"></a>
**Source Files:** 5

### Package `com.gym.tracker`
#### 📄 [`GymApp.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/app/src/main/kotlin/com/gym/tracker/GymApp.kt)
**Declarations:**
- `class GymApp : Application(), KoinComponent`
**Key Functions / Procedures:**
- `fun onCreate(): Unit`
- `fun setupUncaughtExceptionHandler(): Unit`
- `fun scheduleWorkoutReminders(): Unit`

#### 📄 [`MainActivity.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/app/src/main/kotlin/com/gym/tracker/MainActivity.kt)
**Declarations:**
- `class MainActivity : ComponentActivity()`
**Key Functions / Procedures:**
- `fun onCreate(savedInstanceState: Bundle?): Unit`

#### 📄 [`MainViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/app/src/main/kotlin/com/gym/tracker/MainViewModel.kt)
**Declarations:**
- `class MainUiState`
- `class MainViewModel : ViewModel()`
**Key Functions / Procedures:**
- `fun recordScreenView(screen: String): Unit`
- `fun recordFriction(type: String, targetElement: String, screen: String, detail: String = ""): Unit`

### Package `com.gym.tracker.navigation`
#### 📄 [`GymNavHost.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/app/src/main/kotlin/com/gym/tracker/navigation/GymNavHost.kt)
**Declarations:**
- `object Destinations`
- `class NavigationItemData`
**Key Functions / Procedures:**
- `fun templateEditorRoute(templateId: Long): Unit`
- `fun exercisePickerRoute(target: String = "template"): Unit`
- `fun workoutSummaryRoute(workoutId: Long): Unit`
- `fun GymNavHost(navController: NavHostController, modifier: Modifier = Modifier, mainViewModel: MainViewModel = koinViewModel(): Unit`
- `fun GymBottomNavigationBar(currentRoute: String?, targetArg: String?, isCoach: Boolean, onNavigate: (String): Unit`

### Package `com.gym.tracker.reminder`
#### 📄 [`WorkoutReminderWorker.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/app/src/main/kotlin/com/gym/tracker/reminder/WorkoutReminderWorker.kt)
**Declarations:**
- `class WorkoutReminderWorker : CoroutineWorker(context, params), KoinComponent`
**Key Functions / Procedures:**
- `fun doWork(): Result`
- `fun sendReminderNotification(): Unit`

## Module `:core:data` <a id="module-coredata"></a>
**Source Files:** 10

### Package `com.gym.core.data.repository`
#### 📄 [`OfflineFirstBackupRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstBackupRepository.kt)
**Declarations:**
- `class OfflineFirstBackupRepository : BackupRepository`
**Key Functions / Procedures:**
- `fun exportBackupJson(): String`
- `fun exportWorkoutsCsv(): String`
- `fun importBackupJson(jsonString: String): Result<BackupImportSummary>`

#### 📄 [`OfflineFirstBodyMeasurementRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstBodyMeasurementRepository.kt)
**Declarations:**
- `class OfflineFirstBodyMeasurementRepository : BodyMeasurementRepository`
**Key Functions / Procedures:**
- `fun getAllMeasurementsFlow(userId: String): Flow<List<BodyMeasurement>>`
- `fun getLatestMeasurement(userId: String): BodyMeasurement?`
- `fun insertMeasurement(measurement: BodyMeasurement): Long`
- `fun deleteMeasurement(id: Long): Unit`

#### 📄 [`OfflineFirstCoachRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstCoachRepository.kt)
**Declarations:**
- `class OfflineFirstCoachRepository : CoachRepository`
**Key Functions / Procedures:**
- `fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>>`
- `fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?>`
- `fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int): Long`
- `fun submitCoachReview(reviewId: Long, setId: Long, localVideoUri: String, feedbackComment: String, coachRating: Int, coachName: String): Unit`
- `fun getClientsFlow(): Flow<List<CoachClient>>`
- `fun getClientById(id: String): CoachClient?`
- `fun saveClient(client: CoachClient): Unit`
- `fun deleteClient(id: String): Unit`
- `fun incrementCompletedSession(id: String, timestamp: Long): Unit`
- `fun getClientCount(): Int`
- `fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>>`
- `fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>>`
- `fun saveAssignment(assignment: CoachAssignment): Long`

#### 📄 [`OfflineFirstExerciseRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstExerciseRepository.kt)
**Declarations:**
- `class OfflineFirstExerciseRepository : ExerciseRepository`
**Key Functions / Procedures:**
- `fun getAllExercises(): Flow<List<Exercise>>`
- `fun getActiveExercises(): Flow<List<Exercise>>`
- `fun getAllExercisesList(): List<Exercise>`
- `fun getExerciseById(id: Long): Exercise?`
- `fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>>`
- `fun searchExercises(query: String): Flow<List<Exercise>>`
- `fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?): Unit`
- `fun updateExerciseMaxWeight(id: Long, maxWeight: Double?): Unit`
- `fun insertExercise(exercise: Exercise): Long`
- `fun deleteCustomExercise(id: Long): Unit`

#### 📄 [`OfflineFirstTelemetryRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstTelemetryRepository.kt)
**Declarations:**
- `class OfflineFirstTelemetryRepository`
**Key Functions / Procedures:**
- `fun recordEvent(event: TelemetryRecord): Unit`
- `fun exportTelemetryJsonl(): String`
- `fun clearTelemetryLogs(): Unit`
- `fun getTelemetryEventCount(): Int`
- `fun getSessionId(): String`
- `fun writeRecordToFile(event: TelemetryRecord): Unit`
- `fun formatTelemetryRecordToJson(event: TelemetryRecord, activeSessionId: String): String`
- `fun formatJsonValue(v: Any?): String`
- `fun escapeJson(str: String): String`

#### 📄 [`OfflineFirstTelemetryRepositoryTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/test/kotlin/com/gym/core/data/repository/OfflineFirstTelemetryRepositoryTest.kt)
**Declarations:**
- `class OfflineFirstTelemetryRepositoryTest`

#### 📄 [`OfflineFirstTemplateRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstTemplateRepository.kt)
**Declarations:**
- `class OfflineFirstTemplateRepository : TemplateRepository`
**Key Functions / Procedures:**
- `fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>>`
- `fun getTemplateWithExercises(templateId: Long): WorkoutTemplate?`
- `fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExercise: Exercise): Unit`
- `fun syncWorkoutStructureToTemplate(templateId: Long, workoutExercises: List<WorkoutExercise>): Unit`
- `fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long`
- `fun deleteTemplate(id: Long): Unit`
- `fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int): Int`
- `fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?>`
- `fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>>`
- `fun setActivePlan(planId: Long): Unit`

#### 📄 [`OfflineFirstUserProfileRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstUserProfileRepository.kt)
**Declarations:**
- `class OfflineFirstUserProfileRepository : UserProfileRepository`
**Key Functions / Procedures:**
- `fun getUserProfile(id: String): Flow<UserProfile?>`
- `fun getUserProfileSync(id: String): UserProfile?`
- `fun saveUserProfile(profile: UserProfile): Unit`
- `fun updateWeight(newWeight: Float, id: String): Unit`
- `fun hasCompletedProfile(): Boolean`
- `fun deleteUserProfile(id: String): Unit`
- `fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>>`
- `fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile`
- `fun saveEquipmentSettings(profile: EquipmentWeightProfile): Unit`

#### 📄 [`OfflineFirstWorkoutRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepository.kt)
**Declarations:**
- `class OfflineFirstWorkoutRepository : WorkoutRepository`
**Key Functions / Procedures:**
- `fun getActiveWorkout(): Flow<Workout?>`
- `fun getCompletedWorkouts(): Flow<List<Workout>>`
- `fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>>`
- `fun getWorkoutById(workoutId: Long): Workout?`
- `fun getLatestCompletedWorkout(): Workout?`
- `fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String, limit: Int): List<WorkoutSet>`
- `fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String): Long`
- `fun startEmptyWorkout(title: String, userId: String): Long`
- `fun repeatWorkout(sourceWorkout: Workout, userId: String): Long`
- `fun finishWorkout(workoutId: Long): Unit`
- `fun cancelOtherActiveWorkouts(exceptWorkoutId: Long): Unit`
- `fun cleanupStaleWorkouts(maxAgeHours: Long): Unit`
- `fun deleteWorkout(workoutId: Long): Unit`
- `fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long`
- *... and 9 more procedures*

#### 📄 [`OfflineFirstWorkoutRepositoryTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/data/src/test/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepositoryTest.kt)
**Declarations:**
- `class OfflineFirstWorkoutRepositoryTest`
**Key Functions / Procedures:**
- `fun testStartWorkoutFromTemplateCallsTransactionalInsertion(): Unit`
- `fun testGetLatestCompletedSetsForExerciseScopesToLatestSessionInAscendingOrder(): Unit`
- `fun testStartWorkoutFromTemplatePrePopulatesSetsInAscendingOrderWithFallbackToLastWorkingSet(): Unit`
- `fun testStartWorkoutFromTemplateCancelsOtherActiveWorkouts(): Unit`
- `fun testFinishWorkoutCalculatesRealisticEffectiveDurationWhenStartedHoursAgo(): Unit`
- `fun testUpdateSetTypeInvokesDao(): Unit`
- `fun testAddWarmupSetsShiftsSetNumbersAndInsertsWarmupSets(): Unit`

## Module `:core:database` <a id="module-coredatabase"></a>
**Source Files:** 20

### Package `com.gym.core.database`
#### 📄 [`BackupManagerTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/test/kotlin/com/gym/core/database/BackupManagerTest.kt)
**Declarations:**
- `class BackupManagerTest`
**Key Functions / Procedures:**
- `fun testExportBackupJsonStructure(): Unit`
- `fun testExportWorkoutsCsvFormat(): Unit`

#### 📄 [`DefaultExercises.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/DefaultExercises.kt)
**Declarations:**
- `object DefaultExercises`

#### 📄 [`DefaultTemplates.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/DefaultTemplates.kt)
**Declarations:**
- `object DefaultTemplates`
- `class ExConfig`
**Key Functions / Procedures:**
- `fun loadCatalogFromAssets(context: Context): List<ExerciseEntity>`
- `fun seedDefaultDataIfEmpty(context: Context? = null, exerciseDao: ExerciseDao, templateDao: TemplateDao, workoutPlanDao: WorkoutPlanDao? = null): Unit`
- `fun findExercise(nameRu: String, nameEn: String? = null, fallbackId: Long? = null): ExerciseEntity?`
- `fun createTemplate(title: String, description: String, level: TrainingExperience, exercises: List<ExConfig>): Unit`
- `fun seedDefaultWorkoutPlans(templateDao: TemplateDao, workoutPlanDao: WorkoutPlanDao): Unit`
- `fun findTemplateId(titlePrefix: String): Long?`

#### 📄 [`ExercisesCatalogIntegrityTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/test/kotlin/com/gym/core/database/ExercisesCatalogIntegrityTest.kt)
**Declarations:**
- `class ExercisesCatalogIntegrityTest`
**Key Functions / Procedures:**
- `fun loadCatalog(): JSONArray`
- `fun testCatalogSize_containsFullDataset(): Unit`
- `fun testTricepsKickbacks_notTranslatedAsLegKicks(): Unit`
- `fun testPushUps_notClassifiedAsHamstrings(): Unit`
- `fun testElevatorExercise_classifiedAsCalves(): Unit`

#### 📄 [`GymDatabase.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/GymDatabase.kt)
**Declarations:**
- `class GymDatabase : RoomDatabase()`

### Package `com.gym.core.database.backup`
#### 📄 [`BackupManager.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/backup/BackupManager.kt)
**Declarations:**
- `class ImportSummary`
- `class BackupManager`
**Key Functions / Procedures:**
- `fun exportBackupJson(): String`
- `fun exportWorkoutsCsv(): String`
- `fun importBackupJson(jsonString: String): Result<ImportSummary>`
- `fun escapeCsv(value: String): String`

### Package `com.gym.core.database.converter`
#### 📄 [`GymTypeConverters.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/converter/GymTypeConverters.kt)
**Declarations:**
- `class GymTypeConverters`
**Key Functions / Procedures:**
- `fun fromUserRole(value: UserRole): String`
- `fun toUserRole(value: String): UserRole`
- `fun fromGender(value: Gender): String`
- `fun toGender(value: String): Gender`
- `fun fromExperience(value: TrainingExperience): String`
- `fun toExperience(value: String): TrainingExperience`
- `fun fromFitnessGoal(value: FitnessGoal): String`
- `fun toFitnessGoal(value: String): FitnessGoal`
- `fun fromMuscleGroup(value: MuscleGroup): String`
- `fun toMuscleGroup(value: String): MuscleGroup`
- `fun fromEquipment(value: Equipment): String`
- `fun toEquipment(value: String): Equipment`
- `fun fromSetType(value: SetType): String`
- `fun toSetType(value: String): SetType`
- *... and 4 more procedures*

### Package `com.gym.core.database.dao`
#### 📄 [`BodyMeasurementDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/BodyMeasurementDao.kt)
**Declarations:**
- `interface BodyMeasurementDao`
**Key Functions / Procedures:**
- `fun getAllMeasurementsFlow(userId: String): Flow<List<BodyMeasurementEntity>>`
- `fun getLatestMeasurement(userId: String): BodyMeasurementEntity?`
- `fun insertMeasurement(entity: BodyMeasurementEntity): Long`
- `fun deleteMeasurement(id: Long): Unit`

#### 📄 [`CoachAndReviewDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/CoachAndReviewDao.kt)
**Declarations:**
- `interface CoachAndReviewDao`
**Key Functions / Procedures:**
- `fun getVideoReviewForSet(setId: Long): Flow<SetVideoReviewEntity?>`
- `fun getPendingReviewsForCoach(): Flow<List<SetVideoReviewEntity>>`
- `fun attachVideoToSet(review: SetVideoReviewEntity): Long`
- `fun submitCoachReview(review: SetVideoReviewEntity): Unit`
- `fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignmentEntity>>`
- `fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignmentEntity>>`
- `fun createAssignment(assignment: CoachAssignmentEntity): Long`
- `fun updateAssignment(assignment: CoachAssignmentEntity): Unit`

#### 📄 [`CoachClientDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/CoachClientDao.kt)
**Declarations:**
- `interface CoachClientDao`
**Key Functions / Procedures:**
- `fun getClientsFlow(): Flow<List<CoachClientEntity>>`
- `fun getClientById(id: String): CoachClientEntity?`
- `fun insertClient(client: CoachClientEntity): Unit`
- `fun insertClients(clients: List<CoachClientEntity>): Unit`
- `fun updateClient(client: CoachClientEntity): Unit`
- `fun deleteClient(id: String): Unit`
- `fun incrementCompletedSession(id: String, timestamp: Long = System.currentTimeMillis(): Unit`
- `fun getClientCount(): Int`

#### 📄 [`EquipmentSettingsDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/EquipmentSettingsDao.kt)
**Declarations:**
- `interface EquipmentSettingsDao`
**Key Functions / Procedures:**
- `fun getAllSettings(): Flow<List<EquipmentSettingsEntity>>`
- `fun getSettingsForEquipment(equipment: Equipment): EquipmentSettingsEntity?`
- `fun saveSettings(settings: EquipmentSettingsEntity): Unit`
- `fun saveAllSettings(settingsList: List<EquipmentSettingsEntity>): Unit`

#### 📄 [`ExerciseDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/ExerciseDao.kt)
**Declarations:**
- `interface ExerciseDao`
**Key Functions / Procedures:**
- `fun getAllExercises(): Flow<List<ExerciseEntity>>`
- `fun getAllExercisesList(): List<ExerciseEntity>`
- `fun getExerciseCount(): Int`
- `fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<ExerciseEntity>>`
- `fun getExerciseById(id: Long): ExerciseEntity?`
- `fun getActiveExercises(): Flow<List<ExerciseEntity>>`
- `fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?): Int`
- `fun updateExerciseMaxWeight(id: Long, maxWeight: Double?): Int`
- `fun searchExercises(query: String): Flow<List<ExerciseEntity>>`
- `fun insertExercise(exercise: ExerciseEntity): Long`
- `fun insertExercises(exercises: List<ExerciseEntity>): Unit`
- `fun updateExercise(exercise: ExerciseEntity): Unit`
- `fun updateExercises(exercises: List<ExerciseEntity>): Unit`
- `fun deleteCustomExercise(id: Long): Int`

#### 📄 [`TemplateDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/TemplateDao.kt)
**Declarations:**
- `class TemplateExerciseWithDetails`
- `class WorkoutTemplateWithExercises`
- `interface TemplateDao`
**Key Functions / Procedures:**
- `fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplateWithExercises>>`
- `fun getTemplateCount(): Int`
- `fun getAllTemplatesList(): List<WorkoutTemplateEntity>`
- `fun getTemplateWithExercises(templateId: Long): WorkoutTemplateWithExercises?`
- `fun insertTemplate(template: WorkoutTemplateEntity): Long`
- `fun updateTemplate(template: WorkoutTemplateEntity): Unit`
- `fun deleteTemplate(id: Long): Int`
- `fun deleteAllTemplates(): Int`
- `fun insertTemplateExercises(exercises: List<TemplateExerciseEntity>): Unit`
- `fun deleteTemplateExercises(templateId: Long): Int`
- `fun deleteAllTemplateExercises(): Int`
- `fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int = 1): Int`
- `fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExerciseId: Long): Int`
- `fun saveTemplateWithExercises(template: WorkoutTemplateEntity, exercises: List<TemplateExerciseEntity>): Long`

#### 📄 [`UserProfileDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/UserProfileDao.kt)
**Declarations:**
- `interface UserProfileDao`
**Key Functions / Procedures:**
- `fun getUserProfile(id: String = "default_user"): Flow<UserProfileEntity?>`
- `fun getUserProfileSync(id: String = "default_user"): UserProfileEntity?`
- `fun saveUserProfile(profile: UserProfileEntity): Unit`
- `fun updateWeight(newWeight: Float, id: String = "default_user"): Unit`
- `fun hasCompletedProfile(): Int`
- `fun deleteUserProfile(id: String = "default_user"): Unit`

#### 📄 [`WorkoutDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/WorkoutDao.kt)
**Declarations:**
- `class WorkoutExerciseWithSets`
- `class WorkoutWithDetails`
- `interface WorkoutDao`
- `class WorkoutInitialExerciseData`
**Key Functions / Procedures:**
- `fun getActiveWorkout(): Flow<WorkoutWithDetails?>`
- `fun cancelOtherActiveWorkouts(exceptWorkoutId: Long, cancelTime: Long = System.currentTimeMillis(): Unit`
- `fun cancelStaleActiveWorkouts(cutoffTime: Long, cancelTime: Long = System.currentTimeMillis(): Unit`
- `fun getCompletedWorkouts(): Flow<List<WorkoutWithDetails>>`
- `fun getCompletedWorkoutsForUser(userId: String = "default_user"): Flow<List<WorkoutWithDetails>>`
- `fun getWorkoutById(workoutId: Long): WorkoutWithDetails?`
- `fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String = "default_user", limit: Int = 10): List<WorkoutSetEntity>`
- `fun getWorkoutExerciseIdBySetId(setId: Long): Long?`
- `fun getSetsForWorkoutExercise(workoutExerciseId: Long): List<WorkoutSetEntity>`
- `fun insertWorkout(workout: WorkoutEntity): Long`
- `fun updateWorkout(workout: WorkoutEntity): Unit`
- `fun insertWorkoutExercise(workoutExercise: WorkoutExerciseEntity): Long`
- `fun insertWorkoutSets(sets: List<WorkoutSetEntity>): Unit`
- `fun insertWorkoutSet(set: WorkoutSetEntity): Long`
- *... and 14 more procedures*

#### 📄 [`WorkoutPlanDao.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/dao/WorkoutPlanDao.kt)
**Declarations:**
- `interface WorkoutPlanDao`
**Key Functions / Procedures:**
- `fun getAllPlansFlow(): Flow<List<WorkoutPlanEntity>>`
- `fun getActivePlanWithDaysFlow(): Flow<WorkoutPlanWithDays?>`
- `fun getActivePlanWithDays(): WorkoutPlanWithDays?`
- `fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlanWithDays>>`
- `fun getPlanWithDays(planId: Long): WorkoutPlanWithDays?`
- `fun getPlansCount(): Int`
- `fun insertPlan(plan: WorkoutPlanEntity): Long`
- `fun insertPlanDays(days: List<WorkoutPlanDayEntity>): Unit`
- `fun clearAllActivePlans(): Unit`
- `fun activatePlan(planId: Long): Unit`
- `fun setActivePlan(planId: Long): Unit`
- `fun deletePlan(planId: Long): Unit`
- `fun deleteAllPlans(): Unit`
- `fun insertPlanWithDays(plan: WorkoutPlanEntity, days: List<WorkoutPlanDayEntity>): Long`

### Package `com.gym.core.database.di`
#### 📄 [`DatabaseModule.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/di/DatabaseModule.kt)
**Key Functions / Procedures:**
- `fun seedDemoCoachClientsOnce(context: Context, dao: CoachClientDao): Unit`

### Package `com.gym.core.database.entity`
#### 📄 [`Entities.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/entity/Entities.kt)
**Declarations:**
- `class ExerciseEntity`
- `class WorkoutTemplateEntity`
- `class TemplateExerciseEntity`
- `class WorkoutEntity`
- `class WorkoutExerciseEntity`
- `class WorkoutSetEntity`
- `class EquipmentSettingsEntity`
- `class SetVideoReviewEntity`
- `class CoachAssignmentEntity`
- `class UserProfileEntity`
- `class CoachClientEntity`
- `class WorkoutPlanEntity`
- `class WorkoutPlanDayEntity`
- `class WorkoutPlanWithDays`
- `class BodyMeasurementEntity`

### Package `com.gym.core.database.mapper`
#### 📄 [`Mappers.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/mapper/Mappers.kt)
**Key Functions / Procedures:**
- `fun ExerciseEntity.toDomain(): Exercise`
- `fun Exercise.toEntity(): ExerciseEntity`
- `fun TemplateExerciseWithDetails.toDomain(): TemplateExercise`
- `fun WorkoutTemplateWithExercises.toDomain(): WorkoutTemplate`
- `fun WorkoutSetEntity.toDomain(): WorkoutSet`
- `fun WorkoutSet.toEntity(workoutExerciseId: Long): WorkoutSetEntity`
- `fun WorkoutExerciseWithSets.toDomain(): WorkoutExercise`
- `fun WorkoutWithDetails.toDomain(): Workout`

### Package `com.gym.core.database.migration`
#### 📄 [`GymDatabaseMigrations.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/database/src/main/kotlin/com/gym/core/database/migration/GymDatabaseMigrations.kt)
**Declarations:**
- `object GymDatabaseMigrations`
**Key Functions / Procedures:**
- `fun migrate(db: SupportSQLiteDatabase): Unit`
- `fun migrate(db: SupportSQLiteDatabase): Unit`
- `fun migrate(db: SupportSQLiteDatabase): Unit`
- `fun migrate(db: SupportSQLiteDatabase): Unit`

## Module `:core:model` <a id="module-coremodel"></a>
**Source Files:** 35

### Package `com.gym.core.model`
#### 📄 [`AnalyticsCalculator.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/AnalyticsCalculator.kt)
**Declarations:**
- `class OneRmTrendPoint`
- `class WeeklyVolumePoint`
- `class MuscleGroupBalance`
- `class BalanceStatus`
- `class CompoundPrTrophy`
- `object AnalyticsCalculator`
**Key Functions / Procedures:**
- `fun isStretchingExercise(name: String?): Boolean`
- `fun calculate1RmTrend(exerciseId: Long, completedWorkouts: List<Workout>, exercise: Exercise? = null): List<OneRmTrendPoint>`
- `fun calculateWeeklyVolume(completedWorkouts: List<Workout>, numberOfWeeks: Int = 4): List<WeeklyVolumePoint>`
- `fun calculateMuscleBalance(completedWorkouts: List<Workout>): MuscleGroupBalance`
- `fun findCompoundTrophies(completedWorkouts: List<Workout>): List<CompoundPrTrophy>`

#### 📄 [`AnalyticsCalculatorTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/AnalyticsCalculatorTest.kt)
**Declarations:**
- `class AnalyticsCalculatorTest`

#### 📄 [`AnthropometryCalculator.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/AnthropometryCalculator.kt)
**Declarations:**
- `class BodyMeasurementDeltas`
- `object AnthropometryCalculator`
**Key Functions / Procedures:**
- `fun calculateBodyFatPercentage(waistCm: Double?, neckCm: Double?, heightCm: Double?, hipsCm: Double? = null, isFemale: Boolean = false): Double?`
- `fun calculateLeanBodyMass(weightKg: Double?, bodyFatPercentage: Double?): Double?`
- `fun calculateWaistToHipRatio(waistCm: Double?, hipsCm: Double?): Double?`
- `fun calculateDeltas(current: BodyMeasurement, previous: BodyMeasurement): BodyMeasurementDeltas`
- `fun diff(curr: Double?, prev: Double?): Double?`

#### 📄 [`AnthropometryCalculatorTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/AnthropometryCalculatorTest.kt)
**Declarations:**
- `class AnthropometryCalculatorTest`
**Key Functions / Procedures:**
- `fun testMaleBodyFatPercentageCalculation(): Unit`
- `fun testFemaleBodyFatPercentageCalculation(): Unit`
- `fun testInvalidInputsReturnNull(): Unit`
- `fun testLeanBodyMassCalculation(): Unit`
- `fun testWaistToHipRatio(): Unit`
- `fun testMeasurementDeltas(): Unit`

#### 📄 [`BodyMeasurement.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/BodyMeasurement.kt)
**Declarations:**
- `class BodyMeasurement`

#### 📄 [`CoachAndReviews.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/CoachAndReviews.kt)
**Declarations:**
- `class SetVideoReview`
- `class CoachAssignment`
- `class CoachClient`
- `class BackupImportSummary`

#### 📄 [`Enums.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/Enums.kt)
**Declarations:**
- `class MuscleGroup`
- `class Equipment`
- `class SetType`
- `class WorkoutStatus`
- `class WeightUnit`
- `class PerceivedEffort`
- `class MuscleCategory`
**Key Functions / Procedures:**
- `fun categoryFor(group: MuscleGroup): MuscleCategory`

#### 📄 [`EquipmentWeightProfile.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/EquipmentWeightProfile.kt)
**Declarations:**
- `class EquipmentWeightProfile`
**Key Functions / Procedures:**
- `fun snapWeight(targetWeight: Double): Double`
- `fun getStepForWeight(currentWeight: Double = 0.0): Double`
- `fun defaultFor(equipment: Equipment): EquipmentWeightProfile`

#### 📄 [`Exercise.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/Exercise.kt)
**Declarations:**
- `class Exercise`

#### 📄 [`MuscleAnatomy.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/MuscleAnatomy.kt)
**Declarations:**
- `object MuscleAnatomy`
**Key Functions / Procedures:**
- `fun antagonistsOf(group: MuscleGroup): Set<MuscleGroup>`
- `fun defaultSynergistsOf(group: MuscleGroup): Set<MuscleGroup>`
- `fun effectiveSecondaryMuscles(exercise: Exercise): Set<MuscleGroup>`
- `fun effortFatigueMultiplier(effort: PerceivedEffort?, setType: SetType): Double`

#### 📄 [`MuscleAnatomyTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/MuscleAnatomyTest.kt)
**Declarations:**
- `class MuscleAnatomyTest`
**Key Functions / Procedures:**
- `fun testAntagonistPairsAreSymmetric(): Unit`
- `fun testEffectiveSecondaryMusclesUsesExplicitOrDefaultFallback(): Unit`
- `fun testEffortFatigueMultiplierWeights(): Unit`

#### 📄 [`SmartProgressionEngine.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/SmartProgressionEngine.kt)
**Declarations:**
- `class ProgressionDecision`
- `class ProgressionRecommendation`
- `object SmartProgressionEngine`
**Key Functions / Procedures:**
- `fun estimate1Rm(weight: Double, reps: Int): Double`
- `fun estimateTargetWeightForReps(oneRepMax: Double, targetReps: Int): Double`
- `fun targetRepRangeForGoal(goal: FitnessGoal): Pair<Int, Int>`
- `fun isStretchingExercise(name: String?): Boolean`
- `fun calculateGoalAwareLoad(previousSets: List<WorkoutSet>, equipmentProfile: EquipmentWeightProfile, goal: FitnessGoal = FitnessGoal.HYPERTROPHY, experience: TrainingExperience = TrainingExperience.INTERMEDIATE, // [AI-TASK:TASK-038] Physical machine stack / equipment maximum weight limit maxWeight: Double? = null, // [AI-TASK:TASK-041] Guard bodyweight & stretching movements from external weight progression exerciseName: String? = null): ProgressionRecommendation`
- `fun calculateNextLoad(previousSets: List<WorkoutSet>, targetMinReps: Int = 8, targetMaxReps: Int = 10, equipmentProfile: EquipmentWeightProfile, maxWeight: Double? = null, // [AI-TASK:TASK-041] Guard bodyweight & stretching movements from external weight progression exerciseName: String? = null): ProgressionRecommendation`

#### 📄 [`SmartProgressionEngineTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/SmartProgressionEngineTest.kt)
**Declarations:**
- `class SmartProgressionEngineTest`
**Key Functions / Procedures:**
- `fun testDumbbellSnappingBelowAndAboveThreshold(): Unit`
- `fun testCableSnapping2_5KgSteps(): Unit`
- `fun testBarbellSnappingWithBarAndPlates(): Unit`
- `fun testSuccessfulProgressionIncreasesWeightToNextAvailableStep(): Unit`
- `fun testHitMaxRepsWithFailureEffortMaintainsWeightForSafety(): Unit`
- `fun testHypertrophyGoalIncreasesWeightWhen12RepsReached(): Unit`
- `fun testStrengthGoalIncreasesWeightWhen4to6RepsHitWithReserve(): Unit`
- `fun testStrengthGoalMaintainsWeightOnFailureEffort(): Unit`
- `fun testFatLossGoalMaintainsWeightUnlessEffortIsEasy(): Unit`
- `fun testInitialStartingWeightsDifferentiateByEquipment(): Unit`
- `fun testStrengthGoalHandlesOvershotReps(): Unit`
- `fun testOneRepMaxCalculationAndTargetRecalibration(): Unit`
- `fun testSingleSetHardEffortAutoregulationMaintainsWeight(): Unit`
- `fun testSingleSetEasyEffortAutoregulationIncreasesWeight(): Unit`
- *... and 4 more procedures*

#### 📄 [`TrainingHistoryAnalyzer.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/TrainingHistoryAnalyzer.kt)
**Declarations:**
- `class ReadinessStatus`
- `class MuscleReadinessState`
- `class SessionMuscleContext`
- `class FullHistorySnapshot`
- `object TrainingHistoryAnalyzer`
- `class MuscleAccumulator`
**Key Functions / Procedures:**
- `fun analyzeHistory(completedWorkouts: List<Workout>, nowMillis: Long = System.currentTimeMillis(): Unit`
- `fun buildSessionContext(activeWorkout: Workout, targetWorkoutExerciseId: Long, historySnapshot: FullHistorySnapshot? = null): SessionMuscleContext?`

#### 📄 [`TrainingHistoryAnalyzerTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/TrainingHistoryAnalyzerTest.kt)
**Declarations:**
- `class TrainingHistoryAnalyzerTest`
**Key Functions / Procedures:**
- `fun makeCompletedWorkout(id: Long, daysAgo: Double, exercise: Exercise, sets: List<WorkoutSet>): Workout`
- `fun testColdStartEmptyHistoryReturns100PercentOptimal(): Unit`
- `fun testMultiMonthBanisterDecayAndSynergistPropagation(): Unit`
- `fun testDetrainedStatusAfter14DaysGapWithEstablishedHistory(): Unit`
- `fun testOverreachedStatusAfterBackToBackFailureSessions(): Unit`
- `fun testBuildSessionContextDetectsPreWarmedTargetAndExcludesOwnSets(): Unit`
- `fun testBuildSessionContextDetectsAntagonistPrimed(): Unit`

#### 📄 [`UserProfile.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/UserProfile.kt)
**Declarations:**
- `class Gender`
- `class TrainingExperience`
- `class FitnessGoal`
- `class UserRole`
- `class UserProfile`

#### 📄 [`UserProfileTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/UserProfileTest.kt)
**Declarations:**
- `class UserProfileTest`
**Key Functions / Procedures:**
- `fun testBmiCalculationNormal(): Unit`
- `fun testBmiCalculationZeroHeight(): Unit`
- `fun testRecommendedProgramForBeginner(): Unit`
- `fun testRecommendedProgramForLowFrequency(): Unit`
- `fun testRecommendedProgramForHypertrophySplit(): Unit`
- `fun testRecommendedProgramForStrengthSplit(): Unit`
- `fun testRecommendedProgramForFatLossSplit(): Unit`

#### 📄 [`WarmupCalculator.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/WarmupCalculator.kt)
**Declarations:**
- `class WarmupMode`
- `class AdaptiveWarmupPlan`
- `object WarmupCalculator`
- `class WarmupRecommendation`
**Key Functions / Procedures:**
- `fun calculateAdaptiveWarmupPlan(targetWeight: Double, equipment: Equipment, profile: EquipmentWeightProfile = EquipmentWeightProfile.defaultFor(equipment): Unit`
- `fun calculateWarmupSets(targetWeight: Double, equipment: Equipment, profile: EquipmentWeightProfile = EquipmentWeightProfile.defaultFor(equipment): Unit`
- `fun buildPreWarmedFeederSet(targetWeight: Double, equipment: Equipment, profile: EquipmentWeightProfile): List<WarmupRecommendation>`
- `fun buildAntagonistPrimedRamp(targetWeight: Double, equipment: Equipment, profile: EquipmentWeightProfile): List<WarmupRecommendation>`
- `fun calculateBarbellRamp(targetWeight: Double, profile: EquipmentWeightProfile): List<WarmupRecommendation>`
- `fun calculateDumbbellRamp(targetWeight: Double, profile: EquipmentWeightProfile): List<WarmupRecommendation>`
- `fun calculateMachineRamp(targetWeight: Double, profile: EquipmentWeightProfile): List<WarmupRecommendation>`
- `fun calculateBodyweightRamp(targetWeight: Double): List<WarmupRecommendation>`
- `fun calculateGenericRamp(targetWeight: Double, profile: EquipmentWeightProfile): List<WarmupRecommendation>`

#### 📄 [`WarmupCalculatorTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/WarmupCalculatorTest.kt)
**Declarations:**
- `class WarmupCalculatorTest`
**Key Functions / Procedures:**
- `fun testZeroOrNegativeWeightYieldsNoWarmup(): Unit`
- `fun testBarbellWarmupPyramid100Kg(): Unit`
- `fun testBarbellWarmupHeavy140KgHasPapSingle(): Unit`
- `fun testBarbellWarmupWhenTargetIsBarWeight(): Unit`
- `fun testDumbbellWarmup24Kg(): Unit`
- `fun testCableMachineWarmup100Kg(): Unit`
- `fun testWeightedBodyweightWarmupUsesZeroWeight(): Unit`
- `fun testAdaptiveWarmupPreWarmedTargetProducesSingleFeederSet(): Unit`
- `fun testAdaptiveWarmupAntagonistPrimedSkipsEmptyBarAndUsesConciseRamp(): Unit`

#### 📄 [`Workout.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/Workout.kt)
**Declarations:**
- `class WorkoutExercise`
- `class Workout`

#### 📄 [`WorkoutPlan.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/WorkoutPlan.kt)
**Declarations:**
- `class WorkoutPlanDay`
- `class WorkoutPlan`

#### 📄 [`WorkoutSet.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/WorkoutSet.kt)
**Declarations:**
- `class WorkoutSet`

#### 📄 [`WorkoutTemplate.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/WorkoutTemplate.kt)
**Declarations:**
- `class TemplateExercise`
- `class WorkoutTemplate`

### Package `com.gym.core.model.auth`
#### 📄 [`PasswordHasher.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/auth/PasswordHasher.kt)
**Declarations:**
- `object PasswordHasher`
**Key Functions / Procedures:**
- `fun hashPassword(password: String): String`
- `fun verifyPassword(password: String, storedHash: String?): Boolean`
- `fun computePbkdf2(password: String, salt: ByteArray, iterations: Int, keyLengthBits: Int): String`
- `fun computeSha256(salt: String, input: String): String`
- `fun bytesToHex(bytes: ByteArray): String`
- `fun hexToBytes(hex: String): ByteArray?`
- `fun slowEquals(a: String, b: String): Boolean`

#### 📄 [`PasswordHasherTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/test/kotlin/com/gym/core/model/auth/PasswordHasherTest.kt)
**Declarations:**
- `class PasswordHasherTest`
**Key Functions / Procedures:**
- `fun testPbkdf2HashAndVerify(): Unit`
- `fun testBackwardCompatibleLegacySha256Verification(): Unit`
- `fun testInvalidOrBlankHashReturnsFalse(): Unit`

### Package `com.gym.core.model.repository`
#### 📄 [`BackupRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/BackupRepository.kt)
**Declarations:**
- `interface BackupRepository`
**Key Functions / Procedures:**
- `fun exportBackupJson(): String`
- `fun exportWorkoutsCsv(): String`
- `fun importBackupJson(jsonString: String): Result<BackupImportSummary>`

#### 📄 [`BodyMeasurementRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/BodyMeasurementRepository.kt)
**Declarations:**
- `interface BodyMeasurementRepository`
**Key Functions / Procedures:**
- `fun getAllMeasurementsFlow(userId: String): Flow<List<BodyMeasurement>>`
- `fun getLatestMeasurement(userId: String): BodyMeasurement?`
- `fun insertMeasurement(measurement: BodyMeasurement): Long`
- `fun deleteMeasurement(id: Long): Unit`

#### 📄 [`CoachRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/CoachRepository.kt)
**Declarations:**
- `interface CoachRepository`
**Key Functions / Procedures:**
- `fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>>`
- `fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?>`
- `fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int = 60): Long`
- `fun submitCoachReview(reviewId: Long, setId: Long, localVideoUri: String, feedbackComment: String, coachRating: Int, coachName: String): Unit`
- `fun getClientsFlow(): Flow<List<CoachClient>>`
- `fun getClientById(id: String): CoachClient?`
- `fun saveClient(client: CoachClient): Unit`
- `fun deleteClient(id: String): Unit`
- `fun incrementCompletedSession(id: String, timestamp: Long = System.currentTimeMillis(): Unit`
- `fun getClientCount(): Int`
- `fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>>`
- `fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>>`
- `fun saveAssignment(assignment: CoachAssignment): Long`

#### 📄 [`ExerciseRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/ExerciseRepository.kt)
**Declarations:**
- `interface ExerciseRepository`
**Key Functions / Procedures:**
- `fun getAllExercises(): Flow<List<Exercise>>`
- `fun getActiveExercises(): Flow<List<Exercise>>`
- `fun getAllExercisesList(): List<Exercise>`
- `fun getExerciseById(id: Long): Exercise?`
- `fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>>`
- `fun searchExercises(query: String): Flow<List<Exercise>>`
- `fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?): Unit`
- `fun updateExerciseMaxWeight(id: Long, maxWeight: Double?): Unit`
- `fun insertExercise(exercise: Exercise): Long`
- `fun deleteCustomExercise(id: Long): Unit`

#### 📄 [`RestTimerController.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/RestTimerController.kt)
**Declarations:**
- `class RestTimerDomainState`
- `interface RestTimerController`
**Key Functions / Procedures:**
- `fun start(seconds: Int): Unit`
- `fun adjust(deltaSeconds: Int): Unit`
- `fun stop(): Unit`

#### 📄 [`TelemetryRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/TelemetryRepository.kt)
**Declarations:**
- `interface TelemetryRepository`
**Key Functions / Procedures:**
- `fun recordEvent(event: TelemetryRecord): Unit`
- `fun exportTelemetryJsonl(): String`
- `fun clearTelemetryLogs(): Unit`
- `fun getTelemetryEventCount(): Int`
- `fun getSessionId(): String`

#### 📄 [`TemplateRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/TemplateRepository.kt)
**Declarations:**
- `interface TemplateRepository`
**Key Functions / Procedures:**
- `fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>>`
- `fun getTemplateWithExercises(templateId: Long): WorkoutTemplate?`
- `fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long`
- `fun deleteTemplate(id: Long): Unit`
- `fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int = 1): Int`
- `fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExercise: Exercise): Unit`
- `fun syncWorkoutStructureToTemplate(templateId: Long, workoutExercises: List<WorkoutExercise>): Unit`
- `fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?>`
- `fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>>`
- `fun setActivePlan(planId: Long): Unit`

#### 📄 [`UserProfileRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/UserProfileRepository.kt)
**Declarations:**
- `interface UserProfileRepository`
**Key Functions / Procedures:**
- `fun getUserProfile(id: String = "default_user"): Flow<UserProfile?>`
- `fun getUserProfileSync(id: String = "default_user"): UserProfile?`
- `fun saveUserProfile(profile: UserProfile): Unit`
- `fun updateWeight(newWeight: Float, id: String = "default_user"): Unit`
- `fun hasCompletedProfile(): Boolean`
- `fun deleteUserProfile(id: String = "default_user"): Unit`
- `fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>>`
- `fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile`
- `fun saveEquipmentSettings(profile: EquipmentWeightProfile): Unit`

#### 📄 [`WorkoutRepository.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/repository/WorkoutRepository.kt)
**Declarations:**
- `interface WorkoutRepository`
**Key Functions / Procedures:**
- `fun getActiveWorkout(): Flow<Workout?>`
- `fun getCompletedWorkouts(): Flow<List<Workout>>`
- `fun getCompletedWorkoutsForUser(userId: String = "default_user"): Flow<List<Workout>>`
- `fun getWorkoutById(workoutId: Long): Workout?`
- `fun getLatestCompletedWorkout(): Workout?`
- `fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String = "default_user", limit: Int = 10): List<WorkoutSet>`
- `fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String = "default_user"): Long`
- `fun startEmptyWorkout(title: String = "Свободная тренировка", userId: String = "default_user"): Long`
- `fun repeatWorkout(sourceWorkout: Workout, userId: String = "default_user"): Long`
- `fun finishWorkout(workoutId: Long): Unit`
- `fun deleteWorkout(workoutId: Long): Unit`
- `fun cancelOtherActiveWorkouts(exceptWorkoutId: Long): Unit`
- `fun cleanupStaleWorkouts(maxAgeHours: Long = 12): Unit`
- `fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long`
- *... and 9 more procedures*

### Package `com.gym.core.model.telemetry`
#### 📄 [`TelemetryEvent.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/model/src/main/kotlin/com/gym/core/model/telemetry/TelemetryEvent.kt)
**Declarations:**
- `class TelemetryRecord`
**Key Functions / Procedures:**
- `fun formatUtcIso(timestamp: Long): String`
- `fun screenView(screen: String, sessionId: String = "session_default"): TelemetryRecord`
- `fun workoutLifecycle(action: String, workoutId: Long, screen: String = "live_workout", durationSec: Int = 0, setsCount: Int = 0, tonnage: Double = 0.0, templateId: Long? = null, sessionId: String = "session_default"): TelemetryRecord`
- `fun setInteraction(action: String, workoutId: Long, exerciseId: Long, setNumber: Int, weight: Double, reps: Int, isCompleted: Boolean = false, rpe: Double? = null, openedPlateCalc: Boolean = false, setType: String? = null, screen: String = "live_workout", sessionId: String = "session_default"): TelemetryRecord`
- `fun exerciseSearch(query: String, resultsCount: Int, screen: String = "ExercisePicker", sessionId: String = "session_default"): TelemetryRecord`
- `fun restTimer(action: String, targetSec: Int, actualRestSec: Int? = null, screen: String = "live_workout", sessionId: String = "session_default"): TelemetryRecord`
- `fun featureUse(featureName: String, screen: String = "live_workout", details: Map<String, Any?> = emptyMap(): Unit`
- `fun friction(type: String, targetElement: String, screen: String, details: String = "", sessionId: String = "session_default"): TelemetryRecord`
- `fun crash(throwable: Throwable, screen: String = "Global", sessionId: String = "session_default"): TelemetryRecord`

## Module `:core:ui` <a id="module-coreui"></a>
**Source Files:** 11

### Package `com.gym.core.ui.component`
#### 📄 [`ExerciseDetailSheet.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/ExerciseDetailSheet.kt)
**Key Functions / Procedures:**
- `fun ExerciseDetailSheet(exercise: Exercise?, onDismiss: (): Unit`
- `fun ExerciseFallbackIllustration(exercise: Exercise): Unit`

#### 📄 [`ExerciseThumbnail.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/ExerciseThumbnail.kt)
**Key Functions / Procedures:**
- `fun ExerciseThumbnail(thumbnailUrl: String?, gifUrl: String?, primaryMuscleGroup: MuscleGroup, equipment: Equipment, modifier: Modifier = Modifier.size(52.dp): Unit`

#### 📄 [`GymBrandLogo.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/GymBrandLogo.kt)
**Key Functions / Procedures:**
- `fun GymBrandLogo(modifier: Modifier = Modifier, size: Dp = 40.dp, showWordmark: Boolean = false, subtitle: String? = null): Unit`
- `fun GymBrandHeroBanner(modifier: Modifier = Modifier, title: String = "THE IRON APEX", subtitle: String = "Умный трекинг тренировок и прогрессии"): Unit`
- `fun GymBrandGraphicBanner(modifier: Modifier = Modifier): Unit`

#### 📄 [`GymIconsShowcase.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/GymIconsShowcase.kt)
**Key Functions / Procedures:**
- `fun GymIconsShowcase(modifier: Modifier = Modifier): Unit`
- `fun ShowcaseSection(title: String, content: @Composable (): Unit`
- `fun ShowcaseIconCard(label: String, iconRes: Int): Unit`
- `fun GymIconsShowcasePreview(): Unit`

#### 📄 [`PerceivedEffortSelector.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/PerceivedEffortSelector.kt)
**Key Functions / Procedures:**
- `fun PerceivedEffortSelector(selectedEffort: PerceivedEffort?, onEffortSelect: (PerceivedEffort): Unit`

#### 📄 [`PlateCalculatorDialog.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/PlateCalculatorDialog.kt)
**Key Functions / Procedures:**
- `fun getPlateColor(weight: Double): Color`
- `fun PlateCalculatorDialog(initialTargetWeight: Double, onDismiss: (): Unit`

#### 📄 [`SetTypeBadge.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/SetTypeBadge.kt)
**Key Functions / Procedures:**
- `fun SetTypeBadge(setNumber: Int, setType: SetType, modifier: Modifier = Modifier, onClick: ((): Unit`

#### 📄 [`SupersetBadge.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/component/SupersetBadge.kt)
**Key Functions / Procedures:**
- `fun SupersetBadge(groupLabel: String = "СУПЕРСЕТ", color: Color = GymAccentPurple, modifier: Modifier = Modifier): Unit`

### Package `com.gym.core.ui.icon`
#### 📄 [`GymIcons.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/icon/GymIcons.kt)
**Declarations:**
- `object GymIcons`
**Key Functions / Procedures:**
- `fun iconForGoal(goal: FitnessGoal): Int`
- `fun iconForSplitTitle(title: String): Int`
- `fun iconForCategory(category: MuscleCategory): Int`
- `fun iconForMuscleGroup(group: MuscleGroup): Int`
- `fun iconForEquipment(equipment: Equipment): Int`

#### 📄 [`GymVectors.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/icon/GymVectors.kt)
**Declarations:**
- `object GymVectors`

### Package `com.gym.core.ui.theme`
#### 📄 [`Theme.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/theme/Theme.kt)
**Key Functions / Procedures:**
- `fun GymTheme(darkTheme: Boolean = true, // По умолчанию всегда высококонтрастная темная тема Cyber Lime content: @Composable (): Unit`

## Module `:feature:analytics` <a id="module-featureanalytics"></a>
**Source Files:** 8

### Package `com.gym.feature.analytics`
#### 📄 [`AnalyticsViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/AnalyticsViewModel.kt)
**Declarations:**
- `class AnalyticsTimeRange`
- `class MuscleCategoryVolume`
- `class OneRmRecord`
- `class ExercisePrSummary`
- `class QuickCompoundChip`
- `class AnalyticsUiState`
- `interface AnalyticsIntent`
- `class SelectTimeRange : AnalyticsIntent`
- `class SelectExercise : AnalyticsIntent`
- `class AutoBalanceLaggingMuscles : AnalyticsIntent`
- `object DismissBalanceMessage : AnalyticsIntent`
- `class LogMeasurement : AnalyticsIntent`
- `class DeleteMeasurement : AnalyticsIntent`
- `class SetLogMeasurementDialog : AnalyticsIntent`
- `interface AnalyticsEffect`
- `class BalanceAdjusted : AnalyticsEffect`
- `class AnthropometryState`
- `class AnalyticsViewModel : ViewModel()`
**Key Functions / Procedures:**
- `fun handleIntent(intent: AnalyticsIntent): Unit`
- `fun openLogMeasurementDialog(): Unit`
- `fun closeLogMeasurementDialog(): Unit`
- `fun saveMeasurement(measurement: BodyMeasurement): Unit`
- `fun deleteMeasurement(id: Long): Unit`
- `fun autoBalanceTemplatesForLaggingMuscles(status: BalanceStatus): Unit`
- `fun dismissBalanceActionMessage(): Unit`
- `fun selectTimeRange(range: AnalyticsTimeRange): Unit`
- `fun selectExercise(exerciseId: Long): Unit`
- `fun calculateExercisePrSummary(exerciseId: Long, allCompletedWorkouts: List<Workout>, allExercises: List<Exercise>): ExercisePrSummary?`

#### 📄 [`AnalyticsViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/test/kotlin/com/gym/feature/analytics/AnalyticsViewModelTest.kt)
**Declarations:**
- `class AnalyticsViewModelTest`
- `class FakeWorkoutRepository : WorkoutRepository`
- `class FakeExerciseRepository : ExerciseRepository`
- `class FakeTemplateRepository : TemplateRepository`
- `class FakeUserProfileRepository : UserProfileRepository`
**Key Functions / Procedures:**
- `fun getActiveWorkout(): Flow<Workout?>`
- `fun getCompletedWorkouts(): Flow<List<Workout>>`
- `fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>>`
- `fun getWorkoutById(workoutId: Long): Workout?`
- `fun getLatestCompletedWorkout(): Workout?`
- `fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String, limit: Int): List<WorkoutSet>`
- `fun startWorkoutFromTemplate(template: WorkoutTemplate, userId: String): Long`
- `fun startEmptyWorkout(title: String, userId: String): Long`
- `fun repeatWorkout(sourceWorkout: Workout, userId: String): Long`
- `fun finishWorkout(workoutId: Long): Unit`
- `fun deleteWorkout(workoutId: Long): Unit`
- `fun cancelOtherActiveWorkouts(exceptWorkoutId: Long): Unit`
- `fun cleanupStaleWorkouts(maxAgeHours: Long): Unit`
- `fun addExerciseToActiveWorkout(workoutId: Long, userId: String, nextOrder: Int, exercise: Exercise): Long`
- *... and 43 more procedures*

### Package `com.gym.feature.analytics.ui`
#### 📄 [`AnalyticsScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/ui/AnalyticsScreen.kt)
**Key Functions / Procedures:**
- `fun AnalyticsScreen(viewModel: AnalyticsViewModel, onBackClick: (): Unit`

### Package `com.gym.feature.analytics.ui.components`
#### 📄 [`BodyMeasurementsSection.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/ui/components/BodyMeasurementsSection.kt)
**Key Functions / Procedures:**
- `fun BodyMeasurementsSection(measurements: List<BodyMeasurement>, latestMeasurement: BodyMeasurement?, deltas: BodyMeasurementDeltas?, bodyFatPercentage: Double?, leanBodyMassKg: Double?, waistToHipRatio: Double?, onOpenLogDialog: (): Unit`
- `fun MetricCard(label: String, value: String, subtext: String, accentColor: Color, modifier: Modifier = Modifier): Unit`
- `fun GirthChip(name: String, value: String, delta: Double?, isShrinkingGood: Boolean): Unit`

#### 📄 [`LogMeasurementDialog.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/ui/components/LogMeasurementDialog.kt)
**Key Functions / Procedures:**
- `fun LogMeasurementDialog(latestMeasurement: BodyMeasurement?, onDismiss: (): Unit`
- `fun MeasurementInputField(label: String, value: String, onValueChange: (String): Unit`

#### 📄 [`MuscleBalanceAndBreakdownCards.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/ui/components/MuscleBalanceAndBreakdownCards.kt)
**Key Functions / Procedures:**
- `fun MuscleGroupBalanceCard(balance: MuscleGroupBalance, balanceActionMessage: String? = null, onAutoBalanceClick: (BalanceStatus): Unit`
- `fun MuscleVolumeBreakdownCard(breakdown: List<MuscleCategoryVolume>): Unit`
- `fun MuscleProgressRow(item: MuscleCategoryVolume): Unit`

#### 📄 [`OneRmTrendSection.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/ui/components/OneRmTrendSection.kt)
**Key Functions / Procedures:**
- `fun OneRepMaxInteractiveCanvasSection(availableExercises: List<Exercise>, quickChips: List<QuickCompoundChip>, selectedExerciseId: Long?, summary: ExercisePrSummary?, onSelectExercise: (Long): Unit`
- `fun OneRepMaxCanvasLineChart(trendPoints: List<OneRmTrendPoint>): Unit`

#### 📄 [`WeeklyVolumeAndPrTrophiesCards.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/analytics/src/main/kotlin/com/gym/feature/analytics/ui/components/WeeklyVolumeAndPrTrophiesCards.kt)
**Key Functions / Procedures:**
- `fun TimeRangeSelector(selectedRange: AnalyticsTimeRange, onSelectRange: (AnalyticsTimeRange): Unit`
- `fun KpiSummaryCards(totalVolumeKg: Double, totalWorkouts: Int, totalSets: Int): Unit`
- `fun KpiCard(title: String, value: String, subtitle: String, icon: ImageVector, accentColor: Color, modifier: Modifier = Modifier): Unit`
- `fun WeeklyVolumeCanvasCard(weeklyVolumeHistory: List<WeeklyVolumePoint>): Unit`
- `fun CompoundHallOfFameSection(trophies: List<CompoundPrTrophy>): Unit`
- `fun TrophyStatChip(label: String, value: String): Unit`

## Module `:feature:coach` <a id="module-featurecoach"></a>
**Source Files:** 6

### Package `com.gym.feature.coach`
#### 📄 [`CoachViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/coach/src/main/kotlin/com/gym/feature/coach/CoachViewModel.kt)
**Declarations:**
- `class CoachUiState`
- `interface CoachIntent`
- `object ToggleRole : CoachIntent`
- `class SelectTab : CoachIntent`
- `class SelectReview : CoachIntent`
- `class ChangeFeedbackText : CoachIntent`
- `class ChangeRating : CoachIntent`
- `object SubmitReviewFeedback : CoachIntent`
- `class SetShowAddClientDialog : CoachIntent`
- `class ChangeNewClientName : CoachIntent`
- `class ChangeNewClientPhone : CoachIntent`
- `class ChangeNewClientGoal : CoachIntent`
- `class ChangeNewClientNotes : CoachIntent`
- `class ChangeNewClientSessions : CoachIntent`
- `object ConfirmCreateClient : CoachIntent`
- `class IncrementClientCompletedSession : CoachIntent`
- `class ExtendClientSubscription : CoachIntent`
- `class ChangeInviteCodeInput : CoachIntent`
- `object LinkCoachByCode : CoachIntent`
- `object UnlinkCoach : CoachIntent`
- `interface CoachEffect`
- `class ReviewSubmitted : CoachEffect`
- `class CoachViewModel : ViewModel()`
- `class LocalFormState`
**Key Functions / Procedures:**
- `fun handleIntent(intent: CoachIntent): Unit`

#### 📄 [`CoachViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/coach/src/test/kotlin/com/gym/feature/coach/CoachViewModelTest.kt)
**Declarations:**
- `class CoachViewModelTest`
- `class FakeCoachRepository : CoachRepository`
- `class SubmittedReview`
- `class FakeUserProfileRepository : UserProfileRepository`
**Key Functions / Procedures:**
- `fun getClientsFlow(): Flow<List<CoachClient>>`
- `fun getClientById(id: String): CoachClient?`
- `fun saveClient(client: CoachClient): Unit`
- `fun deleteClient(id: String): Unit`
- `fun incrementCompletedSession(id: String, timestamp: Long): Unit`
- `fun getClientCount(): Int`
- `fun getPendingReviewsForCoach(): Flow<List<SetVideoReview>>`
- `fun getVideoReviewForSet(setId: Long): Flow<SetVideoReview?>`
- `fun attachVideoToSet(setId: Long, localVideoUri: String, durationSeconds: Int): Long`
- `fun submitCoachReview(reviewId: Long, setId: Long, localVideoUri: String, feedbackComment: String, coachRating: Int, coachName: String): Unit`
- `fun getAssignmentsForAthlete(athleteId: String): Flow<List<CoachAssignment>>`
- `fun getAssignmentsByCoach(coachId: String): Flow<List<CoachAssignment>>`
- `fun saveAssignment(assignment: CoachAssignment): Long`
- `fun getUserProfile(id: String): Flow<UserProfile?>`
- *... and 14 more procedures*

### Package `com.gym.feature.coach.ui`
#### 📄 [`CoachReviewScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/coach/src/main/kotlin/com/gym/feature/coach/ui/CoachReviewScreen.kt)
**Key Functions / Procedures:**
- `fun CoachReviewScreen(onBackClick: (): Unit`

### Package `com.gym.feature.coach.ui.components`
#### 📄 [`AthleteCoachPortalTab.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/coach/src/main/kotlin/com/gym/feature/coach/ui/components/AthleteCoachPortalTab.kt)
**Key Functions / Procedures:**
- `fun AthleteCoachPortalTab(linkedCoachCode: String?, inviteCodeInput: String, inviteFeedbackMessage: String?, onInviteCodeChange: (String): Unit`

#### 📄 [`CoachClientsCrmTab.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/coach/src/main/kotlin/com/gym/feature/coach/ui/components/CoachClientsCrmTab.kt)
**Key Functions / Procedures:**
- `fun CoachClientsCrmTab(coachInviteCode: String, clients: List<CoachClient>, onOpenAddClientDialog: (): Unit`
- `fun AddClientDialog(name: String, phone: String, goal: String, notes: String, totalSessions: Int, onNameChange: (String): Unit`

#### 📄 [`CoachVideoReviewsTab.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/coach/src/main/kotlin/com/gym/feature/coach/ui/components/CoachVideoReviewsTab.kt)
**Key Functions / Procedures:**
- `fun CoachVideoReviewsTab(reviews: List<SetVideoReview>, activeReview: SetVideoReview?, feedbackText: String, rating: Int, onSelectReview: (SetVideoReview): Unit`
- `fun onIsPlayingChanged(playing: Boolean): Unit`
- `fun onPlayerError(error: PlaybackException): Unit`
- `fun ReviewListItemCard(review: SetVideoReview, onClick: (): Unit`

## Module `:feature:exercises` <a id="module-featureexercises"></a>
**Source Files:** 4

### Package `com.gym.feature.exercises`
#### 📄 [`ExercisesViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/exercises/src/main/kotlin/com/gym/feature/exercises/ExercisesViewModel.kt)
**Declarations:**
- `class ExercisesUiState`
- `interface ExercisesIntent`
- `class SearchQueryChanged : ExercisesIntent`
- `class SelectRegion : ExercisesIntent`
- `class SelectMuscleGroup : ExercisesIntent`
- `class SelectEquipment : ExercisesIntent`
- `object ToggleShowExcluded : ExercisesIntent`
- `class ExcludeExercise : ExercisesIntent`
- `class RestoreExercise : ExercisesIntent`
- `class CreateCustomExercise : ExercisesIntent`
- `class DeleteCustomExercise : ExercisesIntent`
- `interface ExercisesEffect`
- `class CustomExerciseCreated : ExercisesEffect`
- `class ExercisesViewModel : ViewModel()`
- `class FilterState`
**Key Functions / Procedures:**
- `fun handleIntent(intent: ExercisesIntent): Unit`
- `fun onSearchQueryChanged(query: String): Unit`
- `fun onRegionSelected(region: MuscleCategory?): Unit`
- `fun onEquipmentSelected(equipment: Equipment?): Unit`
- `fun onMuscleGroupSelected(group: MuscleGroup?): Unit`
- `fun toggleShowExcluded(): Unit`
- `fun excludeExercise(exerciseId: Long, reason: String = "Нет в моем зале"): Unit`
- `fun restoreExercise(exerciseId: Long): Unit`
- `fun deleteCustomExercise(exerciseId: Long): Unit`
- `fun createCustomExercise(name: String, muscleGroup: MuscleGroup, equipment: Equipment, defaultRestSeconds: Int = 90, initialPosition: String? = null, execution: String? = null, commonMistakes: String? = null, onSuccess: (Long): Unit`
- `fun createCustomExerciseInternal(name: String, muscleGroup: MuscleGroup, equipment: Equipment, defaultRestSeconds: Int = 90, initialPosition: String? = null, execution: String? = null, commonMistakes: String? = null, onSuccess: (Long): Unit`

#### 📄 [`ExercisesViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/exercises/src/test/kotlin/com/gym/feature/exercises/ExercisesViewModelTest.kt)
**Declarations:**
- `class ExercisesViewModelTest`
- `class FakeExerciseRepository : ExerciseRepository`
**Key Functions / Procedures:**
- `fun setInitial(exercises: List<Exercise>): Unit`
- `fun getAllExercises(): Flow<List<Exercise>>`
- `fun getActiveExercises(): Flow<List<Exercise>>`
- `fun getAllExercisesList(): List<Exercise>`
- `fun getExerciseById(id: Long): Exercise?`
- `fun getExercisesByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>>`
- `fun searchExercises(query: String): Flow<List<Exercise>>`
- `fun insertExercise(exercise: Exercise): Long`
- `fun updateExclusionStatus(id: Long, isExcluded: Boolean, reason: String?): Unit`
- `fun deleteCustomExercise(id: Long): Unit`
- `fun updateExerciseMaxWeight(id: Long, maxWeight: Double?): Unit`
- `fun setUp(): Unit`
- `fun tearDown(): Unit`
- `fun testFilteringByMuscleCategory_returnsOnlyMatchingExercises(): Unit`
- *... and 3 more procedures*

### Package `com.gym.feature.exercises.ui`
#### 📄 [`CreateExerciseDialog.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/exercises/src/main/kotlin/com/gym/feature/exercises/ui/CreateExerciseDialog.kt)
**Key Functions / Procedures:**
- `fun CreateExerciseDialog(onDismiss: (): Unit`

#### 📄 [`ExercisesScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/exercises/src/main/kotlin/com/gym/feature/exercises/ui/ExercisesScreen.kt)
**Key Functions / Procedures:**
- `fun ExercisesScreen(viewModel: ExercisesViewModel, onBackClick: (): Unit`
- `fun ExerciseListItem(exercise: Exercise, onClick: (): Unit`

## Module `:feature:onboarding` <a id="module-featureonboarding"></a>
**Source Files:** 15

### Package `com.gym.feature.onboarding`
#### 📄 [`OnboardingViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/OnboardingViewModel.kt)
**Declarations:**
- `class OnboardingUiState`
- `interface OnboardingIntent`
- `class SetName : OnboardingIntent`
- `class SetGender : OnboardingIntent`
- `class SetAge : OnboardingIntent`
- `class SetHeight : OnboardingIntent`
- `class SetWeight : OnboardingIntent`
- `class SetExperience : OnboardingIntent`
- `class SetGoal : OnboardingIntent`
- `class SetWorkoutsPerWeek : OnboardingIntent`
- `class SetRole : OnboardingIntent`
- `class SetLinkedCoachCode : OnboardingIntent`
- `object NextStep : OnboardingIntent`
- `object PreviousStep : OnboardingIntent`
- `object CompleteOnboarding : OnboardingIntent`
- `interface OnboardingEffect`
- `object OnboardingFinished : OnboardingEffect`
- `class OnboardingViewModel : ViewModel()`
**Key Functions / Procedures:**
- `fun handleIntent(intent: OnboardingIntent): Unit`
- `fun handleNextStep(): Unit`
- `fun handlePreviousStep(): Unit`
- `fun completeOnboarding(): Unit`
- `fun calculateBmi(heightCm: Float, weightKg: Float): Float`
- `fun recommendProgram(experience: TrainingExperience, goal: FitnessGoal,): String`

#### 📄 [`OnboardingViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/test/kotlin/com/gym/feature/onboarding/OnboardingViewModelTest.kt)
**Declarations:**
- `class OnboardingViewModelTest`
- `class FakeUserProfileRepository : UserProfileRepository`
**Key Functions / Procedures:**
- `fun getUserProfile(id: String): Flow<UserProfile?>`
- `fun getUserProfileSync(id: String): UserProfile?`
- `fun saveUserProfile(profile: UserProfile): Unit`
- `fun updateWeight(newWeight: Float, id: String): Unit`
- `fun hasCompletedProfile(): Boolean`
- `fun deleteUserProfile(id: String): Unit`
- `fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>>`
- `fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile`
- `fun saveEquipmentSettings(profile: EquipmentWeightProfile): Unit`
- `fun setUp(): Unit`
- `fun testInitialState(): Unit`
- `fun testStep0ValidationNameCannotBeBlank(): Unit`
- `fun testAnthropometryUpdatesRecalculateBmi(): Unit`
- `fun testStepNavigationLimits(): Unit`
- *... and 2 more procedures*

### Package `com.gym.feature.onboarding.auth`
#### 📄 [`AuthScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/auth/AuthScreen.kt)
**Key Functions / Procedures:**
- `fun AuthScreen(onAuthSuccess: (): Unit`
- `fun RoleSelectionCard(title: String, subtitle: String, description: String, iconRes: Int, isSelected: Boolean, onClick: (): Unit`

#### 📄 [`AuthViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/auth/AuthViewModel.kt)
**Declarations:**
- `class AuthUiState`
- `interface AuthIntent`
- `object ToggleMode : AuthIntent`
- `class SetEmail : AuthIntent`
- `class SetPassword : AuthIntent`
- `class SelectRole : AuthIntent`
- `object Submit : AuthIntent`
- `object ContinueAsGuest : AuthIntent`
- `interface AuthEffect`
- `object NavigateNext : AuthEffect`
- `class AuthViewModel : ViewModel()`
**Key Functions / Procedures:**
- `fun handleIntent(intent: AuthIntent): Unit`
- `fun submit(): Unit`
- `fun continueAsGuest(): Unit`

#### 📄 [`AuthViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/test/kotlin/com/gym/feature/onboarding/auth/AuthViewModelTest.kt)
**Declarations:**
- `class AuthViewModelTest`
- `class FakeUserProfileRepository : UserProfileRepository`
**Key Functions / Procedures:**
- `fun getUserProfile(id: String): Flow<UserProfile?>`
- `fun getUserProfileSync(id: String): UserProfile?`
- `fun saveUserProfile(profile: UserProfile): Unit`
- `fun updateWeight(newWeight: Float, id: String): Unit`
- `fun hasCompletedProfile(): Boolean`
- `fun deleteUserProfile(id: String): Unit`
- `fun getAllEquipmentSettings(): Flow<Map<Equipment, EquipmentWeightProfile>>`
- `fun getSettingsForEquipment(equipment: Equipment): EquipmentWeightProfile`
- `fun saveEquipmentSettings(profile: EquipmentWeightProfile): Unit`
- `fun setUp(): Unit`
- `fun tearDown(): Unit`
- `fun testRegistration_hashesPasswordWithSalt(): Unit`
- `fun testLogin_successfulWithCorrectPassword(): Unit`
- `fun testLogin_rejectsMismatchedPasswordWithClearRussianError(): Unit`
- *... and 2 more procedures*

### Package `com.gym.feature.onboarding.settings`
#### 📄 [`EquipmentSettingsScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/EquipmentSettingsScreen.kt)
**Key Functions / Procedures:**
- `fun EquipmentSettingsScreen(onBackClick: (): Unit`

#### 📄 [`SettingsViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/SettingsViewModel.kt)
**Declarations:**
- `class SettingsUiState`
- `interface SettingsIntent`
- `class SetDumbbellThreshold : SettingsIntent`
- `class SetCableStep : SettingsIntent`
- `class SetBarWeight : SettingsIntent`
- `class SetMinPlatesPair : SettingsIntent`
- `class SwitchRole : SettingsIntent`
- `object SignOutToGuest : SettingsIntent`
- `object ExportBackupJson : SettingsIntent`
- `object ExportWorkoutsCsv : SettingsIntent`
- `object ExportTelemetryLogs : SettingsIntent`
- `object ClearTelemetryLogs : SettingsIntent`
- `class SetShowRestoreDialog : SettingsIntent`
- `class SetRestoreJsonInput : SettingsIntent`
- `object ConfirmRestoreJson : SettingsIntent`
- `class SetShowPrivacyDialog : SettingsIntent`
- `class SetShowTermsDialog : SettingsIntent`
- `interface SettingsEffect`
- `class ShareContent : SettingsEffect`
- `class SettingsViewModel : ViewModel()`
- `class DialogState`
**Key Functions / Procedures:**
- `fun handleIntent(intent: SettingsIntent): Unit`

### Package `com.gym.feature.onboarding.settings.components`
#### 📄 [`BackupAndAccountCards.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/components/BackupAndAccountCards.kt)
**Key Functions / Procedures:**
- `fun BackupRestoreSectionCard(onExportJsonClick: (): Unit`
- `fun AccountAuthSectionCard(userProfile: UserProfile?, onNavigateToAuth: (): Unit`
- `fun LegalInfoSectionCard(onOpenPrivacyClick: (): Unit`

#### 📄 [`EquipmentCalibrationCards.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/components/EquipmentCalibrationCards.kt)
**Key Functions / Procedures:**
- `fun DumbbellConfigCard(dumbbellThreshold: Double, dumbbellSmallStep: Double, dumbbellHeavyStep: Double, onThresholdChange: (Double): Unit`
- `fun CableConfigCard(cableStep: Double, onStepSelect: (Double): Unit`
- `fun BarbellConfigCard(barWeight: Double, minPlatesPair: Double, onBarWeightSelect: (Double): Unit`
- `fun EquipmentConfigCard(title: String, subtitle: String, content: @Composable (): Unit`
- `fun StepChip(label: String, isSelected: Boolean, onClick: (): Unit`

#### 📄 [`SettingsDialogs.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/components/SettingsDialogs.kt)
**Key Functions / Procedures:**
- `fun RestoreJsonDialog(restoreJsonInput: String, importStatusMessage: String?, onInputChange: (String): Unit`
- `fun PrivacyPolicyDialog(onDismiss: (): Unit`
- `fun TermsOfServiceDialog(onDismiss: (): Unit`

### Package `com.gym.feature.onboarding.ui`
#### 📄 [`OnboardingScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/ui/OnboardingScreen.kt)
**Key Functions / Procedures:**
- `fun OnboardingScreen(viewModel: OnboardingViewModel, onOnboardingComplete: (): Unit`

### Package `com.gym.feature.onboarding.ui.components`
#### 📄 [`AnthropometryStep.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/ui/components/AnthropometryStep.kt)
**Key Functions / Procedures:**
- `fun AnthropometryStep(heightCm: Float, weightKg: Float, bmi: Float, onHeightChange: (Float): Unit`

#### 📄 [`OnboardingControls.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/ui/components/OnboardingControls.kt)
**Key Functions / Procedures:**
- `fun StepIndicator(currentStep: Int, totalSteps: Int, modifier: Modifier = Modifier): Unit`
- `fun OnboardingBottomBar(currentStep: Int, totalSteps: Int, canProceed: Boolean, isSaving: Boolean, onPreviousClick: (): Unit`

#### 📄 [`PersonalInfoStep.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/ui/components/PersonalInfoStep.kt)
**Key Functions / Procedures:**
- `fun PersonalInfoStep(name: String, gender: Gender, age: Int, role: UserRole, onNameChange: (String): Unit`

#### 📄 [`TrainingProfileStep.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/ui/components/TrainingProfileStep.kt)
**Key Functions / Procedures:**
- `fun TrainingProfileStep(experience: TrainingExperience, goal: FitnessGoal, workoutsPerWeek: Int, recommendedProgram: String, role: UserRole, coachInviteCode: String?, linkedCoachCode: String?, onExperienceChange: (TrainingExperience): Unit`

## Module `:feature:templates` <a id="module-featuretemplates"></a>
**Source Files:** 7

### Package `com.gym.feature.templates`
#### 📄 [`TemplatesContract.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/main/kotlin/com/gym/feature/templates/TemplatesContract.kt)
**Declarations:**
- `class TemplateExerciseDraft`
- `class TemplatesListUiState`
- `class TemplateEditorUiState`
- `interface TemplateEditorIntent`
- `class ChangeTitle : TemplateEditorIntent`
- `class ChangeDescription : TemplateEditorIntent`
- `class AddExercise : TemplateEditorIntent`
- `class RemoveExercise : TemplateEditorIntent`
- `class UpdateSetsCount : TemplateEditorIntent`
- `class UpdateRestSeconds : TemplateEditorIntent`
- `class LinkAsSuperset : TemplateEditorIntent`
- `class UnlinkFromSuperset : TemplateEditorIntent`
- `object SaveTemplate : TemplateEditorIntent`

#### 📄 [`TemplatesViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/main/kotlin/com/gym/feature/templates/TemplatesViewModel.kt)
**Declarations:**
- `interface TemplatesEffect`
- `class TemplateSaved : TemplatesEffect`
- `class TemplatesViewModel : ViewModel()`
**Key Functions / Procedures:**
- `fun selectActivePlan(planId: Long): Unit`
- `fun initEditor(templateId: Long = 0, forceReset: Boolean = false): Unit`
- `fun clearEditorSession(): Unit`
- `fun handleIntent(intent: TemplateEditorIntent): Unit`
- `fun saveTemplate(onSaved: ((Long): Unit`
- `fun deleteTemplate(id: Long): Unit`

#### 📄 [`TemplatesViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/test/kotlin/com/gym/feature/templates/TemplatesViewModelTest.kt)
**Declarations:**
- `class TemplatesViewModelTest`
- `class FakeTemplateRepository : TemplateRepository`
- `class FakeWorkoutRepository : WorkoutRepository`
**Key Functions / Procedures:**
- `fun getAllTemplatesWithExercises(): Flow<List<WorkoutTemplate>>`
- `fun getTemplateWithExercises(templateId: Long): WorkoutTemplate?`
- `fun saveTemplateWithExercises(template: WorkoutTemplate, exercises: List<TemplateExercise>): Long`
- `fun deleteTemplate(id: Long): Unit`
- `fun incrementSetsForExercises(exerciseIds: List<Long>, delta: Int): Int`
- `fun replaceExerciseInTemplate(templateId: Long, oldExerciseId: Long, newExercise: Exercise): Unit`
- `fun syncWorkoutStructureToTemplate(templateId: Long, workoutExercises: List<com.gym.core.model.WorkoutExercise>): Unit`
- `fun getAllPlansWithDaysFlow(): Flow<List<WorkoutPlan>>`
- `fun getActivePlanWithDaysFlow(): Flow<WorkoutPlan?>`
- `fun setActivePlan(planId: Long): Unit`
- `fun getActiveWorkout(): Flow<Workout?>`
- `fun getCompletedWorkouts(): Flow<List<Workout>>`
- `fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>>`
- `fun getWorkoutById(workoutId: Long): Workout?`
- *... and 25 more procedures*

### Package `com.gym.feature.templates.ui`
#### 📄 [`TemplateEditorScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplateEditorScreen.kt)
**Key Functions / Procedures:**
- `fun TemplateEditorScreen(templateId: Long, viewModel: TemplatesViewModel, onBackClick: (): Unit`
- `fun TemplateExerciseItemView(item: TemplateExerciseDraft, isSelectedForSuperset: Boolean, onSelectForSuperset: (): Unit`

#### 📄 [`TemplatesListScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplatesListScreen.kt)
**Key Functions / Procedures:**
- `fun TemplatesListScreen(viewModel: TemplatesViewModel, onCreateTemplateClick: (): Unit`

### Package `com.gym.feature.templates.ui.components`
#### 📄 [`TemplateCardItem.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/main/kotlin/com/gym/feature/templates/ui/components/TemplateCardItem.kt)
**Key Functions / Procedures:**
- `fun TemplateCardItem(template: WorkoutTemplate, onClick: (): Unit`
- `fun EmptyTemplatesPlaceholder(modifier: Modifier = Modifier, onCreateClick: (): Unit`

#### 📄 [`WeeklyPlanComponents.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/templates/src/main/kotlin/com/gym/feature/templates/ui/components/WeeklyPlanComponents.kt)
**Key Functions / Procedures:**
- `fun TodayWorkoutFocusCard(plan: WorkoutPlan, todayDayOfWeek: Int, selectedDayOfWeek: Int, onSelectDay: (Int): Unit`
- `fun SelectPlanBottomSheet(plans: List<WorkoutPlan>, activePlanId: Long?, onSelectPlan: (Long): Unit`

## Module `:feature:workout` <a id="module-featureworkout"></a>
**Source Files:** 11

### Package `com.gym.feature.workout`
#### 📄 [`WorkoutViewModel.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt)
**Declarations:**
- `class RestTimerState`
- `interface WorkoutUiState`
- `object Idle : WorkoutUiState`
- `class Active : WorkoutUiState`
- `class WorkoutScreenUiState`
- `interface WorkoutIntent`
- `class StartFromTemplate : WorkoutIntent`
- `class StartEmptyWorkout : WorkoutIntent`
- `class RepeatWorkout : WorkoutIntent`
- `class FinishWorkout : WorkoutIntent`
- `class DiscardWorkout : WorkoutIntent`
- `class DeleteCompletedWorkout : WorkoutIntent`
- `object ToggleAutoProgression : WorkoutIntent`
- `class ApplyRecommendation : WorkoutIntent`
- `class AddExerciseToActive : WorkoutIntent`
- `class ReplaceExerciseInActive : WorkoutIntent`
- `class RemoveExerciseFromActive : WorkoutIntent`
- `class AddSetToExercise : WorkoutIntent`
- `class RemoveSet : WorkoutIntent`
- `class ToggleSetCompletion : WorkoutIntent`
- `class UpdateSetWeightAndReps : WorkoutIntent`
- `class ToggleSetType : WorkoutIntent`
- `class UpdateSet : WorkoutIntent`
- `class AddWarmupPyramid : WorkoutIntent`
- `class SetExerciseMaxWeight : WorkoutIntent`
- `class SaveAndCompleteSet : WorkoutIntent`
- `class LogPlateCalculatorOpened : WorkoutIntent`
- `class UpdateSetEffort : WorkoutIntent`
- `class AttachVideoToSet : WorkoutIntent`
- `class StartRestTimer : WorkoutIntent`
- `class AdjustRestTimer : WorkoutIntent`
- `object StopRestTimer : WorkoutIntent`
- `object ExportHistoryCsv : WorkoutIntent`
- `object ExportFullBackupJson : WorkoutIntent`
- `interface WorkoutEffect`
- `class WorkoutFinished : WorkoutEffect`
- `class ShareExport : WorkoutEffect`
- `class WorkoutViewModel : ViewModel()`
- `class Tuple5`
**Key Functions / Procedures:**
- `fun handleIntent(intent: WorkoutIntent): Unit`
- `fun toggleAutoProgression(): Unit`
- `fun startDurationTicker(startTime: Long): Unit`
- `fun startRestTimer(seconds: Int = 90): Unit`
- `fun adjustRestTimer(deltaSeconds: Int): Unit`
- `fun setRestTimer(seconds: Int): Unit`
- `fun stopRestTimer(logSkip: Boolean = true): Unit`
- `fun attachVideoToSet(setId: Long, uriString: String): Unit`
- `fun getEquipmentProfile(equipment: Equipment): EquipmentWeightProfile`
- `fun computeRecommendationForExercise(exercise: WorkoutExercise, overrideSetId: Long? = null, overrideIsCompleted: Boolean? = null, effort: PerceivedEffort? = null, overrideWeight: Double? = null, overrideReps: Int? = null): ProgressionRecommendation`
- `fun loadProgressionRecommendations(workout: Workout): Unit`
- `fun applyProgressionRecommendation(workoutExerciseId: Long, recommendation: ProgressionRecommendation): Unit`
- `fun submitCoachFeedback(reviewId: Long, setId: Long, uri: String, comment: String, rating: Int, coachName: String): Unit`
- `fun getCurrentUserId(): String`
- *... and 24 more procedures*

#### 📄 [`WorkoutViewModelTest.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/test/kotlin/com/gym/feature/workout/WorkoutViewModelTest.kt)
**Declarations:**
- `class WorkoutViewModelTest`
- `class FakeTelemetryRepository : TelemetryRepository`
- `class FakeRestTimerController : RestTimerController`
- `class FakeWorkoutRepository : WorkoutRepository`
- `class FakeTemplateRepository : TemplateRepository`
- `class FakeCoachRepository : CoachRepository`
**Key Functions / Procedures:**
- `fun recordEvent(event: TelemetryRecord): Unit`
- `fun exportTelemetryJsonl(): String`
- `fun clearTelemetryLogs(): Unit`
- `fun getTelemetryEventCount(): Int`
- `fun getSessionId(): String`
- `fun start(seconds: Int): Unit`
- `fun adjust(deltaSeconds: Int): Unit`
- `fun stop(): Unit`
- `fun getActiveWorkout(): Flow<Workout?>`
- `fun getCompletedWorkouts(): Flow<List<Workout>>`
- `fun getCompletedWorkoutsForUser(userId: String): Flow<List<Workout>>`
- `fun getWorkoutById(workoutId: Long): Workout?`
- `fun getLatestCompletedWorkout(): Workout?`
- `fun getLatestCompletedSetsForExercise(exerciseId: Long, userId: String, limit: Int): List<WorkoutSet>`
- *... and 63 more procedures*

### Package `com.gym.feature.workout.service`
#### 📄 [`AndroidRestTimerController.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/service/AndroidRestTimerController.kt)
**Declarations:**
- `class AndroidRestTimerController : RestTimerController`
**Key Functions / Procedures:**
- `fun start(seconds: Int): Unit`
- `fun adjust(deltaSeconds: Int): Unit`
- `fun stop(): Unit`

#### 📄 [`RestTimerService.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/service/RestTimerService.kt)
**Declarations:**
- `class RestTimerService : Service()`
**Key Functions / Procedures:**
- `fun start(context: Context, seconds: Int): Unit`
- `fun adjust(context: Context, deltaSeconds: Int): Unit`
- `fun stop(context: Context): Unit`
- `fun onCreate(): Unit`
- `fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int`
- `fun startCountdown(seconds: Int): Unit`
- `fun adjustCountdown(delta: Int): Unit`
- `fun stopCountdown(): Unit`
- `fun onTimerFinished(): Unit`
- `fun triggerVibration(): Unit`
- `fun buildNotification(remaining: Int, total: Int): android.app.Notification`
- `fun updateNotification(remaining: Int, total: Int): Unit`
- `fun createNotificationChannel(): Unit`
- `fun onDestroy(): Unit`
- *... and 1 more procedures*

### Package `com.gym.feature.workout.ui`
#### 📄 [`LiveWorkoutScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/ui/LiveWorkoutScreen.kt)
**Key Functions / Procedures:**
- `fun LiveWorkoutScreen(viewModel: WorkoutViewModel, onFinishClick: (Long): Unit`
- `fun WorkoutDurationBadge(durationFlow: kotlinx.coroutines.flow.StateFlow<Long>, modifier: Modifier = Modifier): Unit`
- `fun ActiveWorkoutContent(workout: Workout, durationFlow: kotlinx.coroutines.flow.StateFlow<Long>, restTimer: RestTimerState, recommendations: Map<Long, ProgressionRecommendation> = emptyMap(): Unit`

#### 📄 [`WorkoutHistoryScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/ui/WorkoutHistoryScreen.kt)
**Key Functions / Procedures:**
- `fun WorkoutHistoryScreen(viewModel: WorkoutViewModel, onWorkoutClick: (Long): Unit`

#### 📄 [`WorkoutSummaryScreen.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/ui/WorkoutSummaryScreen.kt)
**Key Functions / Procedures:**
- `fun WorkoutSummaryScreen(workoutId: Long, viewModel: WorkoutViewModel, onDoneClick: (): Unit`

### Package `com.gym.feature.workout.ui.components`
#### 📄 [`RestTimerBanner.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/ui/components/RestTimerBanner.kt)
**Key Functions / Procedures:**
- `fun RestTimerBanner(timerState: RestTimerState, onAdjust: (Int): Unit`

#### 📄 [`WorkoutDialogs.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/ui/components/WorkoutDialogs.kt)
**Key Functions / Procedures:**
- `fun SetEditDialog(set: WorkoutSet, equipment: Equipment = Equipment.BARBELL, equipmentProfile: EquipmentWeightProfile? = null, onDismiss: (): Unit`
- `fun SetMaxWeightDialog(exerciseName: String, currentMaxWeight: Double?, onDismiss: (): Unit`
- `fun ReplaceExerciseDialog(currentExercise: Exercise, allExercises: List<Exercise>, templateTitle: String? = null, onDismiss: (): Unit`
- `fun ConfirmTemplateSyncDialog(templateTitle: String, onDismiss: (): Unit`

#### 📄 [`WorkoutExerciseCard.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/ui/components/WorkoutExerciseCard.kt)
**Key Functions / Procedures:**
- `fun WorkoutExerciseCard(exercise: WorkoutExercise, recommendation: ProgressionRecommendation? = null, muscleReadiness: MuscleReadinessState? = null, isAutoProgression: Boolean = false, onApplyRecommendation: (ProgressionRecommendation): Unit`
- `fun WorkoutSetRow(set: WorkoutSet, onToggleType: (): Unit`
- `fun SmartProgressionBanner(recommendation: ProgressionRecommendation, isAutoProgression: Boolean = false, onApplyClick: (): Unit`

### Package `com.gym.feature.workout.video`
#### 📄 [`VideoRecordingHelper.kt`](file:///C:/Users/ThinkpadX1/Downloads/Gym/feature/workout/src/main/kotlin/com/gym/feature/workout/video/VideoRecordingHelper.kt)
**Declarations:**
- `object VideoRecordingHelper`
**Key Functions / Procedures:**
- `fun createVideoFileUri(context: Context, setId: Long): Pair<File, Uri>`
- `fun createCaptureVideoIntent(outputUri: Uri): Intent`
