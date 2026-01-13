-- Исправление последовательности для таблицы users
-- Выполните этот SQL в psql или pgAdmin

-- Подключитесь к базе данных petproject
\c petproject

-- Сбросьте последовательность до максимального существующего ID + 1
SELECT setval('users_id_seq', COALESCE((SELECT MAX(id) FROM users), 0) + 1, false);

-- Проверьте текущее значение последовательности
SELECT currval('users_id_seq');

