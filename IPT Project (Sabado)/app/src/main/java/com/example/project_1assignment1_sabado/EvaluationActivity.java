package com.example.project_1assignment1_sabado;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class EvaluationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_evaluation);
        Button homeButton = findViewById(R.id.homeButton);
        homeButton.setOnClickListener(view -> finish());
    }
}
