package com.medicalzone.app.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.medicalzone.app.ml.IntentModel;

import org.junit.BeforeClass;
import org.junit.Test;

import java.io.FileInputStream;

public class ChatbotEngineTest {
    private static IntentModel model;
    private final ChatbotEngine engine = new ChatbotEngine();

    @BeforeClass
    public static void load() throws Exception {
        model = IntentModel.load(new FileInputStream("src/main/assets/chatbot/intent_model.txt"));
    }

    @Test
    public void emergencyAlwaysUsesSafetyRule() {
        ChatbotEngine.Reply r = engine.reply("I have chest pain", model);
        assertEquals("emergency", r.intent);
        assertFalse(r.fromModel);
    }

    @Test
    public void modelHandlesSpellingVariants() {
        ChatbotEngine.Reply r = engine.reply("kal se bukaar hai", model);
        assertEquals("fever", r.intent);
        assertTrue(r.fromModel);
    }

    @Test
    public void salamGetsSalamReply() {
        assertTrue(engine.reply("assalam o alaikum", model).text.startsWith("Wa Alaikum Assalam"));
    }

    @Test
    public void worksWithoutModel() {
        assertEquals("fever", engine.reply("bukhar", null).intent);
        assertEquals("unknown", engine.reply("asdkjh qwe", null).intent);
    }
}
