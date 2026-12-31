package com.vitpune.studyplanner;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays study tasks sorted by due date with status badges and overdue highlighting.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onToggleDone(StudyTask task, boolean isDone);
        void onEditTask(StudyTask task);
        void onDeleteTask(StudyTask task);
    }

    private final List<StudyTask> items = new ArrayList<>();
    private final OnTaskActionListener listener;

    public TaskAdapter(OnTaskActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<StudyTask> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        StudyTask task = items.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvSubject.setText(task.getSubject());
        holder.tvTaskTitle.setText(task.getTask());
        holder.tvDueDate.setText("Due: " + task.getDueDate());
        holder.tvStatusBadge.setText(task.getStatusLabel());

        // Avoid firing listener while recycling views.
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.isDone());
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onToggleDone(task, isChecked));

        if (task.isDone()) {
            holder.tvTaskTitle.setPaintFlags(
                    holder.tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTaskTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
            applyStatusColors(ctx, holder, R.color.status_done, R.color.status_done_bg, R.color.card_stroke);
        } else if (task.isOverdue()) {
            holder.tvTaskTitle.setPaintFlags(
                    holder.tvTaskTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTaskTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
            applyStatusColors(ctx, holder, R.color.status_overdue, R.color.status_overdue_bg, R.color.status_overdue);
        } else if (task.isDueToday()) {
            holder.tvTaskTitle.setPaintFlags(
                    holder.tvTaskTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTaskTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
            applyStatusColors(ctx, holder, R.color.status_today, R.color.status_today_bg, R.color.card_stroke);
        } else {
            holder.tvTaskTitle.setPaintFlags(
                    holder.tvTaskTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTaskTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
            applyStatusColors(ctx, holder, R.color.status_pending, R.color.status_pending_bg, R.color.card_stroke);
        }

        holder.cardTask.setOnClickListener(v -> listener.onEditTask(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteTask(task));
    }

    private void applyStatusColors(
            Context ctx,
            TaskViewHolder holder,
            int accentColorRes,
            int badgeBgColorRes,
            int strokeColorRes
    ) {
        int accent = ContextCompat.getColor(ctx, accentColorRes);
        int badgeBg = ContextCompat.getColor(ctx, badgeBgColorRes);
        int stroke = ContextCompat.getColor(ctx, strokeColorRes);

        holder.viewAccentBar.setBackgroundColor(accent);
        holder.tvStatusBadge.setTextColor(accent);
        holder.cardTask.setStrokeColor(stroke);

        GradientDrawable pill = new GradientDrawable();
        pill.setShape(GradientDrawable.RECTANGLE);
        pill.setCornerRadius(100f);
        pill.setColor(badgeBg);
        holder.tvStatusBadge.setBackground(pill);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardTask;
        final View viewAccentBar;
        final CheckBox cbDone;
        final TextView tvSubject;
        final TextView tvTaskTitle;
        final TextView tvDueDate;
        final TextView tvStatusBadge;
        final ImageButton btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTask = itemView.findViewById(R.id.cardTask);
            viewAccentBar = itemView.findViewById(R.id.viewAccentBar);
            cbDone = itemView.findViewById(R.id.cbDone);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
