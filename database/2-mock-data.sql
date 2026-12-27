-- Equipment loan system: mock data. Run 1-schema.sql before this file.
-- The dates are relative to today, so every case works on any day.
-- All the people here are invented. The password of every user is Demo2026! (saved as a BCrypt hash).

SET NAMES utf8mb4;
USE college_equipment;

SET @today = CURDATE();
SET @hash = '$2a$10$C7EJTKzwErqfeBiI23NtPuur/I1SPGVbPJBugRTJ8daRCYLzuMJjK';

START TRANSACTION;

INSERT INTO users (id, email, password_hash, full_name, role) VALUES
    (1,  'warehouse@college.ac.il',              @hash, 'יוסי מנהל המחסן',    'WAREHOUSE_MANAGER'),
    (2,  'admin@college.ac.il',                  @hash, 'רונית מנהלת המערכת', 'ADMIN'),
    (3,  'noa.cohen@student.college.ac.il',      @hash, 'נועה כהן',           'STUDENT'),
    (4,  'itay.levi@student.college.ac.il',      @hash, 'איתי לוי',           'STUDENT'),
    (5,  'maya.mizrahi@student.college.ac.il',   @hash, 'מאיה מזרחי',         'STUDENT'),
    (6,  'daniel.peretz@student.college.ac.il',  @hash, 'דניאל פרץ',          'STUDENT'),
    (7,  'shira.biton@student.college.ac.il',    @hash, 'שירה ביטון',         'STUDENT'),
    (8,  'omer.avraham@student.college.ac.il',   @hash, 'עומר אברהם',         'STUDENT'),
    (9,  'yael.dahan@student.college.ac.il',     @hash, 'יעל דהן',            'STUDENT'),
    (10, 'ori.azulay@student.college.ac.il',     @hash, 'אורי אזולאי',        'STUDENT'),
    (11, 'tamar.friedman@student.college.ac.il', @hash, 'תמר פרידמן',         'STUDENT'),
    (12, 'roi.gabay@student.college.ac.il',      @hash, 'רועי גבאי',          'STUDENT');

