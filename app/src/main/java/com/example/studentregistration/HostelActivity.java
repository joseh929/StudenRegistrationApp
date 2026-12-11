package com.example.studentregistration;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HostelActivity extends AppCompatActivity {

    private EditText etHostelStudentId;
    private Spinner spnHostelLocation, spnRoomType;
    private SwitchCompat switchSharable;
    private TextView tvShareStatus;
    private Button btnNextPayment;
    private StudentRecord studentRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hostel);

        // System insets handling for status bar & navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootScrollViewHostel), (v, insets) -> {
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int navBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, statusBarHeight, 0, navBarHeight);
            return insets;
        });

        // Retrieve existing accumulated record from LibraryActivity
        studentRecord = (StudentRecord) getIntent().getSerializableExtra("student_data");

        // Bind Views
        etHostelStudentId = findViewById(R.id.etHostelStudentId);
        spnHostelLocation = findViewById(R.id.spnHostelLocation);
        spnRoomType = findViewById(R.id.spnRoomType);
        switchSharable = findViewById(R.id.switchSharable);
        tvShareStatus = findViewById(R.id.tvShareStatus);
        btnNextPayment = findViewById(R.id.btnNextPayment);

        // Pre-fill Student ID from previous activities
        if (studentRecord != null && studentRecord.idNo != null) {
            etHostelStudentId.setText(studentRecord.idNo);
        }

        // Setup Spinners with high-contrast spinner_item layout
        ArrayAdapter<CharSequence> locationAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.hostel_locations_array,
                R.layout.spinner_item
        );
        locationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnHostelLocation.setAdapter(locationAdapter);

        ArrayAdapter<CharSequence> roomAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.room_types_array,
                R.layout.spinner_item
        );
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnRoomType.setAdapter(roomAdapter);

        // Listener for the Sharable switch text change
        switchSharable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvShareStatus.setText("Sharable (Shared room)");
                tvShareStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                tvShareStatus.setText("Non-sharable (Private)");
                tvShareStatus.setTextColor(getResources().getColor(R.color.hint_gray));
            }
        });

        // Navigation to Activity 4 (Payment)
        btnNextPayment.setOnClickListener(v -> validateAndProceed());
    }

    private void validateAndProceed() {
        String studentId = etHostelStudentId.getText().toString().trim();

        if (studentId.isEmpty()) {
            etHostelStudentId.setError("Student ID Number is required");
            etHostelStudentId.requestFocus();
            return;
        }

        if (spnHostelLocation.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a hostel location", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spnRoomType.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a room type", Toast.LENGTH_SHORT).show();
            return;
        }

        // Safeguard if object is null
        if (studentRecord == null) {
            studentRecord = new StudentRecord();
        }

        // Save Activity 3 data
        studentRecord.idNo = studentId;
        studentRecord.hostelLocation = spnHostelLocation.getSelectedItem().toString();
        studentRecord.roomType = spnRoomType.getSelectedItem().toString();
        studentRecord.isSharable = switchSharable.isChecked();

        // Pass full record to Activity 4 (PaymentActivity)
        Intent intent = new Intent(HostelActivity.this, PaymentActivity.class);
        intent.putExtra("student_data", studentRecord);
        startActivity(intent);
    }
}