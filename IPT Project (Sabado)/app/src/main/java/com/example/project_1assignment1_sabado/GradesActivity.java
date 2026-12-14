package com.example.project_1assignment1_sabado;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class GradesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grades);
        Button homeButton = findViewById(R.id.superButton);
        homeButton.setOnClickListener(view -> finish());
    }
}
