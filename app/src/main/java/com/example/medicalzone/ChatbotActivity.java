package com.example.medicalzone;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatbotActivity extends AppCompatActivity {

    private final List<ChatMessage> messageList = new ArrayList<>();
    private ChatAdapter adapter;
    private EditText etInput;
    private final Map<String, String> knowledgeBase = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        initKnowledgeBase();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewChat);
        etInput = findViewById(R.id.etMessageInput);
        Button btnSend = findViewById(R.id.btnSend);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatAdapter(this, messageList);
        recyclerView.setAdapter(adapter);

        // Initial bot greeting
        messageList.add(new ChatMessage("Hello! I am your MedicalZone AI Assistant. Ask me about symptoms, appointments, or pharmacy. (Note: Not a medical diagnosis)", false));
        adapter.notifyItemInserted(0);

        btnSend.setOnClickListener(v -> {
            String text = etInput.getText().toString().trim();
            if (!text.isEmpty()) {
                messageList.add(new ChatMessage(text, true));
                adapter.notifyItemInserted(messageList.size() - 1);
                recyclerView.scrollToPosition(messageList.size() - 1);
                etInput.setText("");

                // Generate bot response
                String reply = getBotResponse(text);
                messageList.add(new ChatMessage(reply, false));
                adapter.notifyItemInserted(messageList.size() - 1);
                recyclerView.scrollToPosition(messageList.size() - 1);
            }
        });
    }

    private void initKnowledgeBase() {
        knowledgeBase.put("fever", "For fever, stay hydrated, rest, and consider paracetamol. If fever persists above 103°F (39°C), consult a doctor immediately.");
        knowledgeBase.put("headache", "Headaches can be caused by stress, dehydration, or lack of sleep. Rest in a quiet, dark room and drink water.");
        knowledgeBase.put("appointment", "You can easily book an appointment with our specialist doctors from the Home screen by tapping 'Doctors'.");
        knowledgeBase.put("medicine", "You can search and order medicines directly from our e-Pharmacy section on the Home screen.");
        knowledgeBase.put("doctor", "We have verified specialists in Cardiology, Dermatology, Pediatrics, and General Medicine ready to assist you.");
        knowledgeBase.put("hello", "Hello! Welcome to MedicalZone. How can I assist your health needs today?");
        knowledgeBase.put("hi", "Hi there! How can I help you?");
        knowledgeBase.put("cough", "For a cough, warm water with honey and ginger can soothe the throat. If persistent for over a week, see a doctor.");
        knowledgeBase.put("stomach", "Stomach discomfort can stem from indigestion or diet. Eat light meals and stay hydrated.");
    }

    private String getBotResponse(String input) {
        String lower = input.toLowerCase();
        for (Map.Entry<String, String> entry : knowledgeBase.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "I understand your query. As an offline assistant, I recommend discussing this with one of our qualified doctors for personalized medical advice. (Disclaimer: This chat is for informational purposes and is not a medical diagnosis.)";
    }
}
