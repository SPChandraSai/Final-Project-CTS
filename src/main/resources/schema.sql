CREATE TABLE IF NOT EXISTS employees (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(50) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_joining DATE NOT NULL,
    department VARCHAR(100) NOT NULL,
    photo BLOB,
    photo_content_type VARCHAR(100),
    PRIMARY KEY (id)
);

SET @department_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'employees'
      AND COLUMN_NAME = 'department'
);

SET @department_column_sql = IF(
    @department_column_exists = 0,
    'ALTER TABLE employees ADD COLUMN department VARCHAR(100) NOT NULL DEFAULT ''General''',
    'SELECT 1'
);

PREPARE stmt FROM @department_column_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @photo_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'employees'
      AND COLUMN_NAME = 'photo'
);

SET @photo_column_sql = IF(
    @photo_column_exists = 0,
    'ALTER TABLE employees ADD COLUMN photo BLOB',
    'SELECT 1'
);

PREPARE photo_stmt FROM @photo_column_sql;
EXECUTE photo_stmt;
DEALLOCATE PREPARE photo_stmt;

SET @photo_content_type_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'employees'
      AND COLUMN_NAME = 'photo_content_type'
);

SET @photo_content_type_column_sql = IF(
    @photo_content_type_column_exists = 0,
    'ALTER TABLE employees ADD COLUMN photo_content_type VARCHAR(100)',
    'SELECT 1'
);

PREPARE photo_content_type_stmt FROM @photo_content_type_column_sql;
EXECUTE photo_content_type_stmt;
DEALLOCATE PREPARE photo_content_type_stmt;

