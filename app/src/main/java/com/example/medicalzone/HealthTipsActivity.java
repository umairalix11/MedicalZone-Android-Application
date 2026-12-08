package com.example.medicalzone;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HealthTipsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_tips);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewHealthTips);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<HealthTip> tips = new ArrayList<>();
        tips.add(new HealthTip("Staying Hydrated", "Drinking adequate water prevents fatigue, kidney stones, and heat stroke. Aim for at least 8 glasses daily.", "General Wellness"));
        tips.add(new HealthTip("Heart-Healthy Diet", "Incorporate leafy greens, omega-3 fatty acids, whole grains, and reduce sodium intake to maintain cardiovascular health.", "Cardiology"));
        tips.add(new HealthTip("Importance of Quality Sleep", "Getting 7-8 hours of sleep boosts immune function, cognitive performance, and metabolic health.", "Lifestyle"));
        tips.add(new HealthTip("Managing Diabetes", "Monitor carbohydrate intake, consume fiber-rich foods, and engage in regular physical activity to regulate blood sugar.", "Endocrinology"));
        tips.add(new HealthTip("Stress Reduction", "Practice mindfulness meditation, deep breathing exercises, and maintain work-life balance to reduce chronic stress.", "Mental Health"));
        tips.add(new HealthTip("Immunity Boosters", "Wash hands frequently, eat citrus fruits rich in Vitamin C, and maintain a balanced diet to prevent infections.", "Immunity"));

        HealthTipAdapter adapter = new HealthTipAdapter(this, tips);
        recyclerView.setAdapter(adapter);
    }
}
