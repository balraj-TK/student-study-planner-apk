package com.vitpune.studyplanner;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Main screen for Student Study Planner.
 * Displays progress, filters, sorted task cards, and add/edit/delete dialogs.
 */
public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private enum FilterMode {
        ALL, PENDING, OVERDUE, DONE
    }

    private List<StudyTask> allTasks = new ArrayList<>();
    private FilterMode currentFilter = FilterMode.ALL;

    private TaskAdapter adapter;
    private View rootView;
    private TextView tvProgressPercent;
    private ProgressBar progressBar;
    private TextView tvProgressSubtitle;
    private TextView tvTotalCount;
    private TextView tvPendingCount;
    private TextView tvDoneCount;
    private TextView tvOverdueCount;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rootView = findViewById(android.R.id.content);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_about) {
                showAboutDialog();
                return true;
            }
            return false;
        });

        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        progressBar = findViewById(R.id.progressBar);
        tvProgressSubtitle = findViewById(R.id.tvProgressSubtitle);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvDoneCount = findViewById(R.id.tvDoneCount);
        tvOverdueCount = findViewById(R.id.tvOverdueCount);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        RecyclerView recyclerTasks = findViewById(R.id.recyclerTasks);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this);
        recyclerTasks.setAdapter(adapter);

        ChipGroup chipGroupFilter = findViewById(R.id.chipGroupFilter);
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipPending) {
                currentFilter = FilterMode.PENDING;
            } else if (id == R.id.chipOverdue) {
                currentFilter = FilterMode.OVERDUE;
            } else if (id == R.id.chipDone) {
                currentFilter = FilterMode.DONE;
            } else {
                currentFilter = FilterMode.ALL;
            }
            refreshUI();
        });

        ExtendedFloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v -> showTaskDialog(null));

        allTasks = TaskStorage.loadTasks(this);
        refreshUI();
    }

    private void refreshUI() {
        TaskStorage.sortTasks(allTasks);

        int total = allTasks.size();
        int done = 0;
        int overdue = 0;
        List<StudyTask> visibleTasks = new ArrayList<>();

        for (StudyTask task : allTasks) {
            if (task.isDone()) {
                done++;
            } else if (task.isOverdue()) {
                overdue++;
            }

            if (matchesFilter(task)) {
                visibleTasks.add(task);
            }
        }

        int pending = total - done;
        int percent = total > 0 ? Math.round((done * 100f) / total) : 0;

        tvProgressPercent.setText(percent + "%");
        progressBar.setProgress(percent);
        tvTotalCount.setText(String.valueOf(total));
        tvPendingCount.setText(String.valueOf(pending));
        tvDoneCount.setText(String.valueOf(done));
        tvOverdueCount.setText(String.valueOf(overdue));

        if (total == 0) {
            tvProgressSubtitle.setText("Add a task to start tracking your progress.");
        } else if (done == total) {
            tvProgressSubtitle.setText("Great job! All study tasks are complete.");
        } else if (overdue > 0) {
            tvProgressSubtitle.setText(
                    overdue + (overdue == 1 ? " task is overdue!" : " tasks are overdue!"));
        } else {
            tvProgressSubtitle.setText(
                    pending + (pending == 1 ? " task remaining." : " tasks remaining."));
        }

        adapter.submitList(visibleTasks);

        if (visibleTasks.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText(total == 0 ? R.string.empty_all : R.string.empty_filter);
        } else {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private boolean matchesFilter(StudyTask task) {
        switch (currentFilter) {
            case PENDING:
                return !task.isDone();
            case OVERDUE:
                return task.isOverdue();
            case DONE:
                return task.isDone();
            case ALL:
            default:
                return true;
        }
    }

    private void showTaskDialog(StudyTask existingTask) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null);
        TextInputLayout tilSubject = dialogView.findViewById(R.id.tilSubject);
        TextInputLayout tilTask = dialogView.findViewById(R.id.tilTask);
        TextInputLayout tilDueDate = dialogView.findViewById(R.id.tilDueDate);

        TextInputEditText etSubject = dialogView.findViewById(R.id.etSubject);
        TextInputEditText etTask = dialogView.findViewById(R.id.etTask);
        TextInputEditText etDueDate = dialogView.findViewById(R.id.etDueDate);

        boolean isEdit = existingTask != null;
        if (isEdit) {
            etSubject.setText(existingTask.getSubject());
            etTask.setText(existingTask.getTask());
            etDueDate.setText(existingTask.getDueDate());
        } else {
            etDueDate.setText(LocalDate.now().plusDays(1).format(StudyTask.DATE_FORMATTER));
        }

        View.OnClickListener openDatePicker = v -> {
            LocalDate initial = LocalDate.now();
            String currentText = textOf(etDueDate);
            if (StudyTask.isValidDate(currentText)) {
                initial = LocalDate.parse(currentText, StudyTask.DATE_FORMATTER);
            }
            DatePickerDialog picker = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        LocalDate selected = LocalDate.of(year, month + 1, dayOfMonth);
                        etDueDate.setText(selected.format(StudyTask.DATE_FORMATTER));
                        tilDueDate.setError(null);
                    },
                    initial.getYear(),
                    initial.getMonthValue() - 1,
                    initial.getDayOfMonth()
            );
            picker.show();
        };

        etDueDate.setOnClickListener(openDatePicker);
        tilDueDate.setEndIconOnClickListener(openDatePicker);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? R.string.edit_task : R.string.add_task)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String subject = textOf(etSubject);
                    String taskDesc = textOf(etTask);
                    String dueDate = textOf(etDueDate);

                    boolean valid = true;
                    if (subject.isEmpty()) {
                        tilSubject.setError("Subject cannot be empty");
                        valid = false;
                    } else {
                        tilSubject.setError(null);
                    }

                    if (taskDesc.isEmpty()) {
                        tilTask.setError("Task description cannot be empty");
                        valid = false;
                    } else {
                        tilTask.setError(null);
                    }

                    if (!StudyTask.isValidDate(dueDate)) {
                        tilDueDate.setError("Please pick a valid date");
                        valid = false;
                    } else {
                        tilDueDate.setError(null);
                    }

                    if (!valid) {
                        return;
                    }

                    if (isEdit) {
                        existingTask.setSubject(subject);
                        existingTask.setTask(taskDesc);
                        existingTask.setDueDate(dueDate);
                    } else {
                        allTasks.add(new StudyTask(subject, taskDesc, dueDate, false));
                    }

                    TaskStorage.saveTasks(this, allTasks);
                    refreshUI();
                    dialog.dismiss();
                    Snackbar.make(rootView, isEdit ? "Task updated" : "Task added",
                            Snackbar.LENGTH_SHORT).show();
                }));

        dialog.show();
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onToggleDone(StudyTask task, boolean isDone) {
        task.setDone(isDone);
        TaskStorage.saveTasks(this, allTasks);
        refreshUI();
    }

    @Override
    public void onEditTask(StudyTask task) {
        showTaskDialog(task);
    }

    @Override
    public void onDeleteTask(StudyTask task) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Task?")
                .setMessage("Remove '" + task.getTask() + "' (" + task.getSubject() + ")?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    allTasks.remove(task);
                    TaskStorage.saveTasks(this, allTasks);
                    refreshUI();
                    Snackbar.make(rootView, "Task deleted", Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }
}
