package com.ultraprobvsf4421.triptimecalcx;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDistance, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDistance = findViewById(R.id.editTextDistance);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Travel time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateTime() {
        String distanceStr = editTextDistance.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (distanceStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter distance and speed.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double distance = Double.parseDouble(distanceStr);
            double speed = Double.parseDouble(speedStr);

            if (distance < 0 || speed <= 0) {
                resultText = "Distance must be ≥ 0, speed > 0.";
            } else {
                double timeHrs = distance / speed;
                int hours = (int) timeHrs;
                int minutes = (int) Math.round((timeHrs - hours) * 60);

                if (hours == 0 && minutes == 0) {
                    resultText = "Travel time: less than a minute.";
                } else if (hours == 0) {
                    resultText = String.format(Locale.US, "Travel time: %d min%s", minutes, (minutes == 1 ? "" : "s"));
                } else if (minutes == 0) {
                    resultText = String.format(Locale.US, "Travel time: %d hour%s", hours, (hours == 1 ? "" : "s"));
                } else {
                    resultText = String.format(Locale.US, "Travel time: %d hour%s %d min%s",
                            hours, (hours == 1 ? "" : "s"), minutes, (minutes == 1 ? "" : "s"));
                }
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Input valid numbers only.", Toast.LENGTH_SHORT).show();
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TripTimeCalcX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDistance.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textResult.setText("Travel time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}