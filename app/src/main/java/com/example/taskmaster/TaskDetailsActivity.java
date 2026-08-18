package com.example.taskmaster;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * TaskDetailsActivity receives a task id through an Intent extra,
 * loads that task from SQLite, and allows the user to update or delete it.
 */
public class TaskDetailsActivity extends AppCompatActivity {

    private EditText etDetailTitle, etDetailDescription;
    private Spinner spinnerDetailCategory;
    private RadioGroup radioGroupDetailPriority;
    private Button btnUpdateTask, btnDeleteTask;

    private DatabaseHelper databaseHelper;
    private int taskId = -1;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        databaseHelper = new DatabaseHelper(this);

        etDetailTitle = findViewById(R.id.etDetailTitle);
        etDetailDescription = findViewById(R.id.etDetailDescription);
        spinnerDetailCategory = findViewById(R.id.spinnerDetailCategory);
        radioGroupDetailPriority = findViewById(R.id.radioGroupDetailPriority);
        btnUpdateTask = findViewById(R.id.btnUpdateTask);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);

        // Set up the category spinner (same source list as AddTaskActivity)
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.task_categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDetailCategory.setAdapter(adapter);

        // Receive the task id sent through the Intent from TaskListActivity
        taskId = getIntent().getIntExtra(TaskListActivity.EXTRA_TASK_ID, -1);

        if (taskId == -1) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadTaskDetails();

        btnUpdateTask.setOnClickListener(v -> updateTask());
        btnDeleteTask.setOnClickListener(v -> deleteTask());
    }

    private void loadTaskDetails() {
        currentTask = databaseHelper.getTaskById(taskId);

        if (currentTask == null) {
            Toast.makeText(this, "Task not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etDetailTitle.setText(currentTask.getTitle());
        etDetailDescription.setText(currentTask.getDescription());

        // Select the matching category in the spinner
        ArrayAdapter adapter = (ArrayAdapter) spinnerDetailCategory.getAdapter();
        int categoryPosition = adapter.getPosition(currentTask.getCategory());
        if (categoryPosition >= 0) {
            spinnerDetailCategory.setSelection(categoryPosition);
        }

        // Select the matching priority radio button
        switch (currentTask.getPriority()) {
            case "High":
                radioGroupDetailPriority.check(R.id.radioDetailHigh);
                break;
            case "Low":
                radioGroupDetailPriority.check(R.id.radioDetailLow);
                break;
            default:
                radioGroupDetailPriority.check(R.id.radioDetailMedium);
                break;
        }
    }

    private void updateTask() {
        String title = etDetailTitle.getText().toString().trim();
        String description = etDetailDescription.getText().toString().trim();
        String category = spinnerDetailCategory.getSelectedItem().toString();

        int selectedId = radioGroupDetailPriority.getCheckedRadioButtonId();
        String priority = "Medium";
        if (selectedId != -1) {
            RadioButton radioButton = findViewById(selectedId);
            priority = radioButton.getText().toString();
        }

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a task title", Toast.LENGTH_SHORT).show();
            return;
        }

        currentTask.setTitle(title);
        currentTask.setDescription(description);
        currentTask.setCategory(category);
        currentTask.setPriority(priority);

        int rowsAffected = databaseHelper.updateTask(currentTask);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error updating task", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteTask() {
        int rowsDeleted = databaseHelper.deleteTask(taskId);

        if (rowsDeleted > 0) {
            Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error deleting task", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
