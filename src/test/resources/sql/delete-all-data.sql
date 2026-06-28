DELETE FROM `posts` where 1;
DELETE from `users` where 1;

ALTER TABLE users ALTER COLUMN id RESTART WITH 1;