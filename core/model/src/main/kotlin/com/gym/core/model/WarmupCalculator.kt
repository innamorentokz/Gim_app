package com.gym.core.model

// [START:TASK-038] Sports science warm-up pyramid calculator based on NSCA & Renaissance Periodization
// [START:TASK-046] Context-aware adaptive warmup modes using intra-session muscle & antagonist context
enum class WarmupMode {
    FULL_PYRAMID,
    PRE_WARMED_TARGET,
    ANTAGONIST_PRIMED
}

data class AdaptiveWarmupPlan(
    val sets: List<WorkoutSet>,
    val mode: WarmupMode,
    val rationaleRu: String
)

object WarmupCalculator {

    data class WarmupRecommendation(
        val weight: Double,
        val reps: Int,
        val percentageOfWork: Int,
        val descriptionRu: String
    )

    /**
     * Рассчитывает адаптивную разминочную пирамиду с учётом уже выполненных подходов в текущей тренировке.
     */
    fun calculateAdaptiveWarmupPlan(
        targetWeight: Double,
        equipment: Equipment,
        profile: EquipmentWeightProfile = EquipmentWeightProfile.defaultFor(equipment),
        sessionContext: SessionMuscleContext? = null
    ): AdaptiveWarmupPlan {
        if (targetWeight <= 0.0) {
            return AdaptiveWarmupPlan(emptyList(), WarmupMode.FULL_PYRAMID, "")
        }

        val (plans, mode, rationale) = when {
            sessionContext?.isTargetWarmedUp == true -> Triple(
                buildPreWarmedFeederSet(targetWeight, equipment, profile),
                WarmupMode.PRE_WARMED_TARGET,
                "Мышца уже разогрета в текущей тренировке — достаточно 1 подводящего подхода"
            )
            sessionContext?.isJointWarmedByAntagonist == true -> Triple(
                buildAntagonistPrimedRamp(targetWeight, equipment, profile),
                WarmupMode.ANTAGONIST_PRIMED,
                "Суставы разогреты антагонистом (${sessionContext.antagonistMuscleNamesRu.joinToString()}) — сокращённая пристрелка"
            )
            else -> Triple(
                when (equipment) {
                    Equipment.BARBELL -> calculateBarbellRamp(targetWeight, profile)
                    Equipment.DUMBBELL -> calculateDumbbellRamp(targetWeight, profile)
                    Equipment.CABLE, Equipment.MACHINE -> calculateMachineRamp(targetWeight, profile)
                    Equipment.BODYWEIGHT, Equipment.WEIGHTED_BODYWEIGHT -> calculateBodyweightRamp(targetWeight)
                    else -> calculateGenericRamp(targetWeight, profile)
                },
                WarmupMode.FULL_PYRAMID,
                "Полная разминочная пирамида"
            )
        }

        val sets = plans.mapIndexed { index, plan ->
            WorkoutSet(
                id = 0L,
                setNumber = index + 1,
                setType = SetType.WARMUP,
                weight = plan.weight,
                reps = plan.reps,
                isCompleted = false
            )
        }

        return AdaptiveWarmupPlan(sets = sets, mode = mode, rationaleRu = rationale)
    }

    /**
     * Рассчитывает научно обоснованную разминочную пирамиду для заданного рабочего веса и снаряда.
     * Правило: разминка подготавливает синовиальную жидкость суставов и ЦНС без накопления лактата.
     *
     * @param targetWeight Целевой рабочий вес атлета (в кг)
     * @param equipment Тип используемого снаряда
     * @param profile Профиль оборудования с физическими шагами весов и весом грифа
     * @return Список разминочных сетов [WorkoutSet] со статусом SetType.WARMUP
     */
    fun calculateWarmupSets(
        targetWeight: Double,
        equipment: Equipment,
        profile: EquipmentWeightProfile = EquipmentWeightProfile.defaultFor(equipment)
    ): List<WorkoutSet> = calculateAdaptiveWarmupPlan(
        targetWeight = targetWeight,
        equipment = equipment,
        profile = profile,
        sessionContext = null
    ).sets

    private fun buildPreWarmedFeederSet(
        targetWeight: Double,
        equipment: Equipment,
        profile: EquipmentWeightProfile
    ): List<WarmupRecommendation> {
        return when (equipment) {
            Equipment.BODYWEIGHT, Equipment.WEIGHTED_BODYWEIGHT -> listOf(
                WarmupRecommendation(
                    weight = 0.0,
                    reps = 5,
                    percentageOfWork = 0,
                    descriptionRu = "Короткий подводящий подход с собственным весом"
                )
            )
            Equipment.BARBELL -> {
                val barWeight = profile.barWeight.coerceAtLeast(20.0)
                if (targetWeight <= barWeight) return emptyList()
                val feederWeight = profile.snapWeight(targetWeight * 0.72).coerceAtLeast(barWeight)
                if (feederWeight >= targetWeight) return emptyList()
                listOf(
                    WarmupRecommendation(
                        weight = feederWeight,
                        reps = 3,
                        percentageOfWork = ((feederWeight / targetWeight) * 100).toInt(),
                        descriptionRu = "Подводящий сет (мышца уже разогрета)"
                    )
                )
            }
            else -> {
                val feederWeight = profile.snapWeight(targetWeight * 0.72)
                if (feederWeight <= 0.0 || feederWeight >= targetWeight) return emptyList()
                listOf(
                    WarmupRecommendation(
                        weight = feederWeight,
                        reps = 4,
                        percentageOfWork = ((feederWeight / targetWeight) * 100).toInt(),
                        descriptionRu = "Подводящий сет (мышца уже разогрета)"
                    )
                )
            }
        }
    }

