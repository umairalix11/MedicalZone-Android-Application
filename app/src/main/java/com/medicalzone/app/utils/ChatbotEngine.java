package com.medicalzone.app.utils;

import com.medicalzone.app.ml.IntentModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Hybrid medical assistant.
 * <ol>
 *   <li>Safety first: emergency keywords are always checked before anything else.</li>
 *   <li>The on-device ML model ({@link IntentModel}) predicts the intent of the message.
 *       If it is confident enough, the matching answer is used.</li>
 *   <li>Otherwise whole-word keyword rules (English and Roman Urdu) are tried.</li>
 *   <li>Finally a fallback answer asks the user to rephrase.</li>
 * </ol>
 */
public class ChatbotEngine {
    /** Minimum model confidence before its intent is trusted over keyword rules. */
    public static final float MODEL_THRESHOLD = 0.45f;

    /** One answer plus where it came from (shown under the bubble for transparency). */
    public static final class Reply {
        public final String text;
        public final String intent;
        public final float confidence;
        public final boolean fromModel;

        Reply(String text, String intent, float confidence, boolean fromModel) {
            this.text = text;
            this.intent = intent;
            this.confidence = confidence;
            this.fromModel = fromModel;
        }
    }

    private static final String FALLBACK = "I'm not sure about that one yet. Try describing a symptom like fever, cough or headache, "
            + "or ask about appointments, medicines or reports. For anything serious, please book a doctor.";

    public static final String[] QUICK_REPLIES = {
            "I have a fever", "Headache", "Cough and cold", "Stomach pain",
            "Book appointment", "Diet tips", "Chest pain"
    };

    private static final class Rule {
        final List<Pattern> patterns = new ArrayList<>();
        final String intent;
        final String reply;

        Rule(String intent, String reply, String... keywords) {
            this.intent = intent;
            this.reply = reply;
            for (String k : keywords) {
                patterns.add(Pattern.compile("\\b" + Pattern.quote(k) + "\\b"));
            }
        }

        boolean matches(String text) {
            for (Pattern p : patterns) if (p.matcher(text).find()) return true;
            return false;
        }
    }

    private final List<Rule> rules = new ArrayList<>();

