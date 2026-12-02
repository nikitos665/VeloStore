# ВелосипедДрайв

## Запуск
Требуется JDK 17+ и Maven.

1. Откройте папку проекта в IntelliJ IDEA как Maven-проект.
2. Дождитесь загрузки зависимости SQLite JDBC.
3. Запустите `ru.velodrive.Main` или выполните `mvn package`.
4. Исполняемый JAR после сборки: `target/velodrive-app-1.0.0.jar`.

При первом запуске база `velodrive.sqlite` автоматически создаётся в `%USERPROFILE%/.velodrive/` (Windows) или `~/.velodrive/` (Linux/macOS) и заполняется данными из приложенных Excel-файлов.

## Возможности
- Вход по учётным записям из `user_import.xlsx`, просмотр каталога гостем.
- Разграничение ролей: клиент, менеджер, администратор.
- Для менеджера и администратора: поиск по текстовым полям, фильтр скидки, сортировка.
- Для администратора: добавление, редактирование и удаление товаров; удаление запрещено, если товар есть в заказе.
- Для менеджера и администратора: просмотр заказов.
- Для администратора: добавление, редактирование и удаление заказов.
- Проверки цены, остатка, скидки и количества товара в заказе.
- Стиль по заданию: Arial, белый фон, фиолетовые цвета; подсветка скидки свыше 15% и отсутствующего остатка.

## Тестовые учётные записи
Логины и пароли находятся в `user_import.xlsx`, также импортированы в SQLite. Не публикуйте их в открытом доступе.

## Структура
- `src/main/java/ru/velodrive/Main.java` — интерфейс и логика приложения.
- `src/main/resources/seed.sql` — создание нормализованной БД и импорт исходных данных.
- `src/main/resources/images/` — предоставленные изображения и иконки.

## Окно авторизации 

<img width="636" height="484" alt="image" src="https://github.com/user-attachments/assets/04afe952-fd6e-40a2-ab47-bf4d7266ceed" />

## Главное окно администратора

<img width="1280" height="749" alt="image" src="https://github.com/user-attachments/assets/b12adf5e-1468-4c9a-8069-6746c78e1984" />

## Окно добавление

<img width="455" height="396" alt="image" src="https://github.com/user-attachments/assets/031a18fa-8754-4a2d-a4c9-a1f795a55941" />

## Окно редактирования

<img width="455" height="412" alt="image" src="https://github.com/user-attachments/assets/74530599-0833-4a91-a755-bd7978034fe9" />

## Окно сортировки

<img width="158" height="119" alt="image" src="https://github.com/user-attachments/assets/ddb66d28-8b34-4e3c-879d-685dba37131e" />

## Окно заказов

<img width="661" height="385" alt="image" src="https://github.com/user-attachments/assets/df8da122-8397-4e57-b173-45258b209061" />

## Окно добавления заказов

<img width="379" height="281" alt="image" src="https://github.com/user-attachments/assets/ccf35c99-ed39-4079-b7e5-d855a2d3eaee" />

## Окно редактирования заказов

<img width="377" height="277" alt="image" src="https://github.com/user-attachments/assets/3542d5d9-9134-415b-bb99-c858336c2bc7" />








