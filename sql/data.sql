SET NAMES utf8mb4;
USE lab_borrow;

INSERT INTO sys_user(username, password, real_name, role) VALUES
('admin', '4/mRrVixE33gpwan3gSc3Q==:KeGhRD7ACViSSrX9Bm2kh41qFtV36wVAwGQBdk3Y7Xw=', '实验室管理员', 'ADMIN'),
('student01', 'f9vyLGW+GvyKC/ismgJUFQ==:ZEbg7lLuZpEmWXCgo3h2tjiUq9pmFEv7Ittfdq7gjKU=', '学生 01', 'STUDENT'),
('student02', 'QoiHOLlUtqztgt5spI0Y0w==:8+yQ4A6f6s9o2/gKTMyiLpTRr5M6uHKz7+2GTuE9gos=', '学生 02', 'STUDENT');

INSERT INTO lab_room(room_no, name, location, capacity) VALUES
('LAB-A101', '嵌入式实验室', '实验楼A区101', 40),
('LAB-B202', '网络工程实验室', '实验楼B区202', 36),
('LAB-C303', '人工智能实验室', '实验楼C区303', 32);

INSERT INTO equipment(asset_no, equipment_name, category, room_id, total_quantity, available_quantity, status, description) VALUES
('EQ-2026-001', 'Arduino开发板', '开发板', 1, 20, 20, 'AVAILABLE', '用于嵌入式课程实验'),
('EQ-2026-002', '示波器', '测量仪器', 1, 6, 6, 'AVAILABLE', '数字存储示波器'),
('EQ-2026-003', '网络实验箱', '网络设备', 2, 10, 10, 'AVAILABLE', '支持路由交换实验'),
('EQ-2026-004', 'GPU工作站', '计算设备', 3, 4, 4, 'AVAILABLE', '用于机器学习训练');
