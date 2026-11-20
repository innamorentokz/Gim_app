# ADR-005: Clean 11-Module Architecture, Repository Layer & Strict MVI Contract (`TASK-024`)

- **Статус:** Принято (Implemented)
- **Дата:** 18 ноября 2026
- **Задача:** `TASK-024`

---

## 1. Контекст и проблема

По мере стремительного развития функционала в спринтах 1–18 в проекте накопился архитектурный технический долг:
1. **Размытие границ модулей:**
   - Модуль `:feature:templates` совмещал шаблоны тренировок, авторизацию (`AuthScreen`), 3-шаговый онбординг (`OnboardingScreen`) и экран калибровки оборудования/бэкапов (`EquipmentSettingsScreen`).
   - Модуль `:feature:workout` совмещал активный логгер (`LiveWorkoutScreen`), историю, сложную аналитику с графиками (`AnalyticsScreen`) и кабинет тренера с Media3 ExoPlayer (`CoachReviewScreen`).
2. **Утечка слоя БД (`:core:database`) в UI-слой:**
   - Все `:feature:*` модули и `:app` напрямую зависели от `:core:database`.
   - Room Entities (`*Entity`) и `*Dao` инжектились напрямую во ViewModel и даже внутрь `@Composable` функций (`GymNavHost`, `CoachReviewScreen`, `EquipmentSettingsScreen`, `WorkoutHistoryScreen`).
3. **Утечка Android Context во ViewModel и непоследовательный MVI:**
   - `WorkoutViewModel` принимал `android.content.Context?`, напрямую вызывал статические методы `RestTimerService` и выставлял 7 разрозненных `StateFlow` вместо единого `UiState` и `Intent`.
   - В `ExercisesViewModel` поле `_selectedMuscleGroup` не входило в `combine`, из-за чего фильтрация по конкретной мышце не вызывала эмиссию нового состояния.
4. **God-Objects в UI:**
   - Четыре файла экранов превышали 1 000 строк (`LiveWorkoutScreen.kt` — 1 480 строк, `AnalyticsScreen.kt` — 1 312 строк, `CoachReviewScreen.kt` — 1 139 строк, `OnboardingScreen.kt` — 1 050 строк).
5. **Риски инициализации Room:**
   - `DefaultTemplates.seedDefaultDataIfEmpty` запускался параллельно в 3 корутинах (`onCreate`, `onOpen`, post-`build()`), а `exportSchema` был отключён (`false`).

---

## 2. Принятое решение

### 2.1. Переход на 11-модульную структуру с изоляцией `:core:database`

```mermaid
flowchart TD
    App[":app"]

    subgraph Features [":feature:* (Compose UI + MVI ViewModels)"]
        F_Onb[":feature:onboarding"]
        F_Tmpl[":feature:templates"]
        F_Ex[":feature:exercises"]
        F_Work[":feature:workout"]
        F_Ana[":feature:analytics"]
        F_Coach[":feature:coach"]
    end

    subgraph Core [":core:*"]
        C_UI[":core:ui"]
        C_Data[":core:data (OfflineFirst*Repository)"]
        C_DB[":core:database (Room Entities, DAOs, Seeders)"]
        C_Model[":core:model (Pure Kotlin Models, Repository Contracts, Engines)"]
    end

    App --> F_Onb & F_Tmpl & F_Ex & F_Work & F_Ana & F_Coach
    App --> C_UI & C_Data & C_Model
    F_Onb & F_Tmpl & F_Ex & F_Work & F_Ana & F_Coach --> C_UI & C_Model
    C_Data --> C_DB & C_Model
    C_DB --> C_Model
```

- Выделен модуль `:core:data`, реализующий контракты репозиториев из `:core:model` (`ExerciseRepository`, `TemplateRepository`, `WorkoutRepository`, `UserProfileRepository`, `CoachRepository`, `BackupRepository`).
- Из перегруженных фичей выделены модули `:feature:onboarding`, `:feature:analytics` и `:feature:coach`.
- Из `build.gradle.kts` всех модулей `:feature:*` и `:app` удалена зависимость `project(":core:database")`.

### 2.2. Строгий MVI-контракт и абстракция сервисов
- Введены `MainViewModel` (для `GymNavHost`), `CoachViewModel` (для `CoachReviewScreen`) и `SettingsViewModel` (для `EquipmentSettingsScreen`).
- Все ViewModel стандартизированы вокруг `StateFlow<UiState>`, `sealed interface Intent` и `Channel<Effect>` (`Flow<Effect>`).
- Управление Android Foreground Service таймера отдыха вынесено за интерфейс `RestTimerController` (`AndroidRestTimerController` в `:feature:workout`), что позволило полностью удалить `Context` из `WorkoutViewModel`.

### 2.3. Декомпозиция God-экранов
- Все экраны >900 строк (`LiveWorkoutScreen`, `AnalyticsScreen`, `CoachReviewScreen`, `OnboardingScreen`, `TemplatesListScreen`, `EquipmentSettingsScreen`) декомпозированы на компактные изолированные компоненты в подпакетах `ui/components/` (размер головных файлов экранов снижен до 110–310 строк).

### 2.4. Надежность Room Database
- Включён `exportSchema = true` со схемой в `core/database/schemas`.
- В `DatabaseModule` внедрён потокобезопасный `Mutex`-сидер и однократный флаг `demo_coach_clients_seeded`.

---

## 3. Последствия

- **Плюсы:** Полная защита UI-слоя от деталей хранения Room; ускорение инкрементальной сборки Gradle за счёт распараллеливания 6 независимых feature-модулей; 100% тестируемость всех ViewModel без Android-зависимостей и без Room; читаемые файлы экранов по 120–300 строк.
- **Минусы:** Небольшое увеличение числа Gradle-модулей (с 7 до 11), полностью компенсируемое прозрачностью зависимостей.
