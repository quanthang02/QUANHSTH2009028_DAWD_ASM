package com.example.feedbackapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etEmail, etFeedback;
    private Spinner spinnerCategory;
    private CheckBox cbEmailResponse;
    private Button btnSendFeedback;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize views
        initViews();

        // Setup spinner
        setupSpinner();

        // Setup button click listener
        btnSendFeedback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFeedback();
            }
        });
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etFeedback = findViewById(R.id.etFeedback);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        cbEmailResponse = findViewById(R.id.cbEmailResponse);
        btnSendFeedback = findViewById(R.id.btnSendFeedback);
    }

    private void setupSpinner() {
        String[] categories = {"Select Category", "Gripe", "Suggestion", "Bug Report", "Compliment", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void saveFeedback() {
        // Get input values
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String feedback = etFeedback.getText().toString().trim();
        boolean wantsEmailResponse = cbEmailResponse.isChecked();

        // Validation
        if (!validateInputs(name, email, category, feedback)) {
            return;
        }

        // Insert into database
        boolean isInserted = databaseHelper.insertFeedback(name, email, category, feedback, wantsEmailResponse);

        if (isInserted) {
            // Get record count
            int recordCount = databaseHelper.getRecordCount();

            // Show success dialog with record count
            showSuccessDialog(recordCount);

            // Clear form
            clearForm();
        } else {
            Toast.makeText(this, "Error saving feedback!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String name, String email, String category, String feedback) {
        boolean isValid = true;

        // Validate Name
        if (name.isEmpty()) {
            etName.setError("Name is required!");
            etName.requestFocus();
            isValid = false;
        }

        // Validate Email
        if (email.isEmpty()) {
            etEmail.setError("Email is required!");
            if (isValid) {
                etEmail.requestFocus();
            }
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email!");
            if (isValid) {
                etEmail.requestFocus();
            }
            isValid = false;
        }

        // Validate Category
        if (category.equals("Select Category")) {
            Toast.makeText(this, "Please select a category!", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // Validate Feedback
        if (feedback.isEmpty()) {
            etFeedback.setError("Feedback is required!");
            if (isValid) {
                etFeedback.requestFocus();
            }
            isValid = false;
        }

        return isValid;
    }

    private void showSuccessDialog(int recordCount) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Success");
        builder.setMessage("Feedback saved successfully!\n\nTotal records in database: " + recordCount);
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void clearForm() {
        etName.setText("");
        etEmail.setText("");
        etFeedback.setText("");
        spinnerCategory.setSelection(0);
        cbEmailResponse.setChecked(false);
    }
}
