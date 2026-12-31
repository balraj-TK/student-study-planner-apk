package com.vitpune.studyplanner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Model representing a single study task.
 * Mirrors the Python synopsis schema: subject, task, due_date (YYYY-MM-DD), done.
 */
public class StudyTask {
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private String subject;
    private String task;
    private String dueDate; // YYYY-MM-DD
    private boolean done;

    public StudyTask(String subject, String task, String dueDate, boolean done) {
        this.subject = subject;
        this.task = task;
        this.dueDate = dueDate;
        this.done = done;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return false;
        }
        try {
            LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public long getDaysLeft() {
        return getDaysLeft(LocalDate.now());
    }

    public long getDaysLeft(LocalDate today) {
        LocalDate parsed = LocalDate.parse(dueDate, DATE_FORMATTER);
        return ChronoUnit.DAYS.between(today, parsed);
    }

    public boolean isOverdue() {
        return !done && isValidDate(dueDate) && getDaysLeft() < 0;
    }

    public boolean isDueToday() {
        return !done && isValidDate(dueDate) && getDaysLeft() == 0;
    }

    public String getStatusLabel() {
        if (done) {
            return "Completed";
        }
        if (!isValidDate(dueDate)) {
            return "Pending";
        }
        long daysLeft = getDaysLeft();
        if (daysLeft < 0) {
            long overdueDays = Math.abs(daysLeft);
            return "OVERDUE \u00B7 " + overdueDays + (overdueDays == 1 ? " day ago" : " days ago");
        }
        if (daysLeft == 0) {
            return "DUE TODAY";
        }
        if (daysLeft == 1) {
            return "1 day left";
        }
        return daysLeft + " days left";
    }
}
