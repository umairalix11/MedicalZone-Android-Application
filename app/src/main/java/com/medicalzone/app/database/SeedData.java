package com.medicalzone.app.database;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.medicalzone.app.utils.DateUtils;

/** Demo content inserted on first launch so every portal has something to show. */
final class SeedData {
    private SeedData() { }

    static void seed(SQLiteDatabase db) {
        ContentValues admin = new ContentValues();
        admin.put("username", "admin");
        admin.put("password", DBHelperUtils.hash("admin123"));
        admin.put("name", "System Administrator");
        db.insert(DBHelperUtils.T_ADMINS, null, admin);

        doctor(db, "Dr. Ayesha Khan", "ayesha@medicalzone.pk", "03001234501", "Cardiologist", "MBBS, FCPS (Cardiology)", 12, 2500, "Holy Family Hospital, Rawalpindi", 4.9f, true,
                "Specialist in preventive cardiology, hypertension and heart failure care.");
        doctor(db, "Dr. Hamza Siddiqui", "hamza@medicalzone.pk", "03001234502", "General Physician", "MBBS, MCPS", 8, 1200, "Kahuta Medical Centre", 4.7f, true,
                "Family medicine, fevers, infections and long-term care for diabetes and BP.");
        doctor(db, "Dr. Fatima Noor", "fatima@medicalzone.pk", "03001234503", "Dermatologist", "MBBS, FCPS (Dermatology)", 9, 2000, "Skin & Laser Clinic, Islamabad", 4.8f, true,
                "Acne, eczema, hair loss and cosmetic dermatology.");
        doctor(db, "Dr. Bilal Ahmed", "bilal@medicalzone.pk", "03001234504", "Pediatrician", "MBBS, DCH, FCPS (Paeds)", 11, 1800, "Children's Hospital, PIMS", 4.8f, true,
                "Newborn care, vaccinations, growth and childhood illnesses.");
        doctor(db, "Dr. Sana Malik", "sana@medicalzone.pk", "03001234505", "Gynecologist", "MBBS, FCPS (Obs & Gynae)", 14, 2200, "Maternal Care Hospital", 4.9f, true,
                "Pregnancy care, PCOS and women's health.");
        doctor(db, "Dr. Usman Tariq", "usman@medicalzone.pk", "03001234506", "Orthopedic Surgeon", "MBBS, FRCS (Ortho)", 15, 2800, "Bone & Joint Centre, Rawalpindi", 4.6f, true,
                "Sports injuries, back pain, fractures and joint replacement.");
        doctor(db, "Dr. Zainab Raza", "zainab@medicalzone.pk", "03001234507", "Neurologist", "MBBS, FCPS (Neurology)", 10, 2600, "Neuro Clinic, Islamabad", 4.7f, true,
                "Migraine, epilepsy, stroke recovery and nerve disorders.");
        doctor(db, "Dr. Ali Haider", "ali@medicalzone.pk", "03001234508", "ENT Specialist", "MBBS, FCPS (ENT)", 7, 1500, "City ENT Clinic", 4.5f, true,
                "Sinus, tonsils, hearing loss and allergies.");
        doctor(db, "Dr. Hira Javed", "hira@medicalzone.pk", "03001234509", "Dentist", "BDS, FCPS (Operative Dentistry)", 6, 1500, "Smile Dental Studio", 4.8f, true,
                "Root canals, fillings, braces consultation and whitening.");
        doctor(db, "Dr. Kamran Shah", "kamran@medicalzone.pk", "03001234510", "Psychiatrist", "MBBS, FCPS (Psychiatry)", 13, 2400, "MindCare Clinic", 4.8f, true,
                "Anxiety, depression, sleep problems and counselling.");
        doctor(db, "Dr. Omar Farooq", "omar@medicalzone.pk", "03001234511", "General Physician", "MBBS", 3, 1000, "Kahuta Rural Health Centre", 4.4f, false,
                "Newly registered physician awaiting verification.");

        medicine(db, "Panadol", "Pain Relief", "500mg · 20 tablets", "GSK", 60, 120, false,
                "Paracetamol for fever and mild to moderate pain. Adults: 1 to 2 tablets every 4 to 6 hours, max 8 a day.");
        medicine(db, "Brufen", "Pain Relief", "400mg · 30 tablets", "Abbott", 145, 80, false,
                "Ibuprofen for pain, inflammation and fever. Take with food.");
        medicine(db, "Augmentin", "Antibiotics", "625mg · 6 tablets", "GSK", 520, 35, true,
                "Amoxicillin + clavulanic acid. Complete the full course as prescribed.");
        medicine(db, "Flagyl", "Antibiotics", "400mg · 20 tablets", "Sanofi", 110, 6, true,
                "Metronidazole for certain bacterial and parasitic infections. Avoid alcohol.");
        medicine(db, "Risek", "Gastro", "20mg · 14 capsules", "Getz Pharma", 330, 60, false,
                "Omeprazole for acidity, heartburn and ulcers. Take before breakfast.");
        medicine(db, "ORS Sachet", "Gastro", "Orange · 10 sachets", "Searle", 150, 200, false,
                "Oral rehydration salts for diarrhoea and heat exhaustion. Dissolve one sachet in 1 litre of water.");
        medicine(db, "Softin", "Allergy", "10mg · 10 tablets", "Hilton Pharma", 175, 45, false,
                "Loratadine for sneezing, runny nose and itchy skin. Non-drowsy.");
        medicine(db, "Arinac Forte", "Allergy", "10 tablets", "Abbott", 95, 8, false,
                "Ibuprofen + pseudoephedrine for blocked nose and flu symptoms.");
        medicine(db, "Surbex-Z", "Vitamins", "30 tablets", "Abbott", 520, 70, false,
                "Vitamin B complex with vitamin C and zinc for energy and immunity.");
        medicine(db, "Sunny D", "Vitamins", "200,000 IU · 1 capsule", "Hilton Pharma", 210, 90, false,
                "High-dose vitamin D3. Typically one capsule a month or as advised.");
        medicine(db, "Glucophage", "Diabetes", "500mg · 30 tablets", "Merck", 180, 50, true,
                "Metformin to control blood sugar in type 2 diabetes. Take with meals.");
        medicine(db, "Concor", "Cardiac", "5mg · 30 tablets", "Merck", 410, 4, true,
                "Bisoprolol for blood pressure and heart rhythm. Do not stop suddenly.");
        medicine(db, "Ventolin Inhaler", "Respiratory", "100mcg · 200 doses", "GSK", 450, 25, true,
                "Salbutamol reliever inhaler for asthma and wheezing.");
        medicine(db, "Betadine", "First Aid", "Solution · 60ml", "Mundipharma", 240, 40, false,
                "Povidone-iodine antiseptic for cuts, wounds and burns.");
        medicine(db, "Crepe Bandage", "First Aid", "10cm × 4m", "MediPlus", 180, 0, false,
                "Elastic support bandage for sprains and swelling.");

        labTest(db, "Complete Blood Count (CBC)", "Hematology", 900, "Report in 24 hours", false,
                "No fasting required. Drink water as usual.",
                "Measures red cells, white cells, haemoglobin and platelets. Screens for anaemia and infection.",
                "Hemoglobin|13.8|g/dL|13.0 - 17.0;WBC Count|7.2|x10^9/L|4.0 - 11.0;RBC Count|4.9|x10^12/L|4.5 - 5.9;"
                        + "Platelets|265|x10^9/L|150 - 400;Hematocrit|42.1|%|40 - 52;MCV|86|fL|80 - 100");
        labTest(db, "Lipid Profile", "Biochemistry", 1800, "Report in 24 hours", true,
                "Fast for 10 to 12 hours before the test. Water is allowed.",
                "Checks cholesterol and triglycerides to assess heart disease risk.",
                "Total Cholesterol|212|mg/dL|< 200;HDL Cholesterol|48|mg/dL|> 40;LDL Cholesterol|132|mg/dL|< 130;"
                        + "Triglycerides|158|mg/dL|< 150;VLDL|32|mg/dL|5 - 40");
        labTest(db, "HbA1c", "Diabetes", 1500, "Report in 24 hours", false,
                "No fasting needed.",
                "Shows your average blood sugar over the last 3 months.",
                "HbA1c|5.6|%|4.0 - 5.6;Estimated Avg Glucose|114|mg/dL|70 - 126");
        labTest(db, "Liver Function Test (LFT)", "Biochemistry", 1600, "Report in 24 hours", true,
                "Fast for 8 hours. Avoid alcohol and fatty food the day before.",
                "Evaluates how well the liver is working.",
                "Bilirubin Total|0.8|mg/dL|0.2 - 1.2;ALT (SGPT)|34|U/L|7 - 56;AST (SGOT)|28|U/L|10 - 40;"
                        + "Alkaline Phosphatase|92|U/L|44 - 147;Albumin|4.3|g/dL|3.5 - 5.0");
        labTest(db, "Thyroid Profile", "Endocrinology", 2200, "Report in 48 hours", false,
                "Take the test in the morning before thyroid medicine.",
                "Measures TSH, T3 and T4 to check thyroid activity.",
                "TSH|2.4|uIU/mL|0.4 - 4.0;Free T3|3.1|pg/mL|2.3 - 4.2;Free T4|1.2|ng/dL|0.8 - 1.8");
        labTest(db, "Vitamin D (25-OH)", "Vitamins", 2800, "Report in 48 hours", false,
                "No special preparation required.",
                "Checks vitamin D levels. Low levels are common and cause fatigue and bone pain.",
                "25-OH Vitamin D|18|ng/mL|30 - 100");
        labTest(db, "Fasting Blood Sugar", "Diabetes", 300, "Report in 6 hours", true,
                "Fast for 8 to 10 hours. Water is allowed.",
                "Screens for diabetes and prediabetes.",
                "Fasting Glucose|94|mg/dL|70 - 100");
        labTest(db, "Kidney Function Test (RFT)", "Biochemistry", 1400, "Report in 24 hours", false,
                "Drink water normally. Avoid heavy exercise 24 hours before.",
                "Evaluates kidney filtration using urea, creatinine and electrolytes.",
                "Urea|28|mg/dL|15 - 45;Creatinine|0.9|mg/dL|0.6 - 1.3;Uric Acid|5.4|mg/dL|3.4 - 7.0;"
                        + "Sodium|139|mmol/L|135 - 145;Potassium|4.2|mmol/L|3.5 - 5.1");
        labTest(db, "Urine Complete Examination", "Pathology", 400, "Report in 12 hours", false,
                "Collect a mid-stream morning sample in a sterile container.",
                "Screens for urinary infection, kidney problems and diabetes.",
                "pH|6.0|-|4.5 - 8.0;Specific Gravity|1.020|-|1.005 - 1.030;Pus Cells|2|/HPF|0 - 5;"
                        + "Glucose|Negative|-|Negative;Protein|Negative|-|Negative");
    }

