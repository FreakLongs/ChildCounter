package com.example.childcounter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private CounterView counterView;
    private TextView numberDisplay;
    private Button resetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        counterView = findViewById(R.id.counterView);
        numberDisplay = findViewById(R.id.numberDisplay);
        resetButton = findViewById(R.id.resetButton);

        // 设置归零按钮点击事件
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                counterView.reset();
                updateNumberDisplay();
            }
        });

        // 监听计数器变化
        counterView.setOnCounterChangeListener(new CounterView.OnCounterChangeListener() {
            @Override
            public void onCounterChange(int value) {
                updateNumberDisplay();
            }
        });

        updateNumberDisplay();
    }

    private void updateNumberDisplay() {
        numberDisplay.setText(String.valueOf(counterView.getValue()));
    }
}