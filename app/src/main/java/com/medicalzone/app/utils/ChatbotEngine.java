package com.medicalzone.app.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Rule-based medical assistant. Matches whole words (English and common Roman Urdu)
 * and returns preliminary guidance. Emergency rules are checked first.
 */
public class ChatbotEngine {

    public static final String[] QUICK_REPLIES = {
            "I have a fever", "Headache", "Cough and cold", "Stomach pain",
            "Book appointment", "Diet tips", "Chest pain"
    };

    private static final class Rule {
        final List<Pattern> patterns = new ArrayList<>();
        final String reply;

        Rule(String reply, String... keywords) {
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
        rules.add(new Rule("This could be serious. If you have chest pain, trouble breathing, fainting, "
                + "or one side of the face or body feels weak, call 1122 or go to the nearest emergency room now. "
                + "Do not wait for an appointment.",
                "chest pain", "heart attack", "can't breathe", "cannot breathe", "breathless", "unconscious",
                "fainted", "stroke", "seizure", "heavy bleeding", "suicide", "seena", "saans"));
        rules.add(new Rule("Wa Alaikum Assalam! I'm MZ Assistant. Tell me what you're feeling, "
                + "or ask me about appointments, medicines and lab reports.",
                "salam", "assalam", "assalamualaikum", "aoa"));
        rules.add(new Rule("Hi! I'm MZ Assistant. Describe a symptom, or ask about booking a doctor, "
                + "ordering medicines or viewing reports.",
                "hi", "hello", "hey", "good morning", "good evening"));
        rules.add(new Rule("For a fever: rest, drink plenty of fluids and take paracetamol (e.g. Panadol 500mg) "
                + "every 6 hours if needed, no more than 4 doses a day. Sponge with lukewarm water.\n\n"
                + "See a doctor if it lasts over 3 days, goes above 103°F, or comes with rash, stiff neck or confusion. "
                + "A CBC test can help find the cause.",
                "fever", "temperature", "bukhar", "bukhaar"));
        rules.add(new Rule("Most headaches ease with water, rest in a dark room, and paracetamol. "
                + "Skipping meals, poor sleep and screen time are common triggers.\n\n"
                + "See a Neurologist if headaches are sudden and severe, wake you from sleep, or come with "
                + "vision changes or vomiting.",
                "headache", "migraine", "sar dard", "sir dard"));
        rules.add(new Rule("Coughs and colds are usually viral and clear in 7 to 10 days. Try steam, warm fluids, "
                + "honey in warm water, and rest. Antibiotics don't help viral infections.\n\n"
                + "Book a General Physician if you have fever over 3 days, green phlegm, or wheezing.",
                "cough", "cold", "flu", "sore throat", "khansi", "zukam", "nazla", "gala"));
        rules.add(new Rule("For stomach upset: eat light (rice, yogurt, bananas), avoid oily food and drink ORS "
                + "to stay hydrated. Omeprazole can help with acidity.\n\n"
                + "See a doctor if pain is severe, on the lower right side, or there is blood in stool or vomit.",
                "stomach", "diarrhea", "diarrhoea", "loose motion", "vomit", "vomiting", "acidity",
                "gas", "pait", "pet dard", "ulti"));
        rules.add(new Rule("A healthy blood pressure is under 120/80. Cut down on salt, walk daily, and take "
                + "prescribed medicine at the same time each day. Readings above 140/90 twice in a week "
                + "need a Cardiologist or Physician visit.",
                "blood pressure", "bp", "hypertension"));
        rules.add(new Rule("For blood sugar control: walk after meals, limit sugar and white rice, and test "
                + "regularly. Fasting sugar under 100 mg/dL is normal; 126 or above suggests diabetes. "
                + "Book an HbA1c test from Lab Tests to see your 3-month average.",
                "diabetes", "sugar", "glucose", "insulin", "hba1c"));
        rules.add(new Rule("Mild skin rashes often respond to gentle soap, moisturiser and avoiding new products. "
                + "An antihistamine like cetirizine can calm itching. See a Dermatologist if it spreads, "
                + "blisters, or lasts over a week.",
                "rash", "itch", "itching", "skin", "allergy", "acne", "kharish"));
        rules.add(new Rule("To book a visit: Home → Book Doctor, pick a specialty, choose a doctor, then a date and "
                + "free time slot. You'll get a notification once the doctor confirms.",
                "appointment", "book", "doctor", "consult", "checkup"));
        rules.add(new Rule("Open Pharmacy from the home screen, search for a medicine, add it to your cart and "
                + "check out. Payment is cash on delivery. Prescription medicines are marked Rx.",
                "medicine", "order", "pharmacy", "dawai", "tablet", "cart"));
        rules.add(new Rule("Lab reports appear under My Reports as PDFs you can open anytime. "
                + "To book a new test, go to Lab Tests and pick a date.",
                "report", "lab", "test", "cbc", "pdf"));
        rules.add(new Rule("For a balanced diet: half your plate vegetables, a quarter protein (daal, eggs, chicken), "
                + "a quarter whole grains. Drink 8 glasses of water and keep sugary drinks rare.",
                "diet", "food", "weight", "nutrition", "khana", "obesity"));
        rules.add(new Rule("Aim for 7 to 9 hours. Keep a fixed wake-up time, stop screens 30 minutes before bed, "
                + "and avoid tea after 4 PM. Ongoing insomnia is worth discussing with a doctor.",
                "sleep", "insomnia", "neend", "tired"));
        rules.add(new Rule("Try 4-4-6 breathing: in for 4, hold 4, out for 6, six times. Short walks and talking "
                + "to someone help too. If low mood or anxiety lasts over 2 weeks, please see a Psychiatrist.",
                "stress", "anxiety", "depression", "sad", "panic", "pareshan"));
        rules.add(new Rule("You're welcome! Take care, and reach out anytime.",
                "thanks", "thank you", "shukriya", "jazakallah"));
    }

    public String reply(String input) {
        String text = input == null ? "" : input.toLowerCase(Locale.ROOT).trim();
        for (Rule r : rules) {
            if (r.matches(text)) return r.reply;
        }
        return "I'm not sure about that one yet. Try describing a symptom like fever, cough or headache, "
                + "or ask about appointments, medicines or reports. For anything serious, please book a doctor.";
    }
}
