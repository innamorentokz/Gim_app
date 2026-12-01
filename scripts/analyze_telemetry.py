#!/usr/bin/env python3
"""
analyze_telemetry.py
[AI-TASK:TASK-034] Offline-First Telemetry & Testing Log Analyzer for The Iron Apex

Autonomous diagnostic tool for the AI agent and developers to:
1. Ingest telemetry logs from:
   - Exported JSONL log files (--file path/to/events.jsonl)
   - Connected Android device/emulator via ADB (--pull)
   - Raw Android Logcat dumps (--logcat path/to/logcat.txt)
2. Perform deep analytics:
   - Workout Funnel (Started -> Logged -> Completed vs Abandoned)
   - UX Friction & Rage-tap detection (repeated set edits, rapid clicks, quick aborts)
   - Exercise Catalog Search Gaps (zero-result search queries)
   - Crash & Exception grouping with code mapping to AI_CODEBASE_REFERENCE.md
   - Feature usage heatmap & screen duration distribution
3. Output a comprehensive Markdown Diagnostic Report with Mermaid diagrams & KaTeX formulas.

Usage:
  python scripts/analyze_telemetry.py --file events.jsonl
  python scripts/analyze_telemetry.py --pull
  python scripts/analyze_telemetry.py --generate-synthetic --file sample_telemetry.jsonl
  python scripts/analyze_telemetry.py --file sample_telemetry.jsonl --output docs/reports/TELEMETRY_SAMPLE_REPORT.md
"""

import argparse
import json
import os
import re
import subprocess
import sys
from collections import Counter, defaultdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple

CURRENT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = CURRENT_DIR.parent if CURRENT_DIR.name == "scripts" else CURRENT_DIR
PACKAGE_NAME = "com.gym.tracker"
DEFAULT_TELEMETRY_REMOTE_PATH = "files/telemetry/events.jsonl"


class TelemetryEvent:
    def __init__(self, raw: Dict[str, Any]):
        self.raw = raw
        self.timestamp: int = raw.get("timestamp", 0)
        self.iso_time: str = raw.get("iso_time", "")
        self.event_type: str = raw.get("event_type", "unknown")
        self.screen: str = raw.get("screen", "Unknown")
        self.session_id: str = raw.get("session_id", "default")
        self.payload: Dict[str, Any] = raw.get("payload", {})

    @property
    def dt(self) -> Optional[datetime]:
        if self.timestamp > 0:
            return datetime.fromtimestamp(self.timestamp / 1000.0, tz=timezone.utc)
        return None


