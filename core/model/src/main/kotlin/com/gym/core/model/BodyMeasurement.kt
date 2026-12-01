package com.gym.core.model

/**
 * [AI-TASK:TASK-042] Доменная сущность замера параметров тела атлета (антропометрия).
 * Фиксирует вес и ключевые анатомические обхваты тела для отслеживания рекомпозиции.
 */
data class BodyMeasurement(
    val id: Long = 0,
    val userId: String = "default_user",
    val dateMillis: Long = System.currentTimeMillis(),
    val weightKg: Double? = null,
    val waistCm: Double? = null,     // Талия (на уровне пупка на выдохе)
    val chestCm: Double? = null,     // Грудь (по соскам / широчайшим мышцам)
    val bicepsCm: Double? = null,    // Обхват руки / бицепса в напряжении
    val thighCm: Double? = null,     // Бедро (квадрицепс в верхней трети)
    val hipsCm: Double? = null,      // Ягодицы / таз (по наиболее выступающим точкам)
    val neckCm: Double? = null,      // Шея (для расчета % жира по формуле ВМС США)
    val calvesCm: Double? = null,    // Обхват голени / икры
    val notes: String? = null
)
