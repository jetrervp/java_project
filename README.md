# Показатели спортивных команд (вариант 7)

Выполнила: Фирсова София Александровна, 

## Задание варианта

1. Построить график по среднему возрасту во всех командах.
2. Найти команду с самым высоким средним ростом и вывести в консоль 5 самых высоких игроков команды.
3. Найти команду со средним ростом от 74 до 78 дюймов и средним весом от 190 до 210 фунтов с самым высоким средним возрастом.

## Технологии

- Java 17
- Maven
- OpenCSV - чтение CSV-файла
- Hibernate 6 - ORM, сохранение объектов в базу
- SQLite - база данных
- JFreeChart - построение диаграмм

## Структура проекта

![Структура проекта](screenshots/pr_struct.png)

## Ход работы

### 1. Анализ данных
Файл содержит 347 игроков из 10 команд, которые играют на 9 позициях. Значения команды и позиции в файле записаны с лишними кавычками (`" ""BAL"""`), поэтому при чтении они очищаются.

### 2. Классы
Созданы классы:

`Team` - команда (код команды);

![Класс Team](screenshots/team.png)

`Position` - позиция игрока;

![Класс position](screenshots/position.png)

`Player` - игрок (имя, рост, вес, возраст, ссылки на команду и позицию);

![Класс Player](screenshots/player.png)


`TeamStats` - результат агрегирующих запросов (средние рост, вес, возраст команды).

![Класс TeamStats](screenshots/teamstat.png)

### 3. Чтение CSV
Класс `CsvPlayerParser` с помощью OpenCSV читает файл построчно и создаёт объекты. Каждая команда и позиция создаётся один раз и используется всеми игроками.

![Класс CsvPlayerParser](screenshots/parser.png)

### 4. Подключение базы данных
В файле `hibernate.cfg.xml` настроено подключение к SQLite (`baseball.db`). Hibernate автоматически создаёт таблицы по аннотациям классов.

![Конфиг hibernate.cfg.xml](screenshots/hibernate.png)

![Класс HibernateUtil](screenshots/hibernateut.png)

### 5. Структура базы данных (3НФ)

![Структура БД](screenshots/dbstruct.png)

### 6. Сохранение данных
Все объекты сохраняются в базу в одной транзакции методом `DataRepository.saveAll()`.
![Класс DataRepository](screenshots/datarepo.png)
### 7. Запросы к базе

**Средний возраст по командам:**
```sql
SELECT t.code, ROUND(AVG(p.age), 2) AS avg_age
FROM players p JOIN teams t ON p.team_id = t.id
GROUP BY t.code
ORDER BY avg_age DESC;
```

**Команда с самым высоким средним ростом:**
```sql
SELECT t.code, AVG(p.height_inches) AS avg_height
FROM players p JOIN teams t ON p.team_id = t.id
GROUP BY t.code
ORDER BY avg_height DESC
LIMIT 1;
```

**5 самых высоких игроков команды:**
```sql
SELECT p.name, p.height_inches
FROM players p JOIN teams t ON p.team_id = t.id
WHERE t.code = 'CWS'
ORDER BY p.height_inches DESC, p.weight_lbs DESC, p.name
LIMIT 5;
```

**Команда по условиям роста и веса с самым высоким средним возрастом:**
```sql
SELECT t.code, AVG(p.height_inches), AVG(p.weight_lbs), AVG(p.age) AS avg_age
FROM players p JOIN teams t ON p.team_id = t.id
GROUP BY t.code
HAVING AVG(p.height_inches) BETWEEN 74 AND 78
   AND AVG(p.weight_lbs) BETWEEN 190 AND 210
ORDER BY avg_age DESC
LIMIT 1;
```

## Результаты

## Вывод в консоль
![Вывод программы](screenshots/output.png)
![Вывод программы](screenshots/output1.png)

#### Задание 1. Средний возраст по командам

![График среднего возраста](screenshots/average_age_chart.png)

#### Задание 2. Команда с самым высоким средним ростом
Команда CWS - средний рост 74.64 дюйма.


#### Задание 3. Команда по условиям роста и веса
Под условия подходят NYY, BOS и CLE. Самый высокий средний возраст у NYY - 30.15 лет (рост 74.34 in, вес 208.31 lbs).





