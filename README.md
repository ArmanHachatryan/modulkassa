# Modullkassa-autotests
***
###### Settings:

    Language: Java
    Build system: Gradle
    JDK: corretto-17.0.14
    Gradle DSL: Kotlin
    Gradle distribution: Wrapper
    Gradle version: 8.4

***
###### Горячие клавиши

    Удалять лишние import (ctrl + alt + O)
    Форматирование кода (ctrl + alt + L)
    Установить курсор на нескольких полях (ctrl + alt + shift + j)

***
### Прогон автотестов и получение Allure отчета

    1. Gradle -> Tasks -> clean (очистка артефактов)
    2. Gradle -> Tasks -> verification -> test (запуск всех тестов)
    3. Gradle -> Tasks -> allureReport (генерация index.html отчета,
    путь в котором этот отчет был сохранен указан будет указан в консоли, обычно находится по пути
    E:\Repositories\ui-mk-tests\build\reports\allure-report\allureReport).
    Или allureServe для запуска отчета в браузере (не забывать остановаливать процесс когда он не нужен)

***
### Дополнительные настройки

    Установить Lombok:
        File -> Settings -> Plugins.
        Найти плагин Lombok и установите его
        Перезапустите IDEA
    Включить обработку аннотаций:
        File -> Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors.
        Включить опцию Enable annotation processing.

    resources/junit-platform.properties - настройки парарельности запуска тестов
    resources/logback.xml - настройка вывода логов