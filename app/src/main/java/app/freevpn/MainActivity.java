package app.freevpn;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextDataPlan, editTextDailyUse;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textDownloadLimitDaysResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDataPlan = findViewById(R.id.editTextDataPlan);
        editTextDailyUse = findViewById(R.id.editTextDailyUse);
        btnCalculate = findViewById(R.id.btnCalculateDownloadLimitDays);
        btnCopy = findViewById(R.id.btnCopyDownloadLimitDays);
        btnShare = findViewById(R.id.btnShareDownloadLimitDays);
        btnReset = findViewById(R.id.btnResetDownloadLimitDays);
        resultCard = findViewById(R.id.resultCardDownloadLimitDays);
        textDownloadLimitDaysResult = findViewById(R.id.textDownloadLimitDaysResult);

        resultCard.setVisibility(View.VISIBLE);
        textDownloadLimitDaysResult.setText("Days remaining will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDownloadLimitDays();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDownloadLimitDays() {
        String planStr = editTextDataPlan.getText().toString().trim();
        String dailyStr = editTextDailyUse.getText().toString().trim();

        if (planStr.isEmpty() || dailyStr.isEmpty()) {
            Toast.makeText(this, "Enter data plan and daily use.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double plan = Double.parseDouble(planStr);
            double daily = Double.parseDouble(dailyStr);

            if (plan < 0 || daily <= 0) {
                resultText = "Plan must be ≥ 0 and daily use > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double days = plan / daily;
                resultText = "Days Remaining: " + String.format("%.2f", days);
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textDownloadLimitDaysResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textDownloadLimitDaysResult.setText("Days remaining will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DownloadLimitDays Result", resultText);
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
        editTextDataPlan.setText("");
        editTextDailyUse.setText("");
        resultText = "";
        textDownloadLimitDaysResult.setText("Days remaining will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}