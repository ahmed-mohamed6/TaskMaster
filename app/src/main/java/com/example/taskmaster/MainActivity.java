package com.example.taskmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity is the home screen of the app.
 * It lets the user navigate to AddTaskActivity, TaskListActivity and AboutActivity,
 * either using the buttons on screen or the Options Menu (with a Settings submenu).
 */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        Button btnAddTask = findViewById(R.id.btnAddTask);
        Button btnViewTasks = findViewById(R.id.btnViewTasks);
        Button btnAbout = findViewById(R.id.btnAbout);

        btnAddTask.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddTaskActivity.class)));

        btnViewTasks.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TaskListActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    // ---------- Options Menu (with Settings submenu) ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_add_task) {
            startActivity(new Intent(this, AddTaskActivity.class));
            return true;

        } else if (id == R.id.menu_view_tasks) {
            startActivity(new Intent(this, TaskListActivity.class));
            return true;

        } else if (id == R.id.menu_about || id == R.id.menu_about_sub) {
            // Both the top-level "About" item and the "About" item inside the
            // Settings submenu open the same screen.
            startActivity(new Intent(this, AboutActivity.class));
            return true;

        } else if (id == R.id.menu_clear_tasks) {
            // Submenu item: clears every task from the database.
            databaseHelper.clearAllTasks();
            Toast.makeText(this, "All tasks cleared", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
