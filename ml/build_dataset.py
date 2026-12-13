"""
Builds ml/dataset/intents.csv for the MedicalZone chatbot.

Each intent has hand-written seed sentences (English + Roman Urdu) and short
symptom phrases that are expanded with everyday sentence templates. The
held-out test set (intents_test.csv) is written by hand separately and is
never used for training.

Run:  python build_dataset.py
"""
import csv
import random

random.seed(42)

EN_WRAP = ["i have {p}", "i have {p} since yesterday", "{p} since 2 days", "what should i do for {p}",
           "my child has {p}", "suffering from {p}", "{p} please help", "i am having {p}",
           "is {p} serious", "home remedy for {p}", "{p}"]
UR_WRAP = ["mujhe {p} hai", "kal se {p} hai", "{p} ka kya ilaj hai", "mere bache ko {p} hai",
           "{p} ho raha hai", "do din se {p} hai", "ammi ko {p} hai", "{p} kya karun",
           "bohat {p} hai", "{p}"]

# phrases are wrapped with templates; sentences are used as they are
INTENTS = {
    "emergency": {
        "phrases": ["chest pain", "severe chest pain", "seene mein dard", "seena dard", "saans nahi aa rahi",
                    "breathing problem", "shortness of breath", "can't breathe", "heart attack",
                    "behoshi", "fainting", "stroke symptoms", "face drooping", "heavy bleeding",
                    "khoon nahi ruk raha", "fits", "seizure", "daura para"],
        "sentences": ["my father is unconscious", "he fainted and is not waking up", "someone collapsed",
                      "abbu behosh ho gaye hain", "saans bilkul band ho rahi hai", "left arm pain and sweating",
                      "baazu mein dard aur paseena", "call ambulance", "emergency hai", "bleeding a lot after accident",
                      "accident ho gaya hai", "i want to kill myself", "khud ko nuqsan pohanchana chahta hoon",
                      "baby is turning blue", "my mother has sudden weakness on one side"],
    },
    "greeting": {
        "phrases": [],
        "sentences": ["hi", "hello", "hey", "hello there", "hi doctor", "good morning", "good evening",
                      "good afternoon", "assalam o alaikum", "assalamualaikum", "salam", "aoa", "asalam alaikum",
                      "salam doctor sahab", "hey bot", "hello mz assistant", "kya haal hai", "kaise ho",
                      "hi there", "hello anyone there", "salam kya aap madad karenge", "hey how are you",
                      "good night", "hello sir", "adaab"],
    },
    "fever": {
        "phrases": ["fever", "high fever", "bukhar", "bukhaar", "tez bukhar", "temperature", "high temperature",
                    "body hot", "jism garam", "102 fever", "103 fever", "fever and chills", "kapkapi aur bukhar",
                    "feaver", "bukar", "halka bukhar", "viral fever", "typhoid", "dengue fever"],
        "sentences": ["my temperature is 101", "body is burning hot", "jism tap raha hai", "thermometer shows 102",
                      "bachay ka jism garam hai", "fever is not going down", "bukhar utar nahi raha",
                      "panadol kitni leni chahiye bukhar mein"],
    },
    "headache": {
        "phrases": ["headache", "severe headache", "sar dard", "sir dard", "sar mein dard", "migraine",
                    "head pain", "head is paining", "aadhe sar ka dard", "sar bhaari", "throbbing headache",
                    "head ache", "headech"],
        "sentences": ["my head hurts", "sar phat raha hai", "pain behind my eyes", "headache after screen time",
                      "har roz sar dard hota hai", "migraine attack again", "sar ghoom raha hai aur dard hai"],
    },
    "cold_cough": {
        "phrases": ["cough", "dry cough", "cold", "flu", "sore throat", "khansi", "khaansi", "zukam", "nazla",
                    "gala kharab", "gale mein dard", "runny nose", "naak beh rahi", "blocked nose", "naak band",
                    "sneezing", "cheenkein", "phlegm", "balgham", "cough and cold"],
        "sentences": ["throat is itchy and i keep coughing", "raat ko khansi barh jati hai",
                      "cold weather se zukam ho gaya", "nose is blocked and throat hurts", "awaz baith gayi hai",
                      "my voice is hoarse", "flu jaisi halat hai"],
    },
    "stomach": {
        "phrases": ["stomach pain", "stomach ache", "pait dard", "pet dard", "pait mein dard", "diarrhea",
                    "loose motion", "dast", "vomiting", "ulti", "nausea", "matli", "acidity", "heartburn",
                    "seene mein jalan", "gas", "bloating", "pait phoolna", "constipation", "qabz", "food poisoning",
                    "indigestion", "badhazmi"],
        "sentences": ["ate street food and now my stomach hurts", "khana hazam nahi hota", "baar baar bathroom jana par raha hai",
                      "ulti aur dast dono", "khane ke baad jalan hoti hai", "tummy hurts", "bachay ko dast lag gaye"],
    },
    "blood_pressure": {
        "phrases": ["high blood pressure", "low blood pressure", "bp high", "bp low", "hypertension",
                    "blood pressure", "bp", "high bp", "low bp", "bp ka masla", "bp barh gaya", "bp gir gaya"],
        "sentences": ["my bp is 150 over 95", "bp 160/100 aa raha hai", "how to control blood pressure",
                      "bp ki dawai kab leni chahiye", "chakkar aate hain bp low lagta hai", "is 140/90 high",
                      "namak kam karne se bp theek hota hai"],
    },
    "diabetes": {
        "phrases": ["diabetes", "sugar", "high sugar", "low sugar", "sugar ka masla", "blood sugar", "glucose",
                    "sugar level", "insulin", "hba1c", "sugar barh gayi", "type 2 diabetes", "fasting sugar"],
        "sentences": ["my fasting sugar is 140", "sugar 250 aa rahi hai", "is 126 fasting glucose normal",
                      "insulin kab lagani chahiye", "sugar ke mareez kya khayen", "frequent urination and thirst",
                      "baar baar pyaas lagti hai aur peshab aata hai"],
    },
    "skin": {
        "phrases": ["skin rash", "rash", "itching", "kharish", "allergy", "skin allergy", "acne", "pimples",
                    "daane", "eczema", "dry skin", "jild par daane", "hives", "red spots", "fungal infection",
                    "khujli"],
        "sentences": ["red itchy patches on arms", "chehre par daane nikal aaye", "skin peel ho rahi hai",
                      "new cream se allergy ho gayi", "hands are very dry and cracked", "jild par laal nishan"],
    },
    "appointment": {
        "phrases": [],
        "sentences": ["book an appointment", "i want to see a doctor", "how to book doctor", "doctor se milna hai",
                      "appointment kaise book karun", "book appointment with cardiologist", "need a dermatologist",
                      "find a doctor near me", "doctor ka time lena hai", "can i consult a child specialist",
                      "schedule a checkup", "checkup karwana hai", "which doctor should i see", "cancel my appointment",
                      "meri appointment kab hai", "reschedule my visit", "is the doctor available tomorrow",
                      "kal doctor available hai", "consultation fee kitni hai", "gynecologist ka appointment chahiye",
                      "i need a specialist", "book a visit", "doctor se baat karni hai", "dentist ka time chahiye",
                      "how do i make an appointment"],
    },
    "pharmacy": {
        "phrases": [],
        "sentences": ["order medicine", "i want to buy medicines", "dawai mangwani hai", "how to order panadol",
                      "is augmentin available", "medicine delivery", "dawai ghar par mil sakti hai",
                      "where is my order", "mera order kahan hai", "add to cart", "cash on delivery available",
                      "medicine price", "dawai ki qeemat", "tablet khatam ho gayi mangwani hai", "pharmacy open hai",
                      "do you deliver medicines", "need a refill", "buy vitamins", "order surbex z",
                      "kya prescription ke baghair dawai milegi", "track my medicine order", "cart kaise use karun"],
    },
    "reports": {
        "phrases": [],
        "sentences": ["show my report", "where is my lab report", "meri report kahan hai", "book a blood test",
                      "cbc test karwana hai", "lab test kaise book karun", "report download", "view pdf report",
                      "test results", "mera result aaya", "lipid profile test", "thyroid test book karna hai",
                      "scan my paper report", "purani report upload karni hai", "what does my report mean",
                      "is my hemoglobin normal", "blood test ki report", "lab tests ki list", "when will my report come",
                      "report kab tak milegi", "sugar test book karo", "urine test"],
    },
    "diet": {
        "phrases": [],
        "sentences": ["diet plan", "healthy diet", "what should i eat", "kya khana chahiye", "weight loss tips",
                      "wazan kam karna hai", "how to lose weight", "wazan barhana hai", "best food for health",
                      "healthy breakfast ideas", "nashte mein kya khayen", "how much water should i drink",
                      "pani kitna peena chahiye", "is rice bad for me", "junk food chorna hai", "protein ke liye kya khayen",
                      "obesity", "motapa kam karna hai", "nutrition tips", "fruits kaun se achay hain", "diet tips"],
    },
    "sleep": {
        "phrases": ["insomnia", "neend nahi aati", "sleep problem", "can't sleep", "raat ko neend nahi aati",
                    "tired all the time", "thakawat", "kamzori", "fatigue", "bura khwab", "neend ki kami"],
        "sentences": ["i wake up at 3 am every night", "how many hours should i sleep", "kitne ghante sona chahiye",
                      "sleeping late every day", "din bhar thaka hua mehsoos karta hoon", "neend ki goli leni chahiye"],
    },
    "stress": {
        "phrases": ["stress", "anxiety", "depression", "panic attack", "tension", "pareshani", "ghabrahat",
                    "udasi", "overthinking", "mental stress", "dil ghabrata hai", "mood off"],
        "sentences": ["i feel sad all the time", "har waqt pareshan rehta hoon", "exam ki tension hai",
                      "i feel anxious before work", "kuch acha nahi lagta", "i am very stressed", "dil bohat udaas hai",
                      "how to calm down"],
    },
    "thanks": {
        "phrases": [],
        "sentences": ["thanks", "thank you", "thank you so much", "shukriya", "bohat shukriya", "jazakallah",
                      "jazak allah khair", "thanks a lot", "ok thanks", "great thanks", "theek hai shukriya",
                      "that helped", "acha theek hai", "ok got it", "bohat acha", "thank u", "thx", "meherbani",
                      "allah hafiz", "bye", "khuda hafiz", "see you", "ok bye thanks"],
    },
}


def expand(intent, spec):
    rows = set()
    for s in spec["sentences"]:
        rows.add(s)
    if not spec["phrases"]:
        # Sentence-only intents get light polite-form variants so classes stay balanced.
        for s in spec["sentences"]:
            rows.add("please " + s)
            rows.add(s + " batao")
    for p in spec["phrases"]:
        en = random.sample(EN_WRAP, 4)
        ur = random.sample(UR_WRAP, 4)
        for w in en + ur:
            rows.add(w.format(p=p))
    return sorted(rows)


def main():
    with open("dataset/intents.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["text", "label"])
        total = 0
        for intent, spec in INTENTS.items():
            rows = expand(intent, spec)
            for r in rows:
                w.writerow([r, intent])
            total += len(rows)
            print(f"{intent:15s} {len(rows)}")
        print("total", total)


if __name__ == "__main__":
    main()
