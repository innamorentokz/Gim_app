#!/usr/bin/env python3
"""
generate_ai_codebase_reference.py
[AI-TASK:TASK-032] Automated Codebase Symbol, Module, and Function Reference Generator

Scans all Kotlin source files across the 11 modules of The Iron Apex (Gym Workout Tracker):
  :core:model, :core:database, :core:data, :core:ui,
  :feature:onboarding, :feature:templates, :feature:exercises, :feature:workout,
  :feature:analytics, :feature:coach, :app

Extracts packages, declarations (classes, interfaces, sealed hierarchies, objects, data classes),
Room DAOs/Entities, ViewModels (UiState, Intent, Effect), Repositories, and public functions.
Outputs a structured, token-efficient reference document:
  docs/architecture/AI_CODEBASE_REFERENCE.md

Usage:
  python scripts/generate_ai_codebase_reference.py [--output docs/architecture/AI_CODEBASE_REFERENCE.md]
"""

import os
import re
import sys
from pathlib import Path
from collections import defaultdict
from typing import Dict, List, Any

# Root is assumed to be project root when executed from repository root or scripts/
CURRENT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = CURRENT_DIR.parent if CURRENT_DIR.name == "scripts" else CURRENT_DIR

MODULE_DIRS = ["core", "feature", "app"]

CLASS_PATTERN = re.compile(
    r'^\s*(?:@\w+(?:\([^)]*\))?\s*)*(?:(?:public|internal|private|protected)\s+)?'
    r'(?:(?:abstract|sealed|open|data|enum)\s+)*'
    r'(class|interface|object)\s+([A-Za-z0-9_]+)(?:<[^>]+>)?'
    r'(?:\s*\([^)]*\))?'
    r'(?:\s*:\s*([^{\n]+))?',
    re.MULTILINE
)

FUN_PATTERN = re.compile(
    r'^\s*(?:@\w+(?:\([^)]*\))?\s*)*(?:(?:public|internal|private|protected|suspend|override)\s+)*'
    r'fun\s+(?:<[^>]+>\s+)?(?:([A-Za-z0-9_]+)\.)?([A-Za-z0-9_]+)\s*\(([^)]*)\)(?:\s*:\s*([^{=\n]+))?',
    re.MULTILINE
)

PACKAGE_PATTERN = re.compile(r'^\s*package\s+([A-Za-z0-9_.]+)', re.MULTILINE)

def clean_signature(sig: str) -> str:
    return re.sub(r'\s+', ' ', sig.strip())

def parse_kotlin_file(file_path: Path) -> Dict[str, Any]:
    try:
        content = file_path.read_text(encoding="utf-8", errors="replace")
    except Exception:
        return {}

    pkg_match = PACKAGE_PATTERN.search(content)
    pkg = pkg_match.group(1) if pkg_match else "default"

    entities = []
    for match in CLASS_PATTERN.finditer(content):
        kind, name, inheritance = match.groups()
        entities.append({
            "kind": kind,
            "name": name,
            "inheritance": clean_signature(inheritance) if inheritance else ""
        })

    functions = []
    for match in FUN_PATTERN.finditer(content):
        receiver, name, params, ret_type = match.groups()
        start_pos = match.start()
        line_start = content.rfind('\n', 0, start_pos) + 1
        line_prefix = content[line_start:start_pos]
        if "private" in line_prefix:
            continue

        clean_params = clean_signature(params)
        ret = clean_signature(ret_type) if ret_type else "Unit"
        func_sig = f"{name}({clean_params}): {ret}"
        if receiver:
            func_sig = f"{receiver}.{func_sig}"
        functions.append(func_sig)

    return {
        "file_name": file_path.name,
        "rel_path": file_path.relative_to(PROJECT_ROOT).as_posix(),
        "package": pkg,
        "entities": entities,
        "functions": functions
    }

def collect_project_symbols() -> Dict[str, List[Dict[str, Any]]]:
    modules = defaultdict(list)
    for root_dir in MODULE_DIRS:
        target_path = PROJECT_ROOT / root_dir
        if not target_path.exists():
            continue
        for kt_file in sorted(target_path.rglob("*.kt")):
            if "build" in kt_file.parts or ".gradle" in kt_file.parts:
                continue
            parsed = parse_kotlin_file(kt_file)
            if not parsed or (not parsed["entities"] and not parsed["functions"]):
                continue

            parts = kt_file.relative_to(PROJECT_ROOT).parts
            if parts[0] == "core" and len(parts) > 1:
                mod_name = f":core:{parts[1]}"
            elif parts[0] == "feature" and len(parts) > 1:
                mod_name = f":feature:{parts[1]}"
            else:
                mod_name = f":{parts[0]}"

            modules[mod_name].append(parsed)
    return modules

