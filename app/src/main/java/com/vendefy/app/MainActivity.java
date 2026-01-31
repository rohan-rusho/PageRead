package com.vendefy.app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPagesRead, editTextTotalPages;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPageReadResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPagesRead = findViewById(R.id.editTextPagesRead);
        editTextTotalPages = findViewById(R.id.editTextTotalPages);
        btnCalculate = findViewById(R.id.btnCalculatePageRead);
        btnCopy = findViewById(R.id.btnCopyPageRead);
        btnShare = findViewById(R.id.btnSharePageRead);
        btnReset = findViewById(R.id.btnResetPageRead);
        resultCard = findViewById(R.id.resultCardPageRead);
        textPageReadResult = findViewById(R.id.textPageReadResult);

        resultCard.setVisibility(View.VISIBLE);
        textPageReadResult.setText("Completion % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePageRead();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculatePageRead() {
        String readStr = editTextPagesRead.getText().toString().trim();
        String totalStr = editTextTotalPages.getText().toString().trim();

        if (readStr.isEmpty() || totalStr.isEmpty()) {
            Toast.makeText(this, "Enter pages read and total pages.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double pagesRead = Double.parseDouble(readStr);
            double totalPages = Double.parseDouble(totalStr);

            if (pagesRead < 0 || totalPages <= 0) {
                resultText = "Pages read must be non-negative, total pages must be positive.";
            } else if (pagesRead > totalPages) {
                resultText = "Pages read exceeds total pages!";
            } else {
                double percent = (pagesRead / totalPages) * 100.0;
                resultText = "Completion: " + String.format("%.2f", percent) + "%" +
                        "\nRead: " + String.format("%.2f", pagesRead) +
                        "\nTotal: " + String.format("%.2f", totalPages);
            }
            textPageReadResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PageRead Result", resultText);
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
        editTextPagesRead.setText("");
        editTextTotalPages.setText("");
        resultText = "";
        textPageReadResult.setText("Completion % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}