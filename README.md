# CheckApp

Android-приложение для быстрой проверки состава продуктов и косметики прямо в магазине. Находит пищевые добавки (E-коды) и косметические ингредиенты, показывает их статус и влияние на здоровье, а также работает локально на устройстве без интернета.

## Скриншоты

<img width="150" height="300" alt="изображение" src="https://github.com/user-attachments/assets/e3cf7bc0-50d5-45e1-8bcc-1eb4dce221e2" />
<img width="150" height="300" alt="изображение" src="https://github.com/user-attachments/assets/70446c02-7407-4dac-ba5c-4ebced4b6440" />
<img width="150" height="300" alt="изображение" src="https://github.com/user-attachments/assets/99bc0811-3b56-4249-973c-c67e3901b65c" />
<img width="150" height="300" alt="изображение" src="https://github.com/user-attachments/assets/a27deec6-7cc5-4fd8-8619-66a390a7421e" />
<img width="150" height="300" alt="изображение" src="https://github.com/user-attachments/assets/05b9f48e-23c5-4afe-aef1-3adc83464315" />
<img width="150" height="300" alt="изображение" src="https://github.com/user-attachments/assets/2497eed3-abfc-4357-9fbc-83eab1f54838" />

## Возможности

### Распознавание и проверка состава
- Фото или галерея: сфотографируйте состав или выберите картинку из галереи (`OCRActivity`) — текст распознаётся через Google ML Kit (`TextRecognition`) и очищается регулярными выражениями перед проверкой.
- Ввод списка компонентов (`ManualInputActivity`): введите или вставьте состав вручную (например, названия, E-коды или косметические компоненты) и нажмите «Проверить состав».
- Сводный вердикт и разбор (`ResultActivity`): определяет общий статус состава (`БЕЗОПАСНЫЙ СОСТАВ`, `ЕСТЬ ВРЕДНЫЕ ДОБАВКИ / КОМПОНЕНТЫ`, `ЕСТЬ ОПАСНЫЕ ДОБАВКИ / КОМПОНЕНТЫ` или `НЕ РАСПОЗНАНО`) и выводит список найденных веществ с описанием.

### Справочник и карточка компонента
- Поиск по базе (`MainActivity`): мгновенная фильтрация записей при вводе текста в поле поиска (`searchEditText`) через `LIKE` в Room.
- Детальный просмотр (`AdditiveDetailActivity`): открывает экран с названием, кодом (если есть), цветовым статусом и подробным описанием компонента.
- Справка и информация (`SecondActivity`): стартовый экран с выбором режима и нижними шторками (`BottomSheetDialog`) «Инструкция» и «О приложении».

### База данных и категории
- Локальное хранилище Room (`additives_database`, версия 3): при первом создании базы данные загружаются из `app/src/main/assets/additives.json` в фоновом потоке (`Dispatchers.IO`).
- Два типа записей (`category`): `FOOD` (пищевые добавки с кодом и названием) и `COSMETIC` (косметические компоненты без E-кода).
- Цветовая индикация статуса (`legality`): зелёный — безопасен/разрешён, оранжевый — вреден, красный — опасен/запрещён.

## Как это работает

```text
SecondActivity (выбор способа)
 ├── OCRActivity (камера / галерея) ──► ML Kit OCR + очистка текста ──┐
 └── ManualInputActivity (ручной ввод) ───────────────────────────────┼──► ResultActivity
                                                                     │         │
                                                                     ▼         ▼
                                                                Room DB    Вердикт + список
                                                            (additives.json) (ResultDetailAdapter)
```

## Ограничения
- Качество OCR зависит от освещения, резкости, шрифта и бликов на упаковке. Текущий `TextRecognizerOptions.DEFAULT_OPTIONS` ориентирован на латиницу, а фильтр в `OCRActivity` оставляет только латинские буквы, цифры и пробелы (`[^a-zA-Z0-9 ]`) — кириллические названия с фото могут отсекаться при распознавании.
- Поиск в `ResultActivity` проверяет вхождение строки (`contains`) без учёта границ слов и морфологии, поэтому короткие строки или части слов могут давать неточные срабатывания.
- В `additives.json` встречаются дубликаты записей (например, по коду или названию), а полем первичного ключа в сущности `Additive` выступает `name` (`OnConflictStrategy.REPLACE` при заполнении базы).
- Справочник носит информационный характер и не заменяет консультацию врача или специалиста.
- Для работы с камерой и файлами используется `FileProvider` (`${applicationId}.provider`) и `ActivityResultContracts.TakePicture` — лучше проверять на реальном устройстве.

