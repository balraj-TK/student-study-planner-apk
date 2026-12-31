package com.vitpune.studyplanner;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Persists study tasks offline as tasks.json in app-private internal storage.
 * Uses the exact same JSON format as the Python Study Planner application.
 */
public class TaskStorage {
    private static final String TASKS_FILE = "tasks.json";

    public static void sortTasks(List<StudyTask> tasks) {
        tasks.sort(Comparator
                .comparing(StudyTask::getDueDate)
                .thenComparing(t -> t.getSubject().toLowerCase())
                .thenComparing(t -> t.getTask().toLowerCase()));
    }

    public static List<StudyTask> loadTasks(Context context) {
        List<StudyTask> tasks = new ArrayList<>();
        File file = new File(context.getFilesDir(), TASKS_FILE);
        if (!file.exists()) {
            return tasks;
        }

        String jsonContent;
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            jsonContent = bos.toString(StandardCharsets.UTF_8.name());
        } catch (IOException e) {
            return tasks;
        }

        try {
            JSONArray array = new JSONArray(jsonContent);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String subject = obj.optString("subject", "").trim();
                String taskDesc = obj.optString("task", "").trim();
                String dueDate = obj.optString("due_date", "").trim();
                boolean done = obj.optBoolean("done", false);
                if (!subject.isEmpty() && !taskDesc.isEmpty() && StudyTask.isValidDate(dueDate)) {
                    tasks.add(new StudyTask(subject, taskDesc, dueDate, done));
                }
            }
        } catch (JSONException e) {
            return new ArrayList<>();
        }

        sortTasks(tasks);
        return tasks;
    }

    public static boolean saveTasks(Context context, List<StudyTask> tasks) {
        sortTasks(tasks);
        JSONArray array = new JSONArray();
        try {
            for (StudyTask item : tasks) {
                JSONObject obj = new JSONObject();
                obj.put("subject", item.getSubject());
                obj.put("task", item.getTask());
                obj.put("due_date", item.getDueDate());
                obj.put("done", item.isDone());
                array.put(obj);
            }
        } catch (JSONException e) {
            return false;
        }

        File file = new File(context.getFilesDir(), TASKS_FILE);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(array.toString(2).getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException | JSONException e) {
            return false;
        }
    }
}
