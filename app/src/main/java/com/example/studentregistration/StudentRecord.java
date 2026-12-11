package com.example.studentregistration;

import java.io.Serializable;

// Must implement Serializable so it can be passed via Intent putExtra()
public class StudentRecord implements Serializable {

    // Activity 1: Personal Details
    public String fullName;
    public String idNo;
    public String regNo;
    public String gender;
    public String department;
    public String course;

    // Activity 2: Library Details
    public String isbn;
    public String author;
    public String bookTitle;
    public String dateBorrowed;
    public String dateReturn;

    // Activity 3: Hostel Details
    public String hostelLocation;
    public String roomType;
    public boolean isSharable;

    // Activity 4: Payment Details
    public String mpesaPhone;
    public String amountPaid;
    public String mpesaReceipt;
    public boolean isPaymentConfirmed;

    // Default constructor (required for Firebase Realtime Database)
    public StudentRecord() {
    }
}