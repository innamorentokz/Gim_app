#!/usr/bin/env python3
"""
scripts/fix_exercises_catalog.py
[AI-TASK:TASK-043] Audit and Fix Exercises Catalog Translation and Muscle Group Discrepancies
"""

import json
from pathlib import Path

CATALOG_PATH = Path("core/database/src/main/assets/exercises_catalog.json")

def main():
    with open(CATALOG_PATH, "r", encoding="utf-8") as f:
        catalog = json.load(f)

    fixed_count = 0

    for ex in catalog:
        eid = ex.get("id")
        name_en = ex.get("nameEn", "")
        name_ru = ex.get("name", "")
        muscle = ex.get("primaryMuscleGroup", "")

        # 1. Fix Triceps Kickback mistranslations ("Махи ногой назад" -> "Разгибания рук назад на трицепс (Kickback)")
        if "kickback" in name_en.lower() and muscle == "TRICEPS":
            old_name = ex["name"]
            if eid == 303:
                ex["name"] = "Разгибание руки назад на блоке (Kickback)"
            elif eid == 418:
                ex["name"] = "Разгибания рук назад на блоке двумя руками (Kickback)"
            elif eid == 551:
                ex["name"] = "Разгибание руки с гантелью назад в наклоне (Kickback)"
            elif eid == 552:
                ex["name"] = "Разгибания рук с гантелями назад на фитболе"
            elif eid == 594:
                ex["name"] = "Разгибание одной руки с гантелью назад в наклоне"
            elif eid == 664:
                ex["name"] = "Попеременные разгибания рук с гантелями назад сидя в наклоне"
            elif eid == 674:
                ex["name"] = "Разгибания рук с гантелями назад сидя в наклоне (Kickback)"
            elif eid == 679:
                ex["name"] = "Разгибание одной руки с гантелью назад сидя в наклоне"
            elif eid == 705:
                ex["name"] = "Попеременные разгибания рук с гантелями стоя в наклоне"
            elif eid == 714:
                ex["name"] = "Разгибания рук с гантелями назад стоя в наклоне"
            elif eid == 737:
                ex["name"] = "Разгибания рук с гантелями назад на одной ноге (Stork Stance)"
            else:
                ex["name"] = ex["name"].replace("Махи ногой назад", "Разгибания на трицепс назад")
            print(f"Fixed Kickback [ID {eid}]: '{old_name}' -> '{ex['name']}'")
            fixed_count += 1

        # 2. Fix Push-Ups incorrectly assigned to LEGS_HAMSTRINGS
        if eid == 1043:
            ex["name"] = "Отжимания с махом ногой в сторону (Outside Leg Kick Push-Up)"
            ex["primaryMuscleGroup"] = "CHEST"
            ex["secondaryMuscleGroups"] = "TRICEPS,SHOULDERS,CORE"
            print(f"Fixed Pushup [ID 1043]: CHEST")
            fixed_count += 1
        elif eid == 1048:
            ex["name"] = "Отжимания Пика-в-Кобру (Pike-to-Cobra Push-Up)"
            ex["primaryMuscleGroup"] = "SHOULDERS"
            ex["secondaryMuscleGroups"] = "CHEST,TRICEPS"
            print(f"Fixed Pushup [ID 1048]: SHOULDERS")
            fixed_count += 1
        elif eid == 1071:
            ex["name"] = "Отжимания с махом ногой под себя (Inside Leg Kick Push-Up)"
            ex["primaryMuscleGroup"] = "CHEST"
            ex["secondaryMuscleGroups"] = "CORE,TRICEPS"
            print(f"Fixed Pushup [ID 1071]: CHEST")
            fixed_count += 1
        elif eid == 1222:
            ex["name"] = "Отжимания 'Человек-паук' с подтягиванием колена к локтю"
            ex["primaryMuscleGroup"] = "CHEST"
            ex["secondaryMuscleGroups"] = "CORE,TRICEPS"
            print(f"Fixed Pushup [ID 1222]: CHEST")
            fixed_count += 1

        # 3. Fix Elevator (Calf raise on one leg mistakenly marked as BACK)
        if eid == 751:
            ex["name"] = "Подъемы на носки на одной ноге (Elevator)"
            ex["primaryMuscleGroup"] = "CALVES"
            print(f"Fixed Calf raise [ID 751]: CALVES")
            fixed_count += 1

    with open(CATALOG_PATH, "w", encoding="utf-8") as f:
        json.dump(catalog, f, ensure_ascii=False, indent=2)

    print(f"\nDone! Corrected {fixed_count} exercises in {CATALOG_PATH}.")

if __name__ == "__main__":
    main()
