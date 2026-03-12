-- 就诊通知功能升级SQL
-- 1. 修改jiuzhentongzhi表，添加通知状态相关字段

-- 添加发送状态字段 (0:待发送, 1:发送中, 2:发送成功, 3:发送失败)
ALTER TABLE jiuzhentongzhi ADD COLUMN send_status INT DEFAULT 0 COMMENT '发送状态：0-待发送，1-发送中，2-发送成功，3-发送失败';

-- 添加接收状态字段 (0:未接收, 1:已接收, 2:已读)
ALTER TABLE jiuzhentongzhi ADD COLUMN receive_status INT DEFAULT 0 COMMENT '接收状态：0-未接收，1-已接收，2-已读';

-- 添加重试次数字段
ALTER TABLE jiuzhentongzhi ADD COLUMN retry_count INT DEFAULT 0 COMMENT '重试次数';

-- 添加最大重试次数字段
ALTER TABLE jiuzhentongzhi ADD COLUMN max_retry_count INT DEFAULT 3 COMMENT '最大重试次数';

-- 添加发送时间字段
ALTER TABLE jiuzhentongzhi ADD COLUMN send_time DATETIME COMMENT '实际发送时间';

-- 添加接收时间字段
ALTER TABLE jiuzhentongzhi ADD COLUMN receive_time DATETIME COMMENT '用户接收时间';

-- 添加失败原因字段
ALTER TABLE jiuzhentongzhi ADD COLUMN fail_reason VARCHAR(500) COMMENT '发送失败原因';

-- 添加通知类型字段 (1:预约成功通知, 2:就诊前一天提醒, 3:就诊前一小时提醒)
ALTER TABLE jiuzhentongzhi ADD COLUMN notify_type INT DEFAULT 1 COMMENT '通知类型：1-预约成功通知，2-就诊前一天提醒，3-就诊前一小时提醒';

-- 2. 创建通知发送日志表
CREATE TABLE IF NOT EXISTS notification_log (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    addtime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    notification_id BIGINT(20) NOT NULL COMMENT '关联的通知ID',
    notify_type INT DEFAULT 1 COMMENT '通知类型',
    operation VARCHAR(200) COMMENT '操作类型：发送/重试/接收确认',
    status INT COMMENT '操作结果状态：0-失败，1-成功',
    message VARCHAR(500) COMMENT '操作信息/错误信息',
    PRIMARY KEY (id),
    INDEX idx_notification_id (notification_id),
    INDEX idx_addtime (addtime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送日志表';

-- 3. 创建通知配置表（用于管理员配置通知参数）
CREATE TABLE IF NOT EXISTS notification_config (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    addtime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    config_name VARCHAR(200) NOT NULL COMMENT '配置名称',
    config_key VARCHAR(200) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    remark VARCHAR(500) COMMENT '备注说明',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知配置表';

-- 插入默认配置
INSERT INTO notification_config (config_name, config_key, config_value, remark) VALUES
('最大重试次数', 'max_retry_count', '3', '通知发送失败后的最大重试次数'),
('重试间隔（分钟）', 'retry_interval_minutes', '5', '每次重试之间的间隔时间'),
('是否启用通知', 'notification_enabled', 'true', '是否启用就诊通知功能'),
('提前一天提醒时间', 'notify_one_day_before', '09:00', '就诊前一天提醒的发送时间（24小时制）'),
('提前一小时提醒', 'notify_one_hour_before', 'true', '是否在就诊前一小时发送提醒');
