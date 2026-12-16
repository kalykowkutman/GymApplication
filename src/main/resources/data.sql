-- Seed data. Loaded only once (first start on an empty database); the marker row is inserted at the end.
INSERT INTO trainer (license, name, specialization) SELECT 'T01', 'Bakyt Toktogulov', 'Strength' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO trainer (license, name, specialization) SELECT 'T02', 'Emil Asanov', 'Cardio' WHERE NOT EXISTS (SELECT 1 FROM seed_log);

INSERT INTO group_class (id, title, capacity) SELECT 'C01', 'Yoga', 3 WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO group_class (id, title, capacity) SELECT 'C02', 'Boxing', 2 WHERE NOT EXISTS (SELECT 1 FROM seed_log);

INSERT INTO member (id, type, name, age, monthly_fee) SELECT 'M001', 'STANDARD', 'Gulnur Satylganova', 23, 3000.00 WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO member (id, type, name, age, monthly_fee) SELECT 'M002', 'STANDARD', 'Aktan Ryskeldiev', 25, 4000.00 WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO member (id, type, name, age, monthly_fee, free_sessions, trainer_license) SELECT 'M003', 'PREMIUM', 'Mirbek Atabekov', 31, 7000.00, 2, 'T01' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO member (id, type, name, age, monthly_fee, company, employees) SELECT 'M005', 'CORPORATE', 'Nurlan Sadykov', 40, 3500.00, 'Kyrgyz Telecom', 12 WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO member (id, type, name, age, monthly_fee, university, discount) SELECT 'M007', 'STUDENT', 'Dastan Omurov', 21, 4000.00, 'Ala-Too', 25.00 WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO member (id, type, name, age, monthly_fee, company, employees) SELECT 'M008', 'CORPORATE', 'Ainura Kasymova', 35, 3000.00, 'Optima Bank, OJSC', 5 WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO member (id, type, name, age, monthly_fee) SELECT 'M009', 'BASIC', 'Elena Petrova', 28, 2000.00 WHERE NOT EXISTS (SELECT 1 FROM seed_log);

INSERT INTO enrollment (member_id, class_id) SELECT 'M002', 'C02' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO enrollment (member_id, class_id) SELECT 'M003', 'C01' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO enrollment (member_id, class_id) SELECT 'M005', 'C02' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO enrollment (member_id, class_id) SELECT 'M007', 'C01' WHERE NOT EXISTS (SELECT 1 FROM seed_log);

INSERT INTO visit (member_id, visited_at) SELECT 'M002', TIMESTAMP '2026-11-11 14:07:37' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO visit (member_id, visited_at) SELECT 'M002', TIMESTAMP '2026-11-12 18:30:00' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO visit (member_id, visited_at) SELECT 'M003', TIMESTAMP '2026-11-11 14:07:37' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO visit (member_id, visited_at) SELECT 'M003', TIMESTAMP '2026-11-13 09:15:00' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO visit (member_id, visited_at) SELECT 'M005', TIMESTAMP '2026-11-11 14:07:37' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO visit (member_id, visited_at) SELECT 'M007', TIMESTAMP '2026-11-11 14:07:37' WHERE NOT EXISTS (SELECT 1 FROM seed_log);

INSERT INTO service_request (member_id, type, status, created_at) SELECT 'M002', 'LOCKER', 'NEW', TIMESTAMP '2026-12-10 10:00:00' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
INSERT INTO service_request (member_id, type, status, created_at) SELECT 'M003', 'PERSONAL_SESSION', 'NEW', TIMESTAMP '2026-12-10 11:00:00' WHERE NOT EXISTS (SELECT 1 FROM seed_log);

INSERT INTO seed_log (name) SELECT 'initial' WHERE NOT EXISTS (SELECT 1 FROM seed_log);
