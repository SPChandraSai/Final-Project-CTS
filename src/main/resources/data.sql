INSERT INTO employees (employee_code, first_name, last_name, date_of_joining, department, photo, photo_content_type)
VALUES
    ('EMP001', 'Aman', 'Kumar', '2026-05-29', 'Engineering', NULL, NULL),
    ('EMP002', 'Priya', 'Sharma', '2026-05-29', 'HR', NULL, NULL),
    ('EMP003', 'Rohit', 'Verma', '2026-05-28', 'Finance', NULL, NULL)
ON DUPLICATE KEY UPDATE
    first_name = VALUES(first_name),
    last_name = VALUES(last_name),
    date_of_joining = VALUES(date_of_joining),
    department = VALUES(department),
    photo = VALUES(photo),
    photo_content_type = VALUES(photo_content_type);

