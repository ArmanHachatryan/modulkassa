# Modullkassa-autotests API&UI

***

###### Установка:

    0. Установить IntelliJ IDEA простую бесплатную версию
    1. Склонировать репозиторий к себе локально на ПК
    2. Установить JDK Amazon corretto-17.0.14 внутри IDEA или отдельно
    3. Настройте переменные среды:
        Откройте "Панель управления" → "Система" → "Дополнительные параметры системы" → "Переменные среды"
        В системных переменных создайте или измените:
        JAVA_HOME - укажите путь к папке JDK (например, C:\Program Files\Java\jdk-17)
        Добавьте в Path путь к bin (например, %JAVA_HOME%\bin)

    4. Установить Lombok и включить его:
        File -> Settings -> Plugins.
        Найти плагин Lombok и установите его
        Перезапустите IDEA
        Включить обработку аннотаций:
            File -> Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors.
            Включить опцию Enable annotation processing.

***

###### Settings:

    Language: Java
    Build system: Gradle
    JDK: corretto-17.0.14
    Gradle DSL: Kotlin
    Gradle distribution: Wrapper
    Gradle version: 8.4

***

### Дополнительные настройки IDEA для работы

    Не обязательно: Настроить автоформатирование кода: 
        Включить замену * при импортах на классы:
            File -> Settings -> Editor -> Code Style -> Java -> вкладка Imports
                - Class count to use import with '*': -> 500
                - Names count to use static import with '*': -> 500

        Включаем табы вместо пробелов:
            File -> Settings -> Editor -> Code Style -> Java
                - Use tab character
                - Tab and indent size = 4

        Автоформатирование и оптимизация при сохранении:
            Settings -> Tools -> Actions on Save
                - Reformat code
                - Optimize imports

        Удаление неиспользуемых импортов:
            Settings -> Editor -> General -> Auto Import
                - Optimize imports on the fly
                - Add unambiguous imports on the fly

***

### Прогон автотестов и получение Allure отчета

    1. Gradle -> Tasks -> clean (очистка артефактов)
    2. Gradle -> Tasks -> verification -> test (запуск всех тестов)
    3. Gradle -> Tasks -> allureReport (генерация index.html отчета,
    путь в котором этот отчет был сохранен указан будет указан в консоли, обычно находится по пути
    E:\Repositories\ui-mk-tests\build\reports\allure-report\allureReport).
    Или allureServe для запуска отчета в браузере (не забывать остановаливать процесс когда он не нужен)

    resources/junit-platform.properties - настройки парарельности запуска тестов
    resources/logback.xml - настройка вывода логов 
    rescources/selenide.properties - настройка библиотеки selenide

***

###### Правила работы с Gitlab

    1. Перед началом работы, создать ветку (+New Branch) от master (Remote-origin-master)
    Пример названий веток: 
        bugfix/mk-14859 - для фикса упавших тестов 
        ref/mk-14858 - для рефакторинга
        feature/mk-14857 - для написание новых тестов

    2. Выполнить задачу
    3. Открыть вкладку Commit (Alt + O)
    4. Подтвердить сделанные изменения и написать комментарий к commit.
    5. "Закомитеть" (Commit) изменения, но не "пушить" (Commit and Push) их
    6. Перейти в ветку master через Checkout
    7. Бургер-меню -> Git -> Update Project
    8. Вернуться в свою ветку через Checkout
    9. Бургер-меню -> Git -> Pull -> "пулим" ветку master в нашу
    10. Решить конфликты (если есть) и подтвердить изменения
    11. После загрузки, Бургер-меню -> Git -> Push
    12. Открыть Gitlab в браузере и "смержить" (Megre reqeust) с веткой master

***

###### Горячие клавиши

    Удалять лишние import (ctrl + alt + O)
    Форматирование кода (ctrl + alt + L)
    Установить курсор на нескольких полях (ctrl + alt + shift + j)

***

###### Полезные Git команды

    - `git reset --soft HEAD~1` - откатить commit, сохранив изменения файл перед commit
    - `git reset HEAD~1` - откатить commit и удалить из index
    - `git reset --hard HEAD~1` - удалить commit, откатив файл

    - `git restore --staged <file_name>` - убрать файл из index area, file_name - path from Repository Root