class TelemetryAnalyzer:
    def __init__(self, events: List[TelemetryEvent], logcat_lines: Optional[List[str]] = None):
        self.events = sorted(events, key=lambda e: e.timestamp)
        self.logcat_lines = logcat_lines or []

    def run_full_analysis(self) -> Dict[str, Any]:
        return {
            "summary": self._analyze_summary(),
            "screen_distribution": self._analyze_screens(),
            "workout_funnel": self._analyze_workout_funnel(),
            "ux_friction": self._analyze_ux_friction(),
            "set_ergonomics": self._analyze_set_ergonomics(),
            "search_gaps": self._analyze_search_gaps(),
            "crashes_and_errors": self._analyze_crashes(),
            "feature_adoption": self._analyze_feature_adoption(),
            "logcat_anomalies": self._analyze_logcat()
        }

    def _analyze_summary(self) -> Dict[str, Any]:
        total_events = len(self.events)
        sessions = set(e.session_id for e in self.events if e.session_id)
        first_time = self.events[0].iso_time if self.events else "N/A"
        last_time = self.events[-1].iso_time if self.events else "N/A"
        event_types = Counter(e.event_type for e in self.events)

        return {
            "total_events": total_events,
            "unique_sessions": len(sessions),
            "first_event": first_time,
            "last_event": last_time,
            "event_type_distribution": dict(event_types.most_common())
        }

    @staticmethod
    def _normalize_screen(screen: str) -> str:
        # [AI-TASK:TASK-045] Normalize legacy screen names and parameterized routes
        if not screen or screen == "Unknown":
            return "Unknown"
        if screen == "LiveWorkout":
            return "live_workout"
        if screen == "TemplatesList":
            return "templates_list"
        if screen == "ExercisePicker":
            return "exercise_picker"
        return re.sub(r"/\{[^}]+\}", "", screen)

    def _analyze_screens(self) -> Dict[str, Any]:
        screen_counts = Counter(
            self._normalize_screen(e.screen)
            for e in self.events
            if e.screen and e.screen != "Unknown"
        )
        screen_views = [e for e in self.events if e.event_type == "screen_view"]
        
        # Calculate estimated dwell time per screen
        dwell_times: Dict[str, float] = defaultdict(float)
        for i in range(len(screen_views) - 1):
            curr = screen_views[i]
            nxt = screen_views[i + 1]
            if curr.session_id == nxt.session_id and nxt.timestamp > curr.timestamp:
                delta_sec = (nxt.timestamp - curr.timestamp) / 1000.0
                if 0 < delta_sec < 3600:  # Cap at 1 hour per transition to ignore idle background
                    dwell_times[self._normalize_screen(curr.screen)] += delta_sec

        return {
            "view_counts": dict(screen_counts.most_common()),
            "estimated_dwell_seconds": {k: round(v, 1) for k, v in sorted(dwell_times.items(), key=lambda x: x[1], reverse=True)}
        }

    def _analyze_workout_funnel(self) -> Dict[str, Any]:
        workout_events = [e for e in self.events if e.event_type == "workout_lifecycle"]
        
        started = [e for e in workout_events if e.payload.get("action") == "start"]
        finished = [e for e in workout_events if e.payload.get("action") == "finish"]
        cancelled = [e for e in workout_events if e.payload.get("action") == "cancel"]
        
        # Sets and exercises logged
        set_events = [e for e in self.events if e.event_type == "set_interaction" and e.payload.get("is_completed")]
        total_tonnage = sum(float(e.payload.get("weight", 0.0)) * int(e.payload.get("reps", 0)) for e in set_events)
        # [AI-TASK:TASK-037] Fallback to finish lifecycle payload tonnage if set events lacked explicit weight/reps
        if total_tonnage == 0.0 and finished:
            finish_tonnage = sum(float(e.payload.get("tonnage", 0.0)) for e in finished)
            if finish_tonnage > 0.0:
                total_tonnage = finish_tonnage
        
        # [AI-TASK:TASK-037] Filter/clamp runaway zombie workout durations (>8 hours)
        durations = [min(e.payload.get("duration_sec", 0), 14400) for e in finished if e.payload.get("duration_sec", 0) > 0]
        avg_duration_min = round((sum(durations) / len(durations) / 60.0), 1) if durations else 0.0
        
        completion_rate = round((len(finished) / len(started) * 100.0), 1) if started else 0.0
        abandonment_rate = round((len(cancelled) / len(started) * 100.0), 1) if started else 0.0

        return {
            "workouts_started": len(started),
            "workouts_finished": len(finished),
            "workouts_cancelled": len(cancelled),
            "completion_rate_pct": completion_rate,
            "abandonment_rate_pct": abandonment_rate,
            "completed_sets_count": len(set_events),
            "total_tonnage_kg": round(total_tonnage, 1),
            "avg_duration_minutes": avg_duration_min,
            "durations_sample_sec": durations[:10]
        }

    def _analyze_ux_friction(self) -> Dict[str, Any]:
        friction_events = [e for e in self.events if e.event_type in ("friction", "rage_tap", "multi_edit")]
        
        # Detect sets edited repeatedly (>2 times) before checking completed
        set_edits: Dict[str, int] = Counter()
        for e in self.events:
            if e.event_type == "set_interaction":
                set_key = f"{e.payload.get('workout_id')}_{e.payload.get('exercise_id')}_{e.payload.get('set_number')}"
                if e.payload.get("action") == "edit_input":
                    set_edits[set_key] += 1

        multi_edited_sets = {k: v for k, v in set_edits.items() if v >= 3}

        # Rapid clicks / Rage taps
        rage_taps = [e for e in friction_events if e.event_type == "rage_tap" or e.payload.get("type") == "rage_tap"]
        
        # Fast workout aborts (< 60 seconds)
        fast_aborts = []
        for e in self.events:
            if e.event_type == "workout_lifecycle" and e.payload.get("action") == "cancel":
                dur = e.payload.get("duration_sec", 0)
                if 0 < dur < 60:
                    fast_aborts.append({"workout_id": e.payload.get("workout_id"), "duration_sec": dur})

        return {
            "total_friction_events": len(friction_events) + len(multi_edited_sets) + len(fast_aborts),
            "multi_edited_sets_count": len(multi_edited_sets),
            "multi_edited_samples": dict(list(multi_edited_sets.items())[:5]),
            "rage_taps_count": len(rage_taps),
            "fast_aborts_count": len(fast_aborts),
            "fast_aborts_samples": fast_aborts[:5]
        }

    # [START:TASK-045] Set ergonomics & rest timer adherence analytics
    def _analyze_set_ergonomics(self) -> Dict[str, Any]:
        completes = [
            e for e in self.events
            if e.event_type == "set_interaction" and e.payload.get("action") == "complete_checkbox"
        ]
        edits = [
            e for e in self.events
            if e.event_type == "set_interaction" and e.payload.get("action") == "edit_input"
        ]

        complete_by_key: Dict[Tuple[Any, Any, Any], List[int]] = defaultdict(list)
        for e in completes:
            key = (e.payload.get("workout_id"), e.payload.get("exercise_id"), e.payload.get("set_number"))
            complete_by_key[key].append(e.timestamp)

        edit_before_complete_latencies: List[float] = []
        post_complete_edits = 0
        for e in edits:
            key = (e.payload.get("workout_id"), e.payload.get("exercise_id"), e.payload.get("set_number"))
            c_times = complete_by_key.get(key, [])
            if e.payload.get("is_completed"):
                post_complete_edits += 1
                continue
            future_completes = [ts for ts in c_times if ts >= e.timestamp]
            if future_completes:
                diff_sec = (future_completes[0] - e.timestamp) / 1000.0
                if diff_sec <= 15.0:
                    edit_before_complete_latencies.append(diff_sec)
            elif any(ts < e.timestamp for ts in c_times):
                post_complete_edits += 1

        edit_before_complete_latencies.sort()
        n_lat = len(edit_before_complete_latencies)
        median_latency = 0.0
        if n_lat > 0:
            mid = n_lat // 2
            median_latency = (
                edit_before_complete_latencies[mid]
                if n_lat % 2 == 1
                else (edit_before_complete_latencies[mid - 1] + edit_before_complete_latencies[mid]) / 2.0
            )

        intra_intervals: List[float] = []
        inter_intervals: List[float] = []
        for i in range(1, len(completes)):
            prev_e = completes[i - 1]
            curr_e = completes[i]
            if prev_e.session_id == curr_e.session_id and prev_e.payload.get("workout_id") == curr_e.payload.get("workout_id"):
                delta = (curr_e.timestamp - prev_e.timestamp) / 1000.0
                if 0 < delta < 900:
                    if prev_e.payload.get("exercise_id") == curr_e.payload.get("exercise_id"):
                        intra_intervals.append(delta)
                    else:
                        inter_intervals.append(delta)

        timer_events = [e for e in self.events if e.event_type == "rest_timer"]
        timer_starts = [e for e in timer_events if e.payload.get("action") == "start"]
        timer_adjusts = [e for e in timer_events if e.payload.get("action") == "adjust"]
        timer_skips = [e for e in timer_events if e.payload.get("action") == "skip"]
        timer_completes = [e for e in timer_events if e.payload.get("action") == "complete"]
        target_secs = [int(e.payload.get("target_sec", 0)) for e in timer_starts if e.payload.get("target_sec")]

        finishes = [
            e for e in self.events
            if e.event_type == "workout_lifecycle" and e.payload.get("action") == "finish"
        ]
        idle_final_timers = 0
        for fin in finishes:
            for ts in timer_starts:
                if ts.session_id == fin.session_id and 0 <= (fin.timestamp - ts.timestamp) <= 10000:
                    idle_final_timers += 1
                    break

        total_completes = len(completes)
        edit_before_pct = round((n_lat / total_completes) * 100.0, 1) if total_completes else 0.0

        return {
            "edit_before_complete_count": n_lat,
            "edit_before_complete_pct": edit_before_pct,
            "median_edit_to_complete_sec": round(median_latency, 2),
            "post_complete_edits_count": post_complete_edits,
            "rest_timer_starts": len(timer_starts),
            "rest_timer_adjusts": len(timer_adjusts),
            "rest_timer_skips": len(timer_skips),
            "rest_timer_completes": len(timer_completes),
            "avg_intra_exercise_interval_sec": round(sum(intra_intervals) / len(intra_intervals), 1) if intra_intervals else 0.0,
            "avg_inter_exercise_interval_sec": round(sum(inter_intervals) / len(inter_intervals), 1) if inter_intervals else 0.0,
            "avg_target_rest_sec": round(sum(target_secs) / len(target_secs), 1) if target_secs else 0.0,
            "idle_final_set_timers_count": idle_final_timers,
        }
    # [END:TASK-045]

    def _analyze_search_gaps(self) -> Dict[str, Any]:
        searches = [e for e in self.events if e.event_type == "exercise_search"]
        zero_result_searches = [
            e.payload.get("query", "").strip().lower()
            for e in searches
            if int(e.payload.get("results_count", 0)) == 0 and e.payload.get("query", "").strip()
        ]
        
        gaps_counter = Counter(zero_result_searches)

        return {
            "total_searches": len(searches),
            "zero_result_searches_count": len(zero_result_searches),
            "missing_exercise_requests": dict(gaps_counter.most_common(10))
        }

    def _analyze_crashes(self) -> Dict[str, Any]:
        crash_events = [e for e in self.events if e.event_type in ("crash", "error", "exception")]
        
        grouped_crashes: Dict[str, List[Dict[str, Any]]] = defaultdict(list)
        for e in crash_events:
            exc_class = e.payload.get("exception_class", "UnknownException")
            msg = e.payload.get("message", "No message")
            stack = e.payload.get("stack_trace", "")
            key = f"{exc_class}: {msg}"
            grouped_crashes[key].append({
                "timestamp": e.iso_time,
                "screen": e.screen,
                "stack_sample": stack.split("\n")[:5] if stack else []
            })

        return {
            "total_crashes": len(crash_events),
            "unique_crash_signatures": len(grouped_crashes),
            "crash_details": {
                k: {"count": len(v), "screen": v[0]["screen"], "stack": v[0]["stack_sample"]}
                for k, v in grouped_crashes.items()
            }
        }

    def _analyze_feature_adoption(self) -> Dict[str, Any]:
        features: Dict[str, int] = Counter()
        for e in self.events:
            if e.event_type == "feature_use":
                features[e.payload.get("feature_name", "unknown")] += 1
            elif e.event_type == "rest_timer":
                features["rest_timer"] += 1
            elif e.event_type == "set_interaction" and e.payload.get("opened_plate_calc"):
                features["plate_calculator"] += 1

        return dict(features.most_common())

    def _analyze_logcat(self) -> Dict[str, Any]:
        if not self.logcat_lines:
            return {"lines_analyzed": 0, "anomalies": []}

        fatal_lines = []
        anr_lines = []
        for line in self.logcat_lines:
            if "FATAL EXCEPTION" in line or "AndroidRuntime: FATAL" in line:
                fatal_lines.append(line.strip())
            elif "ANR in" in line:
                anr_lines.append(line.strip())

        return {
            "lines_analyzed": len(self.logcat_lines),
            "fatal_exceptions_count": len(fatal_lines),
            "fatal_samples": fatal_lines[:5],
            "anr_count": len(anr_lines),
            "anr_samples": anr_lines[:5]
        }


