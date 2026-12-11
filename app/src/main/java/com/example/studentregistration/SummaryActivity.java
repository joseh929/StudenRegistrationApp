package com.example.studentregistration;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SummaryActivity extends AppCompatActivity {

    private EditText etSearchId;
    private Button btnSearch, btnPrintIndividual, btnLoadAll, btnPrintAll, btnRegisterNew;
    private TextView tvIndividualSummary, tvAllStudentsSummary;

    private StudentRecord currentStudent;
    private final List<StudentRecord> allStudentsList = new ArrayList<>();
    private DatabaseReference dbRef;
    private WebView printWebView; // Maintained reference so print jobs are not garbage-collected

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        // Status bar inset padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootScrollViewSummary), (v, insets) -> {
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int navBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(0, statusBarHeight, 0, navBarHeight);
            return insets;
        });

        dbRef = FirebaseDatabase.getInstance().getReference("RegisteredStudents");

        // Bind Views
        etSearchId = findViewById(R.id.etSearchId);
        btnSearch = findViewById(R.id.btnSearch);
        tvIndividualSummary = findViewById(R.id.tvIndividualSummary);
        btnPrintIndividual = findViewById(R.id.btnPrintIndividual);
        tvAllStudentsSummary = findViewById(R.id.tvAllStudentsSummary);
        btnLoadAll = findViewById(R.id.btnLoadAll);
        btnPrintAll = findViewById(R.id.btnPrintAll);
        btnRegisterNew = findViewById(R.id.btnRegisterNew);

        // Receive current registered student from PaymentActivity
        currentStudent = (StudentRecord) getIntent().getSerializableExtra("student_data");
        if (currentStudent != null) {
            displayIndividualStudent(currentStudent);
            if (currentStudent.idNo != null) {
                etSearchId.setText(currentStudent.idNo);
            }
        } else {
            String passedId = getIntent().getStringExtra("student_id");
            if (passedId != null) {
                fetchStudentById(passedId);
            }
        }

        // Search/Fetch button
        btnSearch.setOnClickListener(v -> {
            String idQuery = etSearchId.getText().toString().trim();
            if (idQuery.isEmpty()) {
                etSearchId.setError("Enter ID Number");
                return;
            }
            fetchStudentById(idQuery);
        });

        // Load all students from Firebase (or offline SQLite cache)
        btnLoadAll.setOnClickListener(v -> loadAllStudentsFromDatabase());

        // Printing single student summary
        btnPrintIndividual.setOnClickListener(v -> {
            if (currentStudent == null) {
                Toast.makeText(this, "No individual student selected to print!", Toast.LENGTH_SHORT).show();
                return;
            }
            printIndividualSummary(currentStudent);
        });

        // Printing list of all students
        btnPrintAll.setOnClickListener(v -> {
            if (allStudentsList.isEmpty()) {
                Toast.makeText(this, "Please click 'Load All' first to fetch records", Toast.LENGTH_SHORT).show();
                return;
            }
            printAllStudentsSummary(allStudentsList);
        });

        // Register new student (Return to Activity 1)
        btnRegisterNew.setOnClickListener(v -> {
            Intent intent = new Intent(SummaryActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void displayIndividualStudent(StudentRecord s) {
        String details = "Full Name: " + s.fullName + "\n"
                + "ID Number: " + s.idNo + "\n"
                + "Reg Number: " + s.regNo + "\n"
                + "Gender: " + s.gender + "\n"
                + "Department: " + s.department + "\n"
                + "Course: " + s.course + "\n\n"
                + "Library Material: " + s.bookTitle + " (ISBN: " + s.isbn + ")\n"
                + "Author: " + s.author + "\n"
                + "Dates: " + s.dateBorrowed + " to " + s.dateReturn + "\n\n"
                + "Hostel Location: " + s.hostelLocation + "\n"
                + "Room Type: " + s.roomType + " (Sharable: " + (s.isSharable ? "Yes" : "No") + ")\n\n"
                + "Payment Status: " + (s.isPaymentConfirmed ? "CONFIRMED" : "PENDING") + "\n"
                + "M-Pesa Receipt: " + (s.mpesaReceipt != null ? s.mpesaReceipt : "N/A") + "\n"
                + "Amount Paid: KES " + (s.amountPaid != null ? s.amountPaid : "0");

        tvIndividualSummary.setText(details);
    }

    private void fetchStudentById(String idNo) {
        dbRef.child(idNo).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    currentStudent = snapshot.getValue(StudentRecord.class);
                    if (currentStudent != null) {
                        displayIndividualStudent(currentStudent);
                        Toast.makeText(SummaryActivity.this, "Student loaded", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SummaryActivity.this, "No record found for ID: " + idNo, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SummaryActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAllStudentsFromDatabase() {
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allStudentsList.clear();
                StringBuilder sb = new StringBuilder();
                int count = 1;

                for (DataSnapshot child : snapshot.getChildren()) {
                    StudentRecord record = child.getValue(StudentRecord.class);
                    if (record != null) {
                        allStudentsList.add(record);
                        sb.append(count).append(". ")
                                .append(record.fullName).append(" | Reg: ").append(record.regNo)
                                .append(" | ID: ").append(record.idNo)
                                .append("\n   Course: ").append(record.course)
                                .append("\n   Hostel: ").append(record.hostelLocation).append(" (").append(record.roomType).append(")")
                                .append("\n   Payment: ").append(record.isPaymentConfirmed ? "Confirmed (Receipt: " + record.mpesaReceipt + ")" : "Pending")
                                .append("\n\n");
                        count++;
                    }
                }

                if (allStudentsList.isEmpty()) {
                    tvAllStudentsSummary.setText("No registered students found in database.");
                } else {
                    tvAllStudentsSummary.setText(sb.toString().trim());
                    Toast.makeText(SummaryActivity.this, "Loaded " + allStudentsList.size() + " records", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SummaryActivity.this, "Failed to load records: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==========================================
    // PRINTING UTILITIES (SYSTEM PRINT/PDF)
    // ==========================================

    private void printIndividualSummary(StudentRecord s) {
        String html = "<html><head><style>"
                + "body { font-family: sans-serif; padding: 24px; color: #212121; }"
                + "h2, h3 { color: #0D2538; margin-bottom: 4px; }"
                + "table { width: 100%; border-collapse: collapse; margin-top: 16px; }"
                + "th, td { border: 1px solid #BDBDBD; padding: 10px; text-align: left; }"
                + "th { background-color: #E0E0E0; }"
                + "</style></head><body>"
                + "<h2>Dedan Kimathi University of Technology</h2>"
                + "<h3>First Year Student Registration Summary</h3>"
                + "<hr/>"
                + "<table>"
                + "<tr><th colspan='2'>Personal Details</th></tr>"
                + "<tr><td><b>Full Names</b></td><td>" + s.fullName + "</td></tr>"
                + "<tr><td><b>ID Number</b></td><td>" + s.idNo + "</td></tr>"
                + "<tr><td><b>Registration No</b></td><td>" + s.regNo + "</td></tr>"
                + "<tr><td><b>Gender</b></td><td>" + s.gender + "</td></tr>"
                + "<tr><td><b>Department</b></td><td>" + s.department + "</td></tr>"
                + "<tr><td><b>Course</b></td><td>" + s.course + "</td></tr>"
                + "<tr><th colspan='2'>Library Information</th></tr>"
                + "<tr><td><b>Book Title</b></td><td>" + s.bookTitle + " (ISBN: " + s.isbn + ")</td></tr>"
                + "<tr><td><b>Author</b></td><td>" + s.author + "</td></tr>"
                + "<tr><td><b>Borrow / Return Dates</b></td><td>" + s.dateBorrowed + " to " + s.dateReturn + "</td></tr>"
                + "<tr><th colspan='2'>Hostel Booking</th></tr>"
                + "<tr><td><b>Location</b></td><td>" + s.hostelLocation + "</td></tr>"
                + "<tr><td><b>Room Type</b></td><td>" + s.roomType + " (Sharable: " + (s.isSharable ? "Yes" : "No") + ")</td></tr>"
                + "<tr><th colspan='2'>Payment Details</th></tr>"
                + "<tr><td><b>Payment Status</b></td><td>" + (s.isPaymentConfirmed ? "CONFIRMED" : "PENDING") + "</td></tr>"
                + "<tr><td><b>Receipt / Phone</b></td><td>" + s.mpesaReceipt + " (" + s.mpesaPhone + ")</td></tr>"
                + "<tr><td><b>Amount</b></td><td>KES " + s.amountPaid + "</td></tr>"
                + "</table>"
                + "</body></html>";

        dispatchHtmlPrintJob("Student_" + s.idNo + "_Summary", html);
    }

    private void printAllStudentsSummary(List<StudentRecord> students) {
        StringBuilder rows = new StringBuilder();
        int idx = 1;
        for (StudentRecord s : students) {
            rows.append("<tr>")
                    .append("<td>").append(idx++).append("</td>")
                    .append("<td>").append(s.fullName).append("</td>")
                    .append("<td>").append(s.idNo).append("</td>")
                    .append("<td>").append(s.regNo).append("</td>")
                    .append("<td>").append(s.course).append("</td>")
                    .append("<td>").append(s.hostelLocation).append("</td>")
                    .append("<td>").append(s.isPaymentConfirmed ? s.mpesaReceipt : "Pending").append("</td>")
                    .append("</tr>");
        }

        String html = "<html><head><style>"
                + "body { font-family: sans-serif; padding: 20px; }"
                + "h2 { color: #0D2538; }"
                + "table { width: 100%; border-collapse: collapse; margin-top: 14px; font-size: 12px; }"
                + "th, td { border: 1px solid #757575; padding: 6px; text-align: left; }"
                + "th { background-color: #EEEEEE; }"
                + "</style></head><body>"
                + "<h2>Dedan Kimathi University - All Registered Students</h2>"
                + "<p>Total Students Registered: " + students.size() + "</p>"
                + "<table>"
                + "<thead><tr><th>#</th><th>Name</th><th>ID No</th><th>Reg No</th><th>Course</th><th>Hostel</th><th>Payment Receipt</th></tr></thead>"
                + "<tbody>"
                + rows.toString()
                + "</tbody>"
                + "</table>"
                + "</body></html>";

        dispatchHtmlPrintJob("All_Registered_Students_Report", html);
    }

    private void dispatchHtmlPrintJob(String jobName, String htmlContent) {
        printWebView = new WebView(this);
        printWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                if (printManager != null) {
                    PrintDocumentAdapter adapter = printWebView.createPrintDocumentAdapter(jobName);
                    printManager.print(jobName, adapter, new PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(new PrintAttributes.Resolution("res1", "default", 300, 300))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build());
                }
            }
        });
        printWebView.loadDataWithBaseURL(null, htmlContent, "text/HTML", "UTF-8", null);
    }
}