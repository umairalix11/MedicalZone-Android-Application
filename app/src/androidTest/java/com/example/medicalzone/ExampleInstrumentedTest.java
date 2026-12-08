package com.example.medicalzone;

import android.content.Context;
import android.database.Cursor;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    @Test
    public void testSecurityUtils() {
        String salt = SecurityUtils.generateSalt();
        assertNotNull(salt);
        String hash1 = SecurityUtils.hashPassword("secret123", salt);
        String hash2 = SecurityUtils.hashPassword("secret123", salt);
        assertEquals(hash1, hash2);
        assertTrue(SecurityUtils.verifyPassword("secret123", hash1, salt));
        assertFalse(SecurityUtils.verifyPassword("wrongpass", hash1, salt));
    }

    @Test
    public void testPatientDBHelper() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        PatientDBHelper dbHelper = new PatientDBHelper(context);

        String testEmail = "patient_test_" + System.currentTimeMillis() + "@test.com";
        long id = dbHelper.registerPatient(testEmail, "mypassword");
        assertTrue(id > 0);

        Cursor cursor = dbHelper.checkPatient(testEmail, "mypassword");
        assertNotNull(cursor);
        assertTrue(cursor.moveToFirst());
        cursor.close();

        boolean updated = dbHelper.updateProfile(id, "John Doe", "1234567890", "25", "Male");
        assertTrue(updated);

        long appId = dbHelper.addAppointment(id, 1, "2023-12-01", "10:00 AM", "CONFIRMED");
        assertTrue(appId > 0);

        long orderId = dbHelper.addOrder(id, "Paracetamol x2", 11.98, "PENDING", "2023-12-01");
        assertTrue(orderId > 0);

        dbHelper.close();
    }

    @Test
    public void testDoctorDBHelper() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DoctorDBHelper dbHelper = new DoctorDBHelper(context);

        String testEmail = "doctor_test_" + System.currentTimeMillis() + "@test.com";
        long id = dbHelper.registerDoctor(testEmail, "docpass", "Cardiology", "LIC12345");
        assertTrue(id > 0);

        Cursor cursor = dbHelper.checkDoctor(testEmail, "docpass");
        assertNotNull(cursor);
        assertTrue(cursor.moveToFirst());
        cursor.close();

        boolean updated = dbHelper.updateProfile(id, "Dr. Smith", "9876543210", "Cardiology", "LIC12345");
        assertTrue(updated);

        boolean verified = dbHelper.updateVerificationStatus(id, 1);
        assertTrue(verified);

        long availId = dbHelper.addAvailability(id, "Monday", "09:00 AM - 12:00 PM");
        assertTrue(availId > 0);

        dbHelper.close();
    }

    @Test
    public void testAdminDBHelper() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        AdminDBHelper dbHelper = new AdminDBHelper(context);

        Cursor cursor = dbHelper.checkAdmin("admin@medicalzone.com", "admin123");
        assertNotNull(cursor);
        assertTrue(cursor.moveToFirst());
        cursor.close();

        dbHelper.close();
    }

    @Test
    public void testMedicineAndInventoryManager() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        MedicineManager medManager = new MedicineManager(context);
        InventoryManager invManager = new InventoryManager(context);

        long medId = medManager.addMedicine("Ibuprofen", 8.50, "200mg", 75, "Pain relief");
        assertTrue(medId > 0);

        int stock = invManager.getStock(medId);
        assertEquals(75, stock);

        boolean reduced = invManager.reduceStock(medId, 10);
        assertTrue(reduced);
        assertEquals(65, invManager.getStock(medId));

        invManager.close();
        medManager.close();
    }
}
