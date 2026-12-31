# Student Study Planner — Android APK

A fully offline native Android app built for **Student Study Planner** (Buck · CS-AI, First Year · VIT Pune), designed to compile directly into an installable `.apk` using **GitHub Actions** — no Android Studio, Java, or SDK needed on your laptop.

## App Features

- **Add & Edit Tasks:** Enter Subject, Task description, and pick a Due date with a native calendar picker (with input validation).
- **Sorted Task List:** Automatically sorted chronologically by due date (`YYYY-MM-DD`).
- **Overdue Highlighting:** Color-coded left accent bar and status pill (`OVERDUE`, `DUE TODAY`, `days left`, `Completed`).
- **Mark Done & Delete:** One-tap checkbox to complete/undo, tap card to edit, trash button with confirmation dialog to delete.
- **Progress Dashboard:** Live percentage, progress bar, and Total / Pending / Done / Overdue counts.
- **Filters:** Switch between `All`, `Pending`, `Overdue`, and `Done`.
- **Offline JSON Storage:** Persists tasks privately on the phone in `tasks.json` using the exact same schema as the Python app:
  ```json
  [
    {
      "subject": "Mathematics",
      "task": "Complete Unit 3 assignment",
      "due_date": "2027-01-10",
      "done": false
    }
  ]
  ```

## How to Build & Download the APK (No Laptop Setup Required)

1. **Create a new repository on GitHub** (public or private, e.g., `student-study-planner-apk`). Do not check "Add a README".
2. **Upload this folder's files** to that repository (either via `git push` or directly from the GitHub website — make sure `.github/workflows/build-apk.yml` is included!).
   ```powershell
   cd C:\Users\ADMIN\.gemini\antigravity\scratch\student_study_planner_android
   git init -b main
   git add .
   git commit -m "Initial Student Study Planner Android app"
   git remote add origin https://github.com/<YOUR-USERNAME>/student-study-planner-apk.git
   git push -u origin main
   ```
3. **Download the APK from GitHub Actions:**
   - Open your repository on GitHub and click the **Actions** tab.
   - Wait for **Build Android APK** to turn green (~2–3 minutes).
   - Click the workflow run → scroll to **Artifacts** → download **StudentStudyPlanner-APK**.
   - Unzip it to get **`StudentStudyPlanner.apk`**, transfer it to your Android phone (Android 8.0+), and tap to install (enable *Install unknown apps* if prompted).

You can also trigger a build manually anytime via **Actions → Build Android APK → Run workflow**.
