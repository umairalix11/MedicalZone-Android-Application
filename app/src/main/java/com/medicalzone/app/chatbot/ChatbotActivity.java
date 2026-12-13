package com.medicalzone.app.chatbot;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.ChatAdapter;
import com.medicalzone.app.database.PatientDBHelper;
import com.medicalzone.app.models.ChatMessage;
import com.medicalzone.app.ml.IntentClassifier;
import com.medicalzone.app.models.Patient;
import com.medicalzone.app.utils.ChatbotEngine;

import java.util.Locale;

/**
 * Preliminary medical Q&A. Messages are classified by the on-device ML intent model
 * (with keyword rules as a safety net), shown with quick replies and a typing indicator.
 */
public class ChatbotActivity extends BaseActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ChatbotEngine engine = new ChatbotEngine();
    private ChatAdapter adapter;
    private RecyclerView rv;
    private EditText input;
    private TextView status;
    private boolean busy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);
        setupToolbar("");
        status = findViewById(R.id.tvBotStatus);
        IntentClassifier.preload(this);

        rv = findViewById(R.id.rvChat);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        rv.setLayoutManager(lm);
        adapter = new ChatAdapter();
        rv.setAdapter(adapter);

        input = findViewById(R.id.etMessage);
        MaterialButton send = findViewById(R.id.btnSend);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { send.setEnabled(s.toString().trim().length() > 0); }
        });
        send.setOnClickListener(v -> sendTyped());
        input.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendTyped();
                return true;
            }
            return false;
        });

        ChipGroup quick = findViewById(R.id.chipQuickReplies);
        for (String q : ChatbotEngine.QUICK_REPLIES) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.item_chip_filter, quick, false);
            chip.setText(q);
            chip.setCheckable(false);
            chip.setOnClickListener(v -> ask(q));
            quick.addView(chip);
        }

        Patient p = new PatientDBHelper(this).getById(userId());
        String name = p == null ? "there" : p.firstName();
        adapter.add(new ChatMessage(ChatMessage.BOT, "Assalam o Alaikum, " + name + "! I'm MZ Assistant.\n"
                + "Tell me your symptoms or pick a topic below. " + getString(R.string.medical_disclaimer)));
    }

    private void sendTyped() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        input.setText("");
        ask(text);
    }

    private void ask(String text) {
        if (busy) return;
        busy = true;
        adapter.add(new ChatMessage(ChatMessage.USER, text));
        scroll();
        handler.postDelayed(() -> {
            adapter.add(new ChatMessage(ChatMessage.TYPING, ""));
            status.setText("typing…");
            scroll();
        }, 250);
        // Classification takes well under a millisecond, so it can run on the main thread.
        ChatbotEngine.Reply reply = engine.reply(text, IntentClassifier.peek());
        String meta = reply.fromModel
                ? String.format(Locale.US, "ML · %s %d%%", label(reply.intent), Math.round(reply.confidence * 100))
                : null;
        // Reply time grows a little with answer length, like a person typing.
        long delay = 650 + Math.min(900, reply.text.length() * 3L);
        handler.postDelayed(() -> {
            adapter.removeTyping();
            adapter.add(new ChatMessage(ChatMessage.BOT, reply.text, meta));
            status.setText("Online · on-device AI");
            scroll();
            busy = false;
        }, delay);
    }

    /** "cold_cough" -> "cold cough" */
    private static String label(String intent) {
        return intent.replace('_', ' ');
    }

    private void scroll() {
        rv.post(() -> rv.smoothScrollToPosition(Math.max(0, adapter.getItemCount() - 1)));
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
