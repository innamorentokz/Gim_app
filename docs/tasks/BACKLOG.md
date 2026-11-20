# Task Backlog & Traceability Register

> **File Purpose:** Центральный реестр задач, доработок и архитектурных изменений проекта Gym Workout Tracker (`The Iron Apex`).
> **AI Usage:** Все AI-агенты и модели обращаются к этому файлу для сопоставления меток вида `[AI-TASK:TASK-xxx]` в исходном коде с контекстом требований и проверочными критериями.
> **Language Policy:** Описания задач ведутся на русском (для человека), а ключевые AI-резюме и метки в коде — на лаконичном английском для максимальной экономии токенов (`Token-Optimized English`).

---

## 1. Backlog Summary Table

| Task ID | Status | Module(s) | Summary (AI / EN) | Описание задачи (RU) |
|---|---|---|---|---|
| `TASK-037` | `DONE` | `:core:database`, `:core:model`, `:core:data`, `:feature:workout`, `scripts/` | Active Workout Lifecycle Integrity, Zombie Session Auto-Cleanup & Telemetry Payload Precision | Исправление бага зомби-тренировок: детерминированная сортировка `getActiveWorkout()` (`ORDER BY startTime DESC, id DESC`), отмена брошенных сессий при старте новой (`cancelOtherActiveWorkouts`), автоочистка сессий старше 12 ч при инициализации `WorkoutViewModel`, расчет реалистичной длительности тренировки по выполненным подходам (устранение искажений в 12–40 ч) и передача реальных `exerciseId`, `setNumber`, `weight`, `reps` в телеметрию |
| `TASK-036` | `DONE` | `:core:ui`, `scripts/`, `docs/` | Production-Grade Tactical Duotone Glyphs (Cyber Lime + White, 24dp) & Brand Style Guide | Полная замена набора из 40 векторных иконок на двухтоновые эталонные силуэты (Tactical Duotone: Cyber Lime #22C55E + Crisp White #F9FAFB) на сетке 24x24dp: 2 чистых пути на файл, размер всего комплекта 24.5 КБ (вместо 5.6 МБ в коде и 16.4 МБ в SVG), 100% контраст на AMOLED, создание Brand Style Guide и обновление стандартов |
| `TASK-035` | `DONE` | `AGENTS.md`, `.agents/`, `docs/` | AI Self-Learning Post-Mortem, Zero-Noise Memory Hygiene & Verification Loop Rules | Внедрение регламента обязательного Post-Mortem в MCP memory (Правило 5), политики Zero-Noise гигиены памяти и детерминированного контура валидации через автоматические юнит-тесты (Правило 11) |
| `TASK-034` | `DONE` | `scripts/`, `:core:model`, `:core:data`, `:feature:onboarding`, `:feature:workout`, `:feature:exercises`, `:app` | Offline-First Telemetry Engine, In-App Diagnostics Export & AI Telemetry Analyzer Script | Внедрение автономного сбора телеметрии тестирования (экраны, клики, подходы, воронка тренировок, поиск в каталоге, ошибки и перехват падений), удобная выгрузка диагностического журнала JSONL из настроек и через ADB, и автономный аналитический скрипт для AI-агента `scripts/analyze_telemetry.py` для выявления UX-трения, ненайденных упражнений и генерации диагностических отчетов |
| `TASK-033` | `DONE` | `:core:ui`, `:feature:onboarding`, `:feature:workout`, `All Modules` | New Tactical Vector Icons Integration & Ergonomics Polish | Пакетная конвертация и глубокая оптимизация 40 свежесгенерированных SVG-иконок (`icons/`), удаление непрозрачных подложек, ограничение длины pathData <= 20000 для стабильности AAPT2, расширение витрины `GymIconsShowcase` блоком оборудования и замена Material-эрзацев и эмодзи на фирменные тактические векторы |
| `TASK-032` | `DONE` | `scripts/`, `docs/architecture/`, `All Modules` | Automated Codebase Symbol & Function Reference Generator + Post-Release Policy | Разработка и внедрение автоматического генератора справочника модулей, процедур и функций `scripts/generate_ai_codebase_reference.py`, формирование документа `docs/architecture/AI_CODEBASE_REFERENCE.md` и фиксация Правила 10 в `AGENTS.md` по обязательной актуализации справочника после каждого релиза |
| `TASK-031` | `DONE` | `:core:data`, `:feature:workout` | Workout History Pre-population Chronological Order & SmartProgression Fix | Исправление инверсии порядка подходов при предзаполнении: изоляция подходов последней завершенной сессии упражнения с сортировкой по `setNumber ASC`, фоллбэк на финальный рабочий вес при расширении количества подходов, согласование хронологии для `SmartProgressionEngine` |
| `TASK-030` | `DONE` | `:core:model`, `:app` | VectorDrawable AAPT2 Safety Margin & PBKDF2 Password Hashing | Декомпозиция монохромной иконки (макс. длина pathData снижена с 24966 до 11931 символов, запас >50%) и криптографический апгрейд хэширования паролей до PBKDF2WithHmacSHA256 (10 000 итераций) с сохранением обратной совместимости для SHA-256 |
| `TASK-029` | `DONE` | `:core:data`, `:feature:analytics`, `:feature:templates` | Expanded Unit Test Coverage for Repository & ViewModels | Расширение тестового покрытия: добавлены тесты репозитория `OfflineFirstWorkoutRepositoryTest`, а также MVI-тесты `AnalyticsViewModelTest` (объем, Epley 1RM, временные диапазоны) и `TemplatesViewModelTest` (редактор, суперсеты, подходы) со 100% успехом |
| `TASK-028` | `DONE` | `:core:database` | Room Composite Query Indices & Incremental Schema Migration 9 -> 10 | Оптимизация производительности SQLite: добавлены составные индексы `(userId, status, startTime)`, `(isCompleted, completedAt)`, индексы тренера, инкрементальная миграция Room 9->10 (`MIGRATION_9_10`) и автоэкспорт схемы `10.json` |
| `TASK-027` | `DONE` | `:feature:workout` | Ticker Decoupling & Recomposition Isolation in LiveWorkoutScreen | Изоляция ежесекундного тикера длительности тренировки: вынос `workoutDurationSeconds` из `screenState` в изолированный `WorkoutDurationBadge`, предотвращение паразитных рекомпозиций `LazyColumn`, защита таймера отдыха от Doze-дрейфа через `SystemClock.elapsedRealtime()` |
| `TASK-026` | `DONE` | `:core:database`, `:core:data` | Atomic DB Transactions & Backup Foreign Key Hardening | Обеспечение строгой атомарности операций БД: атомарное создание тренировок с упражнениями (`insertWorkoutWithExercises` в Room `@Transaction`), транзакционный импорт бэкапов `database.withTransaction` с валидацией внешних ключей упражнений |
| `TASK-025` | `DONE` | `:core:ui`, `:core:model`, `:core:database`, `:core:data`, `:feature:onboarding`, `:feature:exercises`, `:feature:workout`, `:feature:analytics`, `:feature:coach`, `:app` | VectorDrawable Optimization, Local Salted SHA-256 Auth, Room Migrations, Extended Icons Removal & MVI Unit Tests | Комплексная техническая реабилитация: оптимизация 51 VectorDrawable (размер XML снижен с 10.6 МБ до 3.5 МБ, 2.96x), соленый SHA-256 хэшер паролей и локальная аутентификация в `AuthViewModel`, реактивный профиль в `AnalyticsViewModel`, инкрементальная миграция Room 8->9 (`MIGRATION_8_9`) с защитой от деструктивного отката, удаление тяжелой зависимости `material-icons-extended` (экономия 10.2 МБ APK) с переходом на легковесный `GymVectors` / `GymIcons.Vectors`, ProGuard/R8 правила и полное покрытие MVI ViewModels unit-тестами (100% pass). |
| `TASK-024` | `DONE` | All 11 modules (`:core:model`, `:core:database`, `:core:data`, `:feature:*`, `:app`) | Clean 11-Module Architecture, Repository Layer, Strict MVI & God-Screen Decomposition | Архитектурная перестройка: выделение `:core:data`, `:feature:onboarding`, `:feature:analytics`, `:feature:coach`, полная изоляция Room за репозиториями, перевод всех экранов на строгий MVI (`UiState` + `Intent` + `Effect`), вынос `RestTimerController` и декомпозиция God-экранов (>1000 строк) |
| `TASK-023` | `DONE` | `:app`, `:core:ui`, `:feature:templates`, `:feature:exercises`, `:feature:workout` | Android Launcher Adaptive Icon, Tactical Profile Badge & Global Icon Scale Harmonization | Обновление системной адаптивной иконки приложения на рабочем столе (`ic_launcher`), замена иконки профиля в TopBar на тактический вектор `ic_action_profile` и масштабное увеличение читаемости иконок сплитов (30dp + бейдж), мышц и оборудования |
| `TASK-022` | `DONE` | `:core:ui`, `:core:model`, `:feature:workout`, `:feature:templates`, `:feature:exercises` | Unified Tactical Icon Polish, RPE Autoregulation & Ergonomics Fixes | Устранение дефектов читаемости и масштаба иконок (TopBar, BottomNav, Chips, Timer, Video, Calc), живая RPE-авторегуляция подходов, фикс автосворачивания с 0 кг веса и исключение перезаписи веса |
| `TASK-021` | `DONE` | `:core:ui`, `:feature:templates`, `:feature:workout` | Tactical Iron Hex Full Vector Asset Refresh | Полная замена векторных иконок приложения на высокодетализированную графику из `icon new` (37 ресурсов) |
| `TASK-017` | `DONE` | `:feature:workout` | Full-input card collapse UX | Сворачивание упражнения строго после полного ввода: чекбокс + вес + повторы + RPE |
| `TASK-018` | `DONE` | `:core:model`, `:feature:workout` | Dynamic 1RM Epley overload engine | Научный перерасчет рабочего веса по формуле 1ПМ (Epley) при превышении целевых повторов |
| `TASK-019` | `DONE` | `:core:database`, `:feature:workout` | Adaptive muscle plan balancing | Автоматическая корректировка (+1 подход) в шаблонах при выявлении мышечного дисбаланса |
| `TASK-020` | `DONE` | `:app` | Unified root APK deploy automation | Автоматическое сохранение `TheIronApex-v<version>-debug.apk` в корень проекта через Gradle |
| `TASK-016` | `DONE` | `:core:database`, `:core:model`, `:feature:templates` | Weekly Workout Plans routine engine | Недельные программы тренировок (PPL, Верх/Низ, Сплит Арнольда) и виджет «Фокус сегодня» |
| `TASK-015` | `DONE` | `:core:ui` | Tactical Iron Hex vector icons | Векторные иконки групп мышц, целей и сплитов в фирменном шестигранном стиле |

---

## 2. Detailed Task Cards

### [TASK-037] Active Workout Lifecycle Integrity, Zombie Session Auto-Cleanup & Telemetry Precision
- **Status:** `DONE`
- **Module:** `:core:database`, `:core:model`, `:core:data`, `:feature:workout`, `scripts/`
- **AI Summary (EN):**
  1. *Deterministic Active Workout Resolution:* Added `ORDER BY startTime DESC, id DESC LIMIT 1` to `WorkoutDao.getActiveWorkout()`, eliminating zombie session deadlocks where the earliest abandoned in-progress workout permanently blocked newer workouts from rendering.
  2. *Automatic Orphan Cleanup:* Implemented `cancelOtherActiveWorkouts(exceptWorkoutId)` invoked on `startWorkoutFromTemplate`, `startEmptyWorkout`, and `repeatWorkout`. Added `cleanupStaleWorkouts(maxAgeHours = 12)` in `OfflineFirstWorkoutRepository` executed automatically on `WorkoutViewModel.init`.
  3. *Realistic Session Duration:* Replaced naive `System.currentTimeMillis() - startTime` in `finishWorkout` with an effective duration bounded to actual set completion timestamps (`completedAt`), eliminating multi-hour (12–41 hour) runaway stats in analytics and telemetry.
  4. *Telemetry Precision:* Replaced hardcoded `0L`, `0`, `0.0` in `toggleSetCompletion` and `updateSetWeightAndReps` with actual `exerciseId`, `setNumber`, `weight`, and `reps`. Enhanced `analyze_telemetry.py` to correctly calculate set tonnage and filter runaway duration outliers.
  5. *Deterministic Verification:* 100% test pass across all 203 tasks via `./gradlew testDebugUnitTest`. Built and deployed `TheIronApex-v1.0.2-debug.apk` in the project root.
- **Affected Files:**
  - `core/database/src/main/kotlin/com/gym/core/database/dao/WorkoutDao.kt`
  - `core/model/src/main/kotlin/com/gym/core/model/repository/WorkoutRepository.kt`
  - `core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepository.kt`
  - `core/data/src/test/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepositoryTest.kt`
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt`
  - `feature/workout/src/test/kotlin/com/gym/feature/workout/WorkoutViewModelTest.kt`
  - `feature/analytics/src/test/kotlin/com/gym/feature/analytics/AnalyticsViewModelTest.kt`
  - `scripts/analyze_telemetry.py`
  - `app/build.gradle.kts`

### [TASK-036] Production-Grade Tactical Solid Glyphs (24dp) Icon Set Replacement
- **Status:** `DONE`
- **Module:** `:core:ui`, `scripts/`, `docs/`
- **AI Summary (EN):**
  1. *Architecture Defect Resolution:* Replaced bloated, multi-layered 3D vector-trace XML assets (40 files, 5.6 MB in codebase, 16.4 MB in SVGs, up to 1800 paths/file, non-tintable) with clean, mathematical 24x24dp Tactical Solid Glyphs.
  2. *Specification & Performance:* Strictly 1-2 `<path>` elements per file using `android:fillColor="#FFFFFFFF"`, enabling 100% native Compose tinting (`MaterialTheme.colorScheme.primary` Cyber Lime, `onSurface`, disabled gray).
  3. *Size Compression:* Reduced total asset weight from 5.61 MB to 21.08 KB (~0.5 KB/icon, >250x compression ratio), eliminating all AAPT2 UTF-8 string buffer overflow risks (`max_d` < 300 chars vs 53,661 chars previously).
  4. *Deterministic Verification:* 100% test pass on `:core:ui:assembleDebug` and `./gradlew testDebugUnitTest`. Successfully produced `TheIronApex-v1.0.1-debug.apk` in project root.
- **Affected Files:**
  - `core/ui/src/main/res/drawable/ic_*.xml` (40 files)
  - `scripts/generate_tactical_glyphs.py`
  - `docs/tasks/BACKLOG.md`
  - `docs/notes/DEV_LOG.md`
  - `docs/architecture/AI_CODEBASE_REFERENCE.md`

### [TASK-035] AI Self-Learning Post-Mortem, Zero-Noise Memory Hygiene & Verification Loop Rules
- **Status:** `DONE`
- **Module:** `AGENTS.md`, `.agents/`, `docs/`
- **AI Summary (EN):**
  1. *Rule 5 Modernization:* Upgraded Rule 5 in `AGENTS.md` with mandatory Post-Mortem recording into MCP `memory` (`add_observations`, `create_entities`) upon completing tasks or fixing multi-iteration non-trivial bugs. Established a strict Zero-Noise memory policy focusing exclusively on high-cost engineering pitfalls (Koin DI, Room migrations, AAPT2, emulators) with periodic deprecation pruning.
  2. *Deterministic Verification Loop (Rule 11):* Introduced mandatory Rule 11 in `AGENTS.md` requiring automated local unit test verification (`./gradlew testDebugUnitTest`) before user handoff and prohibiting passing broken builds or tests to the user.
  3. *Skill Synchronization:* Updated `.agents/skills/gym-architecture-and-standards/SKILL.md` with Section 6 enshrining self-learning, memory hygiene, and deterministic verification.
- **Affected Files:**
  - `AGENTS.md`
  - `.agents/skills/gym-architecture-and-standards/SKILL.md`
  - `docs/tasks/BACKLOG.md`
  - `docs/notes/DEV_LOG.md`

---

### [TASK-034] Offline-First Telemetry Engine, In-App Diagnostics Export & AI Telemetry Analyzer Script
- **Status:** `DONE`
- **Module:** `scripts/`, `:core:model`, `:core:data`, `:feature:onboarding`, `:feature:workout`, `:feature:exercises`, `:app`
- **AI Summary (EN):**
  1. *AI Telemetry Analyzer CLI:* Created `scripts/analyze_telemetry.py` to ingest testing logs (via `--file`, `--pull` adb command, or `--logcat`), parsing structured JSONL events into workout funnels, UX friction/rage clicks, catalog search gaps (zero-result queries), crash stack traces, and generating KaTeX/Mermaid markdown reports (`docs/reports/TELEMETRY_REPORT_<TIMESTAMP>.md`).
  2. *Domain Telemetry Contracts:* Added `TelemetryEvent` sealed hierarchy and `TelemetryRepository` in `:core:model` ensuring zero Android SDK coupling and full offline support.
  3. *Rolling File Telemetry Engine:* Implemented `OfflineFirstTelemetryRepository` in `:core:data` with asynchronous coroutine buffered writing, rolling file retention (`files/telemetry/events.jsonl`, max 5 MB cap), and JSON export.
  4. *In-App Export & Interception:* Integrated uncaught exception handler in `GymApp`, route transition tracking in `GymNavHost`, workout/set tracking in `WorkoutViewModel`, search queries in `ExercisesViewModel`, and a 1-tap "Export Telemetry Logs" intent and share sheet in `SettingsViewModel` / `EquipmentSettingsScreen`.
- **Affected Files:**
  - `scripts/analyze_telemetry.py`
  - `core/model/src/main/kotlin/com/gym/core/model/telemetry/TelemetryEvent.kt`
  - `core/model/src/main/kotlin/com/gym/core/model/repository/TelemetryRepository.kt`
  - `core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstTelemetryRepository.kt`
  - `core/data/src/main/kotlin/com/gym/core/data/di/DataModule.kt`
  - `app/src/main/kotlin/com/gym/tracker/GymApp.kt`
  - `app/src/main/kotlin/com/gym/tracker/navigation/GymNavHost.kt`
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt`
  - `feature/exercises/src/main/kotlin/com/gym/feature/exercises/ExercisesViewModel.kt`
  - `feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/SettingsViewModel.kt`
  - `feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/components/BackupAndAccountCards.kt`

---

### [TASK-033] New Tactical Vector Icons Integration & Ergonomics Polish
- **Status:** `DONE`
- **Module:** `:core:ui`, `:feature:onboarding`, `:feature:workout`, `All Modules`
- **AI Summary (EN):**
  1. *SVG Vector Batch Conversion & AAPT2 Safety:* Convert all 40 fresh SVG vector assets from `icons/` into Android VectorDrawables (`.xml`) in `core/ui/src/main/res/drawable/`. Strip opaque canvas bounds (`M0 0l2048...`). Eliminate micro-contours, smooth collinear beziers, apply error-compensated 1-decimal rounding, and merge paths capping at <= 20,000 characters to prevent AAPT2 `STRING_TOO_LARGE` errors.
  2. *Design System & Showcase Catalog:* Verify `GymIcons.kt` contracts and expand `GymIconsShowcase.kt` with an "ОБОРУДОВАНИЕ (EQUIPMENT)" section (9 equipment items) and complete Action badges (`Profile`, `AiBulb`) on AMOLED `#0A0B0E`.
  3. *Ergonomics & Placeholder Elimination:* Replace generic `Icons.Default.AccountCircle` with `GymIcons.Profile` in `:feature:onboarding` (`BackupAndAccountCards.kt`), harmonize `EquipmentCalibrationCards.kt` with `GymIcons.EquipmentTune`, and replace text emojis in `:feature:workout` (`WorkoutHistoryScreen.kt`) with tactical vectors (`GymIcons.ShareRecord`, `GymIcons.DatabaseBackup`).
  4. *Verification & AI Reference Sync:* Validate zero AAPT2 compile errors, produce unified root APK `TheIronApex-v<version>-debug.apk` (Rule 8), regenerate symbol reference via `scripts/generate_ai_codebase_reference.py` (Rule 10), and log all metrics in `docs/notes/DEV_LOG.md`.
- **Affected Files:**
  - `core/ui/src/main/res/drawable/ic_*.xml` (40 files)
  - `core/ui/src/main/kotlin/com/gym/core/ui/component/GymIconsShowcase.kt`
  - `feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/components/BackupAndAccountCards.kt`
  - `feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/settings/components/EquipmentCalibrationCards.kt`
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/WorkoutHistoryScreen.kt`
  - `docs/tasks/BACKLOG.md`
  - `docs/notes/DEV_LOG.md`

---

### [TASK-032] Automated Codebase Symbol & Function Reference Generator + Post-Release Policy
- **Status:** `DONE`
- **Module:** `scripts/`, `docs/architecture/`, `All Modules`
- **AI Summary (EN):**
  1. *Generator Script:* Developed `scripts/generate_ai_codebase_reference.py` to parse all Kotlin sources (113 files across 11 modules), extracting classes, interfaces, inheritance, ViewModels, Room DAOs, repositories, and public function signatures.
  2. *AI Reference Document:* Generated `docs/architecture/AI_CODEBASE_REFERENCE.md` with structured per-module, per-package tables of symbols and procedures for zero-guessing AI code modifications.
  3. *Core Rule 10 Integration:* Formalized Rule 10 in `AGENTS.md` mandating automated reference re-generation after every release/sprint and continuous script adaptation as the architecture expands.
  4. *Project Index & Skill Linking:* Linked reference docs in `PROJECT_INDEX.md` and `.agents/skills/gym-architecture-and-standards/SKILL.md`.
- **Affected Files:**
  - `scripts/generate_ai_codebase_reference.py`
  - `docs/architecture/AI_CODEBASE_REFERENCE.md`
  - `AGENTS.md`
  - `PROJECT_INDEX.md`
  - `.agents/skills/gym-architecture-and-standards/SKILL.md`

---

### [TASK-031] Workout History Pre-population Chronological Order & SmartProgression Fix
- **Status:** `DONE`
- **Module:** `:core:data`, `:feature:workout`
- **AI Summary (EN):**
  1. *Chronological Latest-Session Scoping:* Refactored `OfflineFirstWorkoutRepository.getLatestCompletedSetsForExercise` to scope historical sets strictly to the most recent completed session (`workoutExerciseId == rawSets.first().workoutExerciseId`) and sort them by ascending order (`setNumber ASC`, then `id ASC`).
  2. *Ascending Pre-population & Working Weight Fallback:* In `startWorkoutFromTemplate` and `addExerciseToActiveWorkout`, mapped sets sequentially using the ascending session history (`setNumber = 1, 2, 3...`). For higher target set counts, replaced the arbitrary `firstOrNull()` reset with `lastOrNull()`, preserving the peak working set weight.
  3. *SmartProgression Harmonization:* With chronological `ASC` order restored, `SmartProgressionEngine.calculateGoalAwareLoad` correctly reads `workingSets.last()` as the final peak working set rather than the oldest warmup.
  4. *Unit Test Coverage:* Added unit tests in `OfflineFirstWorkoutRepositoryTest` asserting session scoping, ascending set order, and working weight fallback behavior.
- **Affected Files:**
  - `core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepository.kt`
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt`
  - `core/data/src/test/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepositoryTest.kt`

---

### [TASK-030] VectorDrawable AAPT2 Safety Margin & PBKDF2 Password Hashing
- **Status:** `DONE`
- **Module:** `:core:model`, `:app`
- **AI Summary (EN):**
  1. *VectorDrawable Splitting:* Inspected `ic_launcher_monochrome.xml` and identified 6 path contours approaching the 25k AAPT2 limit (max 24,966 chars). Decomposed compound subpaths into 17 chunks; maximum `pathData` length decreased to 11,931 characters (>52% AAPT2 safety margin).
  2. *Cryptographic Password Hashing:* Upgraded `PasswordHasher` in `:core:model` from single-round SHA-256 to `PBKDF2WithHmacSHA256` (10,000 iterations, 32-byte hash) with 16-byte random salt, constant-time verification (`slowEquals`), and backward-compatible fallback for legacy SHA-256 hashes. Added comprehensive unit tests in `PasswordHasherTest`.
- **Affected Files:**
  - `app/src/main/res/drawable/ic_launcher_monochrome.xml`
  - `core/model/src/main/kotlin/com/gym/core/model/auth/PasswordHasher.kt`
  - `core/model/src/test/kotlin/com/gym/core/model/auth/PasswordHasherTest.kt`

---

### [TASK-029] Expanded Unit Test Coverage for Repository & ViewModels
- **Status:** `DONE`
- **Module:** `:core:data`, `:feature:analytics`, `:feature:templates`
- **AI Summary (EN):** Expanded unit testing suite across domain, repository, and presentation layers:
  1. *Repository Testing:* Added `OfflineFirstWorkoutRepositoryTest` testing atomic creation of workouts with exercises (`insertWorkoutWithExercises`), repetition of workouts, and set manipulations.
  2. *Analytics MVI Testing:* Added `AnalyticsViewModelTest` validating reactive volume calculations (2400 kg), completed sets counting, Epley 1RM estimation (133.3 kg), and time-range filtering.
  3. *Templates MVI Testing:* Added `TemplatesViewModelTest` testing template creation, exercise addition, superset grouping/unlinking, and target set count updates.
- **Affected Files:**
  - `core/data/src/test/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepositoryTest.kt`
  - `feature/analytics/src/test/kotlin/com/gym/feature/analytics/AnalyticsViewModelTest.kt`
  - `feature/templates/src/test/kotlin/com/gym/feature/templates/TemplatesViewModelTest.kt`

---

### [TASK-028] Room Composite Query Indices & Incremental Schema Migration 9 -> 10
- **Status:** `DONE`
- **Module:** `:core:database`
- **AI Summary (EN):**
  1. *Composite SQLite Indices:* Added composite indices on `workouts` `(userId, status, startTime)` for fast history/analytics filtering, `workout_sets` `(isCompleted, completedAt)` for 1RM trend queries, `coach_assignments` `(coachId, status)` & `(clientId, status)`, and `coach_clients` `(coachId, status)`.
  2. *Incremental Migration:* Incremented `GymDatabase` `version = 10`, implemented `MIGRATION_9_10` in `GymDatabaseMigrations.kt`, registered in `ALL_MIGRATIONS`, and auto-exported schema `10.json` under `core/database/schemas/com.gym.core.database.GymDatabase/`.
- **Affected Files:**
  - `core/database/src/main/kotlin/com/gym/core/database/GymDatabase.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/entity/Entities.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/migration/GymDatabaseMigrations.kt`
  - `core/database/schemas/com.gym.core.database.GymDatabase/10.json`

---

### [TASK-027] Ticker Decoupling & Recomposition Isolation in LiveWorkoutScreen
- **Status:** `DONE`
- **Module:** `:feature:workout`
- **AI Summary (EN):**
  1. *Ticker Decoupling:* Removed high-frequency `_workoutDurationSeconds` from the screen's main `combine` flow in `WorkoutViewModel`, eliminating full-screen recomposition every second.
  2. *Dedicated Duration Badge:* Created isolated `@Composable fun WorkoutDurationBadge(durationFlow: StateFlow<Long>)` reading the ticker locally in `TopAppBar`. Prevents active workout exercises, sets, and `LazyColumn` from recomposing on clock ticks.
  3. *Foreground Rest Timer Drift Protection:* Refactored `RestTimerService` countdown loop using monotonic `SystemClock.elapsedRealtime()` delta calculations to eliminate timer drift when the device is locked in Android Doze mode.
- **Affected Files:**
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt`
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/LiveWorkoutScreen.kt`
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/service/RestTimerService.kt`

---

### [TASK-026] Atomic DB Transactions & Backup Foreign Key Hardening
- **Status:** `DONE`
- **Module:** `:core:database`, `:core:data`
- **AI Summary (EN):**
  1. *Atomic Workout Instantiation:* Added `insertWorkoutWithExercises` annotated with `@Transaction` in `WorkoutDao.kt` accepting `WorkoutInitialExerciseData`. Refactored `startWorkoutFromTemplate` and `repeatWorkout` in `OfflineFirstWorkoutRepository` to guarantee atomic database writes and prevent orphan records on crash.
  2. *Backup Foreign Key Hardening:* Injected `ExerciseDao` into `BackupManager`, wrapped backup JSON restoration in `database.withTransaction`, validated exercise existence prior to inserting workout exercises, and safely caught `SQLiteConstraintException` to protect database integrity.
- **Affected Files:**
  - `core/database/src/main/kotlin/com/gym/core/database/dao/WorkoutDao.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/backup/BackupManager.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/di/DatabaseModule.kt`
  - `core/data/src/main/kotlin/com/gym/core/data/repository/OfflineFirstWorkoutRepository.kt`

---

### [TASK-025] VectorDrawable Optimization, Local Salted SHA-256 Auth, Room Migrations, Extended Icons Removal & MVI Unit Tests
- **Status:** `DONE`
- **Module:** `:core:ui`, `:core:model`, `:core:database`, `:core:data`, `:feature:onboarding`, `:feature:exercises`, `:feature:workout`, `:feature:analytics`, `:feature:coach`, `:app`
- **AI Summary (EN):** Executed a 5-block technical remediation:
  1. *VectorDrawable Optimization:* Optimized 51 high-resolution vector XML drawables in `:core:ui` and `:app` using `tools/optimize_drawables.py` (micro-contour culling, collinear Bezier simplification, float coordinate rounding, and adjacent same-color path merging under a strict 25k-char AAPT2 limit). Total XML size reduced from 10.64 MB to 3.59 MB (2.96x reduction).
  2. *Salted SHA-256 Local Auth & Reactive Profile:* Implemented `PasswordHasher` in `:core:model` (SHA-256 + 16-byte random salt, constant-time `slowEquals`), added `passwordHash` to `UserProfile` & `UserProfileEntity`, updated `AuthViewModel` with registration hashing, login credential verification, clear Russian error messages, and legacy profile auto-hash migration. Wired `AnalyticsViewModel` to reactively stream completed workouts for the active user via `flatMapLatest`.
  3. *Room Safe Migrations:* Incremented Room database schema from `version = 8` to `version = 9`, created `GymDatabaseMigrations.MIGRATION_8_9` (`ALTER TABLE user_profiles ADD COLUMN passwordHash TEXT`), exported `9.json`, and configured `.addMigrations(*GymDatabaseMigrations.ALL_MIGRATIONS)` and `.fallbackToDestructiveMigrationOnDowngrade()`.
  4. *APK Optimization & Extended Icons Removal:* Extracted and created lightweight 24dp `ImageVector` objects in `GymVectors` / `GymIcons.Vectors`, stripped `material-icons-extended` dependency from all 8 module build files and `gradle/libs.versions.toml` (reducing debug APK from 28.31 MB to 18.54 MB, -10.2 MB). Added production keep rules in `app/proguard-rules.pro` and `core/database/consumer-rules.pro`.
  5. *MVI Unit Test Suite Expansion:* Added comprehensive unit test suites in `feature/onboarding/src/test/` (`AuthViewModelTest`), `feature/exercises/src/test/` (`ExercisesViewModelTest`), `feature/workout/src/test/` (`WorkoutViewModelTest`), and `feature/coach/src/test/` (`CoachViewModelTest`) covering registration/login, reactive filtering & custom exercise creation, smart cascading & live rest timer, and CRM client management. 100% test pass rate across all modules.
- **Affected Files:**
  - `tools/optimize_drawables.py`
  - `core/ui/src/main/res/drawable/ic_*.xml`, `app/src/main/res/drawable/ic_launcher_*.xml`
  - `core/model/src/main/kotlin/com/gym/core/model/auth/PasswordHasher.kt`, `UserProfile.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/GymDatabase.kt`, `entity/Entities.kt`, `mapper/Mappers.kt`, `migration/GymDatabaseMigrations.kt`, `di/DatabaseModule.kt`
  - `core/database/schemas/com.gym.core.database.GymDatabase/9.json`
  - `core/database/consumer-rules.pro`, `app/proguard-rules.pro`
  - `core/ui/src/main/kotlin/com/gym/core/ui/icon/GymIcons.kt`, `GymVectors.kt`
  - `feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/auth/AuthViewModel.kt`
  - `feature/analytics/src/main/kotlin/com/gym/feature/analytics/AnalyticsViewModel.kt`, `di/AnalyticsModule.kt`
  - 8 `build.gradle.kts` files & `gradle/libs.versions.toml`
  - `feature/onboarding/src/test/kotlin/com/gym/feature/onboarding/auth/AuthViewModelTest.kt`
  - `feature/exercises/src/test/kotlin/com/gym/feature/exercises/ExercisesViewModelTest.kt`
  - `feature/workout/src/test/kotlin/com/gym/feature/workout/WorkoutViewModelTest.kt`
  - `feature/coach/src/test/kotlin/com/gym/feature/coach/CoachViewModelTest.kt`
  - `TheIronApex-v1.0.0-debug.apk`

---

### [TASK-024] Clean 11-Module Architecture, Repository Layer, Strict MVI & God-Screen Decomposition
- **Status:** `DONE`
- **Module:** `:core:model`, `:core:database`, `:core:data`, `:feature:onboarding`, `:feature:templates`, `:feature:exercises`, `:feature:workout`, `:feature:analytics`, `:feature:coach`, `:app`
- **AI Summary (EN):** Extracted `:core:data` (`OfflineFirst*Repository`), `:feature:onboarding`, `:feature:analytics`, and `:feature:coach` for a clean 11-module hierarchy. Removed `:core:database` dependency from `:app` and all `:feature:*` modules. Introduced `MainViewModel`, `CoachViewModel`, `SettingsViewModel`, and `RestTimerController` (`AndroidRestTimerController`) to eliminate direct DAO/Context injections in Composables and ViewModels. Standardized MVI (`UiState`, `Intent`, `Effect`) across all features and fixed `_selectedMuscleGroup` reactivity in `ExercisesViewModel`. Decomposed God-screens (`LiveWorkoutScreen`, `AnalyticsScreen`, `CoachReviewScreen`, `OnboardingScreen`, `TemplatesListScreen`, `EquipmentSettingsScreen`) into isolated `ui/components/`. Enabled Room `exportSchema = true` and single `Mutex`-guarded seeding in `DatabaseModule`.
- **Affected Files:**
  - `settings.gradle.kts`, `app/build.gradle.kts`, `.gitignore` (`[AI-TASK:TASK-024]`)
  - `core/model/src/main/kotlin/com/gym/core/model/repository/*.kt` (`[AI-TASK:TASK-024]`)
  - `core/database/src/main/kotlin/com/gym/core/database/GymDatabase.kt`, `di/DatabaseModule.kt`, `mapper/Mappers.kt` (`[AI-TASK:TASK-024]`)
  - `core/data/src/main/kotlin/com/gym/core/data/repository/*.kt`, `di/DataModule.kt` (`[AI-TASK:TASK-024]`)
  - `feature/onboarding/src/main/kotlin/com/gym/feature/onboarding/**` (`[AI-TASK:TASK-024]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/**` (`[AI-TASK:TASK-024]`)
  - `feature/exercises/src/main/kotlin/com/gym/feature/exercises/ExercisesViewModel.kt` (`[AI-TASK:TASK-024]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/**` (`[AI-TASK:TASK-024]`)
  - `feature/analytics/src/main/kotlin/com/gym/feature/analytics/**` (`[AI-TASK:TASK-024]`)
  - `feature/coach/src/main/kotlin/com/gym/feature/coach/**` (`[AI-TASK:TASK-024]`)
  - `app/src/main/kotlin/com/gym/tracker/GymApp.kt`, `MainViewModel.kt`, `navigation/GymNavHost.kt`, `reminder/WorkoutReminderWorker.kt` (`[AI-TASK:TASK-024]`)

---

### [TASK-023] Android Launcher Adaptive Icon, Tactical Profile Badge & Global Icon Scale Harmonization
- **Status:** `DONE`
- **Module:** `:app`, `:core:ui`, `:feature:templates`, `:feature:exercises`, `:feature:workout`
- **AI Summary (EN):** Updated system Android Launcher adaptive icons (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`) to use the new tactical emblem with 72% safe-zone scale. Converted and wired user-provided `Gemini_Generated_Профиль.svg` -> `ic_action_profile.xml` replacing generic `Icons.Default.AccountCircle` in `TemplatesListScreen`. Scaled preset split chips in `TemplateEditorScreen` to 30dp inside a dedicated 36dp `#141720` contrast badge. Harmonized muscle category and equipment chips in `ExercisesScreen` (16/18dp -> 24dp) and `CreateExerciseDialog` (22/24dp). Upgraded `TrophyHex` in `AnalyticsScreen` (20dp -> 28dp) and `ShareRecord` in `WorkoutSummaryScreen` and `CoachReviewScreen` (20dp -> 24/26dp).
- **Problem (RU):** 
  1. На рабочем столе смартфона отображалась старая иконка-заглушка вместо нового титанового логотипа с молнией.
  2. Иконка профиля атлета в верхнем баре (`TemplatesListScreen.kt`) была стандартным круглым символом Material Design `AccountCircle`, выбиваясь из тактического стиля.
  3. Иконки сплитов в чипсах названий (`TemplateEditorScreen.kt`) были мелкими (22dp) и сливались с темным фоном чипса, делая силуэты мышц неразборчивыми.
  4. В каталоге упражнений (`ExercisesScreen.kt`), диалоге создания (`CreateExerciseDialog.kt`) и аналитике (`AnalyticsScreen.kt`) иконки мышц, оборудования и трофея рекордов имели маленький размер (16–20dp) и в некоторых местах были принудительно закрашены монохромным тинтом.
- **Solution (RU):**
  1. В `app/src/main/res/drawable/` обновлены `ic_launcher_foreground.xml` (215 путей нового логотипа с масштабом `0.72` в безопасную зону адаптивной маски), `ic_launcher_background.xml` (`#0A0B0E`) и `ic_launcher_monochrome.xml` (контур для Material You).
  2. Сконвертирован файл `Gemini_Generated_Профиль.svg` в `ic_action_profile.xml`, добавлена константа `GymIcons.Profile`, заменена иконка в TopBar на `26dp` без тинта (`tint = Color.Unspecified`).
  3. В `TemplateEditorScreen.kt` иконки сплитов увеличены до `30dp` и помещены в контрастный бейдж `36x36dp` цвета `#141720` со скруглением 8dp; отступы чипса расширены до 12x7dp, текст увеличен до 13sp SemiBold.
  4. В `ExercisesScreen.kt` и `CreateExerciseDialog.kt` иконки категорий и снарядов увеличены до `24dp` со снятием тинта. В `AnalyticsScreen.kt` кубок `TrophyHex` увеличен до `28dp` с возвратом авторской палитры золота и лайма. В `WorkoutSummaryScreen.kt` и `CoachReviewScreen.kt` иконка `ShareRecord` увеличена до `24–26dp`.
- **Affected Files:**
  - `app/src/main/res/drawable/ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml` (`[AI-TASK:TASK-023]`)
  - `core/ui/src/main/res/drawable/ic_action_profile.xml` (`[AI-TASK:TASK-023]`)
  - `core/ui/src/main/kotlin/com/gym/core/ui/icon/GymIcons.kt` (`[AI-TASK:TASK-023]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplatesListScreen.kt` (`[AI-TASK:TASK-023]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplateEditorScreen.kt` (`[AI-TASK:TASK-023]`)
  - `feature/exercises/src/main/kotlin/com/gym/feature/exercises/ui/ExercisesScreen.kt` (`[AI-TASK:TASK-023]`)
  - `feature/exercises/src/main/kotlin/com/gym/feature/exercises/ui/CreateExerciseDialog.kt` (`[AI-TASK:TASK-023]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/LiveWorkoutScreen.kt` (`[AI-TASK:TASK-023]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/analytics/AnalyticsScreen.kt` (`[AI-TASK:TASK-023]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/WorkoutSummaryScreen.kt` (`[AI-TASK:TASK-023]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/CoachReviewScreen.kt` (`[AI-TASK:TASK-023]`)

---

### [TASK-022] Unified Tactical Icon Polish, RPE Autoregulation & Ergonomics Fixes
- **Status:** `DONE`
- **Module:** `:core:ui`, `:core:model`, `:feature:workout`, `:feature:templates`, `:feature:exercises`
- **AI Summary (EN):** Fixed icon scale and contrast across all screens (TopBar, BottomNav, Chips, Video button, Plate Calculator, Rest Timer). Prevented monochrome tinting on multi-colored vector assets (`tint = Color.Unspecified`). Implemented live single-set RPE autoregulation (RTS standard). Fixed bodyweight (0.0kg) exercise card auto-collapse on full logging. Prevented AI weight recommendation from overwriting manual weight input before set logging. Added 10 tactical vector assets (9 equipment + 1 AI bulb) to replace missing assets and emojis.
- **Problem (RU):** 
  1. Векторные многоцветные иконки с тёмным карбоном при наложении монохромного `tint` превращались в сплошные зелёные / серые пятна (BottomNav, Plate Calculator, Rest Timer, Video).
  2. Иконки верхнего бара, нижнего бара, чипсов сплитов и групп мышц имели несогласованный и мелкий размер (13–14dp), не читались на экранах смартфонов.
  3. Текст "ВИДЕО" ломался на две строки ("ВИДЕ / О") в таблице подходов.
  4. При выполнении упражнения со свободным весом (0.0 кг) карточка не сворачивалась автоматически после отметки RPE.
  5. Ручной ввод веса в подходе перезаписывался рекомендацией ИИ до нажатия чекбокса завершения.
  6. Оценка сложности подхода (RPE: «Легко», «В цель», «Тяжело», «Отказ») игнорировалась на уровне текущей тренировки и не корректировала вес следующего сета.
  7. Отсутствовали тактические векторные иконки типов снарядов (штанга, гантели, тренажер, трос и т.д.) и иконка ИИ «лампочка» (использовались эмодзи `💡`, `🏋️`).
- **Solution (RU):**
  1. Созданы 10 векторных ресурсов в стиле Tactical Iron Hex: `ic_equipment_barbell`, `ic_equipment_dumbbell`, `ic_equipment_machine`, `ic_equipment_cable`, `ic_equipment_bodyweight`, `ic_equipment_weighted_bodyweight`, `ic_equipment_kettlebell`, `ic_equipment_band`, `ic_equipment_other`, `ic_action_ai_bulb`.
  2. В `GymNavHost` размер иконок увеличен до 28dp (26dp для неактивных с альфой), снят принудительный монохромный `tint` (`tint = Color.Unspecified`), что раскрыло многослойный стиль титана и неона.
  3. В `LiveWorkoutScreen`: калькулятор дисков увеличен до 28dp, таймер отдыха до 26dp, кнопка видео 28dp (в рамке 48x48dp), колонка видео оптимизирована иконкой 16dp вместо ломающегося текста "ВИДЕО", иконка лампочки ИИ и целей увеличены до 18dp.
  4. Добавлен `LaunchedEffect(isFullyLogged) { if (isFullyLogged) isManuallyExpanded = false }`, обеспечивший автоматическое схлопывание карточки после выставления RPE даже при весе 0.0 кг.
  5. В `WorkoutViewModel.kt` удален преждевременный вызов `applyProgressionRecommendation` при редактировании полей веса/повторов, предотвратив перезапись пользовательских данных.
  6. В `SmartProgressionEngine.kt` реализована научная RTS-авторегуляция: отметка «Тяжело» сохраняет вес без повышения, «Легко» повышает нагрузку, «Отказ» рекомендует продлить отдых и снизить вес при необходимости. Добавлены unit-тесты.
  7. В `TemplateEditorScreen` и `ExercisesScreen` заменены эмодзи на векторные чипы со снарядами и увеличены иконки групп мышц до 22dp.
- **Affected Files:**
  - `core/ui/src/main/res/drawable/ic_equipment_*.xml`, `ic_action_ai_bulb.xml` (`[AI-TASK:TASK-022]`)
  - `core/ui/src/main/kotlin/com/gym/core/ui/icon/GymIcons.kt` (`[AI-TASK:TASK-022]`)
  - `core/model/src/main/kotlin/com/gym/core/model/progression/SmartProgressionEngine.kt` (`[AI-TASK:TASK-022]`)
  - `core/model/src/test/kotlin/com/gym/core/model/progression/SmartProgressionEngineTest.kt` (`[AI-TASK:TASK-022]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt` (`[AI-TASK:TASK-022]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/LiveWorkoutScreen.kt` (`[AI-TASK:TASK-022]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/component/PerceivedEffortSelector.kt` (`[AI-TASK:TASK-022]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplatesListScreen.kt` (`[AI-TASK:TASK-022]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplateEditorScreen.kt` (`[AI-TASK:TASK-022]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/onboarding/OnboardingScreen.kt` (`[AI-TASK:TASK-022]`)
  - `feature/exercises/src/main/kotlin/com/gym/feature/exercises/ui/ExercisesScreen.kt` (`[AI-TASK:TASK-022]`)
  - `feature/exercises/src/main/kotlin/com/gym/feature/exercises/ui/CreateExerciseDialog.kt` (`[AI-TASK:TASK-022]`)
  - `app/src/main/kotlin/com/gym/navigation/GymNavHost.kt` (`[AI-TASK:TASK-022]`)

---

### [TASK-021] Tactical Iron Hex Full Vector Asset Refresh
- **Status:** `DONE`
- **Module:** `:core:ui`, `:feature:templates`, `:feature:workout`
- **AI Summary (EN):** Full replacement of all 37 vector assets with high-fidelity 2048x2048 vector icons generated in Recraft (`icon new`). Stripped opaque background rectangles (`M0 0l2048...`) to ensure transparent backdrop and dynamic Compose tinting compatibility. Added `SplitUpperBody`, `SupersetLink`, `EquipmentTune`, `DatabaseBackup`, `ShareRecord`, `GymLogo`. Replaced generic material icons in `TemplateEditorScreen`, `WorkoutSummaryScreen`, `CoachReviewScreen`, `TemplatesListScreen`, and `EquipmentSettingsScreen`.
- **Problem (RU):** Предыдущие векторные иконки были базовыми заглушками или имели неполный охват функционала (отсутствовали кастомные иконки для суперсетов, бэкапов, калибровки, расшаривания рекордов и сплита «Верх тела»).
- **Solution (RU):** Конвертированы 37 SVG-файлов из папки `icon new` в Android `VectorDrawable` XML. Фоновые непрозрачные подложки холста отсечены для бесшовной интеграции в тему. Добавлены новые константы в `GymIcons.kt`, обновлены экраны приложения и витрина `GymIconsShowcase.kt`.
- **Affected Files:**
  - `core/ui/src/main/res/drawable/ic_*.xml` (37 файлов) (`[AI-TASK:TASK-021]`)
  - `core/ui/src/main/kotlin/com/gym/core/ui/icon/GymIcons.kt` (`[AI-TASK:TASK-021]`)
  - `core/ui/src/main/kotlin/com/gym/core/ui/component/GymIconsShowcase.kt` (`[AI-TASK:TASK-021]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplateEditorScreen.kt` (`[AI-TASK:TASK-021]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplatesListScreen.kt` (`[AI-TASK:TASK-021]`)
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/EquipmentSettingsScreen.kt` (`[AI-TASK:TASK-021]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/WorkoutSummaryScreen.kt` (`[AI-TASK:TASK-021]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/CoachReviewScreen.kt` (`[AI-TASK:TASK-021]`)

---

### [TASK-017] Full-Input Card Collapse Ergonomics
- **Status:** `DONE`
- **Module:** `:feature:workout`
- **AI Summary (EN):** Ensure `WorkoutExerciseCard` stays expanded until all sets satisfy: `isCompleted && reps > 0 && effort != null`. Auto-collapses only after RPE effort chip is selected.
- **Problem (RU):** При завершении последнего подхода (тап по чекбоксу) карточка моментально схлопывалась до того, как атлет успевал оценить усилие (RPE: Легко / В цель / Тяжело / Отказ).
- **Solution (RU):** Заменено условие `allCompleted` на `isFullyLogged = sets.all { it.isCompleted && it.reps > 0 && it.effort != null }`. Ручное управление шевроном сохраняет приоритет.
- **Affected Files:**
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/ui/LiveWorkoutScreen.kt` (`[AI-TASK:TASK-017]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt` (`[AI-TASK:TASK-017]`)

---

### [TASK-018] Dynamic 1RM Epley Overload Recalibration Engine
- **Status:** `DONE`
- **Module:** `:core:model`, `:feature:workout`
- **AI Summary (EN):** Dynamic 1RM calculation via Epley formula: $1\text{RM} = W \times (1 + R/30)$ and $W_{\text{target}} = 1\text{RM} / (1 + R_{\text{target}}/30)$. Recalibrates target weight with equipment discrete snapping when actual reps significantly exceed target rep range (e.g., 40kg x 12 reps -> ~47.5kg for 4-6 reps in Strength mode).
- **Problem (RU):** При плане 30 кг х 4 повт. атлет сделал 40 кг х 12 повт., а приложение предложило лишь 35 кг из-за примитивного линейного шага `lastWeight + step * 2`.
- **Solution (RU):** Добавлены `estimate1Rm` и `estimateTargetWeightForReps` в `SmartProgressionEngine`. При `lastReps >= maxReps + 2` целевой вес пересчитывается от 1RM и округляется через `EquipmentWeightProfile.snapWeight()`. В `WorkoutViewModel` свежие значения веса и повторов передаются в расчет немедленно (`overrideWeight`, `overrideReps`).
- **Affected Files:**
  - `core/model/src/main/kotlin/com/gym/core/model/SmartProgressionEngine.kt` (`[AI-TASK:TASK-018]`)
  - `core/model/src/test/kotlin/com/gym/core/model/SmartProgressionEngineTest.kt` (`[AI-TASK:TASK-018]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/WorkoutViewModel.kt` (`[AI-TASK:TASK-018]`)

---

### [TASK-019] Adaptive Muscle Group Balance Auto-Correction
- **Status:** `DONE`
- **Module:** `:core:database`, `:feature:workout`
- **AI Summary (EN):** One-tap auto-balance action in `MuscleGroupBalanceCard` on `AnalyticsScreen`. When `LEGS_DEFICIT`, `PULL_DEFICIT`, or `PUSH_DOMINANT` is detected, automatically increments `targetSetsCount` by +1 (up to 6) in `template_exercises` for lagging muscle groups.
- **Problem (RU):** Экран аналитики сообщал о дефиците объема на ноги или тяговые движения, но атлету приходилось вручную перенастраивать все свои шаблоны.
- **Solution (RU):** В `TemplateDao` добавлен запрос `incrementSetsForExercises()`. В `AnalyticsViewModel` добавлен метод `autoBalanceTemplatesForLaggingMuscles()`. В `AnalyticsScreen` встроена кнопка «⚡ Сбалансировать план на след. цикл» с анимированным подтверждением успеха.
- **Affected Files:**
  - `core/database/src/main/kotlin/com/gym/core/database/dao/TemplateDao.kt` (`[AI-TASK:TASK-019]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/analytics/AnalyticsViewModel.kt` (`[AI-TASK:TASK-019]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/analytics/AnalyticsScreen.kt` (`[AI-TASK:TASK-019]`)
  - `feature/workout/src/main/kotlin/com/gym/feature/workout/di/WorkoutModule.kt` (`[AI-TASK:TASK-019]`)

---

### [TASK-020] Unified Root APK Deploy Automation
- **Status:** `DONE`
- **Module:** `:app`
- **AI Summary (EN):** Automated post-assemble task `CopyApkToRootTask` configured with `doNotTrackState()` and `@get:Internal` properties to guarantee root APK delivery (`TheIronApex-v<version>-debug.apk`) without Gradle configuration cache issues on locked `.gradle/checksums.lock`.
- **Problem (RU):** APK сохранялся в разных местах под случайными именами (`app-debug.apk`), что нарушало эргономику тестирования и Правило 8.
- **Solution (RU):** В `app/build.gradle.kts` зарегистрирована кастомная задача `CopyApkToRootTask`, финализирующая `:app:assembleDebug`.
- **Affected Files:**
  - `app/build.gradle.kts` (`[AI-TASK:TASK-020]`)
  - `AGENTS.md` (Правило 8)

---

### [TASK-016] Weekly Workout Plans Routine Engine
- **Status:** `DONE`
- **Module:** `:core:database`, `:core:model`, `:feature:templates`
- **AI Summary (EN):** Weekly multi-day workout routines (Push/Pull/Legs, Upper/Lower, Arnold Split, Fullbody) with active day resolution (`LocalDate.now()`) and "Today Workout Focus" widget in template list.
- **Affected Files:**
  - `core/model/src/main/kotlin/com/gym/core/model/WorkoutPlan.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/entity/Entities.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/dao/WorkoutPlanDao.kt`
  - `core/database/src/main/kotlin/com/gym/core/database/DefaultTemplates.kt`
  - `feature/templates/src/main/kotlin/com/gym/feature/templates/ui/TemplatesListScreen.kt`

---

### [TASK-015] Tactical Iron Hex Vector Icons
- **Status:** `DONE`
- **Module:** `:core:ui`
- **AI Summary (EN):** Custom 1.8dp bevelled vector drawables replacing emojis across muscle anatomy, fitness goals, and training splits.
- **Affected Files:**
  - `core/ui/src/main/res/drawable/ic_muscle_*.xml`
  - `core/ui/src/main/res/drawable/ic_goal_*.xml`
  - `core/ui/src/main/res/drawable/ic_split_*.xml`
  - `core/ui/src/main/kotlin/com/gym/core/ui/theme/GymIcons.kt`
