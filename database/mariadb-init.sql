CREATE DATABASE IF NOT EXISTS tournament_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'tournament_user'@'localhost' IDENTIFIED BY '1234';
CREATE USER IF NOT EXISTS 'tournament_user'@'127.0.0.1' IDENTIFIED BY '1234';

GRANT ALL PRIVILEGES ON tournament_db.* TO 'tournament_user'@'localhost';
GRANT ALL PRIVILEGES ON tournament_db.* TO 'tournament_user'@'127.0.0.1';

FLUSH PRIVILEGES;
