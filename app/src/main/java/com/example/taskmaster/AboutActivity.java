package com.example.taskmaster;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * AboutActivity simply displays static information about the application
 * and the team that built it. Edit activity_about.xml to change the
 * team member names shown on screen.
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
    }
}
