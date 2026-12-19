# Chess M3 — Material 3 Expressive Client for Chess.com

Нативная оболочка на **Jetpack Compose + Material 3** поверх WebView с глубокой инъекцией динамической палитры **Material You**, очисткой визуального шума и живой настройкой интерфейса без перезагрузки партии.

## Как получить готовый `.apk` за 2 минуты (без Android Studio)

1. Создайте новый пустой репозиторий на [GitHub](https://github.com/new) (можно приватный).
2. Распакуйте этот архив и загрузите все файлы из папки `ChessM3` (включая `.github/workflows/build-apk.yml`) в корень репозитория.
3. Откройте вкладку **Actions** → выберите **Build ChessM3 APK** (если сборка не стартовала сама, нажмите **Run workflow**).
4. Через 2–3 минуты внизу завершённой сборки появится артефакт **ChessM3-Material3-APK** — скачайте его, распакуйте и установите `app-debug.apk` на смартфон.

## Сборка локально в Android Studio

1. Откройте папку `ChessM3` в **Android Studio Ladybug / Meerkat** (JDK 17).
2. Дождитесь синхронизации Gradle.
3. Выберите **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