-- Tamar (9) is blocked by the manager.
INSERT INTO students (id, user_id, national_id, blocked, created_at) VALUES
    (1,  3,  '200000017', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (2,  4,  '200000025', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (3,  5,  '200000033', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (4,  6,  '200000041', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (5,  7,  '200000058', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (6,  8,  '200000066', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (7,  9,  '200000074', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (8,  10, '200000082', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (9,  11, '200000090', 1, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00')),
    (10, 12, '200000108', 0, TIMESTAMP(@today - INTERVAL 30 DAY, '09:00:00'));

INSERT INTO categories (id, name) VALUES
    (1, 'מחשב נייד'),
    (2, 'מצלמה'),
    (3, 'חצובה'),
    (4, 'מקרן'),
    (5, 'ציוד שמע'),
    (6, 'ציוד מדידה'),
    (7, 'ערכת פיתוח'),
    (8, 'טאבלט'),
    (9, 'אחר');

-- PRJ-001 came back damaged and is in inspection. OTH-002 is retired.
INSERT INTO items (id, barcode, name, category_id, status, created_at) VALUES
    (1,  'LAP-001', 'Dell Latitude 5440',                   1, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (2,  'LAP-002', 'Dell Latitude 5440',                   1, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (3,  'LAP-003', 'Lenovo ThinkPad E14',                  1, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (4,  'LAP-004', 'Lenovo ThinkPad E14',                  1, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (5,  'LAP-005', 'MacBook Air M2',                       1, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (6,  'CAM-001', 'Canon EOS 250D',                       2, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (7,  'CAM-002', 'Sony ZV-E10',                          2, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (8,  'CAM-003', 'GoPro HERO12',                         2, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (9,  'TRI-001', 'Manfrotto Compact',                    3, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (10, 'TRI-002', 'Manfrotto Befree',                     3, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (11, 'PRJ-001', 'Epson EB-W51',                         4, 'IN_INSPECTION', TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (12, 'PRJ-002', 'BenQ MW560',                           4, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (13, 'AUD-001', 'מיקרופון אלחוטי Rode Wireless GO II', 5, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (14, 'AUD-002', 'רמקול נייד JBL Charge 5',              5, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (15, 'MES-001', 'מולטימטר Fluke 117',                   6, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (16, 'MES-002', 'אוסצילוסקופ Rigol DS1054Z',            6, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (17, 'MES-003', 'ספק כוח מעבדתי Korad KA3005D',         6, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (18, 'DEV-001', 'ערכת Arduino Uno Starter',             7, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (19, 'DEV-002', 'ערכת Arduino Uno Starter',             7, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (20, 'DEV-003', 'Raspberry Pi 5 Kit',                   7, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (21, 'TAB-001', 'iPad 10th Gen',                        8, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (22, 'TAB-002', 'Samsung Galaxy Tab S9 FE',             8, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (23, 'OTH-001', 'כבל HDMI 5 מטר',                       9, 'OK',            TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00')),
    (24, 'OTH-002', 'מפצל USB-C',                           9, 'RETIRED',       TIMESTAMP(@today - INTERVAL 30 DAY, '08:30:00'));

-- Loans, oldest booking first. Every status appears at least once.
INSERT INTO loans (id, student_id, item_id, pickup_date, return_date, status, picked_up_at, picked_up_by, returned_at, created_at, version) VALUES
    -- Maya did not collect this one: cancelled
    (1,  3, 5,  @today - INTERVAL 14 DAY, @today - INTERVAL 11 DAY, 'CANCELLED_NOT_COLLECTED', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 15 DAY, '10:15:00'), 1),
    -- Maya returned the item in good condition
    (2,  3, 8,  @today - INTERVAL 10 DAY, @today - INTERVAL 6 DAY, 'RETURNED',
        TIMESTAMP(@today - INTERVAL 10 DAY, '09:30:00'), 1, TIMESTAMP(@today - INTERVAL 6 DAY, '12:00:00'),
        TIMESTAMP(@today - INTERVAL 11 DAY, '10:15:00'), 2),
    -- Daniel returned the item damaged
    (3,  4, 11, @today - INTERVAL 9 DAY, @today - INTERVAL 4 DAY, 'RETURNED',
        TIMESTAMP(@today - INTERVAL 9 DAY, '09:30:00'), 1, TIMESTAMP(@today - INTERVAL 4 DAY, '12:00:00'),
        TIMESTAMP(@today - INTERVAL 10 DAY, '10:15:00'), 2),
    -- Itay is two days late and may not book
    (4,  2, 7,  @today - INTERVAL 7 DAY, @today - INTERVAL 2 DAY, 'ON_LOAN',
        TIMESTAMP(@today - INTERVAL 7 DAY, '09:30:00'), 1, NULL,
        TIMESTAMP(@today - INTERVAL 8 DAY, '10:15:00'), 1),
    -- Noa returns tomorrow
    (5,  1, 3,  @today - INTERVAL 5 DAY, @today + INTERVAL 1 DAY, 'ON_LOAN',
        TIMESTAMP(@today - INTERVAL 5 DAY, '09:30:00'), 1, NULL,
        TIMESTAMP(@today - INTERVAL 6 DAY, '10:15:00'), 1),
    -- Yael did not come yesterday: the next cancellation run cancels this booking
    (6,  7, 13, @today - INTERVAL 1 DAY, @today + INTERVAL 2 DAY, 'AWAITING_PICKUP', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 2 DAY, '10:15:00'), 0),
    -- Shira collects today
    (7,  5, 21, @today, @today + INTERVAL 3 DAY, 'AWAITING_PICKUP', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 1 DAY, '10:15:00'), 0),
    (8,  6, 18, @today + INTERVAL 2 DAY, @today + INTERVAL 5 DAY, 'AWAITING_PICKUP', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 1 DAY, '10:20:00'), 0),
    -- Ori has three active items, which is the maximum
    (9,  8, 15, @today + INTERVAL 3 DAY, @today + INTERVAL 6 DAY, 'AWAITING_PICKUP', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 1 DAY, '10:25:00'), 0),
    (10, 8, 16, @today + INTERVAL 3 DAY, @today + INTERVAL 6 DAY, 'AWAITING_PICKUP', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 1 DAY, '10:26:00'), 0),
    (11, 8, 20, @today + INTERVAL 3 DAY, @today + INTERVAL 6 DAY, 'AWAITING_PICKUP', NULL, NULL, NULL,
        TIMESTAMP(@today - INTERVAL 1 DAY, '10:27:00'), 0);

INSERT INTO returns (loan_id, item_condition, description, photo_url, recorded_by, recorded_at) VALUES
    (2, 'OK',      NULL,                                    NULL, 1, TIMESTAMP(@today - INTERVAL 6 DAY, '12:00:00')),
    (3, 'DAMAGED', 'העדשה של המקרן סדוקה, כבל החשמל תקין', NULL, 1, TIMESTAMP(@today - INTERVAL 4 DAY, '12:00:00'));

INSERT INTO notifications (loan_id, notify_type, message, created_at) VALUES
    (1, 'CANCELLED',
        CONCAT('ההזמנה של MacBook Air M2 ל-', DATE_FORMAT(@today - INTERVAL 14 DAY, '%d/%m/%Y'), ' בוטלה כי הפריט לא נאסף'),
        TIMESTAMP(@today - INTERVAL 14 DAY, '20:05:00')),
    (2, 'RETURN_RECEIPT', 'ההחזרה של GoPro HERO12 נרשמה. מצב הפריט: תקין',
        TIMESTAMP(@today - INTERVAL 6 DAY, '12:00:00')),
    (3, 'RETURN_RECEIPT', 'ההחזרה של Epson EB-W51 נרשמה. מצב הפריט: נזק (העדשה של המקרן סדוקה, כבל החשמל תקין)',
        TIMESTAMP(@today - INTERVAL 4 DAY, '12:00:00')),
    (4, 'OVERDUE',
        CONCAT('הפריט Sony ZV-E10 היה צריך לחזור ב-', DATE_FORMAT(@today - INTERVAL 2 DAY, '%d/%m/%Y'), '. עד שיוחזר אי אפשר להזמין ציוד חדש'),
        TIMESTAMP(@today - INTERVAL 1 DAY, '08:00:00')),
    (4, 'OVERDUE',
        CONCAT('הפריט Sony ZV-E10 היה צריך לחזור ב-', DATE_FORMAT(@today - INTERVAL 2 DAY, '%d/%m/%Y'), '. עד שיוחזר אי אפשר להזמין ציוד חדש'),
        NOW(6)),
    (5, 'REMINDER',
        CONCAT('תזכורת: מחר (', DATE_FORMAT(@today + INTERVAL 1 DAY, '%d/%m/%Y'), ') מחזירים את Lenovo ThinkPad E14'),
        NOW(6));

-- The history of the rows above, in the same format that the server writes.
INSERT INTO audit_log (table_name, record_id, action, details, performed_by, logged_at)
SELECT table_name, record_id, action, details, performed_by, logged_at
FROM (
    SELECT 'loans' AS table_name, l.id AS record_id, 'INSERT' AS action,
           CONCAT('item=', i.barcode, ', ', l.pickup_date, ' - ', l.return_date) AS details,
           u.email AS performed_by, l.created_at AS logged_at
    FROM loans l
    JOIN items i ON i.id = l.item_id
    JOIN students s ON s.id = l.student_id
    JOIN users u ON u.id = s.user_id
    UNION ALL
    SELECT 'loans', l.id, 'UPDATE', 'AWAITING_PICKUP -> ON_LOAN', u.email, l.picked_up_at
    FROM loans l
    JOIN users u ON u.id = l.picked_up_by
    UNION ALL
    SELECT 'loans', r.loan_id, 'UPDATE', CONCAT('ON_LOAN -> RETURNED, condition=', r.item_condition), u.email, r.recorded_at
    FROM returns r
    JOIN users u ON u.id = r.recorded_by
    UNION ALL
    SELECT 'loans', l.id, 'UPDATE', 'AWAITING_PICKUP -> CANCELLED_NOT_COLLECTED', 'system', TIMESTAMP(l.pickup_date, '20:05:00')
    FROM loans l
    WHERE l.status = 'CANCELLED_NOT_COLLECTED'
    UNION ALL
    SELECT 'students', 9, 'UPDATE', 'blocked=true', 'warehouse@college.ac.il', TIMESTAMP(@today - INTERVAL 20 DAY, '11:00:00')
    UNION ALL
    SELECT 'items', 24, 'UPDATE', 'status: OK -> RETIRED', 'warehouse@college.ac.il', TIMESTAMP(@today - INTERVAL 20 DAY, '11:05:00')
) AS history
ORDER BY logged_at, record_id;

COMMIT;

-- Check 1: how many rows each table has.
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'students', COUNT(*) FROM students
UNION ALL SELECT 'categories', COUNT(*) FROM categories
UNION ALL SELECT 'items', COUNT(*) FROM items
UNION ALL SELECT 'loans', COUNT(*) FROM loans
UNION ALL SELECT 'returns', COUNT(*) FROM returns
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications
UNION ALL SELECT 'audit_log', COUNT(*) FROM audit_log;

-- Check 2: all the loans with the student and the item.
SELECT l.id, u.full_name AS student, i.barcode, i.name AS item, l.pickup_date, l.return_date, l.status, r.item_condition
FROM loans l
JOIN students s ON s.id = l.student_id
JOIN users u ON u.id = s.user_id
JOIN items i ON i.id = l.item_id
LEFT JOIN returns r ON r.loan_id = l.id
ORDER BY l.id;
