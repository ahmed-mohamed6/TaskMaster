package com.example.taskmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * TaskListActivity shows every task stored in SQLite inside a RecyclerView.
 * Data is read from the database using a Cursor (inside DatabaseHelper.getAllTasks()).
 *
 * Each row supports:
 *  - Popup Menu (three-dot button) -> Edit / Delete
 *  - Context Menu (long press)     -> View Details / Delete
 */
public class TaskListActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private RecyclerView recyclerViewTasks;
    private TextView tvEmptyList;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        databaseHelper = new DatabaseHelper(this);

        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        tvEmptyList = findViewById(R.id.tvEmptyList);

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));

        // Register this RecyclerView so long-pressing an item shows the context menu
        registerForContextMenu(recyclerViewTasks);

        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list every time we come back to this screen
        // (e.g. after adding, editing or deleting a task).
        loadTasks();
    }

    private void loadTasks() {
        taskList = databaseHelper.getAllTasks();

        if (taskList.isEmpty()) {
            tvEmptyList.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            tvEmptyList.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }

        taskAdapter = new TaskAdapter(this, taskList, this);
        recyclerViewTasks.setAdapter(taskAdapter);
    }

    // ---------- TaskAdapter.OnTaskActionListener callbacks ----------

    @Override
    public void onEditTask(Task task) {
        // Popup menu "Edit" -> open TaskDetailsActivity, passing the task id via Intent
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra(EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteTask(Task task) {
        databaseHelper.deleteTask(task.getId());
        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
        loadTasks();
    }

    @Override
    public void onTaskClicked(Task task) {
        // Normal tap on a row -> open details screen
        Intent intent = new Intent(this, TaskDetailsActivity.class);
        intent.putExtra(EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    // ---------- Context Menu (long press) ----------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        Task task = taskAdapter.getLongPressedTask();
        if (task == null) {
            return super.onContextItemSelected(item);
        }

        int id = item.getItemId();
        if (id == R.id.context_view_details) {
            Intent intent = new Intent(this, TaskDetailsActivity.class);
            intent.putExtra(EXTRA_TASK_ID, task.getId());
            startActivity(intent);
            return true;

        } else if (id == R.id.context_delete) {
            databaseHelper.deleteTask(task.getId());
            Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
            loadTasks();
            return true;
        }

        return super.onContextItemSelected(item);
    }
}
