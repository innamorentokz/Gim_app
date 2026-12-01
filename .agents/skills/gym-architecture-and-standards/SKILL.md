---
name: gym-architecture-and-standards
description: >-
  Руководство по разработке, архитектурным паттернам и стандартам кодовой базы
  Android-приложения Gym Workout Tracker (Kotlin 2.x, Jetpack Compose, Room, MVI, Koin).
---

# Gym Workout Tracker — Engineering Guidelines & Patterns

## 1. MVI (Model-View-Intent) Pattern в Presentation Layer
Каждая фича следует строгому однонаправленному потоку данных (UDF):
- **UiState:** Неизменяемый `data class`, представляющий полное состояние экрана.
- **Intent / Action:** `sealed interface`, описывающий все действия пользователя (клики, ввод, свайпы).
- **Effect:** `sealed interface` в `Channel<Effect>` (`Flow<Effect>`) для одноразовых событий (навигация, системный Share Sheet, снекбары).
- **ViewModel:** Обрабатывает `Intent`, вызывает доменные репозитории из `:core:model` (`com.gym.core.model.repository.*`) и обновляет `StateFlow<UiState>`. Никаких зависимостей от `android.content.Context` или `:core:database` внутри ViewModel.

Пример структуры:
```kotlin
data class FeatureUiState(
    val isLoading: Boolean = false,
    val items: List<Item> = emptyList(),
    val errorMessage: String? = null
)

sealed interface FeatureIntent {
    data class OnItemSelected(val id: Long) : FeatureIntent
    data object Refresh : FeatureIntent
}

sealed interface FeatureEffect {
    data class NavigateToDetail(val id: Long) : FeatureEffect
}
```

---

## 2. Работа с данными и базой данных (Room + Offline-First Repositories)
- **Строгая изоляция слоёв (`:feature:*` -> `:core:model` <- `:core:data` -> `:core:database`):**
  Room Entities (`*Entity`) и DAOs изолированы в модуле `:core:database`. Реализации репозиториев (`OfflineFirst*Repository`) находятся в `:core:data`. Модули `:feature:*` и `:app` **не имеют зависимости** на `:core:database` и работают исключительно с чистыми доменными моделями и интерфейсами репозиториев из `:core:model`.
- **Экспорт схем и потокобезопасный сидинг:** Room `exportSchema = true` сохраняет JSON-схемы в `core/database/schemas`, а первичный посев каталога защищён `Mutex`.
- **Транзакции:** Любые составные операции (например, создание тренировки вместе со списком упражнений и сетов) должны оборачиваться в `@Transaction`.
- **Каскадное удаление:** Удаление тренировки или шаблона каскадно удаляет связанные упражнения и подходы (`ForeignKey.CASCADE`).
- **Справочники:** Предустановленные упражнения `DefaultExercises` имеют `isCustom = false` и не могут быть удалены пользователем.

---

## 3. Требования к UI и эргономике в зале
1. **Кнопка завершения подхода (Check Set):**
   - Минимальный размер зоны нажатия: 40x40dp (с паддингом 48dp).
   - Четкий виброотклик (`VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)`).
   - Автозапуск таймера отдыха без блокировки интерфейса.
2. **Отображение суперсетов:**
   - Упражнения, связанные общим `supersetId`, группируются визуально и выделяются фиолетовым бейджем `SupersetBadge` и единой рамкой.
3. **Темная тема (AMOLED):**
   - Фон экрана `#121214`, карточки `#1E1E24`, акцентный зеленый `#22C55E`.

---

## 4. MCP Tools Интеграция
Для отладки и проверки состояния Room SQLite базы данных используется MCP сервер `gym-sqlite`:
- `gym_db_schema`: Инспекция схемы и индексов.
- `gym_db_query`: Выполнение контрольных SQL-запросов.
- `gym_calculate_1rm`: Расчет одноповторного максимума и тренировочных зон.

---

## 5. Реестр символов и точечная разработка (Codebase Reference)
Для быстрой и корректной точечной модификации методов без слепых предположений:
- Обращайтесь к [`docs/architecture/AI_CODEBASE_REFERENCE.md`](../../docs/architecture/AI_CODEBASE_REFERENCE.md) для получения точных сигнатур классов, интерфейсов репозиториев, ViewModels и методов DAO.
- После каждого релиза, добавления модулей или изменения публичных API запускайте автоматический генератор:
  `python scripts/generate_ai_codebase_reference.py`

