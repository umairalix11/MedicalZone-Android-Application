package com.medicalzone.app.ml;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * On-device intent classifier: TF-IDF (character 2-4 grams + word unigrams)
 * followed by multinomial logistic regression.
 *
 * Trained offline with scikit-learn (ml/train_chatbot.py) and exported as a plain
 * text file, so inference needs no ML library. Pure Java: no Android imports,
 * which also makes it unit-testable on the JVM.
 */
public final class IntentModel {

    /** Result of one classification. */
    public static final class Prediction {
        public final String label;
        public final float confidence;

        Prediction(String label, float confidence) {
            this.label = label;
            this.confidence = confidence;
        }
    }

    private final String[] classes;
    private final float[] bias;
    private final Map<String, Integer> index;
    private final float[] idf;
    private final float[][] weights;   // [feature][class]
    private final int ngramMin;
    private final int ngramMax;

    private IntentModel(String[] classes, float[] bias, Map<String, Integer> index, float[] idf,
                        float[][] weights, int ngramMin, int ngramMax) {
        this.classes = classes;
        this.bias = bias;
        this.index = index;
        this.idf = idf;
        this.weights = weights;
        this.ngramMin = ngramMin;
        this.ngramMax = ngramMax;
    }

    public static IntentModel load(InputStream in) throws IOException {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        try {
            String header = r.readLine();
            if (header == null || !header.startsWith("MZINTENT")) throw new IOException("Not an intent model");
            String[] ngram = r.readLine().split("\t");
            int nMin = Integer.parseInt(ngram[1]);
            int nMax = Integer.parseInt(ngram[2]);
            String[] classLine = r.readLine().split("\t");
            String[] classes = new String[classLine.length - 1];
            System.arraycopy(classLine, 1, classes, 0, classes.length);
            String[] biasLine = r.readLine().split("\t");
            float[] bias = new float[classes.length];
            for (int i = 0; i < bias.length; i++) bias[i] = Float.parseFloat(biasLine[i + 1]);
            int count = Integer.parseInt(r.readLine().split("\t")[1]);

            Map<String, Integer> index = new HashMap<>(count * 2);
            float[] idf = new float[count];
            float[][] weights = new float[count][];
            for (int f = 0; f < count; f++) {
                String line = r.readLine();
                if (line == null) throw new IOException("Model file is truncated");
                // A feature may start with a space (word-boundary n-gram), so split from the right.
                int last = line.lastIndexOf('\t');
                int mid = line.lastIndexOf('\t', last - 1);
                index.put(line.substring(0, mid), f);
                idf[f] = Float.parseFloat(line.substring(mid + 1, last));
                String[] w = line.substring(last + 1).split(",");
                float[] row = new float[classes.length];
                for (int c = 0; c < row.length; c++) row[c] = Float.parseFloat(w[c]);
                weights[f] = row;
            }
            return new IntentModel(classes, bias, index, idf, weights, nMin, nMax);
        } finally {
            r.close();
        }
    }

    /** Lowercase, keep a-z and 0-9, collapse everything else to single spaces. */
    static String normalize(String text) {
        String lower = text == null ? "" : text.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        boolean space = false;
        for (int i = 0; i < lower.length(); i++) {
            char ch = lower.charAt(i);
            boolean keep = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9');
            if (keep) {
                sb.append(ch);
                space = false;
            } else if (!space) {
                sb.append(' ');
                space = true;
            }
        }
        return sb.toString().trim();
    }

    /** Same feature function as features() in train_chatbot.py. */
    List<String> features(String text) {
        List<String> out = new ArrayList<>();
        for (String word : normalize(text).split(" ")) {
            if (word.isEmpty()) continue;
            out.add("w:" + word);
            String padded = " " + word + " ";
            for (int n = ngramMin; n <= ngramMax; n++) {
                for (int i = 0; i + n <= padded.length(); i++) out.add(padded.substring(i, i + n));
            }
        }
        return out;
    }

    public Prediction predict(String text) {
        // Term counts -> sublinear tf * idf -> L2 normalisation (as sklearn TfidfVectorizer).
        Map<Integer, Integer> counts = new HashMap<>();
        for (String f : features(text)) {
            Integer idx = index.get(f);
            if (idx != null) counts.put(idx, counts.containsKey(idx) ? counts.get(idx) + 1 : 1);
        }
        if (counts.isEmpty()) return new Prediction("unknown", 0f);

        double norm = 0;
        Map<Integer, Double> x = new HashMap<>();
        for (Map.Entry<Integer, Integer> e : counts.entrySet()) {
            double v = (1 + Math.log(e.getValue())) * idf[e.getKey()];
            x.put(e.getKey(), v);
            norm += v * v;
        }
        norm = Math.sqrt(norm);

        double[] logits = new double[classes.length];
        for (int c = 0; c < logits.length; c++) logits[c] = bias[c];
        for (Map.Entry<Integer, Double> e : x.entrySet()) {
            float[] w = weights[e.getKey()];
            double v = e.getValue() / norm;
            for (int c = 0; c < logits.length; c++) logits[c] += v * w[c];
        }

        // Softmax
        double max = Double.NEGATIVE_INFINITY;
        for (double l : logits) max = Math.max(max, l);
        double sum = 0;
        int best = 0;
        for (int c = 0; c < logits.length; c++) {
            logits[c] = Math.exp(logits[c] - max);
            sum += logits[c];
            if (logits[c] > logits[best]) best = c;
        }
        return new Prediction(classes[best], (float) (logits[best] / sum));
    }

    public String[] classes() {
        return classes.clone();
    }
}
