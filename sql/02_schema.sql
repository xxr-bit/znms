-- ============================================================
-- 智面 · 数据库建表脚本  v0.1
-- MySQL 8.0 / InnoDB / utf8mb4
-- 使用：mysql -u root -p < 02_schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS zhimian
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE zhimian;

-- ------------------------------------------------------------
-- 1. 账户与安全
-- ------------------------------------------------------------
CREATE TABLE sys_user (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username         VARCHAR(50)     NOT NULL COMMENT '登录名',
  email            VARCHAR(120)    NOT NULL COMMENT '邮箱',
  phone            VARCHAR(20)     NULL     COMMENT '手机号（明文存，展示时打码）',
  password_hash    VARCHAR(100)    NOT NULL COMMENT 'BCrypt',
  real_name        VARCHAR(50)     NULL,
  avatar_url       VARCHAR(255)    NULL,
  role             VARCHAR(20)     NOT NULL COMMENT 'SEEKER/RECRUITER/ADMIN',
  status           VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/BANNED/PENDING',
  login_fail_count TINYINT UNSIGNED NOT NULL DEFAULT 0,
  locked_until     DATETIME        NULL COMMENT '锁定截止时间',
  token_version    INT UNSIGNED    NOT NULL DEFAULT 1 COMMENT '自增即使旧 token 失效',
  last_login_at    DATETIME        NULL,
  created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at       DATETIME        NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  UNIQUE KEY uk_email (email),
  KEY idx_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统一账户';

CREATE TABLE sys_login_log (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id    BIGINT UNSIGNED NULL,
  username   VARCHAR(50)     NOT NULL,
  ip         VARCHAR(45)     NULL,
  user_agent VARCHAR(255)    NULL,
  result     VARCHAR(10)     NOT NULL COMMENT 'SUCCESS/FAIL',
  reason     VARCHAR(100)    NULL,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_time (user_id, created_at),
  KEY idx_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志';

CREATE TABLE sys_operation_log (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  operator_id   BIGINT UNSIGNED NOT NULL,
  operator_role VARCHAR(20)     NOT NULL,
  action        VARCHAR(50)     NOT NULL,
  target_type   VARCHAR(30)     NULL,
  target_id     BIGINT UNSIGNED NULL,
  detail        JSON            NULL,
  ip            VARCHAR(45)     NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_operator_time (operator_id, created_at),
  KEY idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志';

CREATE TABLE sys_audit_access_log (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  viewer_id      BIGINT UNSIGNED NOT NULL,
  viewer_role    VARCHAR(20)     NOT NULL,
  target_user_id BIGINT UNSIGNED NOT NULL,
  target_type    VARCHAR(30)     NOT NULL COMMENT 'RESUME/REPORT/CONTACT',
  target_id      BIGINT UNSIGNED NULL,
  reason         VARCHAR(200)    NULL,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_viewer_time (viewer_id, created_at),
  KEY idx_target_user (target_user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感数据访问日志';

-- ------------------------------------------------------------
-- 2. 求职者
-- ------------------------------------------------------------
CREATE TABLE seeker_profile (
  user_id         BIGINT UNSIGNED NOT NULL,
  target_position VARCHAR(50)     NULL,
  years_exp       DECIMAL(3,1)    NULL,
  education_level VARCHAR(20)     NULL,
  city            VARCHAR(50)     NULL,
  tech_direction  VARCHAR(50)     NULL,
  self_intro      TEXT            NULL,
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  KEY idx_target_position (target_position)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职者档案';

CREATE TABLE seeker_privacy (
  user_id            BIGINT UNSIGNED NOT NULL,
  resume_public      TINYINT(1)      NOT NULL DEFAULT 0,
  allow_report_view  TINYINT(1)      NOT NULL DEFAULT 0,
  allow_contact_view TINYINT(1)      NOT NULL DEFAULT 0,
  updated_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职者隐私设置';

-- ------------------------------------------------------------
-- 3. 简历
-- ------------------------------------------------------------
CREATE TABLE resume (
  id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id            BIGINT UNSIGNED NOT NULL,
  title              VARCHAR(100)    NOT NULL,
  file_name          VARCHAR(255)    NULL,
  file_path          VARCHAR(500)    NULL,
  file_size          INT UNSIGNED    NULL,
  file_type          VARCHAR(10)     NULL,
  parse_status       VARCHAR(20)     NOT NULL DEFAULT 'PENDING'
                     COMMENT 'PENDING/PARSING/SUCCESS/FAILED',
  parse_error        VARCHAR(500)    NULL,
  is_default         TINYINT(1)      NOT NULL DEFAULT 0,
  completeness_score TINYINT UNSIGNED NULL,
  raw_text           MEDIUMTEXT      NULL,
  created_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at         DATETIME        NULL,
  PRIMARY KEY (id),
  KEY idx_user_default (user_id, is_default),
  KEY idx_parse_status (parse_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历主表';

CREATE TABLE resume_basic (
  resume_id       BIGINT UNSIGNED NOT NULL,
  full_name       VARCHAR(50)     NULL,
  phone           VARCHAR(20)     NULL,
  email           VARCHAR(120)    NULL,
  city            VARCHAR(50)     NULL,
  years_exp       DECIMAL(3,1)    NULL,
  education_level VARCHAR(20)     NULL,
  job_intention   VARCHAR(100)    NULL,
  self_evaluation TEXT            NULL,
  PRIMARY KEY (resume_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历基本信息';

CREATE TABLE resume_education (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  resume_id   BIGINT UNSIGNED NOT NULL,
  school      VARCHAR(100)    NULL,
  major       VARCHAR(100)    NULL,
  degree      VARCHAR(20)     NULL,
  start_date  VARCHAR(7)      NULL COMMENT 'YYYY-MM',
  end_date    VARCHAR(7)      NULL,
  description TEXT            NULL,
  sort_order  SMALLINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_resume (resume_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教育经历';

CREATE TABLE resume_experience (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  resume_id    BIGINT UNSIGNED NOT NULL,
  company      VARCHAR(100)    NULL,
  position     VARCHAR(100)    NULL,
  start_date   VARCHAR(7)      NULL,
  end_date     VARCHAR(7)      NULL,
  description  TEXT            NULL,
  achievements TEXT            NULL,
  sort_order   SMALLINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_resume (resume_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实习/工作经历';

CREATE TABLE resume_project (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  resume_id    BIGINT UNSIGNED NOT NULL,
  project_name VARCHAR(150)    NULL,
  role_name    VARCHAR(100)    NULL,
  start_date   VARCHAR(7)      NULL,
  end_date     VARCHAR(7)      NULL,
  description  TEXT            NULL,
  tech_stack   VARCHAR(255)    NULL,
  achievements TEXT            NULL,
  sort_order   SMALLINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_resume (resume_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目经历';

CREATE TABLE resume_skill (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  resume_id  BIGINT UNSIGNED NOT NULL,
  skill_name VARCHAR(50)     NOT NULL,
  level      VARCHAR(20)     NULL,
  sort_order SMALLINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_resume (resume_id),
  KEY idx_skill (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能';

-- ------------------------------------------------------------
-- 4. 企业、职位
-- ------------------------------------------------------------
CREATE TABLE company (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name         VARCHAR(100)    NOT NULL,
  industry     VARCHAR(50)     NULL,
  scale        VARCHAR(30)     NULL,
  city         VARCHAR(50)     NULL,
  description  TEXT            NULL,
  logo_url     VARCHAR(255)    NULL,
  license_url  VARCHAR(255)    NULL,
  audit_status VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  audit_remark VARCHAR(500)    NULL,
  audited_by   BIGINT UNSIGNED NULL,
  audited_at   DATETIME        NULL,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at   DATETIME        NULL,
  PRIMARY KEY (id),
  KEY idx_audit_status (audit_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业';

CREATE TABLE recruiter_profile (
  user_id        BIGINT UNSIGNED NOT NULL,
  company_id     BIGINT UNSIGNED NOT NULL,
  real_name      VARCHAR(50)     NULL,
  position_title VARCHAR(50)     NULL,
  phone          VARCHAR(20)     NULL,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  KEY idx_company (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘方档案（单企业）';

CREATE TABLE job (
  id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  company_id         BIGINT UNSIGNED NOT NULL,
  publisher_id       BIGINT UNSIGNED NOT NULL,
  title              VARCHAR(100)    NOT NULL,
  description        MEDIUMTEXT      NULL COMMENT 'JD 全文',
  city               VARCHAR(50)     NULL,
  salary_min         INT UNSIGNED    NULL,
  salary_max         INT UNSIGNED    NULL,
  exp_required       VARCHAR(20)     NULL,
  education_required VARCHAR(20)     NULL,
  headcount          SMALLINT UNSIGNED NULL,
  status             VARCHAR(20)     NOT NULL DEFAULT 'DRAFT'
                     COMMENT 'DRAFT/ONLINE/OFFLINE/DELETED',
  view_count         INT UNSIGNED    NOT NULL DEFAULT 0,
  apply_count        INT UNSIGNED    NOT NULL DEFAULT 0,
  published_at       DATETIME        NULL,
  created_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at         DATETIME        NULL,
  PRIMARY KEY (id),
  KEY idx_company_status (company_id, status),
  KEY idx_status_city (status, city),
  KEY idx_published (status, published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位';

CREATE TABLE job_skill (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  job_id     BIGINT UNSIGNED NOT NULL,
  skill_name VARCHAR(50)     NOT NULL,
  required   TINYINT(1)      NOT NULL DEFAULT 1,
  PRIMARY KEY (id),
  KEY idx_job (job_id),
  KEY idx_skill (skill_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位技能要求';

-- ------------------------------------------------------------
-- 5. 闭环：投递与邀约
-- ------------------------------------------------------------
CREATE TABLE job_application (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  job_id      BIGINT UNSIGNED NOT NULL,
  seeker_id   BIGINT UNSIGNED NOT NULL,
  resume_id   BIGINT UNSIGNED NOT NULL,
  status      VARCHAR(20)     NOT NULL DEFAULT 'SUBMITTED'
              COMMENT 'SUBMITTED/VIEWED/INVITED/REJECTED/WITHDRAWN',
  match_score TINYINT UNSIGNED NULL,
  created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_job_seeker (job_id, seeker_id),
  KEY idx_seeker (seeker_id, created_at),
  KEY idx_job_status (job_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递记录';

CREATE TABLE invitation (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  job_id        BIGINT UNSIGNED NOT NULL,
  company_id    BIGINT UNSIGNED NOT NULL,
  recruiter_id  BIGINT UNSIGNED NOT NULL,
  seeker_id     BIGINT UNSIGNED NOT NULL,
  message       VARCHAR(500)    NULL,
  expected_time DATETIME        NULL,
  status        VARCHAR(20)     NOT NULL DEFAULT 'PENDING'
                COMMENT 'PENDING/ACCEPTED/REJECTED/EXPIRED/CANCELLED',
  responded_at  DATETIME        NULL,
  expires_at    DATETIME        NOT NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_seeker_status (seeker_id, status),
  KEY idx_recruiter (recruiter_id, created_at),
  KEY idx_expire (status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邀约';

-- ------------------------------------------------------------
-- 6. 面试
-- ------------------------------------------------------------
CREATE TABLE interview_session (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  seeker_id      BIGINT UNSIGNED NOT NULL,
  resume_id      BIGINT UNSIGNED NOT NULL,
  job_id         BIGINT UNSIGNED NULL,
  jd_text        TEXT            NULL,
  interview_type VARCHAR(20)     NOT NULL COMMENT 'TECH/HR/MIXED',
  difficulty     VARCHAR(20)     NOT NULL COMMENT 'JUNIOR/MID/SENIOR',
  question_count TINYINT UNSIGNED NOT NULL,
  status         VARCHAR(20)     NOT NULL DEFAULT 'IN_PROGRESS'
                 COMMENT 'IN_PROGRESS/COMPLETED/ABORTED',
  current_seq    TINYINT UNSIGNED NOT NULL DEFAULT 0,
  started_at     DATETIME        NULL,
  ended_at       DATETIME        NULL,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at     DATETIME        NULL COMMENT '软删除；删除时报告隐藏、授权置 REVOKED',
  PRIMARY KEY (id),
  KEY idx_seeker_time (seeker_id, created_at),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试场次';

CREATE TABLE interview_question (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  session_id      BIGINT UNSIGNED NOT NULL,
  seq_no          TINYINT UNSIGNED NOT NULL,
  question_text   TEXT            NOT NULL,
  dimension       VARCHAR(30)     NULL,
  follow_up_count TINYINT UNSIGNED NOT NULL DEFAULT 0,
  status          VARCHAR(20)     NOT NULL DEFAULT 'ASKED'
                  COMMENT 'ASKED/ANSWERED/SKIPPED',
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_session_seq (session_id, seq_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试题目';

CREATE TABLE interview_message (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  session_id   BIGINT UNSIGNED NOT NULL,
  question_id  BIGINT UNSIGNED NULL,
  seq_no       INT UNSIGNED    NOT NULL,
  speaker      VARCHAR(20)     NOT NULL COMMENT 'INTERVIEWER/CANDIDATE',
  content      TEXT            NOT NULL,
  is_follow_up TINYINT(1)      NOT NULL DEFAULT 0,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_session_seq (session_id, seq_no),
  KEY idx_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试对话消息';

-- ------------------------------------------------------------
-- 7. 报告与授权
-- ------------------------------------------------------------
CREATE TABLE interview_report (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  session_id       BIGINT UNSIGNED NOT NULL,
  overall_score    TINYINT UNSIGNED NULL,
  grade            VARCHAR(10)     NULL,
  dim_professional TINYINT UNSIGNED NULL,
  dim_expression   TINYINT UNSIGNED NULL,
  dim_project      TINYINT UNSIGNED NULL,
  dim_match        TINYINT UNSIGNED NULL,
  dim_adaptability TINYINT UNSIGNED NULL,
  summary          TEXT            NULL,
  improvement_json JSON            NULL,
  recommend_json   JSON            NULL,
  status           VARCHAR(20)     NOT NULL DEFAULT 'GENERATING'
                   COMMENT 'GENERATING/SUCCESS/FAILED',
  model            VARCHAR(50)     NULL,
  created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评估报告';

CREATE TABLE report_question_eval (
  id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  report_id        BIGINT UNSIGNED NOT NULL,
  question_id      BIGINT UNSIGNED NOT NULL,
  score            TINYINT UNSIGNED NULL,
  highlights       TEXT            NULL,
  issues           TEXT            NULL,
  reference_points TEXT            NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_report_question (report_id, question_id),
  KEY idx_report (report_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='逐题点评';

CREATE TABLE report_grant (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  report_id  BIGINT UNSIGNED NOT NULL,
  seeker_id  BIGINT UNSIGNED NOT NULL,
  company_id BIGINT UNSIGNED NOT NULL,
  status     VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/REVOKED',
  granted_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  revoked_at DATETIME        NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_report_company (report_id, company_id),
  KEY idx_company (company_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报告授权给企业';

-- ------------------------------------------------------------
-- 8. 匹配快照
-- ------------------------------------------------------------
CREATE TABLE match_result (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  seeker_id       BIGINT UNSIGNED NOT NULL,
  resume_id       BIGINT UNSIGNED NOT NULL,
  job_id          BIGINT UNSIGNED NULL,
  jd_text         TEXT            NULL,
  total_score     TINYINT UNSIGNED NULL,
  dim_skill       TINYINT UNSIGNED NULL,
  dim_exp         TINYINT UNSIGNED NULL,
  dim_edu         TINYINT UNSIGNED NULL,
  dim_project     TINYINT UNSIGNED NULL,
  gap_json        JSON            NULL,
  suggestion_json JSON            NULL,
  model           VARCHAR(50)     NULL,
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_seeker_time (seeker_id, created_at),
  KEY idx_job (job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 匹配结果快照';

-- ------------------------------------------------------------
-- 9. 招聘方运营（P1）
-- ------------------------------------------------------------
CREATE TABLE candidate_favorite (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  recruiter_id BIGINT UNSIGNED NOT NULL,
  seeker_id    BIGINT UNSIGNED NOT NULL,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_recruiter_seeker (recruiter_id, seeker_id),
  KEY idx_seeker (seeker_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='候选人收藏';

CREATE TABLE candidate_tag (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  company_id BIGINT UNSIGNED NOT NULL,
  name       VARCHAR(30)     NOT NULL,
  color      VARCHAR(10)     NULL,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_company_name (company_id, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='候选人标签定义';

CREATE TABLE candidate_tag_rel (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  tag_id     BIGINT UNSIGNED NOT NULL,
  seeker_id  BIGINT UNSIGNED NOT NULL,
  created_by BIGINT UNSIGNED NOT NULL,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tag_seeker (tag_id, seeker_id),
  KEY idx_seeker (seeker_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='候选人标签关联';

-- ------------------------------------------------------------
-- 10. 系统
-- ------------------------------------------------------------
CREATE TABLE sys_notification (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id    BIGINT UNSIGNED NOT NULL,
  type       VARCHAR(30)     NOT NULL,
  title      VARCHAR(100)    NOT NULL,
  content    VARCHAR(500)    NULL,
  biz_type   VARCHAR(30)     NULL,
  biz_id     BIGINT UNSIGNED NULL,
  is_read    TINYINT(1)      NOT NULL DEFAULT 0,
  created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知';

CREATE TABLE sys_quota_usage (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id    BIGINT UNSIGNED NOT NULL,
  usage_date DATE            NOT NULL,
  quota_type VARCHAR(20)     NOT NULL COMMENT 'INTERVIEW/RESUME_PARSE/JOB_VIEW',
  used_count INT UNSIGNED    NOT NULL DEFAULT 0,
  updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_date_type (user_id, usage_date, quota_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日配额使用';

CREATE TABLE sys_config (
  config_key   VARCHAR(50)  NOT NULL,
  config_value VARCHAR(500) NOT NULL,
  description  VARCHAR(200) NULL,
  updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台配置 KV';

CREATE TABLE sys_notice (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title        VARCHAR(100)    NOT NULL,
  content      TEXT            NULL,
  status       VARCHAR(20)     NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/OFFLINE',
  published_at DATETIME        NULL,
  created_by   BIGINT UNSIGNED NOT NULL,
  created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status_time (status, published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='全站公告';

CREATE TABLE sys_report (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  reporter_id   BIGINT UNSIGNED NOT NULL,
  target_type   VARCHAR(30)     NOT NULL COMMENT 'JOB/USER',
  target_id     BIGINT UNSIGNED NOT NULL,
  reason        VARCHAR(500)    NOT NULL,
  status        VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/HANDLED/IGNORED',
  handled_by    BIGINT UNSIGNED NULL,
  handled_at    DATETIME        NULL,
  handle_remark VARCHAR(500)    NULL,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报';

-- ============================================================
-- 可选：外键约束（课程若要求体现参照完整性，取消注释执行）
-- 注意：外键会约束删除顺序，生产环境常见做法是只建索引不建外键
-- ============================================================
-- ALTER TABLE seeker_profile      ADD CONSTRAINT fk_seeker_user      FOREIGN KEY (user_id)    REFERENCES sys_user(id);
-- ALTER TABLE seeker_privacy      ADD CONSTRAINT fk_privacy_user     FOREIGN KEY (user_id)    REFERENCES sys_user(id);
-- ALTER TABLE resume              ADD CONSTRAINT fk_resume_user      FOREIGN KEY (user_id)    REFERENCES sys_user(id);
-- ALTER TABLE resume_basic        ADD CONSTRAINT fk_basic_resume     FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE resume_education    ADD CONSTRAINT fk_edu_resume       FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE resume_experience   ADD CONSTRAINT fk_exp_resume       FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE resume_project      ADD CONSTRAINT fk_proj_resume      FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE resume_skill        ADD CONSTRAINT fk_skill_resume     FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE recruiter_profile   ADD CONSTRAINT fk_recruiter_user   FOREIGN KEY (user_id)    REFERENCES sys_user(id);
-- ALTER TABLE recruiter_profile   ADD CONSTRAINT fk_recruiter_company FOREIGN KEY (company_id) REFERENCES company(id);
-- ALTER TABLE job                 ADD CONSTRAINT fk_job_company      FOREIGN KEY (company_id) REFERENCES company(id);
-- ALTER TABLE job_skill           ADD CONSTRAINT fk_jobskill_job     FOREIGN KEY (job_id)     REFERENCES job(id);
-- ALTER TABLE job_application     ADD CONSTRAINT fk_app_job          FOREIGN KEY (job_id)     REFERENCES job(id);
-- ALTER TABLE job_application     ADD CONSTRAINT fk_app_resume       FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE invitation          ADD CONSTRAINT fk_inv_job          FOREIGN KEY (job_id)     REFERENCES job(id);
-- ALTER TABLE interview_session   ADD CONSTRAINT fk_session_resume   FOREIGN KEY (resume_id)  REFERENCES resume(id);
-- ALTER TABLE interview_question  ADD CONSTRAINT fk_question_session FOREIGN KEY (session_id) REFERENCES interview_session(id);
-- ALTER TABLE interview_message   ADD CONSTRAINT fk_msg_session      FOREIGN KEY (session_id) REFERENCES interview_session(id);
-- ALTER TABLE interview_report    ADD CONSTRAINT fk_report_session   FOREIGN KEY (session_id) REFERENCES interview_session(id);
-- ALTER TABLE report_question_eval ADD CONSTRAINT fk_eval_report     FOREIGN KEY (report_id)  REFERENCES interview_report(id);
-- ALTER TABLE report_grant        ADD CONSTRAINT fk_grant_report     FOREIGN KEY (report_id)  REFERENCES interview_report(id);

-- ============================================================
-- 初始化数据
-- ============================================================
-- 超管账号（密码 admin123，BCrypt 加密；首次登录强制修改）
-- 由后端初始化类写入，避免脚本里硬编码哈希
INSERT INTO sys_config(config_key, config_value, description) VALUES
  ('quota.interview.daily',   '2',  '求职者每日模拟面试次数'),
  ('quota.resume_parse.daily','5',  '求职者每日简历解析次数'),
  ('quota.job_view.daily',    '50', '招聘方每日查看候选人详情次数'),
  ('invitation.expire.days',  '7',  '邀约有效天数'),
  ('login.fail.lock.count',   '5',  '登录失败锁定阈值'),
  ('login.fail.lock.minutes', '15', '锁定时长（分钟）'),
  ('resume.max.size.mb',      '10', '简历上传大小上限'),
  ('report.wechat',           '',   '报告授权默认关闭')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);