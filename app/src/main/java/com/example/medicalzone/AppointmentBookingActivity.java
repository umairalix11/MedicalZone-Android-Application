package com.example.medicalzone;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AppointmentBookingActivity extends AppCompatActivity {

    private DoctorDBHelper doctorDBHelper;
    private PatientDBHelper patientDBHelper;
    private NotificationsDBHelper notificationsDBHelper;
    private SessionManager sessionManager;

    private BookingDoctorAdapter adapter;
    private long selectedDoctorId = -1;
    private String selectedDoctorName = "";
    private String selectedDate = "";
    private String selectedTime = "";

    private TextView tvSelectedDateTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_booking);

        doctorDBHelper = new DoctorDBHelper(this);
        patientDBHelper = new PatientDBHelper(this);
        notificationsDBHelper = new NotificationsDBHelper(this);
        sessionManager = new SessionManager(this);

        Spinner spinnerSpecialization = findViewById(R.id.spinnerSpecialization);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewBookingDoctors);
        Button btnSelectDate = findViewById(R.id.btnSelectDate);
        Button btnSelectTime = findViewById(R.id.btnSelectTime);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);
        Button btnBook = findViewById(R.id.btnBookAppointment);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load specializations into spinner
        List<String> specializations = new ArrayList<>();
        specializations.add("All Specializations");
        Cursor cursorDocs = doctorDBHelper.getApprovedDoctors();
        if (cursorDocs != null) {
            while (cursorDocs.moveToNext()) {
                int specIdx = cursorDocs.getColumnIndex(DoctorDBHelper.COLUMN_SPECIALIZATION);
                if (specIdx != -1) {
                    String spec = cursorDocs.getString(specIdx);
                    if (spec != null && !spec.isEmpty() && !specializations.contains(spec)) {
                        specializations.add(spec);
                    }
                }
            }
            cursorDocs.close();
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, specializations);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialization.setAdapter(spinnerAdapter);

        adapter = new BookingDoctorAdapter(this, doctorDBHelper.getApprovedDoctors(), (doctorId, doctorName) -> {
            selectedDoctorId = doctorId;
            selectedDoctorName = doctorName;
            updateDateTimeText();
        });
        recyclerView.setAdapter(adapter);

        spinnerSpecialization.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSpec = specializations.get(position);
                Cursor c;
                if ("All Specializations".equals(selectedSpec)) {
                    c = doctorDBHelper.getApprovedDoctors();
                } else {
                    c = doctorDBHelper.getDoctorsBySpecialization(selectedSpec);
                }
                adapter.swapCursor(c);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                selectedDate = year1 + "-" + (month1 + 1) + "-" + dayOfMonth;
                updateDateTimeText();
            }, year, month, day);
            datePickerDialog.show();
        });

        btnSelectTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute1) -> {
                selectedTime = String.format("%02d:%02d", hourOfDay, minute1);
                updateDateTimeText();
            }, hour, minute, true);
            timePickerDialog.show();
        });

        btnBook.setOnClickListener(v -> {
            if (selectedDoctorId == -1) {
                Toast.makeText(this, "Please select a doctor", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
                Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check double booking
            boolean isBooked = patientDBHelper.isAppointmentBooked(selectedDoctorId, selectedDate, selectedTime);
            if (isBooked) {
                Toast.makeText(this, "Doctor is already booked at this date and time. Please choose another slot.", Toast.LENGTH_LONG).show();
                return;
            }

            long patientId = sessionManager.getUserId();
            long appId = patientDBHelper.addAppointment(patientId, selectedDoctorId, selectedDate, selectedTime, "PENDING");
            if (appId != -1) {
                // Insert notification
                notificationsDBHelper.addNotification(patientId, "Appointment Booked", "Your appointment with " + selectedDoctorName + " on " + selectedDate + " at " + selectedTime + " is Pending.");
                Toast.makeText(this, "Appointment booked successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to book appointment", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateDateTimeText() {
        String docText = selectedDoctorName.isEmpty() ? "None" : selectedDoctorName;
        String dateText = selectedDate.isEmpty() ? "None" : selectedDate;
        String timeText = selectedTime.isEmpty() ? "None" : selectedTime;
        tvSelectedDateTime.setText("Doctor: " + docText + "\nDate: " + dateText + " | Time: " + timeText);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (doctorDBHelper != null) doctorDBHelper.close();
        if (patientDBHelper != null) patientDBHelper.close();
        if (notificationsDBHelper != null) notificationsDBHelper.close();
    }
}
