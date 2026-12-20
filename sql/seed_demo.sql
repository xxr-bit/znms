-- ============================================================
-- 智面 · 演示数据（2 家企业 + 4 个职位 + 技能）
-- 使用：mysql -u root -p < seed_demo.sql
-- 幂等：按 title / name 去重
-- ============================================================

USE zhimian;

-- 演示账号（密码均为 abc12345，BCrypt）
INSERT INTO sys_user(username, email, password_hash, role, status, login_fail_count, token_version)
SELECT 'admin', 'admin@example.com',
       '$2a$10$fda.lXYr0i0pRVDTKvLzbuVnYY3r.EXfFWwsi5.GoMSGqbueRPWgS',
       'ADMIN', 'ACTIVE', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin');

INSERT INTO sys_user(username, email, password_hash, role, status, login_fail_count, token_version)
SELECT 'recruiter01', 'hr01@example.com',
       '$2a$10$c2GXWOqs9UbCZj5GQVXMzOYSgeGyWiPuXY4RQa1Rxi8CnU/vyEOBq',
       'RECRUITER', 'ACTIVE', 0, 1
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'recruiter01');

INSERT INTO company(name, industry, scale, city, description, audit_status)
SELECT '星海科技', '互联网', '100-499人', '济南', '专注企业服务 SaaS 的成长型公司。', 'APPROVED'
WHERE NOT EXISTS (SELECT 1 FROM company WHERE name = '星海科技');

INSERT INTO company(name, industry, scale, city, description, audit_status)
SELECT '云图数据', '大数据', '50-99人', '青岛', '面向制造业的数据平台服务商。', 'APPROVED'
WHERE NOT EXISTS (SELECT 1 FROM company WHERE name = '云图数据');

SET @c1 = (SELECT id FROM company WHERE name = '星海科技' LIMIT 1);
SET @c2 = (SELECT id FROM company WHERE name = '云图数据' LIMIT 1);

-- 招聘方 recruiter01 绑定到星海科技
INSERT INTO recruiter_profile(user_id, company_id, real_name, position_title)
SELECT u.id, @c1, '李经理', 'HR' FROM sys_user u
WHERE u.username = 'recruiter01'
  AND NOT EXISTS (SELECT 1 FROM recruiter_profile rp WHERE rp.user_id = u.id);

SET @publisher = COALESCE((SELECT id FROM sys_user WHERE username = 'recruiter01' LIMIT 1),
                          (SELECT id FROM sys_user ORDER BY id LIMIT 1));

INSERT INTO job(company_id, publisher_id, title, description, city, salary_min, salary_max,
                exp_required, education_required, headcount, status, published_at)
SELECT @c1, @publisher, 'Java 后端开发工程师',
       '岗位职责：\n1. 负责订单与支付服务的接口开发与维护；\n2. 参与系统性能优化，保障接口稳定；\n3. 与前端、测试协作完成迭代交付。\n\n任职要求：\n1. 熟悉 Java 基础与 Spring Boot；\n2. 熟悉 MySQL，了解索引与慢查询优化；\n3. 了解 Redis 缓存使用；\n4. 有良好的编码习惯与沟通能力。',
       '济南', 8000, 12000, '1-3年', '本科', 2, 'ONLINE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM job WHERE title = 'Java 后端开发工程师');

INSERT INTO job(company_id, publisher_id, title, description, city, salary_min, salary_max,
                exp_required, education_required, headcount, status, published_at)
SELECT @c1, @publisher, '前端开发工程师（Vue）',
       '岗位职责：\n1. 负责管理后台与业务前端页面开发；\n2. 与后端对接接口，保证交互体验；\n3. 参与组件库建设。\n\n任职要求：\n1. 熟悉 Vue 3 与 Composition API；\n2. 熟悉 Element Plus 等组件库；\n3. 了解 Vite 构建与前端工程化；\n4. 有良好的审美与细节意识。',
       '济南', 7000, 11000, '1年以内', '本科', 1, 'ONLINE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM job WHERE title = '前端开发工程师（Vue）');

INSERT INTO job(company_id, publisher_id, title, description, city, salary_min, salary_max,
                exp_required, education_required, headcount, status, published_at)
SELECT @c2, @publisher, '数据分析工程师',
       '岗位职责：\n1. 负责业务数据的清洗、建模与可视化；\n2. 输出分析报告，支撑业务决策；\n3. 参与数据指标体系搭建。\n\n任职要求：\n1. 熟悉 SQL 与 Python；\n2. 了解数据仓库基本概念；\n3. 有较强的逻辑分析能力。',
       '青岛', 9000, 14000, '不限', '本科', 2, 'ONLINE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM job WHERE title = '数据分析工程师');

INSERT INTO job(company_id, publisher_id, title, description, city, salary_min, salary_max,
                exp_required, education_required, headcount, status, published_at)
SELECT @c2, @publisher, '测试开发工程师',
       '岗位职责：\n1. 负责接口自动化测试与用例设计；\n2. 参与质量体系建设；\n3. 推动缺陷闭环。\n\n任职要求：\n1. 熟悉 Python 或 Java；\n2. 了解接口测试与持续集成；\n3. 细致、有责任心。',
       '青岛', 7000, 10000, '应届', '本科', 1, 'ONLINE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM job WHERE title = '测试开发工程师');

-- 技能（按职位标题定位，避免重复插入）
INSERT INTO job_skill(job_id, skill_name, required)
SELECT j.id, s.skill, 1 FROM job j
JOIN (SELECT 'Java 后端开发工程师' AS t, 'Java' AS skill UNION ALL
      SELECT 'Java 后端开发工程师','Spring Boot' UNION ALL
      SELECT 'Java 后端开发工程师','MySQL' UNION ALL
      SELECT 'Java 后端开发工程师','Redis' UNION ALL
      SELECT '前端开发工程师（Vue）','Vue 3' UNION ALL
      SELECT '前端开发工程师（Vue）','Element Plus' UNION ALL
      SELECT '前端开发工程师（Vue）','Vite' UNION ALL
      SELECT '数据分析工程师','SQL' UNION ALL
      SELECT '数据分析工程师','Python' UNION ALL
      SELECT '数据分析工程师','数据仓库' UNION ALL
      SELECT '测试开发工程师','Python' UNION ALL
      SELECT '测试开发工程师','接口测试' UNION ALL
      SELECT '测试开发工程师','持续集成') s ON j.title = s.t
WHERE NOT EXISTS (SELECT 1 FROM job_skill js WHERE js.job_id = j.id AND js.skill_name = s.skill);

SELECT 'companies' AS t, COUNT(*) AS n FROM company
UNION ALL SELECT 'jobs', COUNT(*) FROM job
UNION ALL SELECT 'job_skill', COUNT(*) FROM job_skill;