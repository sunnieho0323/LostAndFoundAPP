package com.example.lostandfoundapp;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import android.widget.ImageView;

public class CreateAdvertActivity extends AppCompatActivity {

    DatabaseHelper db;
    EditText editName, editPhone, editDescription, editDate, editLocation;
    RadioGroup radioGroupType;
    Spinner spinnerCategory;
    Button btnSave, btnUploadImage;
    TextView tvImagePath;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        db = new DatabaseHelper(this);

        // UI Component Initialization
        radioGroupType = findViewById(R.id.radioGroupType);
        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editDescription = findViewById(R.id.editDescription);
        editDate = findViewById(R.id.editDate);
        editLocation = findViewById(R.id.editLocation);
        btnSave = findViewById(R.id.btnSave);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvImagePath = findViewById(R.id.tvImagePath);

        // Populate the Spinner for Category Filtering subtask [cite: 21]
        String[] categories = {"Electronics", "Pets", "Wallets", "Documents", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // Triggers the chain of pickers when clicking the Date field [cite: 23]
        editDate.setOnClickListener(v -> showDateTimePicker());

        // Result launcher for image selection
        ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();

                        // Take persistable permission so other activities can see the image
                        getContentResolver().takePersistableUriPermission(selectedImageUri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        tvImagePath.setText("Image Selected Successfully");
                    }
                }
        );
        // Add this line inside onCreate, right after the imagePickerLauncher definition
        btnUploadImage.setOnClickListener(v -> {
            // ACTION_OPEN_DOCUMENT is better for long-term access
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        // Inside onCreate, after setContentView
        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // Enable the "Up" button in the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        btnSave.setOnClickListener(v -> saveAdvert());
    }

    private void saveAdvert() {
        int selectedId = radioGroupType.getCheckedRadioButtonId();
        if (selectedId == -1 || selectedImageUri == null) {
            Toast.makeText(this, "Type and Image are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton radioButton = findViewById(selectedId);
        String type = radioButton.getText().toString();
        String name = editName.getText().toString();
        String phone = editPhone.getText().toString();
        String desc = editDescription.getText().toString();
        String date = editDate.getText().toString();
        String location = editLocation.getText().toString();
        String category = spinnerCategory.getSelectedItem().toString();

        // Storing the image URI as a string for SQLite persistence
        if (db.insertItem(type, name, phone, desc, date, location, category, selectedImageUri.toString())) {
            Toast.makeText(this, "Success!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDateTimePicker() {
        final Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (v, y, m, d) -> {
            String date = d + "/" + (m + 1) + "/" + y;
            new TimePickerDialog(this, (v1, h, min) -> {
                editDate.setText(date + " " + String.format("%02d:%02d", h, min));
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }
}