# UI-тесты Books to Scrape и Wikipedia

Проект охватывает учебный веб-каталог Books to Scrape и официальное приложение Wikipedia для Android. Тесты проверяют, что после действия пользователя
интерфейс переходит в ожидаемое состояние. Для обоих наборов требуется доступ к
интернету. [Учебный каталог Books to Scrape](https://books.toscrape.com/)

Классы с тестовыми сценариями расположены в `src/test/java/qa/tests`, объекты страниц и экранов — в `src/test/java/qa/pages`. Для каждого теста
создаётся отдельная сессия. Maven Surefire запускает сценарии через TestNG 7.11.0. Веб-набор использует Selenium 4.43.0, мобильный — Appium Java
Client 10.1.1.

## Сценарии

| Набор   | Действие                                     | Ожидаемый результат                                                                          |
|---------|----------------------------------------------|----------------------------------------------------------------------------------------------|
| Веб     | Открытие каталога                            | Отображаются заголовок и 20 книг. У первой книги указана ожидаемая цена, а обложка загружена |
| Веб     | Переход в категорию Travel                   | Адрес и заголовок соответствуют категории, в списке есть ожидаемая книга                     |
| Веб     | Открытие карточки "A Light in the Attic"     | Название, цена и остаток на складе соответствуют ожидаемым значениям                         |
| Веб     | Переход на вторую страницу и обратно         | Номер страницы и список книг меняются. При возврате восстанавливается исходный список        |
| Android | Запуск приложения и переход к поиску         | На главном экране доступна вкладка "Community", поле "Search Wikipedia" получает фокус       |
| Android | Поиск по слову "Selenium" и выбор результата | Открывается статья с заголовком "Selenium (software)"                                        |
| Android | Открытие статьи по ссылке и прокрутка        | Раздел "Components" появляется на экране после прокрутки                                     |

## Запуск веб-тестов

Для веб-набора требуются JDK 17, Maven 3.9 и Google Chrome. После клонирования репозитория команды выполняются из каталога с `pom.xml`. Вывод
`mvn -version` позволяет проверить, какой JDK использует Maven.

```bash
mvn -version
mvn test -Pweb
```

Chrome запускается без графического окна. При первом запуске Selenium Manager загружает совместимый ChromeDriver. Проверочные прогоны выполнены на
macOS 15.7.4 (Apple Silicon) с JDK 17.0.9, Maven 3.9.4, Chrome 159.0.8154.59 и ChromeDriver 159.0.8154.107.

## Запуск мобильных тестов

Мобильный набор проверен на том же JDK и Maven. Серверное окружение включало Node.js 20.13.1, npm 10.5.2, Appium 2.19.0 и UiAutomator2 4.2.9. В
Android SDK использовались Command-line Tools 7.0, Platform-Tools 34.0.1 и Build-Tools 33.0.2. Прогоны выполнены на Android Emulator 32.1.12 и 37.3.10
с образом Android 11 (API 30, Google APIs, ARM64, ревизия 11).

Для тестов используется отдельное виртуальное устройство Pixel 5 с английским языком системы. Данные Wikipedia сбрасываются перед каждой сессией.

1. **Подготовка SDK.** Для установки Appium требуются Node.js и npm. Android SDK Command-line Tools доступны через SDK Manager в Android Studio.
   Пример рассчитан на стандартный путь SDK в macOS и Command-line Tools 7.0. [Дистрибутив Node.js](https://nodejs.org/en/download)

   ```bash
   export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
   export ANDROID_HOME="$HOME/Library/Android/sdk"
   export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/7.0/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
   sdkmanager --install platform-tools emulator 'build-tools;33.0.2' 'system-images;android-30;google_apis;arm64-v8a'
   ```

   Если установлена другая версия Command-line Tools, в `PATH` указывается её каталог вместо `7.0`. В команду установки достаточно включить
   недостающие пакеты. Лицензии подтверждаются по запросу `sdkmanager`.

2. **Подготовка эмулятора.** Команды создания и запуска виртуального устройства приведены для Apple Silicon.

   ```bash
   printf 'no\n' | avdmanager create avd --name QA_Wikipedia_API_30 \
     --package 'system-images;android-30;google_apis;arm64-v8a' --device pixel_5
   emulator -avd QA_Wikipedia_API_30 -port 5560 -no-window -no-audio -no-snapshot \
     -gpu swiftshader_indirect -memory 1536 -cores 2 &
   adb -s emulator-5560 wait-for-device
   adb devices -l
   adb -s emulator-5560 shell getprop sys.boot_completed
   ```

   Приложение устанавливается после того, как `sys.boot_completed` вернёт `1`. Если порт 5560 занят, используется другой свободный чётный порт и
   соответствующий идентификатор устройства во всех командах.

3. **Установка Wikipedia.** Для проверочных прогонов использовалась версия
   50625-r-2026-12-14. [Каталог стабильных APK Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/)

   ```bash
   curl -fL -o wikipedia-50625-r-2026-12-14.apk \
     https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50625-r-2026-12-14.apk
   adb -s emulator-5560 install -r wikipedia-50625-r-2026-12-14.apk
   ```

4. **Запуск Appium.** Appium устанавливается через npm в отдельный каталог. Драйвер UiAutomator2 подключается к этой установке. Сервер работает до
   завершения прогона.

   ```bash
   export QA_APPIUM_DIR="$(mktemp -d)"
   export APPIUM_HOME="$QA_APPIUM_DIR/extensions"
   export PATH="$QA_APPIUM_DIR/bin:$PATH"
   npm install --global --prefix "$QA_APPIUM_DIR" appium@2.19.0
   appium driver install uiautomator2@4.2.9
   appium driver doctor uiautomator2
   appium --address 127.0.0.1 --port 4723
   ```

5. **Запуск тестов.** Из корня проекта в другом терминале проверяется готовность Appium и запускается профиль `mobile`. При необходимости для Maven
   задаётся тот же `JAVA_HOME`.

   ```bash
   curl -fsS http://127.0.0.1:4723/status
   mvn test -Pmobile -Dandroid.udid=emulator-5560
   ```

   Параметры сессии заданы в `WikipediaTest`. Appium использует UiAutomator2 и подключается к Android-устройству по указанному идентификатору. При
   запуске задаются пакет `org.wikipedia` и стартовая активность `org.wikipedia.main.MainActivity`. Начальные экраны обрабатываются при запуске теста.

## Параметры запуска

| Параметр Maven        | Значение по умолчанию         | Назначение                                          |
|-----------------------|-------------------------------|-----------------------------------------------------|
| `-Dweb.url`           | `https://books.toscrape.com/` | Адрес каталога                                      |
| `-Dappium.url`        | `http://127.0.0.1:4723`       | Адрес сервера Appium                                |
| `-Dandroid.udid`      | Обязательный для Android      | Идентификатор устройства из вывода `adb devices -l` |
| `-Dui.timeoutSeconds` | `20`                          | Тайм-аут явного ожидания элемента в секундах        |

## Результаты

В проверочных прогонах прошли четыре веб-теста и три мобильных теста. Ниже приведена краткая сводка Surefire.

```text
$ mvn test -Pweb
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
$ mvn test -Pmobile -Dandroid.udid=emulator-5560
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

Отчёты сохраняются отдельно для каждого профиля в `target/surefire-reports/web/` и `target/surefire-reports/mobile/`. В обоих каталогах доступны
HTML-отчёт TestNG `index.html`, XML-отчёт TestNG `testng-results.xml` и XML-отчёт Surefire `TEST-*.xml`.
