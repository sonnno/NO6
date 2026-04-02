-- 就诊通知表字段更新
-- 为 jiuzhentongzhi 表添加新字段以支持通知记录和重试机制

-- 预约编号
ALTER TABLE jiuzhentongzhi ADD COLUMN yuyuebianhao VARCHAR(64) DEFAULT NULL COMMENT '预约编号';

-- 通知类型：1-预约成功通知 2-就诊前一天提醒 3-就诊当天提醒
ALTER TABLE jiuzhentongzhi ADD COLUMN tongzhileixing INT DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前一天提醒 3-就诊当天提醒）';

-- 发送状态：0-待发送 1-发送成功 2-发送失败
ALTER TABLE jiuzhentongzhi ADD COLUMN fasongzhuangtai INT DEFAULT 0 COMMENT '发送状态（0-待发送 1-发送成功 2-发送失败）';

-- 失败原因
ALTER TABLE jiuzhentongzhi ADD COLUMN shibaiyuanyin VARCHAR(500) DEFAULT NULL COMMENT '失败原因';

-- 重试次数
ALTER TABLE jiuzhentongzhi ADD COLUMN chongshicishu INT DEFAULT 0 COMMENT '重试次数';

-- 用户接收状态：0-未接收 1-已接收 2-已读
ALTER TABLE jiuzhentongzhi ADD COLUMN jieshouzhuangtai INT DEFAULT 0 COMMENT '用户接收状态（0-未接收 1-已接收 2-已读）';

-- 接收时间
ALTER TABLE jiuzhentongzhi ADD COLUMN jieshoushijian DATETIME DEFAULT NULL COMMENT '接收时间';

-- 创建索引以提高查询性能
CREATE INDEX idx_yuyuebianhao ON jiuzhentongzhi(yuyuebianhao);
CREATE INDEX idx_fasongzhuangtai ON jiuzhentongzhi(fasongzhuangtai);
CREATE INDEX idx_tongzhileixing ON jiuzhentongzhi(tongzhileixing);
