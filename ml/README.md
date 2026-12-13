# Chatbot ML model

The MZ Assistant chatbot uses a small **on-device machine learning model** to understand what the user means (the *intent*), in English and Roman Urdu.

| | |
|---|---|
| Task | Intent classification (16 classes) |
| Features | TF-IDF of character 2-4 grams (inside word boundaries) + word unigrams |
| Classifier | Multinomial Logistic Regression (scikit-learn), `class_weight="balanced"` |
| Training data | `dataset/intents.csv`: 1,723 sentences built from hand-written seeds and templates (`build_dataset.py`) |
| Test data | `dataset/intents_test.csv`: 64 hand-written sentences never used in training |
| Result | 0.984 accuracy on the test set (see `model_report.txt`) |
| App file | `app/src/main/assets/chatbot/intent_model.txt` (~570 KB, plain text) |
| Inference | `app/.../ml/IntentModel.java`, pure Java, no ML library, under 1 ms per message |

**Why character n-grams?** Roman Urdu has no fixed spelling: *bukhar, bukhaar, bukar*. Words written differently still share most of their 2-4 letter pieces, so the model recognises spellings it never saw in training.

**Intents:** emergency, greeting, fever, headache, cold_cough, stomach, blood_pressure, diabetes, skin, appointment, pharmacy, reports, diet, sleep, stress, thanks.

## How the app uses it (`ChatbotEngine`)

1. **Safety first:** emergency keywords (chest pain, saans, behoshi…) are checked before the model and always win.
2. **Model:** if the predicted intent has confidence ≥ 0.45, that intent's answer is used. The bubble shows e.g. `ML · fever 92%`.
3. **Keyword rules** as a fallback when the model is unsure.
4. **Fallback** answer asking the user to rephrase.

If the model file is missing, the chatbot still works on keyword rules.

## Retrain

```bash
cd ml
pip install scikit-learn pandas
python build_dataset.py     # edit INTENTS in this file to add sentences
python train_chatbot.py     # writes the model into app/src/main/assets/chatbot/ and model_report.txt
```
Or open `train_chatbot.ipynb` in Google Colab.

`reference_predictions.tsv` holds scikit-learn's predictions for the test set. The Java port was checked against it: same label for 64/64 sentences, probabilities equal to 4 decimal places.

**Honest limits:** the test set is small and was written by the same author as the training data, so real users will see lower accuracy. Add real user messages to the dataset to improve it.