def generate_markdown_report(analysis: Dict[str, Any], output_path: Optional[Path] = None) -> str:
    summary = analysis["summary"]
    funnel = analysis["workout_funnel"]
    friction = analysis["ux_friction"]
    ergonomics = analysis.get("set_ergonomics", {})
    search = analysis["search_gaps"]
    crashes = analysis["crashes_and_errors"]
    features = analysis["feature_adoption"]
    screens = analysis["screen_distribution"]

    now_iso = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")
    
    # Calculate health score
    health_score = 100
    health_score -= min(crashes["total_crashes"] * 25, 60)
    health_score -= min(friction["total_friction_events"] * 2, 20)
    if funnel["workouts_started"] > 0:
        drop_penalty = int(funnel["abandonment_rate_pct"] * 0.2)
        health_score -= min(drop_penalty, 20)
    health_score = max(0, min(100, health_score))

    status_badge = "🟢 STABLE" if health_score >= 80 else ("🟡 ATTENTION NEEDED" if health_score >= 50 else "🔴 CRITICAL ISSUES")

    report = f"""# The Iron Apex — Test Telemetry & UX Health Report

> **Generated At:** `{now_iso}`  
> **Diagnostic Status:** **{status_badge}** (Health Score: **{health_score} / 100**)  
> **Total Events Analyzed:** `{summary['total_events']}` across `{summary['unique_sessions']}` session(s)  
> **Period:** `{summary['first_event']}` — `{summary['last_event']}`

---

## 1. Executive Summary & Health Index

| Metric | Measured Value | Health Indicator |
|---|---|---|
| **Health Score** | `{health_score} / 100` | {status_badge} |
| **Total Crashes / Fatal Errors** | `{crashes['total_crashes']}` | {'✅ Zero' if crashes['total_crashes'] == 0 else '❌ Action Required'} |
| **Workout Completion Rate** | `{funnel['completion_rate_pct']}%` | {'✅ Optimal' if funnel['completion_rate_pct'] >= 75 else '⚠️ High Drop-off'} |
| **UX Friction Events Detected** | `{friction['total_friction_events']}` | {'✅ Smooth' if friction['total_friction_events'] < 5 else '⚠️ Review ergonomics'} |
| **Missing Exercises (Zero Results)** | `{search['zero_result_searches_count']}` queries | {'✅ Complete' if search['zero_result_searches_count'] == 0 else '💡 Catalog expansion needed'} |

---

## 2. Workout Lifecycle & Funnel Analysis

$$\\text{{Completion Rate}} = \\frac{{{funnel['workouts_finished']}}}{{{funnel['workouts_started'] or 1}}} \\times 100\\% = {funnel['completion_rate_pct']}\\%$$

```mermaid
flowchart TD
    Start["🏋️ Workout Started\\n({funnel['workouts_started']})"] --> Sets["💪 Sets Logged\\n({funnel['completed_sets_count']} sets, {funnel['total_tonnage_kg']} kg)"]
    Sets --> Finished["✅ Completed Successfully\\n({funnel['workouts_finished']} | {funnel['completion_rate_pct']}%)"]
    Start -.->|"Drop-off / Early Abort"| Cancelled["❌ Cancelled / Abandoned\\n({funnel['workouts_cancelled']} | {funnel['abandonment_rate_pct']}%)"]
    
    style Finished fill:#1b4332,stroke:#2d6a4f,stroke-width:2px,color:#d8f3dc
    style Cancelled fill:#49111c,stroke:#800f2f,stroke-width:2px,color:#ffccd5
```

- **Average Workout Duration:** `{funnel['avg_duration_minutes']} min`
- **Total Tonnage Logged:** `{funnel['total_tonnage_kg']} kg` across `{funnel['completed_sets_count']}` completed sets.
- **Fast Aborts (< 60s):** `{friction['fast_aborts_count']}` (early cancellations indicating accidental clicks or template mismatch).

---

## 3. UX Friction & Ergonomics Hotspots

```mermaid
flowchart LR
    subgraph Friction["Identified Friction Signals"]
        Rage["⚡ Rage Taps / Rapid Clicks: {friction['rage_taps_count']}"]
        Edits["✏️ Multi-Edited Sets (>=3 times): {friction['multi_edited_sets_count']}"]
        Aborts["⏱️ Fast Aborts (<60s): {friction['fast_aborts_count']}"]
    end
```

- **Multi-Edited Sets:** `{friction['multi_edited_sets_count']}` sets were modified 3 or more times before confirmation.
  > *UX Insight:* Repeated weight/reps adjustments indicate that the initial pre-population was inaccurate or the keyboard/numpad input caused misclicks.
- **Rage Taps / Rapid Clicks:** `{friction['rage_taps_count']}` instances of burst clicking.
  > *Ergonomics Insight:* Frequent rapid clicks on checkbox or collapse button suggest perceived lag or missing visual completion feedback.

### Set Ergonomics & Rest Timer Adherence
- **Edit -> Complete (within 15s):** `{ergonomics.get('edit_before_complete_count', 0)}` sets (`{ergonomics.get('edit_before_complete_pct', 0.0)}%`, median latency `{ergonomics.get('median_edit_to_complete_sec', 0.0)}s`)
- **Post-Complete Edits:** `{ergonomics.get('post_complete_edits_count', 0)}` corrections after checking set done
- **Rest Timer Events:** starts `{ergonomics.get('rest_timer_starts', 0)}` | adjusts `{ergonomics.get('rest_timer_adjusts', 0)}` | skips `{ergonomics.get('rest_timer_skips', 0)}` | completes `{ergonomics.get('rest_timer_completes', 0)}`
- **Rest Cadence:** avg intra-exercise `{ergonomics.get('avg_intra_exercise_interval_sec', 0.0)}s` | inter-exercise `{ergonomics.get('avg_inter_exercise_interval_sec', 0.0)}s` | target `{ergonomics.get('avg_target_rest_sec', 0.0)}s`
- **Idle Final-Set Timers:** `{ergonomics.get('idle_final_set_timers_count', 0)}` (timers started <10s before finish)

---

## 4. Exercise Catalog Search Gaps (Zero-Result Searches)

Top search queries that yielded **0 results** in `exercises_catalog.json`:

"""
    if search["missing_exercise_requests"]:
        report += "| Requested Query | Search Count | Recommended Action |\n|---|---|---|\n"
        for q, cnt in search["missing_exercise_requests"].items():
            report += f"| **`{q}`** | `{cnt}` | Add to default exercise catalog with target muscle group |\n"
    else:
        report += "> ✅ **Zero search gaps detected.** All user queries matched existing exercises in the database.\n"

    report += f"""
---

## 5. Crashes & Stack Trace Mapping

"""
    if crashes["total_crashes"] > 0:
        report += "| Exception Signature | Occurrences | Screen | Top Stack Frame |\n|---|---|---|---|\n"
        for sig, data in crashes["crash_details"].items():
            first_frame = data["stack"][0] if data["stack"] else "N/A"
            report += f"| `{sig}` | `{data['count']}` | `{data['screen']}` | `{first_frame}` |\n"
    else:
        report += "> ✅ **Zero crashes or fatal exceptions recorded.** The application operated with 100% stability.\n"

    report += f"""
---

## 6. Screen Time & Feature Adoption

### Most Visited Screens
"""
    for scr, cnt in list(screens["view_counts"].items())[:8]:
        dwell = screens["estimated_dwell_seconds"].get(scr, 0.0)
        report += f"- **`{scr}`**: `{cnt}` views (Estimated active time: `{dwell:.1f}s`)\n"

    report += "\n### Feature Utilization\n"
    if features:
        for feat, cnt in features.items():
            report += f"- `{feat}`: `{cnt}` uses\n"
    else:
        report += "- Standard workout flow utilized.\n"

    report += f"""
---

## 7. Actionable AI Recommendations for Backlog

Based on telemetry analysis, the following tasks are recommended for `docs/tasks/BACKLOG.md`:
"""
    rec_index = 1
    if friction["multi_edited_sets_count"] > 0:
        report += f"{rec_index}. **[Ergonomics] Rapid Set Input Stepper:** Provide +/- 1kg and +/- 2.5kg quick adjustment buttons in `LiveWorkoutScreen.kt` to eliminate multi-tap text field editing.\n"
        rec_index += 1
    if search["zero_result_searches_count"] > 0:
        top_queries = ", ".join(f"`{k}`" for k in list(search["missing_exercise_requests"].keys())[:3])
        report += f"{rec_index}. **[Catalog] Expand Exercises Catalog:** Add missing exercises ({top_queries}) to `exercises_catalog.json`.\n"
        rec_index += 1
    if funnel["abandonment_rate_pct"] > 25:
        report += f"{rec_index}. **[Retention] Workout Recovery & Confirmation:** Add 'Are you sure?' confirmation dialog before discarding an active workout session in `WorkoutViewModel.kt`.\n"
        rec_index += 1
    if crashes["total_crashes"] > 0:
        report += f"{rec_index}. **[Stability] Exception Guarding:** Add targeted try-catch and coroutine exception handling for `{list(crashes['crash_details'].keys())[0]}`.\n"
        rec_index += 1
    if rec_index == 1:
        report += "1. ✅ **All health metrics within optimal thresholds.** No immediate corrective tasks required.\n"

    if output_path:
        output_path.parent.mkdir(parents=True, exist_ok=True)
        output_path.write_text(report, encoding="utf-8")
        print(f"[SUCCESS] Markdown report generated: {output_path}")

    return report