---

## 6. Рефлексия, гигиена памяти и детерминированная верификация (AI Self-Learning & Verification)
1. **MCP `memory` и обязательный Post-Mortem:**
   - После закрытия задач или разрешения скрытых/инфраструктурных багов (Koin, Room, AAPT2, эмулятор) агент фиксирует опыт в локальный граф `memory.jsonl` через `add_observations` / `create_entities`.
2. **Гигиена памяти (Zero-Noise):**
   - Запрещено сохранять общеизвестные тривиальные сведения. Хранятся только ценные архитектурные решения и способы устранения специфических ошибок. Устаревшие записи подлежат очистке.
3. **Детерминированный контур верификации:**
   - Перед сдачей работы или сборкой APK обязателен прогон unit-тестов (`./gradlew testDebugUnitTest`). Любые упавшие тесты устраняются до передачи задачи пользователю.

---

## 7. Фирменный стиль и стандарт иконографики (Tactical Duotone & Cyber Lime)
Для сохранения визуальной идентичности бренда The Iron Apex:
- **Гайдлайн бренда:** Всегда следовать стандартам, зафиксированным в [`docs/design/BRAND_STYLE_GUIDE.md`](../../docs/design/BRAND_STYLE_GUIDE.md).
- **Цветовая палитра:** Глубокий оникс `GymDarkBackground` (`#0A0B0E`), карточки `GymDarkSurface` (`#14161D`), границы `GymSurfaceBorder` (`#2A3241`), фирменный акцент `GymAccentGreen` (**Cyber Lime** `#22C55E`), типографика `GymTextPrimary` (`#F9FAFB`).
- **Спецификация иконок (Tactical Duotone):** Сетка 24x24dp, ровно 1–2 чистых `<path>` (база `#F9FAFB` + акцент `#22C55E`). Запрещен 3D-автотрейс, микро-полигоны и захардкоженные растровые градиенты. В Compose для сохранения фирменного дуотона использовать `tint = Color.Unspecified`.

---

## 8. Стандарты генерации промптов и медиа-ассетов (Mobile-First & Spec-Aware Prompting)
При составлении любых промптов для генерации медиа-контента (GIF-анимаций, превью упражнений, видео или 3D):
- **Мобильный форм-фактор:** Исходить из реальных экранов смартфонов, ограничений ОЗУ, кэша и трафика.
- **Разрешение:** Оптимально **$360 \times 360$, $480 \times 480$ или $360 \times 640$ (9:16)**. Запрещены десктопные/кинематографические $1024 \times 1024$, 2K и 4K.
- **Частота кадров (FPS):** Для циклических GIF строго **12–15 FPS** (предотвращает раздувание файла до десятков мегабайт и OOM-сбои декодера Coil/Glide). Для MP4 видео — до 24–30 FPS.
- **Длительность и вес:** 1–2 повторения (2–4 сек), целевой вес файла $\le 1.5–3.0$ МБ.
- **Фокус:** Темный зал/фон (Dark Theme/AMOLED-friendly), четкая траектория движения снаряда и биомеханика целевых мышц.

---

## 9. Синхронизация с Git (Mandatory Commit & Push)
- После каждого завершённого логического блока правок (`TASK-xxx`) и зелёного прогона unit-тестов (Правило 11) агент обязан выполнить `git commit` и `git push origin main`, оставляя рабочее дерево чистым (Правило 13 в `AGENTS.md`).
- **Pre-Commit Hygiene:** перед `git add` проверять `git status` и `git diff --stat`; не коммитить секреты, логи (`mcp-server.log`, `.kotlin/`), кэши (`__pycache__/`, `*.pyc`), локальные БД (`*.db`), бинарники (`*.apk`) и локальные выгрузки (`exported_gifs/`). При появлении новых временных артефактов обновлять `.gitignore`.
- **Формат и безопасность:** использовать Conventional Commits с тегом `[TASK-xxx]`; `git push --force` в `main` запрещён.