    private fun buildAntagonistPrimedRamp(
        targetWeight: Double,
        equipment: Equipment,
        profile: EquipmentWeightProfile
    ): List<WarmupRecommendation> {
        return when (equipment) {
            Equipment.BODYWEIGHT, Equipment.WEIGHTED_BODYWEIGHT -> listOf(
                WarmupRecommendation(
                    weight = 0.0,
                    reps = 6,
                    percentageOfWork = 0,
                    descriptionRu = "Пристрелка с собственным весом (сустав разогрет антагонистом)"
                )
            )
            Equipment.BARBELL -> {
                val barWeight = profile.barWeight.coerceAtLeast(20.0)
                if (targetWeight <= barWeight) {
                    return listOf(
                        WarmupRecommendation(
                            weight = barWeight,
                            reps = 6,
                            percentageOfWork = 100,
                            descriptionRu = "Пристрелка с пустым грифом"
                        )
                    )
                }
                val list = mutableListOf<WarmupRecommendation>()
                val step1 = profile.snapWeight(targetWeight * 0.60).coerceAtLeast(barWeight)
                if (step1 < targetWeight) {
                    list.add(
                        WarmupRecommendation(
                            weight = step1,
                            reps = 5,
                            percentageOfWork = ((step1 / targetWeight) * 100).toInt(),
                            descriptionRu = "Пристрелка ЦНС (сустав разогрет антагонистом)"
                        )
                    )
                }
                if (targetWeight >= 90.0) {
                    val step2 = profile.snapWeight(targetWeight * 0.80)
                    val prev = list.lastOrNull()?.weight ?: 0.0
                    if (step2 > prev && step2 < targetWeight) {
                        list.add(
                            WarmupRecommendation(
                                weight = step2,
                                reps = 2,
                                percentageOfWork = ((step2 / targetWeight) * 100).toInt(),
                                descriptionRu = "Подводящий сет перед тяжелой штангой"
                            )
                        )
                    }
                }
                list
            }
            else -> {
                val step1 = profile.snapWeight(targetWeight * 0.60)
                if (step1 <= 0.0 || step1 >= targetWeight) return emptyList()
                listOf(
                    WarmupRecommendation(
                        weight = step1,
                        reps = 5,
                        percentageOfWork = ((step1 / targetWeight) * 100).toInt(),
                        descriptionRu = "Пристрелка (сустав разогрет антагонистом)"
                    )
                )
            }
        }
    }
    // [END:TASK-046]

    private fun calculateBarbellRamp(
        targetWeight: Double,
        profile: EquipmentWeightProfile
    ): List<WarmupRecommendation> {
        val barWeight = profile.barWeight.coerceAtLeast(20.0)
        val list = mutableListOf<WarmupRecommendation>()

        // Ступень 1: Пустой гриф (суставная мобильность и паттерн движения)
        val step1Weight = barWeight
        if (targetWeight <= barWeight) {
            return listOf(
                WarmupRecommendation(
                    weight = barWeight,
                    reps = 10,
                    percentageOfWork = 100,
                    descriptionRu = "Разминка с пустым грифом: разогрев связок и суставов"
                )
            )
        }
        list.add(
            WarmupRecommendation(
                weight = step1Weight,
                reps = 10,
                percentageOfWork = ((step1Weight / targetWeight) * 100).toInt(),
                descriptionRu = "Пустой гриф: разминка суставов и отработка траектории"
            )
        )

        // Ступень 2: ~50-60% от рабочего веса (нейромышечная активация)
        val rawStep2 = targetWeight * 0.55
        val step2Weight = profile.snapWeight(rawStep2)
        if (step2Weight > step1Weight && step2Weight < targetWeight - profile.minPlatesPairWeight) {
            list.add(
                WarmupRecommendation(
                    weight = step2Weight,
                    reps = 5,
                    percentageOfWork = ((step2Weight / targetWeight) * 100).toInt(),
                    descriptionRu = "Активация двигательных единиц без закисления"
                )
            )
        }

        // Ступень 3: ~75-80% от рабочего веса (акклиматизация / Feeder Set при весе >= 70 кг)
        if (targetWeight >= 70.0) {
            val rawStep3 = targetWeight * 0.77
            val step3Weight = profile.snapWeight(rawStep3)
            val prevWeight = list.lastOrNull()?.weight ?: step1Weight
            if (step3Weight > prevWeight && step3Weight < targetWeight - profile.minPlatesPairWeight) {
                list.add(
                    WarmupRecommendation(
                        weight = step3Weight,
                        reps = 3,
                        percentageOfWork = ((step3Weight / targetWeight) * 100).toInt(),
                        descriptionRu = "Подводящий подход: привыкание связок к тяжести"
                    )
                )
            }
        }

        // Ступень 4: ~90% на 1 повтор (потенциация ЦНС при весе >= 110 кг)
        if (targetWeight >= 110.0) {
            val rawStep4 = targetWeight * 0.90
            val step4Weight = profile.snapWeight(rawStep4)
            val prevWeight = list.lastOrNull()?.weight ?: step1Weight
            if (step4Weight > prevWeight && step4Weight < targetWeight) {
                list.add(
                    WarmupRecommendation(
                        weight = step4Weight,
                        reps = 1,
                        percentageOfWork = ((step4Weight / targetWeight) * 100).toInt(),
                        descriptionRu = "Потенциация ЦНС (PAP): 1 сингл перед рабочим весом"
                    )
                )
            }
        }

        return list
    }