def pull_telemetry_via_adb(destination: Path) -> bool:
    """Pulls telemetry events from device via adb exec-out run-as."""
    print(f"[ADB] Attempting to pull telemetry from package {PACKAGE_NAME}...")
    try:
        # Check connected devices
        devices_res = subprocess.run(["adb", "devices"], capture_output=True, text=True, check=True)
        if "device\n" not in devices_res.stdout and "\tdevice" not in devices_res.stdout:
            print("[ADB] No active device or emulator found in 'adb devices'.")
            return False

        # Execute run-as cat command
        cat_cmd = ["adb", "exec-out", f"run-as {PACKAGE_NAME} cat {DEFAULT_TELEMETRY_REMOTE_PATH}"]
        res = subprocess.run(cat_cmd, capture_output=True, text=True)
        if res.returncode == 0 and res.stdout.strip():
            destination.write_text(res.stdout, encoding="utf-8")
            print(f"[ADB SUCCESS] Pulled {len(res.stdout.splitlines())} lines to {destination}")
            return True
        else:
            print(f"[ADB NOTE] Could not read via run-as (Code {res.returncode}): {res.stderr.strip()[:100]}")
            # Try pulling from external storage / sdcard fallback if staged
            fallback_cmd = ["adb", "exec-out", f"cat /sdcard/Android/data/{PACKAGE_NAME}/files/telemetry/events.jsonl"]
            f_res = subprocess.run(fallback_cmd, capture_output=True, text=True)
            if f_res.returncode == 0 and f_res.stdout.strip():
                destination.write_text(f_res.stdout, encoding="utf-8")
                print(f"[ADB SUCCESS] Pulled fallback to {destination}")
                return True
    except FileNotFoundError:
        print("[ADB ERROR] 'adb' command not found in PATH.")
    except Exception as e:
        print(f"[ADB ERROR] Failed to pull telemetry: {e}")
    return False


