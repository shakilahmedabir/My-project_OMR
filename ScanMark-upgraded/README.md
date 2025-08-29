# ScanMark (Starter)

Android (Kotlin + Jetpack Compose) skeleton for an offline-first OMR scanning & grading app.

## What's included
- Compose UI: Home + OMR Preference form
- PDF generator for customizable OMR sheet (A4)
- Room entities (Exam, Student, AnswerKey, ScanResult, Template)
- Share utilities (FileProvider, PDF/CSV sharing)
- ReportBuilder (summary PDF + CSV string)
- WorkManager stub for Drive sync
- Camera & OMR processing placeholders (wire up CameraX + OpenCV)

## Run
1. Open in Android Studio (Koala+).
2. Sync Gradle.
3. Run on device.

## Next steps
- Implement CameraScreen with CameraX and call `OmrProcessor.process(bitmap)`.
- Replace OmrProcessor with OpenCV pipeline.
- Add barcode/QR on OMR PDF and decode in scanner using ML Kit.