    public ChatbotEngine() {
        rules.add(new Rule("emergency", "This could be serious. If you have chest pain, trouble breathing, fainting, "
                + "or one side of the face or body feels weak, call 1122 or go to the nearest emergency room now. "
                + "Do not wait for an appointment.",
                "chest pain", "heart attack", "can't breathe", "cannot breathe", "breathless", "unconscious",
                "fainted", "stroke", "seizure", "heavy bleeding", "suicide", "seena", "saans"));
        rules.add(new Rule("greeting_salam", "Wa Alaikum Assalam! I'm MZ Assistant. Tell me what you're feeling, "
                + "or ask me about appointments, medicines and lab reports.",
                "salam", "assalam", "assalamualaikum", "asalam", "salaam", "aoa", "alaikum"));
        rules.add(new Rule("greeting", "Hi! I'm MZ Assistant. Describe a symptom, or ask about booking a doctor, "
                + "ordering medicines or viewing reports.",
                "hi", "hello", "hey", "good morning", "good evening"));
        rules.add(new Rule("fever", "For a fever: rest, drink plenty of fluids and take paracetamol (e.g. Panadol 500mg) "
                + "every 6 hours if needed, no more than 4 doses a day. Sponge with lukewarm water.\n\n"
                + "See a doctor if it lasts over 3 days, goes above 103°F, or comes with rash, stiff neck or confusion. "
                + "A CBC test can help find the cause.",
                "fever", "temperature", "bukhar", "bukhaar"));
        rules.add(new Rule("headache", "Most headaches ease with water, rest in a dark room, and paracetamol. "
                + "Skipping meals, poor sleep and screen time are common triggers.\n\n"
                + "See a Neurologist if headaches are sudden and severe, wake you from sleep, or come with "
                + "vision changes or vomiting.",
                "headache", "migraine", "sar dard", "sir dard"));
        rules.add(new Rule("cold_cough", "Coughs and colds are usually viral and clear in 7 to 10 days. Try steam, warm fluids, "
                + "honey in warm water, and rest. Antibiotics don't help viral infections.\n\n"
                + "Book a General Physician if you have fever over 3 days, green phlegm, or wheezing.",
                "cough", "cold", "flu", "sore throat", "khansi", "zukam", "nazla", "gala"));
        rules.add(new Rule("stomach", "For stomach upset: eat light (rice, yogurt, bananas), avoid oily food and drink ORS "
                + "to stay hydrated. Omeprazole can help with acidity.\n\n"
                + "See a doctor if pain is severe, on the lower right side, or there is blood in stool or vomit.",
                "stomach", "diarrhea", "diarrhoea", "loose motion", "vomit", "vomiting", "acidity",
                "gas", "pait", "pet dard", "ulti"));
        rules.add(new Rule("blood_pressure", "A healthy blood pressure is under 120/80. Cut down on salt, walk daily, and take "
                + "prescribed medicine at the same time each day. Readings above 140/90 twice in a week "
                + "need a Cardiologist or Physician visit.",
                "blood pressure", "bp", "hypertension"));
        rules.add(new Rule("diabetes", "For blood sugar control: walk after meals, limit sugar and white rice, and test "
                + "regularly. Fasting sugar under 100 mg/dL is normal; 126 or above suggests diabetes. "
                + "Book an HbA1c test from Lab Tests to see your 3-month average.",
                "diabetes", "sugar", "glucose", "insulin", "hba1c"));
        rules.add(new Rule("skin", "Mild skin rashes often respond to gentle soap, moisturiser and avoiding new products. "
                + "An antihistamine like cetirizine can calm itching. See a Dermatologist if it spreads, "
                + "blisters, or lasts over a week.",
                "rash", "itch", "itching", "skin", "allergy", "acne", "kharish"));
        rules.add(new Rule("appointment", "To book a visit: Home → Book Doctor, pick a specialty, choose a doctor, then a date and "
                + "free time slot. You'll get a notification once the doctor confirms.",
                "appointment", "book", "doctor", "consult", "checkup"));
        rules.add(new Rule("pharmacy", "Open Pharmacy from the home screen, search for a medicine, add it to your cart and "
                + "check out. Payment is cash on delivery. Prescription medicines are marked Rx.",
                "medicine", "order", "pharmacy", "dawai", "tablet", "cart"));
        rules.add(new Rule("reports", "Lab reports appear under My Reports as PDFs you can open anytime. "
                + "To book a new test, go to Lab Tests and pick a date. Have an old paper report? "
                + "Tap Scan paper report on My Reports and the app will read it for you.",
                "report", "lab", "test", "cbc", "pdf", "scan"));
        rules.add(new Rule("diet", "For a balanced diet: half your plate vegetables, a quarter protein (daal, eggs, chicken), "
                + "a quarter whole grains. Drink 8 glasses of water and keep sugary drinks rare.",
                "diet", "food", "weight", "nutrition", "khana", "obesity"));
        rules.add(new Rule("sleep", "Aim for 7 to 9 hours. Keep a fixed wake-up time, stop screens 30 minutes before bed, "
                + "and avoid tea after 4 PM. Ongoing insomnia is worth discussing with a doctor.",
                "sleep", "insomnia", "neend", "tired"));
        rules.add(new Rule("stress", "Try 4-4-6 breathing: in for 4, hold 4, out for 6, six times. Short walks and talking "
                + "to someone help too. If low mood or anxiety lasts over 2 weeks, please see a Psychiatrist.",
                "stress", "anxiety", "depression", "sad", "panic", "pareshan"));
        rules.add(new Rule("thanks", "You're welcome! Take care, and reach out anytime.",
                "thanks", "thank you", "shukriya", "jazakallah"));
    }

    /** Rules-only answer (used when no model is available). */
    public String reply(String input) {
        return reply(input, null).text;
    }

    public Reply reply(String input, IntentModel model) {
        String text = input == null ? "" : input.toLowerCase(Locale.ROOT).trim();

        // 1. Safety: emergency keywords win over everything, including the model.
        Rule emergency = rules.get(0);
        if (emergency.matches(text)) return new Reply(emergency.reply, emergency.intent, 1f, false);

        // 2. ML model
        if (model != null) {
            IntentModel.Prediction p = model.predict(text);
            if (p.confidence >= MODEL_THRESHOLD) {
                String answer = replyForIntent(p.label, text);
                if (answer != null) return new Reply(answer, p.label, p.confidence, true);
            }
        }

        // 3. Keyword rules
        for (Rule r : rules) {
            if (r.matches(text)) return new Reply(r.reply, r.intent, 1f, false);
        }

        // 4. Fallback
        return new Reply(FALLBACK, "unknown", 0f, false);
    }

    /** Maps a model label to its answer. Greetings answer "Wa Alaikum Assalam" to a salam. */
    String replyForIntent(String intent, String text) {
        if ("greeting".equals(intent)) {
            Rule salam = find("greeting_salam");
            if (salam != null && salam.matches(text)) return salam.reply;
        }
        Rule r = find(intent);
        return r == null ? null : r.reply;
    }

    private Rule find(String intent) {
        for (Rule r : rules) if (r.intent.equals(intent)) return r;
        return null;
    }
}
