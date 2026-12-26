# UI-автотесты: Books to Scrape и Wikipedia

Учебный проект на Java 17+, Maven 3.9 и TestNG 7.11.0. Веб-тесты используют Selenium 4.40.0, мобильные — Appium Java Client 10.1.0. Драйвер браузера подбирает встроенный Selenium Manager. Нужен доступ к интернету.

## Веб: быстрый старт

Установите JDK, Maven и Edge или Chrome. Откройте терминал в каталоге с `pom.xml`:

```powershell
java -version
mvn -v
mvn clean test
```

По умолчанию запускается только Edge без окна. Первый запуск скачивает зависимости и драйвер. Для демонстрации или смены браузера:

```powershell
mvn test -Dheadless=false
mvn test -Dbrowser=chrome
mvn test '-Dtest=CatalogTest#detailsMatchCatalog' -Dheadless=false
```

Цель — [Books to Scrape](https://books.toscrape.com/). Параметр `-DbaseUrl=https://books.toscrape.com/` позволяет указать зеркало с той же разметкой и данными. Это статический учебный каталог: тесты опираются на известный состав выдачи.

| Сценарий | Ожидаемый результат |
|---|---|
| Открыть каталог | All products, 20 карточек |
| Выбрать Travel и Poetry (DataProvider) | Заголовок раздела и первая книга соответствуют категории |
| Перейти вперёд | Page 2 of 50, первая книга изменилась |
| Вернуться назад | Page 1 of 50, исходная книга вернулась |
| Открыть первую книгу | Название и цена совпадают с каталогом, UPC — a897fe39b1053632 |
| Вернуться из карточки по хлебным крошкам | Снова Travel, 11 книг |

## Wikipedia: запуск без локального Android SDK

Выложите содержимое проекта в корень репозитория GitHub вместе с `.github`. В основной ветке откройте **Actions → Wikipedia Android → Run workflow**. Если Actions отключены, потребуется их разрешить. Задание использует Linux runner с KVM, эмулятор API 34, стабильный APK Wikimedia и локальный для runner сервер Appium. В приватном репозитории проверьте доступные минуты Actions. Скачайте `wikipedia-results` из Artifacts: там отчёты и журнал сервера, если он стартовал. Это конфигурация для запуска, а не подтверждение успешного прогона.

## Wikipedia: локальный запуск

1. Установите Node.js 24 с npm, JDK 17 или 21 и Android SDK (Platform-Tools, Build-Tools, Command-line Tools). Укажите `JAVA_HOME` и `ANDROID_HOME`, добавьте `platform-tools` в PATH. Для эмулятора создайте в Android Studio → Device Manager виртуальный Pixel, Android 14 / API 34, Google APIs, English (US), и запустите его. Альтернатива — отдельный Android-телефон с включённой USB-отладкой и подтверждённым подключением к этому ПК.
2. Оставьте одно разблокированное устройство с интернетом. Проверьте, что `adb devices` показывает статус `device`. Скачайте [официальный APK 50626](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk) в текущую папку. На чистом устройстве выполните:

```powershell
adb install -g wikipedia-50626-r-2026-12-16.apk
adb shell pm path org.wikipedia
```

Для воспроизведения используйте именно сборку 50626 и английский интерфейс Android. На первом запуске тест проходит три вводных экрана, пропускает выбор интересов и закрывает предложение установить виджет. При повторном запуске он переходит к поиску из Home. Если Wikipedia уже настроена, выберите English первым языком поиска. Тесты перезапускают приложение без очистки данных и могут оставить историю поиска. Используйте тестовое устройство без личных данных.

3. Один раз установите сервер и драйвер, затем запустите сервер в первом терминале:

```powershell
npm install -g appium@3.2.0
appium driver install --source=npm appium-uiautomator2-driver@6.7.0
appium driver doctor uiautomator2
appium --address 127.0.0.1 --port 4723
```

4. Во втором терминале в папке проекта выполните:

```powershell
curl.exe http://127.0.0.1:4723/status
mvn -Pmobile test
```

Чтобы выбрать устройство или другой адрес сервера: `mvn -Pmobile test -Dudid=emulator-5554 '-DappiumUrl=http://127.0.0.1:4723'`. Подставьте серийный номер из `adb devices`. Команда `mvn -Pall test` запускает обе группы. После работы остановите сервер сочетанием Ctrl+C.

| Сценарий | Ожидаемый результат |
|---|---|
| Открыть поиск | Поле в фокусе, кнопки очистки нет |
| Ввести Eiffel Tow | Среди результатов есть Eiffel Tower |
| Заменить Earth на Saturn | Появляется Saturn, прежний результат Earth исчезает |
| Найти и открыть Mount Everest | Текст Mount Everest виден внутри WebView статьи, а не только в выдаче |

При `Connection refused` проверьте адрес сервера и `/status`. При таймауте проверьте язык поиска, доступ к Wikipedia, открытые диалоги и версию APK. Для диагностики сравните дерево в Appium Inspector с локаторами `WikipediaScreen`.

## Структура и отчёты

В `src/test/java/pages` находятся Page Objects и явные ожидания, в `src/test/java/tests` — сценарии, проверки и управление сессиями. Каждый тест получает новый драйвер; `@AfterMethod(alwaysRun = true)` завершает сессию. Пакеты `web` и `mobile` выбираются Maven Surefire.

После запуска откройте `target/surefire-reports/index.html` или `emailable-report.html`. Для CI доступны `TEST-*.xml`. Сохраните нужный отчёт до следующего `clean`.

Проверено локально: Windows 11, JDK 21.0.11, Maven 3.9.16. Результаты отдельных запусков:

| Окружение | Проверок | Ошибок и падений | Пропущено |
|---|---:|---:|---:|
| Edge 159.0.4402.78 headless | 7 | 0 | 0 |
| Pixel 6, Android 14 API 34 Google APIs x86_64, Wikipedia 50626, Appium 3.2.0, UiAutomator2 6.7.0 | 4 | 0 | 0 |

Сценарий открытия Mount Everest дополнительно проверен с первого запуска приложения. Chrome и GitHub Actions не проверялись.
