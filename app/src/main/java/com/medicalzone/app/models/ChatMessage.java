package com.medicalzone.app.models;

/** Single chatbot bubble. */
public class ChatMessage {
    public static final int BOT = 0;
    public static final int USER = 1;
    public static final int TYPING = 2;

    public final int sender;
    public final String text;
    public final long time;
    /** Optional caption under the bubble, e.g. "ML · fever 92%". */
    public final String meta;

    public ChatMessage(int sender, String text) {
        this(sender, text, null);
    }

    public ChatMessage(int sender, String text, String meta) {
        this.sender = sender;
        this.text = text;
        this.meta = meta;
        this.time = System.currentTimeMillis();
    }
}
