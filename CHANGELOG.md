# Changelog

## 1.1: On-device AI

### Added
- **ML chatbot**: on-device intent classifier (TF-IDF char n-grams + Logistic Regression) trained on an English + Roman Urdu dataset.
  - `ml/` training pipeline: `build_dataset.py`, `train_chatbot.py`, `train_chatbot.ipynb`, dataset, `model_report.txt`
  - `app/src/main/assets/chatbot/intent_model.txt`: exported model
  - `ml/IntentModel.java` (pure Java inference), `ml/IntentClassifier.java` (asset loader)
- **Paper report scanning** with Google ML Kit text recognition (on-device, offline)
  - `diagnostics/ScanReportActivity.java`, `activity_scan_report.xml`, `item_scan_value.xml`
  - `utils/ReportParser.java`: rebuilds table rows from OCR lines and extracts value, unit and range for 30+ lab parameters
  - `res/xml/file_paths.xml` + FileProvider for camera photos
  - Icons: `ic_scan`, `ic_camera`, `ic_image`; scan animation drawables
- Unit tests: `IntentModelTest`, `ChatbotEngineTest`, `ReportParserTest`

### Changed
- `ChatbotEngine`: hybrid flow (safety rules → ML model → keyword rules → fallback), returns `Reply` with intent and confidence
- `ChatbotActivity`, `ChatAdapter`, `ChatMessage`: preload the model, show `ML · intent %` under bot replies
- `ReportGenerator`: shared page renderer; new `generateFromScan()` (results page + original photo page)
- `DBHelperUtils`: database version 2, `reports.source` and `reports.extracted_text`; `onUpgrade` now migrates with `ALTER TABLE` instead of dropping tables
- `Report`, `LabManager`, `ReportAdapter`, `item_report.xml`: Lab / Scanned badge
- `ViewReportActivity` + `activity_list.xml`: "Scan paper report" button
- `AndroidManifest.xml`: `ScanReportActivity` and FileProvider
- `app/build.gradle.kts`: ML Kit dependency, version 1.1 (code 2)

### Removed
- Nothing. All earlier features work as before.