def generate_markdown(modules: Dict[str, List[Dict[str, Any]]]) -> str:
    total_files = sum(len(f) for f in modules.values())
    lines = [
        "# Gym Workout Tracker — AI Codebase Symbol & API Reference",
        "",
        "> **Auto-Generated AI Architecture & Symbol Index (TASK-032)**  ",
        f"> **Total Analyzed Kotlin Files:** {total_files} across {len(modules)} modules.  ",
        "> **Rule Policy:** Must be regenerated via `scripts/generate_ai_codebase_reference.py` after each release and architectural change.",
        "",
        "## 1. Architectural Module Overview",
        "",
        "| Module | Target Layer | Primary Responsibilities & Key Contracts |",
        "|---|---|---|",
        "| `:core:model` | Pure Domain (No Android SDK) | Domain entities (`UserProfile`, `Workout`, `Exercise`, `Set`, `Template`), repository interfaces (`com.gym.core.model.repository.*`), `SmartProgressionEngine`, `AnalyticsCalculator` |",
        "| `:core:database` | Data Persistence | Room Database v10 (`GymDatabase`), `@Entity`, `@Dao`, TypeConverters, Transactional Seeds (`DefaultTemplates`, `DefaultExercises`) |",
        "| `:core:data` | Data Implementation | Repository implementations (`OfflineFirstWorkoutRepository`, `OfflineFirstTemplateRepository`, etc.), DI `dataModule` |",
        "| `:core:ui` | Design System & Theme | Tactical Iron Hex UI theme, `GymIcons`, `GymVectors`, dialogs (`PlateCalculatorDialog`, `ExerciseDetailSheet`, `SetEditDialog`), reusable components |",
        "| `:feature:onboarding` | Feature | 3-step athlete onboarding (`OnboardingViewModel`), auth & password hashing (`AuthViewModel`), equipment calibration (`SettingsViewModel`) |",
        "| `:feature:templates` | Feature | Workout template builder & superset editor (`TemplatesViewModel`, `TemplateEditorScreen`) |",
        "| `:feature:exercises` | Feature | Exercise catalog, filters & custom exercise creation (`ExercisesViewModel`, `ExercisesScreen`, `CreateExerciseDialog`) |",
        "| `:feature:workout` | Feature | Live workout tracking (`WorkoutViewModel`, `LiveWorkoutScreen`), Foreground timer service (`RestTimerService`), history & summaries |",
        "| `:feature:analytics` | Feature | 1RM Epley charts, tonnage distribution, PPL balance, PR trophy wall (`AnalyticsViewModel`, `AnalyticsScreen`) |",
        "| `:feature:coach` | Feature | Coach CRM portal, student athlete review, Media3 ExoPlayer video technique audit (`CoachViewModel`, `CoachReviewScreen`) |",
        "| `:app` | Application Root | DI orchestration (`appModule`, `dataModule`), Navigation host (`GymNavHost`), activity lifecycle & WorkManager reminders |",
        "",
        "---",
        "",
        "## 2. Table of Contents by Module",
        ""
    ]

    for mod in sorted(modules.keys()):
        anchor = mod.replace(":", "").replace("-", "")
        lines.append(f"- [{mod}](#module-{anchor}) ({len(modules[mod])} files)")
    lines.append("")

    for mod, files in sorted(modules.items()):
        anchor = mod.replace(":", "").replace("-", "")
        lines.append(f"## Module `{mod}` <a id=\"module-{anchor}\"></a>")
        lines.append(f"**Source Files:** {len(files)}\n")

        by_pkg = defaultdict(list)
        for f in files:
            by_pkg[f["package"]].append(f)

        for pkg, pkg_files in sorted(by_pkg.items()):
            lines.append(f"### Package `{pkg}`")
            for f in sorted(pkg_files, key=lambda x: x["file_name"]):
                file_link = f"[`{f['file_name']}`](file:///{PROJECT_ROOT.as_posix()}/{f['rel_path']})"
                lines.append(f"#### 📄 {file_link}")

                if f["entities"]:
                    lines.append("**Declarations:**")
                    for ent in f["entities"]:
                        inherits = f" : {ent['inheritance']}" if ent["inheritance"] else ""
                        lines.append(f"- `{ent['kind']} {ent['name']}{inherits}`")

                if f["functions"]:
                    lines.append("**Key Functions / Procedures:**")
                    for fn in f["functions"][:14]:
                        lines.append(f"- `fun {fn}`")
                    if len(f["functions"]) > 14:
                        lines.append(f"- *... and {len(f['functions']) - 14} more procedures*")
                lines.append("")

    return "\n".join(lines)

def main():
    out_arg = "docs/architecture/AI_CODEBASE_REFERENCE.md"
    if len(sys.argv) > 2 and sys.argv[1] in ("-o", "--output"):
        out_arg = sys.argv[2]

    out_path = PROJECT_ROOT / out_arg
    out_path.parent.mkdir(parents=True, exist_ok=True)

    print(f"[AI-TASK:TASK-032] Scanning Kotlin sources from {PROJECT_ROOT}...")
    modules = collect_project_symbols()
    print(f"Discovered {len(modules)} modules with Kotlin source code.")

    md_content = generate_markdown(modules)
    out_path.write_text(md_content, encoding="utf-8")
    print(f"[AI-TASK:TASK-032] Reference documentation generated at: {out_path}")

if __name__ == "__main__":
    main()