    private fun calculateDumbbellRamp(
        targetWeight: Double,
        profile: EquipmentWeightProfile
    ): List<WarmupRecommendation> {
        val list = mutableListOf<WarmupRecommendation>()
        if (targetWeight <= 8.0) {
            val step1 = profile.snapWeight(targetWeight * 0.5).coerceAtLeast(profile.smallWeightStep)
            if (step1 < targetWeight) {
                list.add(WarmupRecommendation(step1, 10, 50, "Легкая разминка плечевого пояса"))
            }
            return list
        }

        // Ступень 1: ~50%
        val step1 = profile.snapWeight(targetWeight * 0.5).coerceAtLeast(profile.smallWeightStep)
        if (step1 < targetWeight) {
            list.add(WarmupRecommendation(step1, 8, ((step1 / targetWeight) * 100).toInt(), "Разминка ротаторов и суставов"))
        }

        // Ступень 2: ~75% при гантелях от 18 кг
        if (targetWeight >= 18.0) {
            val step2 = profile.snapWeight(targetWeight * 0.75)
            val prevWeight = list.lastOrNull()?.weight ?: 0.0
            if (step2 > prevWeight && step2 < targetWeight) {
                list.add(WarmupRecommendation(step2, 4, ((step2 / targetWeight) * 100).toInt(), "Подводящий подход к рабочему весу"))
            }
        }

        return list
    }

    private fun calculateMachineRamp(
        targetWeight: Double,
        profile: EquipmentWeightProfile
    ): List<WarmupRecommendation> {
        val list = mutableListOf<WarmupRecommendation>()
        if (targetWeight <= 15.0) {
            val step1 = profile.snapWeight(targetWeight * 0.5).coerceAtLeast(profile.defaultStep)
            if (step1 < targetWeight) {
                list.add(WarmupRecommendation(step1, 10, 50, "Начальная разминка в тренажере"))
            }
            return list
        }

        val step1 = profile.snapWeight(targetWeight * 0.5).coerceAtLeast(profile.defaultStep)
        if (step1 < targetWeight) {
            list.add(WarmupRecommendation(step1, 10, ((step1 / targetWeight) * 100).toInt(), "Активация целевых мышечных волокон"))
        }

        if (targetWeight >= 40.0) {
            val step2 = profile.snapWeight(targetWeight * 0.75)
            val prevWeight = list.lastOrNull()?.weight ?: 0.0
            if (step2 > prevWeight && step2 < targetWeight) {
                list.add(WarmupRecommendation(step2, 5, ((step2 / targetWeight) * 100).toInt(), "Подводящий сет перед рабочим блоком"))
            }
        }

        return list
    }

    private fun calculateBodyweightRamp(targetWeight: Double): List<WarmupRecommendation> {
        if (targetWeight <= 0.0) return emptyList()
        // При подтягиваниях/отжиманиях с отягощением разминка выполняется с собственным весом (0 кг отягощения)
        return listOf(
            WarmupRecommendation(
                weight = 0.0,
                reps = 8,
                percentageOfWork = 0,
                descriptionRu = "Разминка с собственным весом без дополнительного отягощения"
            )
        )
    }

    private fun calculateGenericRamp(
        targetWeight: Double,
        profile: EquipmentWeightProfile
    ): List<WarmupRecommendation> {
        val list = mutableListOf<WarmupRecommendation>()
        val step1 = profile.snapWeight(targetWeight * 0.5).coerceAtLeast(1.0)
        if (step1 < targetWeight) {
            list.add(WarmupRecommendation(step1, 8, 50, "Базовая разминка"))
        }
        val step2 = profile.snapWeight(targetWeight * 0.75)
        if (step2 > step1 && step2 < targetWeight) {
            list.add(WarmupRecommendation(step2, 4, 75, "Подводящий подход"))
        }
        return list
    }
}
// [END:TASK-038]
