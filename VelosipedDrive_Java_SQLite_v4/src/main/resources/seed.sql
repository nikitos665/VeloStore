PRAGMA foreign_keys=ON;
CREATE TABLE IF NOT EXISTS roles(id INTEGER PRIMARY KEY, name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, role_id INTEGER NOT NULL REFERENCES roles(id), full_name TEXT NOT NULL, login TEXT UNIQUE NOT NULL, password TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS categories(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS manufacturers(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS suppliers(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS units(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS products(id INTEGER PRIMARY KEY AUTOINCREMENT, article TEXT UNIQUE NOT NULL, name TEXT NOT NULL, unit_id INTEGER REFERENCES units(id), price REAL NOT NULL CHECK(price>=0), supplier_id INTEGER REFERENCES suppliers(id), manufacturer_id INTEGER REFERENCES manufacturers(id), category_id INTEGER REFERENCES categories(id), discount REAL NOT NULL DEFAULT 0 CHECK(discount>=0 AND discount<=100), stock INTEGER NOT NULL DEFAULT 0 CHECK(stock>=0), description TEXT, image_path TEXT);
CREATE TABLE IF NOT EXISTS pickup_points(id INTEGER PRIMARY KEY AUTOINCREMENT, address TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS clients(id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS orders(id INTEGER PRIMARY KEY, client_id INTEGER REFERENCES clients(id), order_date TEXT, delivery_date TEXT, pickup_point_id INTEGER REFERENCES pickup_points(id), pickup_code TEXT, status TEXT);
CREATE TABLE IF NOT EXISTS order_items(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL REFERENCES orders(id) ON DELETE CASCADE, product_id INTEGER NOT NULL REFERENCES products(id), quantity INTEGER NOT NULL CHECK(quantity>0));
INSERT OR IGNORE INTO roles(name) VALUES ('Авторизированный клиент'),('Менеджер'),('Администратор');
INSERT OR IGNORE INTO categories(name) VALUES ('Велосипед взрослый горный');
INSERT OR IGNORE INTO categories(name) VALUES ('Велосипед городской взрослый');
INSERT OR IGNORE INTO categories(name) VALUES ('Велосипед городской подростковый');
INSERT OR IGNORE INTO categories(name) VALUES ('Велосипед детский горный');
INSERT OR IGNORE INTO categories(name) VALUES ('Велосипед детский городской');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('
Aero');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('Fizard');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('NEXT');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('Shimano');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('Skill bike');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('Slash');
INSERT OR IGNORE INTO manufacturers(name) VALUES ('kari');
INSERT OR IGNORE INTO suppliers(name) VALUES ('kari');
INSERT OR IGNORE INTO suppliers(name) VALUES ('ВелоСтрана');
INSERT OR IGNORE INTO suppliers(name) VALUES ('ПерспективаГрупп');
INSERT OR IGNORE INTO suppliers(name) VALUES ('Скилс');
INSERT OR IGNORE INTO suppliers(name) VALUES ('ЯндексМаркет');
INSERT OR IGNORE INTO units(name) VALUES ('шт.');
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Никифорова Весения Николаевна','94d5ous@gmail.com','uzWC67' FROM roles WHERE name='Администратор';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Сазонов Руслан Германович','uth4iz@mail.com','2L6KZG' FROM roles WHERE name='Администратор';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Одинцов Серафим Артёмович','5d4zbu@tutanota.com','rwVDh9' FROM roles WHERE name='Администратор';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Ситдикова Елена Анатольевна','ptec8ym@yahoo.com','LdNyos' FROM roles WHERE name='Менеджер';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Ворсин Петр Евгеньевич','1qz4kw@mail.com','gynQMT' FROM roles WHERE name='Менеджер';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Старикова Елена Павловна','4np6se@mail.com','AtnDjr' FROM roles WHERE name='Менеджер';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Никифорова Анна Семеновна','yzls62@outlook.com','JlFRCZ' FROM roles WHERE name='Авторизированный клиент';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Стелина Евгения Петровна','1diph5e@tutanota.com','8ntwUp' FROM roles WHERE name='Авторизированный клиент';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Михайлюк Анна Вячеславовна','tjde7c@yahoo.com','YOyhfR' FROM roles WHERE name='Авторизированный клиент';
INSERT OR IGNORE INTO users(role_id,full_name,login,password) SELECT id,'Степанов Михаил Артёмович','wpmrc3do@tutanota.com','RSbvHv' FROM roles WHERE name='Авторизированный клиент';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'А112Т4','Велосипед взрослый горный Slash Stream 27.5 колеса (2025) 17" Черный (162-172 см)',
(SELECT id FROM units WHERE name='шт.'),'19775',
(SELECT id FROM suppliers WHERE name='ВелоСтрана'),
(SELECT id FROM manufacturers WHERE name='Slash'),
(SELECT id FROM categories WHERE name='Велосипед взрослый горный'),
'30','15','Горный велосипед Slash Stream 27.5 (2025) – легкий и надежный компаньон для поездок по пересеченной местности. Мощные шатуны интенсивно передают усилия мышц на вал каретки. ','1.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'G843H5','Велосипед взрослый горный Slash Stream 27.5 колеса (2025) 19" Синий (172-182 см)',
(SELECT id FROM units WHERE name='шт.'),'19791',
(SELECT id FROM suppliers WHERE name='ВелоСтрана'),
(SELECT id FROM manufacturers WHERE name='Slash'),
(SELECT id FROM categories WHERE name='Велосипед взрослый горный'),
'30','9','В комплектацию включены дисковые механические тормоза RPT DSC-310. Особый упор разработчики рамы данной модели сделали на увеличение прочности мест наибольшей нагрузки. ','2.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'D325D4','Велосипед городской подростковый серый',
(SELECT id FROM units WHERE name='шт.'),'9919',
(SELECT id FROM suppliers WHERE name='ЯндексМаркет'),
(SELECT id FROM manufacturers WHERE name='Shimano'),
(SELECT id FROM categories WHERE name='Велосипед городской подростковый'),
'5','12','Городской подростковый велосипед - идеальный выбор для активного образа жизни!
Откройте для себя комфорт и свободу передвижения с нашим стильным городским велосипедом. ','3.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'S432T5','Велосипед Skill Bike 3051, городской, 21 скорость, сталь, 29" колеса, черно-красный',
(SELECT id FROM units WHERE name='шт.'),'16442',
(SELECT id FROM suppliers WHERE name='Скилс'),
(SELECT id FROM manufacturers WHERE name='Skill bike'),
(SELECT id FROM categories WHERE name='Велосипед городской взрослый'),
'15','15','SKILL BIKE модель 3051 - горный велосипед на спицах, обеспечивающий уверенную и комфортную езду как по городским улицам, так и по горной местности.','4.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'F325D4','Велосипед Skillbike 3052, горный, складной, рама 17 дюймов, колеса 26 дюймов, 21 скорость',
(SELECT id FROM units WHERE name='шт.'),'17985',
(SELECT id FROM suppliers WHERE name='Скилс'),
(SELECT id FROM manufacturers WHERE name='Skill bike'),
(SELECT id FROM categories WHERE name='Велосипед взрослый горный'),
'18','50','SKILL BIKE модель 3052 - велосипед складной, предназначен для тех, кто ценит комфорт, стиль и максимальную мобильность. Горный велосипед легко помещается в багажник и идеально подходит для активных поездок в городской суете.','5.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'G432G6','Велосипед Skill Bike 3053, горный, двухподвесный, рама 17 дюймов, колеса 26 дюймов, 21 скорость',
(SELECT id FROM units WHERE name='шт.'),'17621',
(SELECT id FROM suppliers WHERE name='Скилс'),
(SELECT id FROM manufacturers WHERE name='Skill bike'),
(SELECT id FROM categories WHERE name='Велосипед взрослый горный'),
'20','0','SKILL BIKE модель 3053 - горный велосипед на литых дисках, имеет амортизаторы как на переднем, так и на заднем колесе.','6.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'H542F5','Велосипед MILANO M300, горный, для взрослых, 26", 7 скоростей',
(SELECT id FROM units WHERE name='шт.'),'13509',
(SELECT id FROM suppliers WHERE name='ПерспективаГрупп'),
(SELECT id FROM manufacturers WHERE name='NEXT'),
(SELECT id FROM categories WHERE name='Велосипед взрослый горный'),
'4','5','Горный велосипед MILANO M300 с диаметром колес 26 дюйма подойдет для подростков и взрослых, без усилий позволит преодолевать любые непроходимые каменистые поверхности и зоны бездорожья.','7.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'C346F5','Горный велосипед скоростной, колёса 24", рама - 14", черно-красный',
(SELECT id FROM units WHERE name='шт.'),'15212',
(SELECT id FROM suppliers WHERE name='ПерспективаГрупп'),
(SELECT id FROM manufacturers WHERE name='
Aero'),
(SELECT id FROM categories WHERE name='Велосипед детский горный'),
'5','4','Горный велосипед – это надежный и стильный выбор для любителей активного отдыха. Удобное седло из искусственной кожи и наличие подножки добавляют удобства во время поездок.','8.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'F256G6','26" Велосипед Fizard, 15" алюминий, дисковые тормоза, 21 скорость, серый',
(SELECT id FROM units WHERE name='шт.'),'15126',
(SELECT id FROM suppliers WHERE name='ПерспективаГрупп'),
(SELECT id FROM manufacturers WHERE name='Fizard'),
(SELECT id FROM categories WHERE name='Велосипед детский горный'),
'25','3','Горный велосипед Fizard — надёжный универсальный маунтинбайк для города и бездорожья.','9.jpg';
INSERT OR IGNORE INTO products(article,name,unit_id,price,supplier_id,manufacturer_id,category_id,discount,stock,description,image_path)
SELECT 'J532V5','Велосипед двухколесный детский 14 дюймов, со светящимися колесами, черный',
(SELECT id FROM units WHERE name='шт.'),'6417',
(SELECT id FROM suppliers WHERE name='kari'),
(SELECT id FROM manufacturers WHERE name='kari'),
(SELECT id FROM categories WHERE name='Велосипед детский городской'),
'8','6','
Велосипед двухколесный детский 14 дюймов от Kari - это надежный и безопасный транспорт для вашего ребенка.',NULL;
INSERT OR IGNORE INTO pickup_points(address) VALUES ('125061, г. Лесной, ул. Подгорная, 8');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('630370, г. Лесной, ул. Шоссейная, 24');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('400562, г. Лесной, ул. Зеленая, 32');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('614510, г. Лесной, ул. Маяковского, 47');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('410542, г. Лесной, ул. Светлая, 46');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('620839, г. Лесной, ул. Цветочная, 8');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('443890, г. Лесной, ул. Коммунистическая, 1');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('603379, г. Лесной, ул. Спортивная, 46');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('603721, г. Лесной, ул. Гоголя, 41');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('410172, г. Лесной, ул. Северная, 13');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('614611, г. Лесной, ул. Молодежная, 50');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('454311, г.Лесной, ул. Новая, 19');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('660007, г.Лесной, ул. Октябрьская, 19');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('603036, г. Лесной, ул. Садовая, 4');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('394060, г.Лесной, ул. Фрунзе, 43');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('410661, г. Лесной, ул. Школьная, 50');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('625590, г. Лесной, ул. Коммунистическая, 20');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('625683, г. Лесной, ул. 8 Марта');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('450983, г.Лесной, ул. Комсомольская, 26');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('394782, г. Лесной, ул. Чехова, 3');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('603002, г. Лесной, ул. Дзержинского, 28');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('450558, г. Лесной, ул. Набережная, 30');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('344288, г. Лесной, ул. Чехова, 1');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('614164, г.Лесной,  ул. Степная, 30');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('394242, г. Лесной, ул. Коммунистическая, 43');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('660540, г. Лесной, ул. Солнечная, 25');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('125837, г. Лесной, ул. Шоссейная, 40');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('125703, г. Лесной, ул. Партизанская, 49');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('625283, г. Лесной, ул. Победы, 46');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('614753, г. Лесной, ул. Полевая, 35');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('426030, г. Лесной, ул. Маяковского, 44');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('450375, г. Лесной ул. Клубная, 44');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('625560, г. Лесной, ул. Некрасова, 12');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('630201, г. Лесной, ул. Комсомольская, 17');
INSERT OR IGNORE INTO pickup_points(address) VALUES ('190949, г. Лесной, ул. Мичурина, 26');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Степанов Михаил Артёмович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Никифорова Весения Николаевна');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Сазонов Руслан Германович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Одинцов Серафим Артёмович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Степанов Михаил Артёмович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Никифорова Весения Николаевна');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Сазонов Руслан Германович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Одинцов Серафим Артёмович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Степанов Михаил Артёмович');
INSERT OR IGNORE INTO clients(full_name) VALUES ('Степанов Михаил Артёмович');
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('1',(SELECT id FROM clients WHERE full_name='Степанов Михаил Артёмович'),'2023-02-27','2023-04-20',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 0)),'901','Новый');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '1',id,'2' FROM products WHERE article='А112Т4';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '1',id,'2' FROM products WHERE article='G843H5';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('2',(SELECT id FROM clients WHERE full_name='Никифорова Весения Николаевна'),'2022-09-28','2023-04-21',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 10)),'902','Новый');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '2',id,'1' FROM products WHERE article='G843H5';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '2',id,'1' FROM products WHERE article='А112Т4';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('3',(SELECT id FROM clients WHERE full_name='Сазонов Руслан Германович'),'2023-03-21','2023-04-22',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 1)),'903','Новый');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '3',id,'10' FROM products WHERE article='D325D4';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '3',id,'10' FROM products WHERE article='S432T5';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('4',(SELECT id FROM clients WHERE full_name='Одинцов Серафим Артёмович'),'2023-02-20','2023-04-23',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 10)),'904','Завершен');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '4',id,'5' FROM products WHERE article='F325D4';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '4',id,'4' FROM products WHERE article='D325D4';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('5',(SELECT id FROM clients WHERE full_name='Степанов Михаил Артёмович'),'2023-03-17','2023-04-24',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 1)),'905','Завершен');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '5',id,'20' FROM products WHERE article='G432G6';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '5',id,'20' FROM products WHERE article='H542F5';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('6',(SELECT id FROM clients WHERE full_name='Никифорова Весения Николаевна'),'2023-03-01','2023-04-25',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 14)),'906','Завершен');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '6',id,'2' FROM products WHERE article='А112Т4';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '6',id,'2' FROM products WHERE article='G843H5';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('7',(SELECT id FROM clients WHERE full_name='Сазонов Руслан Германович'),'30.02.2023','2023-04-26',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 2)),'907','Завершен');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '7',id,'3' FROM products WHERE article='C346F5';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '7',id,'3' FROM products WHERE article='F256G6';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('8',(SELECT id FROM clients WHERE full_name='Одинцов Серафим Артёмович'),'2023-03-31','2023-04-27',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 18)),'908','Новый');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '8',id,'1' FROM products WHERE article='F325D4';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '8',id,'1' FROM products WHERE article='G432G6';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('9',(SELECT id FROM clients WHERE full_name='Степанов Михаил Артёмович'),'2023-04-02','2023-04-28',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 4)),'909','Новый');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '9',id,'5' FROM products WHERE article='J532V5';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '9',id,'1' FROM products WHERE article='F256G6';
INSERT OR IGNORE INTO orders(id,client_id,order_date,delivery_date,pickup_point_id,pickup_code,status)
VALUES ('10',(SELECT id FROM clients WHERE full_name='Степанов Михаил Артёмович'),'2023-04-03','2023-04-29',
(SELECT id FROM pickup_points WHERE address=(SELECT address FROM pickup_points ORDER BY id LIMIT 1 OFFSET 18)),'910','Новый');
INSERT INTO order_items(order_id,product_id,quantity) SELECT '10',id,'5' FROM products WHERE article='F256G6';
INSERT INTO order_items(order_id,product_id,quantity) SELECT '10',id,'5' FROM products WHERE article='J532V5';