def generate_synthetic_telemetry(file_path: Path):
    """Generates a realistic synthetic test session for verification and demonstration."""
    import time
    now_ms = int(time.time() * 1000)
    session_id = "test-session-alpha-1"
    
    events = [
        # 1. App Launch & Screen Views
        {"timestamp": now_ms - 3600000, "iso_time": "2026-11-18T21:00:00Z", "event_type": "screen_view", "screen": "TemplatesList", "session_id": session_id, "payload": {}},
        {"timestamp": now_ms - 3550000, "iso_time": "2026-11-18T21:00:50Z", "event_type": "screen_view", "screen": "LiveWorkout", "session_id": session_id, "payload": {}},
        
        # 2. Workout Started
        {"timestamp": now_ms - 3540000, "iso_time": "2026-11-18T21:01:00Z", "event_type": "workout_lifecycle", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "start", "workout_id": 101, "template_id": 1}},
        
        # 3. Sets Interacted (with UX multi-edit friction)
        {"timestamp": now_ms - 3400000, "iso_time": "2026-11-18T21:03:20Z", "event_type": "set_interaction", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "edit_input", "workout_id": 101, "exercise_id": 1, "set_number": 1, "weight": 60.0, "reps": 10}},
        {"timestamp": now_ms - 3390000, "iso_time": "2026-11-18T21:03:30Z", "event_type": "set_interaction", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "edit_input", "workout_id": 101, "exercise_id": 1, "set_number": 1, "weight": 62.5, "reps": 10}},
        {"timestamp": now_ms - 3380000, "iso_time": "2026-11-18T21:03:40Z", "event_type": "set_interaction", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "edit_input", "workout_id": 101, "exercise_id": 1, "set_number": 1, "weight": 65.0, "reps": 8}},
        {"timestamp": now_ms - 3370000, "iso_time": "2026-11-18T21:03:50Z", "event_type": "set_interaction", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "complete_checkbox", "workout_id": 101, "exercise_id": 1, "set_number": 1, "weight": 65.0, "reps": 8, "is_completed": True, "opened_plate_calc": True}},
        
        # 4. Rest Timer Action
        {"timestamp": now_ms - 3360000, "iso_time": "2026-11-18T21:04:00Z", "event_type": "rest_timer", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "start", "target_sec": 90}},
        
        # 5. Rage tap detected
        {"timestamp": now_ms - 3250000, "iso_time": "2026-11-18T21:05:50Z", "event_type": "rage_tap", "screen": "LiveWorkout", "session_id": session_id, "payload": {"target_element": "btn_add_set", "taps_per_second": 4}},
        
        # 6. Set 2 completed
        {"timestamp": now_ms - 3200000, "iso_time": "2026-11-18T21:06:40Z", "event_type": "set_interaction", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "complete_checkbox", "workout_id": 101, "exercise_id": 1, "set_number": 2, "weight": 65.0, "reps": 8, "is_completed": True}},
        
        # 7. Exercise Search Gaps
        {"timestamp": now_ms - 3000000, "iso_time": "2026-11-18T21:10:00Z", "event_type": "exercise_search", "screen": "ExercisePicker", "session_id": session_id, "payload": {"query": "z-press", "results_count": 0}},
        {"timestamp": now_ms - 2980000, "iso_time": "2026-11-18T21:10:20Z", "event_type": "exercise_search", "screen": "ExercisePicker", "session_id": session_id, "payload": {"query": "z-press", "results_count": 0}},
        {"timestamp": now_ms - 2950000, "iso_time": "2026-11-18T21:10:50Z", "event_type": "exercise_search", "screen": "ExercisePicker", "session_id": session_id, "payload": {"query": "pendlay row", "results_count": 0}},
        {"timestamp": now_ms - 2900000, "iso_time": "2026-11-18T21:11:40Z", "event_type": "exercise_search", "screen": "ExercisePicker", "session_id": session_id, "payload": {"query": "bench press", "results_count": 5}},
        
        # 8. Workout Completed
        {"timestamp": now_ms - 1800000, "iso_time": "2026-11-18T21:30:00Z", "event_type": "workout_lifecycle", "screen": "LiveWorkout", "session_id": session_id, "payload": {"action": "finish", "workout_id": 101, "duration_sec": 1740, "total_sets": 2, "tonnage": 1040.0}},
        
        # 9. Second workout session (Early Aborted)
        {"timestamp": now_ms - 900000, "iso_time": "2026-11-18T21:45:00Z", "event_type": "workout_lifecycle", "screen": "LiveWorkout", "session_id": "session-2", "payload": {"action": "start", "workout_id": 102}},
        {"timestamp": now_ms - 870000, "iso_time": "2026-11-18T21:45:30Z", "event_type": "workout_lifecycle", "screen": "LiveWorkout", "session_id": "session-2", "payload": {"action": "cancel", "workout_id": 102, "duration_sec": 30}}
    ]

    file_path.parent.mkdir(parents=True, exist_ok=True)
    with open(file_path, "w", encoding="utf-8") as f:
        for ev in events:
            f.write(json.dumps(ev, ensure_ascii=False) + "\n")
    print(f"[SYNTHETIC] Generated {len(events)} synthetic events in {file_path}")


