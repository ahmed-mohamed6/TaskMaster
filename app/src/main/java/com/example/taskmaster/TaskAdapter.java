package com.example.taskmaster;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter that binds a List<Task> to the RecyclerView shown in TaskListActivity.
 * Each row also supports:
 *  - a Popup Menu (three-dot button) with Edit / Delete
 *  - a Context Menu triggered by a long press (registered via registerForContextMenu in the Activity)
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onEditTask(Task task);
        void onDeleteTask(Task task);
        void onTaskClicked(Task task);
    }

    private final Context context;
    private final List<Task> taskList;
    private final OnTaskActionListener listener;

    // Keeps track of which task was long-pressed so the Activity's context menu callback
    // knows which task to act on.
    private Task longPressedTask;

    public TaskAdapter(Context context, List<Task> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    public Task getLongPressedTask() {
        return longPressedTask;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvItemTitle.setText(task.getTitle());
        holder.tvItemCategory.setText(task.getCategory());

        // Change the colored strip on the left based on priority
        int color;
        switch (task.getPriority()) {
            case "High":
                color = ContextCompat.getColor(context, R.color.priority_high);
                break;
            case "Low":
                color = ContextCompat.getColor(context, R.color.priority_low);
                break;
            default:
                color = ContextCompat.getColor(context, R.color.priority_medium);
                break;
        }
        holder.viewPriorityIndicator.setBackgroundColor(color);

        // Normal click -> open TaskDetailsActivity
        holder.itemView.setOnClickListener(v -> listener.onTaskClicked(task));

        // Long click -> remember which task, then let the system show the registered context menu
        holder.itemView.setOnLongClickListener(v -> {
            longPressedTask = task;
            return false; // returning false allows the context menu to still be shown
        });

        // Popup menu (three-dot icon) -> Edit / Delete
        holder.btnPopupMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(context, holder.btnPopupMenu);
            popupMenu.getMenuInflater().inflate(R.menu.popup_menu, popupMenu.getMenu());

            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.popup_edit) {
                    listener.onEditTask(task);
                    return true;
                } else if (itemId == R.id.popup_delete) {
                    listener.onDeleteTask(task);
                    return true;
                }
                return false;
            });

            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemTitle;
        TextView tvItemCategory;
        View viewPriorityIndicator;
        View btnPopupMenu;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            viewPriorityIndicator = itemView.findViewById(R.id.viewPriorityIndicator);
            btnPopupMenu = itemView.findViewById(R.id.btnPopupMenu);
        }
    }
}
