package com.medicalzone.app.ml;

import android.content.Context;

import java.io.InputStream;

/**
 * Loads the bundled chatbot model from assets once and shares it.
 * If the asset is missing or broken, the chatbot keeps working on keyword rules.
 */
public final class IntentClassifier {
    public static final String ASSET = "chatbot/intent_model.txt";

    private static volatile IntentModel model;
    private static volatile boolean failed;

    private IntentClassifier() { }

    /** Loads the model on a background thread so the chat screen opens instantly. */
    public static void preload(Context context) {
        if (model != null || failed) return;
        final Context app = context.getApplicationContext();
        new Thread(() -> get(app), "intent-model-loader").start();
    }

    /** @return the model, or null when it could not be loaded. */
    public static IntentModel get(Context context) {
        if (model == null && !failed) {
            synchronized (IntentClassifier.class) {
                if (model == null && !failed) {
                    try (InputStream in = context.getAssets().open(ASSET)) {
                        model = IntentModel.load(in);
                    } catch (Exception e) {
                        failed = true;
                    }
                }
            }
        }
        return model;
    }

    /** The model if it is already loaded; never blocks. */
    public static IntentModel peek() {
        return model;
    }
}