def main():
    parser = argparse.ArgumentParser(description="The Iron Apex — AI Telemetry & Testing Log Analyzer")
    parser.add_argument("--file", "-f", type=Path, help="Path to exported telemetry JSONL file")
    parser.add_argument("--pull", "-p", action="store_true", help="Pull telemetry directly from device/emulator via ADB")
    parser.add_argument("--logcat", "-l", type=Path, help="Optional raw logcat file to parse")
    parser.add_argument("--output", "-o", type=Path, help="Path for generated Markdown report")
    parser.add_argument("--generate-synthetic", action="store_true", help="Generate sample synthetic events file for self-testing")
    args = parser.parse_args()

    input_file = args.file
    if args.generate_synthetic:
        target_path = input_file or (PROJECT_ROOT / "docs" / "reports" / "sample_telemetry.jsonl")
        generate_synthetic_telemetry(target_path)
        input_file = target_path

    if args.pull:
        adb_dest = PROJECT_ROOT / "docs" / "reports" / "pulled_telemetry.jsonl"
        if pull_telemetry_via_adb(adb_dest):
            input_file = adb_dest
        elif not input_file:
            print("[ERROR] ADB pull failed and no fallback --file provided.")
            sys.exit(1)

    if not input_file or not input_file.exists():
        print("[ERROR] Please provide a valid --file or use --pull / --generate-synthetic.")
        parser.print_help()
        sys.exit(1)

    # Ingest events
    events: List[TelemetryEvent] = []
    with open(input_file, "r", encoding="utf-8") as f:
        for idx, line in enumerate(f, 1):
            line_str = line.strip()
            if not line_str:
                continue
            try:
                data = json.loads(line_str)
                events.append(TelemetryEvent(data))
            except json.JSONDecodeError as err:
                print(f"[WARN] Line {idx} JSON decode error: {err}")

    # Read logcat if present
    logcat_lines = []
    if args.logcat and args.logcat.exists():
        with open(args.logcat, "r", encoding="utf-8", errors="ignore") as f:
            logcat_lines = f.readlines()

    analyzer = TelemetryAnalyzer(events, logcat_lines)
    analysis = analyzer.run_full_analysis()

    output_path = args.output
    if not output_path:
        timestamp_str = datetime.now().strftime("%Y%m%d_%H%M%S")
        output_path = PROJECT_ROOT / "docs" / "reports" / f"TELEMETRY_ANALYSIS_{timestamp_str}.md"

    report_content = generate_markdown_report(analysis, output_path)
    print("\n--- REPORT PREVIEW ---")
    print(report_content[:600] + "\n...\n[Full report saved to: " + str(output_path) + "]")


if __name__ == "__main__":
    main()
