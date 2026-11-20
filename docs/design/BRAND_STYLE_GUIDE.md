# Brand Style Guide & Design System: Tactical Iron Hex (The Iron Apex)

> **File Purpose:** Единый стандарт визуальной идентификации, цветовой палитры, типографики и иконографики мобильного приложения Gym Workout Tracker (`The Iron Apex`). Обязателен к соблюдению всеми дизайнерами, разработчиками и AI-агентами.

---

## 1. Концепция и философия бренда

Дизайн-система **Tactical Iron Hex & Cyber Lime** создана с ориентацией на экстремальную эргономику тренажерного зала (Gym-First Ergonomics):
* **OLED/AMOLED High-Contrast Dark Mode:** Глубокие ониксовые фоны (`#0A0B0E`) исключают паразитное свечение дисплея, экономят батарею смартфона и обеспечивают мгновенное считывание информации в условиях жесткого верхнего света спортзала.
* **Tactical Cyber Lime Accent:** Яркий неоновый сигнал прогресса (`#22C55E`), символизирующий взрывную энергию, успешно завершенные подходы и личные рекорды (PR).
* **Hexagonal Geometry (Iron Hex):** 60-градусные фаски и шестигранные формы, отсылающие к олимпийским замкам, утяжеленным гантелям и несокрушимой геометрии силовых снарядов.

```mermaid
flowchart LR
    A["Dark Onyx (#0A0B0E)<br/>Фон & Энергосбережение"] --> B["Tactical Duotone<br/>High-Contrast UI"]
    C["Cyber Lime (#22C55E)<br/>Энергия & Прогресс"] --> B
    D["Crisp White (#F9FAFB)<br/>Читаемость чисел"] --> B
    B --> E["Эргономика тренажерного зала<br/>1 тап • 0 мыла • 100% фокус"]
```

---

## 2. Фирменная цветовая палитра (Color Palette)

