import os

drawable_dir = r"C:\Users\Thinkpad X1\Downloads\Gym\core\ui\src\main\res\drawable"

# Brand colors:
# Primary Base: #F9FAFB (High-Contrast Crisp White / Slate)
# Brand Accent: #22C55E (Tactical Cyber Lime Neon)
# Secondary Muscle Silhouette: #94A3B8 (Neutral Slate)

ICONS = {
    # --- Brand & Identity ---
    "ic_gym_logo": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Tactical Iron Hex App Logo (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 L21,7.2 L21,16.8 L12,22 L3,16.8 L3,7.2 Z M12,4.3 L5,8.3 L5,15.7 L12,19.7 L19,15.7 L19,8.3 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11,7 H13 V11 H17 V13 H13 V17 H11 V13 H7 V11 H11 Z" />
</vector>""",

    "ic_trophy_hex": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] PR Hall of Fame Hex Trophy (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 L21,7.2 L21,16.8 L12,22 L3,16.8 L3,7.2 Z M5,7 H6 V9 C6,10.1 6.9,11 8,11 H8.5 C7.6,10.4 7,9.3 7,8 V7 Z M19,7 V8 C19,9.3 18.4,10.4 17.5,11 H18 C19.1,11 20,10.1 20,9 V7 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M7,6 H17 V9 C17,11.2 15.2,13 13,13.4 V16 H15 V18 H9 V16 H11 V13.4 C8.8,13 7,11.2 7,9 Z" />
</vector>""",

    # --- Navigation (Bottom Nav) ---
    "ic_nav_workout": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Nav Workout Dumbbell (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M20.5,5.5 L18.5,3.5 C17.7,2.7 16.5,2.7 15.7,3.5 L14.3,4.9 L19.1,9.7 L20.5,8.3 C21.3,7.5 21.3,6.3 20.5,5.5 Z M3.5,20.5 C2.7,19.7 2.7,18.5 3.5,17.7 L4.9,16.3 L9.7,21.1 L8.3,22.5 C7.5,23.3 6.3,23.3 5.5,22.5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M17.7,11.1 L12.9,6.3 L11.5,7.7 L12.9,9.1 L9.1,12.9 L7.7,11.5 L6.3,12.9 L11.1,17.7 Z" />
</vector>""",

    "ic_nav_history": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Nav Workout History Log (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M19,3 H18 V1 H16 V3 H8 V1 H6 V3 H5 C3.9,3 3,3.9 3,5 V19 C3,20.1 3.9,21 5,21 H19 C20.1,21 21,20.1 21,19 V5 C21,3.9 20.1,3 19,3 Z M19,19 H5 V8 H19 V19 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11.5,10 H13 V14.2 L16.3,16.1 L15.5,17.3 L11.5,14.8 Z" />
</vector>""",

    "ic_nav_catalog": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Nav Exercises Catalog Grid (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M3,3 H10 V10 H3 Z M3,14 H10 V21 H3 Z M14,14 H21 V21 H14 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M14,3 H21 V10 H14 Z" />
</vector>""",

    "ic_nav_analytics": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Nav Analytics Growth Graph (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M3.5,18.5 L2,20 L3.5,21.5 H22 V19.5 H5.6 Z M7,13 H9 V18 H7 Z M11,9 H13 V18 H11 Z M19,10 H21 V18 H19 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M15,5 H17 V18 H15 Z M5,11.5 L10.5,6 L14,9.5 L20,3.5 L21.5,5 L14,12.5 L10.5,9 L6.5,13 Z" />
</vector>""",

    "ic_nav_coach": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Nav Coach Whistle / Mentor Badge (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M18.5,10 C18.2,10 17.9,10.1 17.7,10.2 L13.5,7.7 C13.8,7 14,6.3 14,5.5 C14,3 12,1 9.5,1 C7,1 5,3 5,5.5 C5,8 7,10 9.5,10 C10.1,10 10.6,9.9 11.1,9.7 L13.1,10.9 C11.8,12.1 11,13.9 11,16 C11,19.3 13.7,22 17,22 C20.3,22 23,19.3 23,16 C23,12.7 20.3,10 17,10 H18.5 Z M9.5,3 C10.9,3 12,4.1 12,5.5 C12,6.9 10.9,8 9.5,8 C8.1,8 7,6.9 7,5.5 C7,4.1 8.1,3 9.5,3 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M17,12 C14.8,12 13,13.8 13,16 C13,18.2 14.8,20 17,20 C19.2,20 21,18.2 21,16 C21,13.8 19.2,12 17,12 Z M18,14 H16 V16 H18 Z" />
</vector>""",

    # --- Actions & Utilities ---
    "ic_action_bolt": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Tactical Bolt (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M13,3 L7,13 H12 L11,14 L12,10 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11,14 L11,21 L17,11 H12 Z" />
</vector>""",

    "ic_action_timer": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Rest Timer Stopwatch (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M15,1 H9 V3 H15 Z M12,6 C7.6,6 4,9.6 4,14 C4,18.4 7.6,22 12,22 C16.4,22 20,18.4 20,14 C20,9.6 16.4,6 12,6 Z M19,7.5 L20.4,6.1 C19.9,5.5 19.3,5 18.7,4.6 L17.3,6 C17.9,6.4 18.5,6.9 19,7.5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M13,14.5 V15 H11 V10 H13 Z" />
</vector>""",

    "ic_action_swap": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Swap Exercise Arrows (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M6.99,11 L3,15 L6.99,19 V16 H14 V14 H6.99 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M21,9 L17.01,5 V8 H10 V10 H17.01 V13 Z" />
</vector>""",

    "ic_action_plate_calc": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Olympic Barbell Plate Calculator (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 C6.5,2 2,6.5 2,12 C2,17.5 6.5,22 12,22 C17.5,22 22,17.5 22,12 C22,6.5 17.5,2 12,2 Z M12,20 C7.6,20 4,16.4 4,12 C4,7.6 7.6,4 12,4 C16.4,4 20,7.6 20,12 C20,16.4 16.4,20 12,20 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,9 C10.3,9 9,10.3 9,12 C9,13.7 10.3,15 12,15 C13.7,15 15,13.7 15,12 C15,10.3 13.7,9 12,9 Z" />
</vector>""",

    "ic_action_check_hex": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Hexagon Set Complete Checkmark (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 L21,7.2 V16.8 L12,22 L3,16.8 V7.2 Z M12,4.3 L5,8.3 V15.7 L12,19.7 L19,15.7 V8.3 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M10.2,16.2 L17.6,8.8 L16.2,7.4 L10.2,13.4 L7.8,11 L6.4,12.4 Z" />
</vector>""",

    "ic_action_videocam": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Video Audit Camera (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M15,5 H4 C2.9,5 2,5.9 2,7 V17 C2,18.1 2.9,19 4,19 H15 C16.1,19 17,18.1 17,17 V7 C17,5.9 16.1,5 15,5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M17,10.5 L22,5.5 V18.5 L17,13.5 Z" />
</vector>""",

    "ic_action_superset_link": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Superset Chain Link (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M11,15 H7 C5.3,15 4,13.7 4,12 C4,10.3 5.3,9 7,9 H11 V7 H7 C4.2,7 2,9.2 2,12 C2,14.8 4.2,17 7,17 H11 Z M8,11 H16 V13 H8 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M17,7 H13 V9 H17 C18.7,9 20,10.3 20,12 C20,13.7 18.7,15 17,15 H13 V17 H17 C19.8,17 22,14.8 22,12 C22,9.2 19.8,7 17,7 Z" />
</vector>""",

    "ic_action_tune": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Equipment Calibration Sliders (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M3,17 V19 H9 V17 Z M3,5 V7 H13 V5 Z M13,21 V19 H21 V17 H13 Z M21,13 V11 H11 V13 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11,15 H13 V21 H11 Z M7,9 V11 H3 V13 H7 V15 H9 V9 Z M17,3 H19 V5 H21 V7 H19 V9 H17 Z" />
</vector>""",

    "ic_action_backup": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Database Backup (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,3 C7.6,3 4,4.3 4,6 V18 C4,19.7 7.6,21 12,21 C16.4,21 20,19.7 20,18 V6 C20,4.3 16.4,3 12,3 Z M12,5 C15.7,5 18,6 18,6 C18,6 15.7,7 12,7 C8.3,7 6,6 6,6 C6,6 8.3,5 12,5 Z M18,18 C18,18 15.7,19 12,19 C8.3,19 6,18 6,18 V16.2 C7.5,16.8 9.6,17.2 12,17.2 C14.4,17.2 16.5,16.8 18,16.2 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,9 L16,13 H13 V16 H11 V13 H8 Z" />
</vector>""",

    "ic_action_share": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Export Share Record (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M15,5 C15,5.3 15,5.5 15.1,5.8 L8.1,9.8 C7.5,9.3 6.8,9 6,9 C4.3,9 3,10.3 3,12 C3,13.7 4.3,15 6,15 C6.8,15 7.5,14.7 8.1,14.2 L15.2,18.3 C15.1,18.5 15.1,18.8 15.1,19 C15.1,20.7 16.4,22 18,22 C19.6,22 20.9,20.7 20.9,19 C20.9,17.3 19.6,16.1 18,16.1 C17.2,16.1 16.6,16.4 16,16.9 L8.9,12.8 C9,12.5 9,12.3 9,12 C9,11.7 9,11.5 8.9,11.2 L15.9,7.2 C16.5,7.7 17.2,8 18,8 C19.7,8 21,6.7 21,5 C21,3.3 19.7,2 18,2 C16.3,2 15,3.3 15,5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M18,3.5 C17.2,3.5 16.5,4.2 16.5,5 C16.5,5.8 17.2,6.5 18,6.5 C18.8,6.5 19.5,5.8 19.5,5 C19.5,4.2 18.8,3.5 18,3.5 Z" />
</vector>""",

    "ic_action_profile": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Athlete Account Profile (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,14 C9.3,14 4,15.3 4,18 V20 H20 V18 C20,15.3 14.7,14 12,14 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,12 C14.2,12 16,10.2 16,8 C16,5.8 14.2,4 12,4 C9.8,4 8,5.8 8,8 C8,10.2 9.8,12 12,12 Z" />
</vector>""",

    "ic_action_ai_bulb": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Tactical AI Idea Bulb (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M9,21 C9,21.6 9.4,22 10,22 H14 C14.6,22 15,21.6 15,21 V20 H9 V21 Z M12,2 C8.1,2 5,5.1 5,9 C5,11.4 6.2,13.5 8,14.7 V17 C8,17.6 8.4,18 9,18 H15 C15.6,18 16,17.6 16,17 V14.7 C17.8,13.5 19,11.4 19,9 C19,5.1 15.9,2 12,2 Z M14.5,13.2 L14,13.5 V16 H10 V13.5 L9.5,13.2 C8,12.2 7,10.6 7,9 C7,6.2 9.2,4 12,4 C14.8,4 17,6.2 17,9 C17,10.6 16,12.2 14.5,13.2 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11,6 H13 V11 H11 Z M10,8 H14 V9 H10 Z" />
</vector>""",

    # --- Equipment (9) ---
    "ic_equipment_barbell": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Olympic Barbell (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M4,5 H6 V19 H4 Z M18,5 H20 V19 H18 Z M2,8 H4 V16 H2 Z M20,8 H22 V16 H20 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M6,11 H18 V13 H6 Z" />
</vector>""",

    "ic_equipment_dumbbell": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Hex Dumbbell (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M3,7 H5 V17 H3 Z M19,7 H21 V17 H19 Z M6,5 H8 V8 H16 V5 H18 V19 H16 V16 H8 V19 H6 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M8,11 H16 V13 H8 Z" />
</vector>""",

    "ic_equipment_kettlebell": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Cast Iron Kettlebell (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,6 C7.6,6 4,9.6 4,14 C4,18.4 7.6,22 12,22 C16.4,22 20,18.4 20,14 C20,9.6 16.4,6 12,6 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,2 C9.2,2 7,4.2 7,7 H9 C9,5.3 10.3,4 12,4 C13.7,4 15,5.3 15,7 H17 C17,4.2 14.8,2 12,2 Z" />
</vector>""",

    "ic_equipment_machine": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Gym Machine Weight Stack (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M4,2 H20 V4 H18 V20 H20 V22 H4 V20 H6 V4 H4 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M8,6 H16 V8 H8 Z M8,10 H16 V12 H8 Z M8,14 H16 V16 H8 Z M8,18 H16 V20 H8 Z" />
</vector>""",

    "ic_equipment_cable": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Cable Crossover Pulley & D-Handle (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M11,1 H13 V6 H11 Z M12,6 C13.7,6 15,7.3 15,9 C15,10.7 13.7,12 12,12 C10.3,12 9,10.7 9,9 C9,7.3 10.3,6 12,6 Z M11,12 H13 V14 H11 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M7,14 L12,21 L17,14 H15 L12,18.5 L9,14 Z M5,21 H19 V23 H5 Z" />
</vector>""",

    "ic_equipment_bodyweight": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Calisthenics Pull-Up Bodyweight (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M2,3 H22 V5 H2 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,6 C13.1,6 14,6.9 14,8 C14,9.1 13.1,10 12,10 C10.9,10 10,9.1 10,8 C10,6.9 10.9,6 12,6 Z M7,5 L9,12 H11 V22 H13 V12 H15 L17,5 H15 L13.5,10 H10.5 L9,5 Z" />
</vector>""",

    "ic_equipment_weighted_bodyweight": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Weighted Dip Belt with Plate (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M4,3 H20 V6 C18,7 16,7.5 12,7.5 C8,7.5 6,7 4,6 Z M11,7.5 H13 V11 H11 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M8,11 H16 V21 H8 Z M10,13 H14 V19 H10 Z" />
</vector>""",

    "ic_equipment_band": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Resistance Band Loop (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 C7,2 5,6 5,12 C5,18 7,22 12,22 C17,22 19,18 19,12 C19,6 17,2 12,2 Z M12,19 C9.5,19 8,16 8,12 C8,8 9.5,5 12,5 C14.5,5 16,8 16,12 C16,16 14.5,19 12,19 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11,6 H13 V18 H11 Z" />
</vector>""",

    "ic_equipment_other": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Other Equipment Gym Mat (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M19,3 H5 C3.9,3 3,3.9 3,5 V19 C3,20.1 3.9,21 5,21 H19 C20.1,21 21,20.1 21,19 V5 C21,3.9 20.1,3 19,3 Z M19,19 H5 V5 H19 V19 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M7,7 H17 V9 H7 Z M7,11 H17 V13 H7 Z M7,15 H17 V17 H7 Z" />
</vector>""",

    # --- Anatomical Muscle Groups (8) ---
    "ic_muscle_chest": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Chest Pectorals (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M12,2 C10.5,3.5 8,4 5,4 L4,8 C4,13 7,16 11,17 V22 H13 V17 C17,16 20,13 20,8 L19,4 C16,4 13.5,3.5 12,2 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11,14.8 C8.2,14 6,11.8 6,8.5 L6.7,5.7 C8.8,5.9 10.4,5.4 11,4.5 Z M17.3,5.7 L18,8.5 C18,11.8 15.8,14 13,14.8 V4.5 C13.6,5.4 15.2,5.9 17.3,5.7 Z" />
</vector>""",

    "ic_muscle_back": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Back V-Taper Lats & Traps (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M12,2 L8,4 L3,6 L5,14 L8,18 L11,22 H13 L16,18 L19,14 L21,6 L16,4 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,5 L14,7 L12,12 L10,7 Z M6.8,7.5 L10,8.5 L8.5,14 L6,12.5 Z M17.2,7.5 L18,12.5 L15.5,14 L14,8.5 Z" />
</vector>""",

    "ic_muscle_legs": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Legs Quadriceps & Calves (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M6,2 H18 V5 L16,12 L17,19 L15,22 H13 L14,15 L12,8 L10,15 L11,22 H9 L7,19 L8,12 L6,5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M8,7 L10,7 L9,14 L7.5,12 Z M16,7 L14,7 L15,14 L16.5,12 Z" />
</vector>""",

    "ic_muscle_shoulders": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Deltoids Broad Shoulders (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M12,6 C13.5,6 14.8,6.8 15.6,8 H8.4 C9.2,6.8 10.5,6 12,6 Z M8,10 H16 V16 H8 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M5,8 L2,10 L3,14 L7,12 L8,10 H6 Z M19,8 L22,10 L21,14 L17,12 L16,10 H18 Z" />
</vector>""",

    "ic_muscle_biceps": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Arm Flexed Biceps (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M18,3 C16.5,3 15.2,3.8 14.5,5 C13,4.2 11.2,4.5 10,5.5 L6,9 C4.5,10.5 4,12.5 5,14.5 L7,18.5 C8,20.5 10,21.5 12,21 C14.5,20.5 19,17.5 20,13 C21,8.5 20,4.5 18,3 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12.5,8 C13.3,8 14,8.7 14,9.5 C14,10.3 13.3,11 12.5,11 C11.7,11 11,10.3 11,9.5 C11,8.7 11.7,8 12.5,8 Z M9,13 L11,11 L13,13 L11,15 Z" />
</vector>""",

    "ic_muscle_triceps": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Arm Triceps Horseshoe (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M7,3 L15,3 C17,3 18,5 18,8 L17,15 C16.5,18.5 14,21 11,21 C9,21 7.5,19.5 7,17.5 L6,10 C5.5,7 6,4 7,3 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M10,6 C11.7,6 13,7.3 13,9 L13,14 C13,15.1 12.1,16 11,16 C9.9,16 9,15.1 9,14 L9,9 C9,7.3 9.4,6 10,6 Z" />
</vector>""",

    "ic_muscle_core": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Core 6-Pack Abs (Duotone) -->
    <path
        android:fillColor="#94A3B8"
        android:pathData="M5,3 H19 L17,21 H7 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M8,5 H11 V8 H8 Z M13,5 H16 V8 H13 Z M8,10 H11 V13 H8 Z M13,10 H16 V13 H13 Z M8.5,15 H11 V18 H9 Z M13,15 H15.5 L15,18 H13 Z" />
</vector>""",

    "ic_muscle_other": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Full Body Athletic Silhouette (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M15,7 H9 C7.9,7 7,7.9 7,9 V14 H9 V22 H11 V16 H13 V22 H15 V14 H17 V9 C17,7.9 16.1,7 15,7 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,2 C13.1,2 14,2.9 14,4 C14,5.1 13.1,6 12,6 C10.9,6 10,5.1 10,4 C10,2.9 10.9,2 12,2 Z" />
</vector>""",

    # --- Athlete Goals (4) ---
    "ic_goal_hypertrophy": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Goal Hypertrophy Muscle Growth (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M4,20 H20 V22 H4 Z M7.5,12 C5.6,12 4,13.6 4,15.5 C4,17.4 5.6,19 7.5,19 C9.4,19 11,17.4 11,15.5 C11,15 10.9,14.5 10.6,14.1 L14.9,9.8 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M16,4 C14.3,4 13,5.3 13,7 C13,7.4 13.1,7.7 13.2,8.1 L8.9,12.4 C8.5,12.1 8,12 7.5,12 L14.9,9.8 C15.3,9.9 15.6,10 16,10 C17.7,10 19,8.7 19,7 C19,5.3 17.7,4 16,4 Z" />
</vector>""",

    "ic_goal_strength": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Goal Strength Heavy Anvil (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M2,6 H22 V9 L18,11 V14 H16 V11 H8 V14 H6 V11 L2,9 Z M4,20 H20 V22 H4 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M6,16 H18 V18 H6 Z" />
</vector>""",

    "ic_goal_fat_loss": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Goal Fat Loss Calorie Burn Flame (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 C10,5 6,8 6,13 C6,17.4 9.6,21 14,21 C17.9,21 21,17.9 21,14 C21,9 16,5 12,2 Z M13.5,18.5 C11.6,18.5 10,16.9 10,15 C10,13.2 11.5,11.5 13,9.8 C14.2,11.2 16,13.2 16,15 C16,16.9 14.9,18.5 13.5,18.5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M13,9.8 C11.5,11.5 10,13.2 10,15 C10,16.9 11.6,18.5 13.5,18.5 C14.9,18.5 16,16.9 16,15 C16,13.2 14.2,11.2 13,9.8 Z" />
</vector>""",

    "ic_goal_health": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-036] Goal Health Cardio Pulse Heart (Duotone) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,21.35 L10.55,20.03 C5.4,15.36 2,12.28 2,8.5 C2,5.42 4.42,3 7.5,3 C9.24,3 10.91,3.81 12,5.09 C13.09,3.81 14.76,3 16.5,3 C19.58,3 22,5.42 22,8.5 C22,12.28 18.6,15.36 13.45,20.04 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M11.5,14 H12.5 L14,10 L15.5,13 H18 V11 H16.5 L15,8 L13.5,12 H11.5 L10.5,10 L9.5,12 H6 V14 H8.5 Z" />
</vector>""",

    # --- [AI-TASK:TASK-040] Workout Split Glyphs (Tactical Duotone 24dp) ---
    "ic_split_back_biceps": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Back Lat Wings (White) + Biceps Flex Peak (Cyber Lime) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,3 L7,6 L8,14 L12,18 L16,14 L17,6 Z M12,6 L14.5,8 L13.8,13 L12,15 L10.2,13 L9.5,8 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M4,10 C2.8,10 2,11 2,12.5 C2,14.5 3.5,16 5.5,16 H7 V14 H5.5 C4.5,14 4,13.2 4,12.5 C4,11.8 4.5,11.2 5,11.1 V10 H4 Z M20,10 H19 V11.1 C19.5,11.2 20,11.8 20,12.5 C20,13.2 19.5,14 18.5,14 H17 V16 H18.5 C20.5,16 22,14.5 22,12.5 C22,11 21.2,10 20,10 Z" />
</vector>""",

    "ic_split_chest_triceps": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Chest Pec Plates (White) + Horseshoe Triceps (Cyber Lime) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M5,7 C4,7 3,8 3,9.5 V14 C3,15.5 4.5,17 6,17 H11 V7 H5 Z M13,7 V17 H18 C19.5,17 21,15.5 21,14 V9.5 C21,8 20,7 19,7 H13 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M2,9 H0 V15 C0,16.7 1.3,18 3,18 H4 V16 H3 C2.4,16 2,15.6 2,15 V9 Z M22,9 V15 C22,15.6 21.6,16 21,16 H20 V18 H21 C22.7,18 24,16.7 24,15 V9 H22 Z" />
</vector>""",

    "ic_split_legs_shoulders": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Broad Deltoid Armor (Cyber Lime) + Powerful Quad Pillars (White) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M7,11 L5,21 H9 L10.5,15 L12,21 H15 L13,11 H11 L10,14 L9,11 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M3,5 C3,3.5 4.5,2.5 6.5,2.5 H17.5 C19.5,2.5 21,3.5 21,5 L19,9 H15 L13.5,6 H10.5 L9,9 H5 Z" />
</vector>""",

    "ic_split_chest_back": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Wide Lat Wing Silhouette (White) + Antagonist Chest Shield (Cyber Lime) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 L5,6 L6,14 L12,20 L18,14 L19,6 Z M12,4.5 L17,8 L16.2,13.5 L12,17.5 L7.8,13.5 L7,8 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M9,7 H15 V12 C15,13.7 13.7,15 12,15 C10.3,15 9,13.7 9,12 Z" />
</vector>""",

    "ic_split_shoulders_arms": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Deltoid Crest (Cyber Lime) + Dual Arm Struts (White) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M5,10 V19 H8 V10 Z M16,10 V19 H19 V10 Z M9,12 H15 V14 H9 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M4,7 C4,5 5.5,3.5 8,3.5 H16 C18.5,3.5 20,5 20,7 L17.5,9.5 H6.5 Z" />
</vector>""",

    "ic_split_upper_body": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Torso Armor V-Taper (White) + Shoulders/Traps Collar (Cyber Lime) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M6,8 L8,19 H16 L18,8 Z M10,10 H14 V12 H10 Z M10.5,14 H13.5 V16 H10.5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M4,5 L12,2.5 L20,5 L18,8 H6 Z" />
</vector>""",

    "ic_split_lower_body": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Quads & Calves Stance (White) + Pelvic Core Band (Cyber Lime) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M7,9 L5,21 H8.5 L9.5,15 H10.5 L11.5,21 H15 L13,9 Z M12,11 L12.5,14 H11.5 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M6,4 H18 L16.5,8 H7.5 Z" />
</vector>""",

    "ic_split_full_body": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <!-- [AI-TASK:TASK-040] Athletic Hex Armor (White) + Kinetic Lightning Core (Cyber Lime) -->
    <path
        android:fillColor="#F9FAFB"
        android:pathData="M12,2 L20,6.5 V17.5 L12,22 L4,17.5 V6.5 Z M12,4.3 L6,7.8 V16.2 L12,19.7 L18,16.2 V7.8 Z" />
    <path
        android:fillColor="#22C55E"
        android:pathData="M12,7 L8,13 H12 L11,17 L16,11 H12 Z" />
</vector>"""
}

def main():
    written = 0
    for name, xml in ICONS.items():
        file_path = os.path.join(drawable_dir, f"{name}.xml")
        with open(file_path, "w", encoding="utf-8") as f:
            f.write(xml.strip() + "\n")
        written += 1
    print(f"Successfully generated {written} Tactical Duotone Glyphs (Cyber Lime + White) in {drawable_dir}")

if __name__ == "__main__":
    main()
