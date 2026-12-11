package com.example.studentregistration;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class LibraryActivity extends AppCompatActivity {

    private EditText etLibraryStudentId, etBookIsbn, etBookTitle, etBookAuthor;
    private EditText etDateBorrowed, etDateReturn;
    private Button btnNextHostel;
    private StudentRecord studentRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_library);

        // Status bar inset padding to avoid camera notch collisions
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootScrollViewLibrary), (v, insets) -> {
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int navBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, statusBarHeight, 0, navBarHeight);
            return insets;
        });

        // Retrieve existing student details from MainActivity
        studentRecord = (StudentRecord) getIntent().getSerializableExtra("student_data");

        // Bind View references
        etLibraryStudentId = findViewById(R.id.etLibraryStudentId);
        etBookIsbn = findViewById(R.id.etBookIsbn);
        etBookTitle = findViewById(R.id.etBookTitle);
        etBookAuthor = findViewById(R.id.etBookAuthor);
        etDateBorrowed = findViewById(R.id.etDateBorrowed);
        etDateReturn = findViewById(R.id.etDateReturn);
        btnNextHostel = findViewById(R.id.btnNextHostel);

        // Pre-fill the Student ID if available from Activity 1
        if (studentRecord != null && studentRecord.idNo != null) {
            etLibraryStudentId.setText(studentRecord.idNo);
        }

        // Setup DatePicker dialogs
        etDateBorrowed.setOnClickListener(v -> showDatePicker(etDateBorrowed));
        etDateReturn.setOnClickListener(v -> showDatePicker(etDateReturn));

        // Submit and move to Activity 3 (Hostel Booking)
        btnNextHostel.setOnClickListener(v -> validateAndProceed());
    }

    private void showDatePicker(EditText targetField) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                LibraryActivity.this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Month is 0-indexed in Calendar
                    String formattedDate = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            selectedYear,
                            (selectedMonth + 1),
                            selectedDay
                    );
                    targetField.setText(formattedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void validateAndProceed() {
        String studentId = etLibraryStudentId.getText().toString().trim();
        String isbn = etBookIsbn.getText().toString().trim();
        String title = etBookTitle.getText().toString().trim();
        String author = etBookAuthor.getText().toString().trim();
        String borrowedDate = etDateBorrowed.getText().toString().trim();
        String returnDate = etDateReturn.getText().toString().trim();

        if (studentId.isEmpty()) {
            etLibraryStudentId.setError("Student ID Number is required");
            etLibraryStudentId.requestFocus();
            return;
        }

        if (isbn.isEmpty()) {
            etBookIsbn.setError("Book ISBN is required");
            etBookIsbn.requestFocus();
            return;
        }

        if (title.isEmpty()) {
            etBookTitle.setError("Book Title is required");
            etBookTitle.requestFocus();
            return;
        }

        if (author.isEmpty()) {
            etBookAuthor.setError("Book Author is required");
            etBookAuthor.requestFocus();
            return;
        }

        if (borrowedDate.isEmpty()) {
            Toast.makeText(this, "Please select the date borrowed", Toast.LENGTH_SHORT).show();
            return;
        }

        if (returnDate.isEmpty()) {
            Toast.makeText(this, "Please select the return date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Safeguard if record was null
        if (studentRecord == null) {
            studentRecord = new StudentRecord();
        }

        // Attach Library fields to data record
        studentRecord.idNo = studentId;
        studentRecord.isbn = isbn;
        studentRecord.bookTitle = title;
        studentRecord.author = author;
        studentRecord.dateBorrowed = borrowedDate;
        studentRecord.dateReturn = returnDate;

        // Pass to Activity 3 (HostelActivity)
        Intent intent = new Intent(LibraryActivity.this, HostelActivity.class);
        intent.putExtra("student_data", studentRecord);
        startActivity(intent);
    }
}