package com.medicalzone.app.ml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import java.io.FileInputStream;

/** Runs the bundled chatbot model on the JVM (Android Studio: right-click → Run). */
public class IntentModelTest {
    private static IntentModel model;

    @BeforeClass
    public static void load() throws Exception {
        // Unit tests run with the app module as working directory.
        model = IntentModel.load(new FileInputStream("src/main/assets/chatbot/intent_model.txt"));
    }

    @Test
    public void recognisesRomanUrdu() {
        assertEquals("fever", model.predict("mujhe kal raat se bukhaar hai").label);
        assertEquals("headache", model.predict("sar me bohot dard").label);
        assertEquals("pharmacy", model.predict("dawai order karni hai").label);
    }

    @Test
    public void recognisesEnglish() {
        assertEquals("cold_cough", model.predict("i can't stop coughing at night").label);
        assertEquals("appointment", model.predict("i need to see a cardiologist").label);
    }

    @Test
    public void emergencyIsDetected() {
        assertEquals("emergency", model.predict("seene mein sakht dard ho raha hai").label);
    }

    @Test
    public void gibberishHasLowConfidence() {
        assertTrue(model.predict("asdkjh qwe").confidence < 0.45f);
    }
}
