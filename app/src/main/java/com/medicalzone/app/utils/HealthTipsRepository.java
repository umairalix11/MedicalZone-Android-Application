package com.medicalzone.app.utils;

import com.medicalzone.app.R;
import com.medicalzone.app.models.HealthTip;

import java.util.ArrayList;
import java.util.List;

/** Curated preventive-care articles shown in the wellness feed. */
public final class HealthTipsRepository {
    private HealthTipsRepository() { }

    public static final String[] CATEGORIES = {"All", "Heart", "Nutrition", "Fitness", "Mind", "Sleep", "Prevention"};

    public static List<HealthTip> getAll() {
        List<HealthTip> tips = new ArrayList<>();
        tips.add(new HealthTip("Heart", "Know your blood pressure numbers",
                "A reading under 120/80 is ideal. Check it at least once a month after 30.",
                "High blood pressure rarely causes symptoms, which is why it is called the silent killer.\n\n"
                        + "• Measure at the same time each day, seated, after 5 minutes of rest.\n"
                        + "• Keep salt under one teaspoon a day: watch out for pickles, chips and fast food.\n"
                        + "• Walk briskly for 30 minutes on most days.\n"
                        + "• If two readings in a week are above 140/90, book a visit with a physician.",
                3, R.drawable.ic_heart, R.color.tint_pink, R.color.tint_pink_bg));
        tips.add(new HealthTip("Nutrition", "Build a balanced plate",
                "Half vegetables, a quarter protein, a quarter whole grains. Simple and filling.",
                "A balanced plate keeps blood sugar steady and energy up through the day.\n\n"
                        + "• Fill half your plate with vegetables or salad.\n"
                        + "• Add daal, chicken, fish or eggs for protein.\n"
                        + "• Prefer chapati made with whole wheat over white bread or naan.\n"
                        + "• Swap sugary drinks for water, lassi without sugar, or green tea.",
                4, R.drawable.ic_bulb, R.color.tint_green, R.color.tint_green_bg));
        tips.add(new HealthTip("Fitness", "10,000 steps is a goal, not a rule",
                "Even 7,000 steps a day lowers heart risk. Start where you are and add 500 weekly.",
                "Movement matters more than the exact number.\n\n"
                        + "• Take a 10-minute walk after each meal, it helps digestion and sugar control.\n"
                        + "• Use stairs instead of the lift for short trips.\n"
                        + "• Stretch for 5 minutes every hour if you sit at a desk.\n"
                        + "• Add two strength sessions a week: squats, push-ups, or resistance bands.",
                3, R.drawable.ic_flask, R.color.tint_blue, R.color.tint_blue_bg));
        tips.add(new HealthTip("Mind", "Two-minute breathing reset",
                "Breathe in for 4, hold for 4, out for 6. Repeat 6 times when stress spikes.",
                "Slow breathing switches on the body's calming system within minutes.\n\n"
                        + "• Sit upright and relax your shoulders.\n"
                        + "• Inhale through the nose for 4 seconds, hold for 4, exhale slowly for 6.\n"
                        + "• Repeat 6 rounds.\n"
                        + "• If anxiety affects your sleep or work for more than two weeks, talk to a psychiatrist.",
                2, R.drawable.ic_chat, R.color.tint_violet, R.color.tint_violet_bg));
        tips.add(new HealthTip("Sleep", "Protect your 7 hours",
                "Adults need 7 to 9 hours. A fixed wake-up time is the single best sleep habit.",
                "Good sleep repairs the body and sharpens the mind.\n\n"
                        + "• Wake up at the same time every day, even on weekends.\n"
                        + "• Keep phones away 30 minutes before bed.\n"
                        + "• Avoid tea and coffee after 4 PM.\n"
                        + "• Keep the room cool, dark and quiet.",
                3, R.drawable.ic_clock, R.color.tint_amber, R.color.tint_amber_bg));
        tips.add(new HealthTip("Prevention", "Wash hands, skip the antibiotics",
                "Most coughs and colds are viral. Antibiotics will not help and can cause resistance.",
                "Antibiotic resistance is one of the biggest health threats today.\n\n"
                        + "• Wash hands for 20 seconds with soap, especially before eating.\n"
                        + "• Only take antibiotics prescribed by a doctor, and finish the full course.\n"
                        + "• Never share leftover antibiotics.\n"
                        + "• Rest, fluids and paracetamol are enough for most colds.",
                3, R.drawable.ic_shield, R.color.tint_teal, R.color.tint_teal_bg));
        tips.add(new HealthTip("Nutrition", "Drink before you are thirsty",
                "Aim for 8 glasses a day, more in summer. Pale yellow urine means you are on track.",
                "Dehydration causes headaches, tiredness and kidney stones.\n\n"
                        + "• Keep a bottle with you and refill it twice a day.\n"
                        + "• Start the morning with a glass of water.\n"
                        + "• In heat or after diarrhoea, use ORS to replace salts.\n"
                        + "• Fruits like watermelon and oranges count too.",
                2, R.drawable.ic_blood, R.color.tint_blue, R.color.tint_blue_bg));
        tips.add(new HealthTip("Prevention", "Yearly check-ups catch problems early",
                "A yearly CBC, sugar and lipid test can spot silent problems before they grow.",
                "Many conditions like diabetes and high cholesterol show no early symptoms.\n\n"
                        + "• After 30, test fasting sugar and lipid profile once a year.\n"
                        + "• Get a CBC to check for anaemia, especially women and children.\n"
                        + "• Check Vitamin D if you feel tired or have body aches.\n"
                        + "• Book these tests directly from the Lab Tests section.",
                3, R.drawable.ic_report, R.color.tint_green, R.color.tint_green_bg));
        return tips;
    }
}
