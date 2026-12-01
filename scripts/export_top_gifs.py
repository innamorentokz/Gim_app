import os
import json
import re
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from collections import defaultdict
from pathlib import Path

# Paths
BASE_DIR = Path(__file__).resolve().parent.parent
CATALOG_PATH = BASE_DIR / "core" / "database" / "src" / "main" / "assets" / "exercises_catalog.json"
OUTPUT_DIR = BASE_DIR / "exported_gifs"

# Priority for equipment to pick the most relevant baseline exercises first
EQUIPMENT_PRIORITY = {
    "BARBELL": 1,
    "DUMBBELL": 2,
    "BODYWEIGHT": 3,
    "WEIGHTED_BODYWEIGHT": 4,
    "CABLE": 5,
    "MACHINE": 6,
    "KETTLEBELL": 7,
    "RESISTANCE_BAND": 8,
    "OTHER": 9
}

def sanitize_filename(name: str) -> str:
    # Remove chars forbidden in Windows filenames: \ / : * ? " < > |
    cleaned = re.sub(r'[\\/*?:"<>|]', '_', name)
    cleaned = re.sub(r'\s+', ' ', cleaned).strip()
    return cleaned[:60]

def download_file(item: dict) -> tuple:
    url = item.get("gifUrl")
    dest_path = item["dest_path"]
    if not url:
        return item["id"], False, "No URL"
    
    if os.path.exists(dest_path) and os.path.getsize(dest_path) > 1000:
        return item["id"], True, "Already exists"
    
    for attempt in range(1, 4):
        try:
            req = urllib.request.Request(
                url,
                headers={"User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"}
            )
            with urllib.request.urlopen(req, timeout=30) as resp:
                data = resp.read()
                with open(dest_path, "wb") as f:
                    f.write(data)
            return item["id"], True, f"{len(data)} bytes"
        except Exception as e:
            if attempt == 3:
                return item["id"], False, str(e)
            import time
            time.sleep(1.0 * attempt)
    return item["id"], False, "Max retries"

def main():
    if not CATALOG_PATH.exists():
        print(f"Error: Catalog not found at {CATALOG_PATH}")
        return

    with open(CATALOG_PATH, "r", encoding="utf-8") as f:
        catalog = json.load(f)

    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    by_group = defaultdict(list)
    for ex in catalog:
        by_group[ex["primaryMuscleGroup"]].append(ex)

    manifest_items = []
    download_queue = []

    for group in sorted(by_group.keys()):
        group_dir = OUTPUT_DIR / group
        group_dir.mkdir(parents=True, exist_ok=True)

        sorted_ex = sorted(
            by_group[group],
            key=lambda x: (EQUIPMENT_PRIORITY.get(x["equipment"], 99), x["id"])
        )
        top_exercises = sorted_ex[:30]

        for ex in top_exercises:
            clean_name = sanitize_filename(ex["name"])
            filename = f"ID{ex['id']:04d}_{group}_{clean_name}.gif"
            dest_path = group_dir / filename
            rel_path = f"{group}/{filename}"

            item = {
                "id": ex["id"],
                "name": ex["name"],
                "nameEn": ex.get("nameEn"),
                "primaryMuscleGroup": group,
                "equipment": ex["equipment"],
                "filename": filename,
                "relativePath": rel_path,
                "dest_path": str(dest_path),
                "gifUrl": ex.get("gifUrl"),
                "thumbnailUrl": ex.get("thumbnailUrl")
            }
            manifest_items.append(item)
            download_queue.append(item)

    print(f"Prepared {len(download_queue)} exercises across {len(by_group)} categories.")
    print("Starting parallel download...")

    success_count = 0
    fail_count = 0

    with ThreadPoolExecutor(max_workers=4) as executor:
        futures = {executor.submit(download_file, item): item for item in download_queue}
        for future in as_completed(futures):
            item = futures[future]
            ex_id, success, msg = future.result()
            if success:
                success_count += 1
            else:
                fail_count += 1
                print(f"Failed ID {ex_id} ({item['name']}): {msg}")

    print(f"\nDownload finished! Success: {success_count}, Failed: {fail_count}")

    # Clean dest_path from manifest json
    clean_manifest = []
    for m in manifest_items:
        m_copy = dict(m)
        del m_copy["dest_path"]
        clean_manifest.append(m_copy)

    manifest_json_path = OUTPUT_DIR / "manifest.json"
    with open(manifest_json_path, "w", encoding="utf-8") as f:
        json.dump(clean_manifest, f, ensure_ascii=False, indent=2)

    # Generate Markdown Index
    manifest_md_path = OUTPUT_DIR / "MANIFEST.md"
    with open(manifest_md_path, "w", encoding="utf-8") as f:
        f.write("# Реестр выгруженных GIF-анимаций (Топ-30 по категориям)\n\n")
        f.write(f"Всего выгружено файлов: **{len(clean_manifest)}**\n\n")
        f.write("> **Формат сопоставления:** префикс `IDxxxx` в имени файла строго соответствует полю `id` в Room DB (`ExerciseEntity`) и `exercises_catalog.json`.\n\n")
        f.write("| ID | Категория | Название (RU) | Name (EN) | Снаряд | Локальный файл |\n")
        f.write("|---|---|---|---|---|---|\n")
        for m in clean_manifest:
            f.write(f"| `{m['id']}` | `{m['primaryMuscleGroup']}` | {m['name']} | {m['nameEn'] or '-'} | `{m['equipment']}` | `{m['relativePath']}` |\n")

    print(f"Manifest saved to: {manifest_json_path}")
    print(f"Markdown table saved to: {manifest_md_path}")

if __name__ == "__main__":
    main()