## Приватность
База компонентов и логика анализа работают локально в приложении на устройстве. Фотографии во временную папку приложения (`getExternalFilesDir(Environment.DIRECTORY_PICTURES)`) создаются для съёмки через `FileProvider`, а данные из базы не отправляются на внешние серверы.

## Стек
- Kotlin (`jvmTarget = 11`), ViewBinding, XML-разметки (`AppCompat`, `ConstraintLayout`, `RecyclerView`, `CardView`, `Material`)
- Room (`room-runtime`, `room-ktx`, `room-compiler` через `kapt`) и `org.json.JSONArray` для предзаполнения из `assets/additives.json`
- Google ML Kit Text Recognition (`com.google.mlkit:text-recognition:16.0.1`) и корутины (`kotlinx-coroutines-android`)
- В зависимостях проекта также подключены `Hilt` и `tess-two`
- `minSdk = 24`, `targetSdk = 34`, `compileSdk = 35`, Gradle 8.13.2 / AGP 8.13.2

## Структура проекта

```text
app/src/main/
├── assets/
│   └── additives.json             база пищевых добавок (FOOD) и косметики (COSMETIC)
├── java/com/benefind/checkapp/
│   ├── SecondActivity.kt          главный экран выбора режима, инструкция и «О приложении»
│   ├── OCRActivity.kt             съёмка/выбор фото, ML Kit и очистка текста
│   ├── ManualInputActivity.kt     экран ручного ввода состава
│   ├── ResultActivity.kt          анализ состава, расчёт вердикта и вывод результатов
│   ├── ResultDetailAdapter.kt     адаптер списка найденных компонентов на экране результата
│   ├── MainActivity.kt            справочник компонентов с живым поиском
│   ├── AdditiveAdapter.kt         адаптер списка справочника с цветовыми статусами
│   ├── AdditiveDetailActivity.kt  детальная карточка добавки или ингредиента
│   ├── Entity.kt                  сущность Room (Additive)
│   ├── AdditiveDao.kt             DAO-запросы (выборка, поиск по подстроке, вставка)
│   └── AppDatabase.kt             конфигурация Room и предзаполнение из additives.json
└── res/
    ├── drawable/                  векторные иконки, селекторы и формы кнопок/контейнеров
    ├── font/                      семейство шрифтов Geologica
    ├── layout/                    XML-макеты экранов, элементов списков и bottom sheet
    ├── values/                    цвета, темы, стили и строки
    └── xml/                       provider_paths.xml и правила резервного копирования
```

## Сборка и запуск
Можно установить готовый `.apk` из раздела Releases или собрать проект в Android Studio.

1. Склонируйте репозиторий: `git clone <url-репозитория>`
2. Откройте проект в Android Studio и дождитесь синхронизации Gradle (`./gradlew` / Gradle 8.13).
3. Подключите Android-смартфон по USB или запустите эмулятор.
4. Нажмите **Run** (или выполните сборку через Gradle).

Сборка release-версии: **Build → Generate Signed App Bundle / APK** (в `app/build.gradle.kts` для `release` сейчас отключён `isMinifyEnabled`, при публикации понадобится настроить ключ подписи и правила `proguard-rules.pro`).

## Идеи на будущее
- Поддержка распознавания кириллицы в OCR и ручное редактирование распознанного текста перед анализом
- Улучшение парсера состава (разделение по разделителям, учёт границ слов и опечаток)
- Устранение дублей в `additives.json` и фильтрация по категориям (`FOOD` / `COSMETIC`) и статусам безопасности
- Наведение порядка в зависимостях (`Hilt`, `tess-two`) и покрытие логики поиска/анализа unit- и instrumented-тестами
