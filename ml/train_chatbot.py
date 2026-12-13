"""
Trains the MedicalZone chatbot intent classifier and exports it for the app.

Model:    TF-IDF over character n-grams (2-4, inside word boundaries) + word unigrams
          -> multinomial Logistic Regression (scikit-learn).
Why char n-grams: Roman Urdu has no fixed spelling (bukhar / bukhaar / bukar);
          shared n-grams let the model recognise spelling variants it never saw.
Output:   ../app/src/main/assets/chatbot/intent_model.txt  (plain text, read by IntentModel.java)
          model_report.txt                                   (accuracy on the hand-written test set)

Run:  pip install scikit-learn pandas
      python build_dataset.py && python train_chatbot.py
"""
import math
import os
import re

import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, classification_report

NGRAM_MIN, NGRAM_MAX = 2, 4
MAX_FEATURES = 6000
OUT = os.path.join("..", "app", "src", "main", "assets", "chatbot", "intent_model.txt")


def normalize(text):
    """Must match IntentModel.normalize() in Java exactly."""
    text = text.lower()
    text = re.sub(r"[^a-z0-9]+", " ", text)
    return text.strip()


def features(text):
    """Must match IntentModel.features() in Java exactly."""
    out = []
    for word in normalize(text).split(" "):
        if not word:
            continue
        out.append("w:" + word)
        padded = " " + word + " "
        for n in range(NGRAM_MIN, NGRAM_MAX + 1):
            for i in range(0, len(padded) - n + 1):
                out.append(padded[i:i + n])
    return out


def main():
    train = pd.read_csv("dataset/intents.csv")
    test = pd.read_csv("dataset/intents_test.csv")

    vec = TfidfVectorizer(analyzer=features, sublinear_tf=True, norm="l2", max_features=MAX_FEATURES)
    x_train = vec.fit_transform(train.text)
    clf = LogisticRegression(C=8.0, max_iter=3000, class_weight="balanced")
    clf.fit(x_train, train.label)

    pred = clf.predict(vec.transform(test.text))
    acc = accuracy_score(test.label, pred)
    report = classification_report(test.label, pred, zero_division=0)
    with open("model_report.txt", "w") as f:
        f.write("MedicalZone chatbot intent model\n")
        f.write(f"Training sentences: {len(train)} | Test sentences (hand-written, unseen): {len(test)}\n")
        f.write(f"Classes: {len(clf.classes_)} | Features: {len(vec.vocabulary_)}\n")
        f.write(f"Test accuracy: {acc:.3f}\n\n")
        f.write(report)
        f.write("\nMisclassified test sentences:\n")
        for t, y, p in zip(test.text, test.label, pred):
            if y != p:
                f.write(f"  '{t}'  expected={y}  predicted={p}\n")
    print(open("model_report.txt").read())

    # Export: plain text so the Android side needs no JSON or ML library.
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    vocab = sorted(vec.vocabulary_.items(), key=lambda kv: kv[1])
    with open(OUT, "w", encoding="utf-8") as f:
        f.write("MZINTENT\t1\n")
        f.write(f"ngram\t{NGRAM_MIN}\t{NGRAM_MAX}\n")
        f.write("classes\t" + "\t".join(clf.classes_) + "\n")
        f.write("bias\t" + "\t".join(f"{b:.5f}" for b in clf.intercept_) + "\n")
        f.write(f"features\t{len(vocab)}\n")
        for term, idx in vocab:
            weights = ",".join(f"{w:.4f}" for w in clf.coef_[:, idx])
            f.write(f"{term}\t{vec.idf_[idx]:.5f}\t{weights}\n")
    print("exported", OUT, os.path.getsize(OUT) // 1024, "KB")

    # Reference predictions used to verify the Java port.
    with open("reference_predictions.tsv", "w") as f:
        probs = clf.predict_proba(vec.transform(test.text))
        for t, row in zip(test.text, probs):
            k = int(np.argmax(row))
            f.write(f"{t}\t{clf.classes_[k]}\t{row[k]:.4f}\n")


if __name__ == "__main__":
    main()