    private static void doctor(SQLiteDatabase db, String name, String email, String phone, String spec,
                               String qualification, int exp, double fee, String hospital, float rating,
                               boolean verified, String about) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("phone", phone);
        v.put("password", DBHelperUtils.hash("doctor123"));
        v.put("specialization", spec);
        v.put("qualification", qualification);
        v.put("experience", exp);
        v.put("fee", fee);
        v.put("hospital", hospital);
        v.put("about", about);
        v.put("rating", rating);
        v.put("verified", verified ? 1 : 0);
        v.put("created_at", DateUtils.nowStamp());
        db.insert(DBHelperUtils.T_DOCTORS, null, v);
    }

    private static void medicine(SQLiteDatabase db, String name, String category, String dosage, String maker,
                                 double price, int stock, boolean rx, String description) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("dosage", dosage);
        v.put("manufacturer", maker);
        v.put("price", price);
        v.put("stock", stock);
        v.put("requires_rx", rx ? 1 : 0);
        v.put("description", description);
        db.insert(DBHelperUtils.T_MEDICINES, null, v);
    }

    private static void labTest(SQLiteDatabase db, String name, String category, double price, String duration,
                                boolean fasting, String prep, String description, String parameters) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("price", price);
        v.put("duration", duration);
        v.put("fasting", fasting ? 1 : 0);
        v.put("preparation", prep);
        v.put("description", description);
        v.put("parameters", parameters);
        db.insert(DBHelperUtils.T_LAB_TESTS, null, v);
    }
}