Все цвета синхронизированы в кодовой базе модуля `:core:ui` в [Color.kt](file:///c:/Users/Thinkpad%20X1/Downloads/Gym/core/ui/src/main/kotlin/com/gym/core/ui/theme/Color.kt).

### 2.1. Поверхности и фоны (Surfaces & Backgrounds)
| Имя токена | HEX-код | Назначение в интерфейсе |
|---|---|---|
| `GymDarkBackground` | `#0A0B0E` | Основной фон экранов приложения (100% OLED black friendly) |
| `GymDarkSurface` | `#14161D` | Карточки упражнений, диалоговые окна, шторки (BottomSheets) |
| `GymDarkSurfaceVariant` | `#1F2430` | Поля ввода веса/повторов, степперы, контейнеры чипсов |
| `GymSurfaceBorder` | `#2A3241` | Тонкие технологичные границы (1dp) и разделители сетов |

### 2.2. Акцентные цвета (Accents & Statuses)
| Имя токена | HEX-код | Роль в дизайн-системе |
|---|---|---|
| **`GymAccentGreen` (Cyber Lime)** | **`#22C55E`** | **Главный фирменный цвет бренда.** Чекбоксы сетов, активные вкладки, PR-бейджи, акценты иконок |
| `GymAccentGreenVibrant` | `#4ADE80` | Светящийся лайм: индикатор живого таймера, статус 1RM оверлоада |
| `GymAccentGreenDim` | `#2622C55E` | 15% прозрачный лайм: подложки чипсов активных фильтров |
| `GymAccentBlue` | `#38BDF8` | Ледяной синий: таймер отдыха, графики объемов и аналитика |
| `GymAccentAmber` | `#F59E0B` | Электрический янтарь: разминочные подходы (Warm-up) |
| `GymAccentPurple` | `#A855F7` | Неоновый фиолетовый: суперсеты и дропсеты |
| `GymAccentRed` | `#EF4444` | Сигнальный красный: подходы до отказа (Failure), удаление сетов |

### 2.3. Контрастная типографика (Typography)
| Имя токена | HEX-код | Контрастность на `#0A0B0E` | Применение |
|---|---|---|---|
| `GymTextPrimary` | `#F9FAFB` | $18.5:1$ (AAA) | Числовые значения весов, повторов, заголовки упражнений |
| `GymTextSecondary` | `#94A3B8` | $8.2:1$ (AAA) | Подписи единиц измерения («кг», «повт»), лейблы параметров |
| `GymTextTertiary` | `#64748B` | $4.8:1$ (AA) | Плейсхолдеры, неактивные элементы, подсказки |

---

## 3. Стандарт иконографики: Tactical Duotone Glyphs (24dp)

Категорически запрещено использование псевдо-3D, градиентных автотрейсов или растровых иконок.

### 3.1. Спецификация векторного ассета
1. **Сетка и холст:** Фиксированная векторная сетка `viewportWidth="24"`, `viewportHeight="24"`, размер `24dp × 24dp`.
2. **Двухтоновая структура (Duotone):**
   * **Слой 1 — База (`#F9FAFB` / `#94A3B8`):** Основная форма снаряда, силуэт или корпус пиктограммы.
   * **Слой 2 — Фирменный акцент (`#22C55E`):** Активная смысловая деталь (гриф штанги, насечка рукояти гантели, галочка, молния, сердцевина пламени, целевая мышца).
3. **Чистота контуров:** Строго 1–2 элемента `<path>` на файл.
4. **Вес ассета:** От $0.5$ до $0.9$ КБ на иконку.
5. **Масштабируемость:** $100\%$ резкость без замыливания на размерах 16dp, 20dp, 24dp, 28dp, 32dp, 48dp.

```xml
<!-- Эталонная структура VectorDrawable (core/ui/src/main/res/drawable/ic_nav_workout.xml) -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- Базовый слой: белый металл -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M20.5,5.5 L18.5,3.5 ... Z" />
    <!-- Фирменный акцент бренда: Cyber Lime Neon -->
    <path
        android:fillColor="#22C55E"
        android:pathData="M17.7,11.1 L12.9,6.3 ... Z" />
</vector>
```

---

## 4. Регламент и промпт-инженерия для AI-генерации новых иконок

При необходимости генерации новых спортивных пиктограмм через Gemini или другие генеративные модели **обязательно использовать следующий шаблон промпта**:

```text
A minimal flat 2D tactical vector glyph of a [OBJECT_NAME], designed in the "Tactical Cyber Lime" visual identity.

Visual Palette & Rules:
- Accent color: Vibrant Cyber Lime Neon (#22C55E) on the primary functional element or core detail.
- Base shape: Solid high-contrast crisp white (#FFFFFF) or cool slate (#94A3B8) for the supporting structure.
- Background: Pure solid black (#000000).

Geometry & Grid:
- Strictly flat 2D vector graphic.
- Aligned to a 24x24 pixel grid.
- Thick, bold, athletic silhouette, easily readable at 24x24dp on a mobile screen.

Strict Negative Constraints:
NO 3D, NO photorealism, NO gradients, NO lighting effects, NO shading, NO cast shadows, NO specular reflections, NO realistic chrome/metal, NO bevels, NO color blending, NO background textures, NO complex curves, NO sketch lines. Pure crisp 2-color stencil vector silhouette only.
```

---

## 5. Использование в коде Jetpack Compose

Для корректного отображения фирменных цветов двухтонового вектора:

```kotlin
// Вариант 1: Сохранение фирменных цветов Cyber Lime + White (Рекомендуемый для витрин, карточек и бейджей)
Icon(
    painter = painterResource(id = GymIcons.NavWorkout),
    contentDescription = "Тренировка",
    tint = Color.Unspecified, // Не перекрывает встроенный двухтоновый вектор
    modifier = Modifier.size(24.dp)
)

// Вариант 2: Динамический перекрас (для неактивных/отключенных состояний в навигации)
Icon(
    painter = painterResource(id = GymIcons.NavWorkout),
    contentDescription = "Тренировка",
    tint = if (selected) GymAccentGreen else GymTextTertiary,
    modifier = Modifier.size(24.dp)
)
```
