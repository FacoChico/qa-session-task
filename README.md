# UI-тесты Books to Scrape и Wikipedia

Проект содержит веб-тесты учебного каталога [Books to Scrape](https://books.toscrape.com/) и мобильные тесты официального Android-приложения
Wikipedia. Для обоих наборов нужен доступ к интернету.

| Набор   | Сценарий                               | Проверка                                                                        |
|---------|----------------------------------------|---------------------------------------------------------------------------------|
| Веб     | Открытие каталога                      | Заголовок, 20 видимых книг, загрузка обложки и цена первой книги                |
| Веб     | Переход в категорию Travel             | Заголовок, адрес категории и наличие ожидаемой книги                            |
| Веб     | Открытие карточки A Light in the Attic | Название, цена и остаток на складе                                              |
| Веб     | Переход на вторую страницу и обратно   | Номера страниц, новый набор книг и восстановление исходного списка              |
| Android | Запуск приложения                      | Вкладка Community и сфокусированное поле Search Wikipedia при переходе к поиску |
| Android | Поиск по слову Selenium                | Результат Selenium (software) и заголовок открытой статьи                       |
| Android | Открытие статьи по ссылке и прокрутка  | Раздел Components появляется на экране после прокрутки                          |

Классы сценариев находятся в `src/test/java/qa/tests`, объекты страниц и экранов — в `src/test/java/qa/pages`. Каждый тест запускается в отдельной
сессии. Maven Surefire выполняет TestNG 7.11.0. Веб-набор использует Selenium 4.43.0, мобильный — Appium Java Client 10.1.1.

## Веб-тесты

1. Установите JDK 17, Maven 3.9 и Google Chrome. Клонируйте репозиторий и откройте каталог с `pom.xml`.
2. Проверьте, что Maven использует нужный JDK, и запустите веб-набор.

   ```bash
   mvn -version
   mvn test -Pweb
   ```

Chrome запускается без окна. При первом запуске Selenium Manager скачивает совместимый ChromeDriver. Проверено на macOS 15.7.4 (Apple Silicon), JDK
17.0.9, Maven 3.9.4, Chrome 159.0.8154.59 и ChromeDriver 159.0.8154.107.

## Мобильные тесты

Проверено на том же JDK и Maven, с Node.js 20.13.1 и npm 10.5.2, Appium 2.19.0, UiAutomator2 4.2.9, Android SDK Command-line Tools 7.0, Platform-Tools
34.0.1, Build-Tools 33.0.2, Android Emulator 32.1.12 и 37.3.10, образом Android 11 (API 30, Google APIs, ARM64, ревизия 11). Устройство — отдельный
AVD Pixel 5 с английским языком системы. Тесты сбрасывают данные Wikipedia перед каждой сессией, поэтому следует использовать выделенный эмулятор.

1. Установите [Node.js с npm](https://nodejs.org/en/download) и Android SDK Command-line Tools через SDK Manager в Android Studio. Добавьте
   инструменты в `PATH`. Пример для macOS с типовым расположением SDK и Command-line Tools 7.0.

   ```bash
   export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
   export ANDROID_HOME="$HOME/Library/Android/sdk"
   export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/7.0/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
   sdkmanager --install platform-tools emulator 'build-tools;33.0.2' 'system-images;android-30;google_apis;arm64-v8a'
   ```

   Для другой установленной версии Command-line Tools укажите её каталог вместо `7.0`. Если часть пакетов SDK уже установлена, укажите в команде
   только недостающие. При установке подтвердите лицензии нужных пакетов по запросу `sdkmanager`.

2. Создайте и запустите AVD. Команды приведены для Apple Silicon.

   ```bash
   printf 'no\n' | avdmanager create avd --name QA_Wikipedia_API_30 \
     --package 'system-images;android-30;google_apis;arm64-v8a' --device pixel_5
   emulator -avd QA_Wikipedia_API_30 -port 5560 -no-window -no-audio -no-snapshot \
     -gpu swiftshader_indirect -memory 1536 -cores 2 &
   adb -s emulator-5560 wait-for-device
   adb devices -l
   adb -s emulator-5560 shell getprop sys.boot_completed
   ```

   Дождитесь значения `1` у `sys.boot_completed` перед установкой приложения. Если порт 5560 занят, выберите свободный чётный порт и используйте
   соответствующий serial во всех командах.

3. Загрузите и установите проверенную версию Wikipedia 50625-r-2026-12-14
   из [каталога стабильных APK Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/).

   ```bash
   curl -fL -o wikipedia-50625-r-2026-12-14.apk \
     https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50625-r-2026-12-14.apk
   adb -s emulator-5560 install -r wikipedia-50625-r-2026-12-14.apk
   ```

4. Установите Appium через npm в отдельный каталог. Запустите сервер и оставьте его работать до конца прогона.

   ```bash
   export QA_APPIUM_DIR="$(mktemp -d)"
   export APPIUM_HOME="$QA_APPIUM_DIR/extensions"
   export PATH="$QA_APPIUM_DIR/bin:$PATH"
   npm install --global --prefix "$QA_APPIUM_DIR" appium@2.19.0
   appium driver install uiautomator2@4.2.9
   appium driver doctor uiautomator2
   appium --address 127.0.0.1 --port 4723
   ```

5. В другом терминале из корня проекта проверьте готовность Appium и запустите мобильный набор. При необходимости задайте тот же `JAVA_HOME` для
   Maven.

   ```bash
   curl -fsS http://127.0.0.1:4723/status
   mvn test -Pmobile -Dandroid.udid=emulator-5560
   ```

   Capabilities задаются в `WikipediaTest`. Используются Android, UiAutomator2, указанный serial, пакет `org.wikipedia` и activity
   `org.wikipedia.main.MainActivity`. Начальные экраны Wikipedia обрабатываются при запуске тестов.

## Параметры запуска

| Параметр Maven | Значение по умолчанию | Назначение |
| --- | --- | --- |
| `-Dweb.url` | `https://books.toscrape.com/` | Адрес каталога |
| `-Dappium.url` | `http://127.0.0.1:4723` | Адрес локального сервера Appium |
| `-Dandroid.udid` | Обязательный для Android | Serial тестового устройства из `adb devices -l` |
| `-Dui.timeoutSeconds` | `20` | Время явного ожидания элемента в секундах |

## Результаты

Отчёты сохраняются в `target/surefire-reports/web/` и `target/surefire-reports/mobile/`. В каждом каталоге есть HTML-отчёт TestNG `index.html`, XML
TestNG `testng-results.xml` и отчёт Surefire `TEST-*.xml`.

Пример консольной сводки Surefire из проверочных прогонов.

```text
$ mvn test -Pweb
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
$ mvn test -Pmobile -Dandroid.udid=emulator-5560
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```
