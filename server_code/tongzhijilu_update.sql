-- 通知记录功能数据库更新脚本

-- 1. 创建通知记录表
CREATE TABLE IF NOT EXISTS `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `yuyuebianhao` varchar(200) DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) DEFAULT NULL COMMENT '用户账号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前一天提醒 3-就诊当天提醒）',
  `tongzhineirong` text COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送成功 2-发送失败）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `shibaiyuanyin` varchar(500) DEFAULT NULL COMMENT '失败原因',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '用户接收状态（0-未接收 1-已接收 2-已读）',
  `jieshoushijian` datetime DEFAULT NULL COMMENT '接收时间',
  `jihuafasongshijian` datetime DEFAULT NULL COMMENT '计划发送时间',
  `addtime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yuyuebianhao` (`yuyuebianhao`),
  KEY `idx_zhanghao` (`zhanghao`),
  KEY `idx_fasongzhuangtai` (`fasongzhuangtai`),
  KEY `idx_jihuafasongshijian` (`jihuafasongshijian`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知记录表';

-- 2. 添加菜单（如果menu表存在）
-- 通知记录管理菜单
INSERT INTO `menu` (`parentid`, `name`, `url`, `seq`, `icon`, `addtime`) 
SELECT 0, '通知记录管理', '', 9, 'el-icon-message', NOW()
FROM DUAL 
WHERE NOT EXISTS (SELECT 1 FROM `menu` WHERE `name` = '通知记录管理');

-- 获取通知记录管理菜单的ID
SET @parentId = (SELECT id FROM `menu` WHERE `name` = '通知记录管理' LIMIT 1);

-- 添加子菜单
INSERT INTO `menu` (`parentid`, `name`, `url`, `seq`, `icon`, `addtime`) 
SELECT @parentId, '通知记录', 'tongzhijilu', 1, '', NOW()
FROM DUAL 
WHERE NOT EXISTS (SELECT 1 FROM `menu` WHERE `name` = '通知记录' AND `parentid` = @parentId);

-- 3. 添加管理员权限（如果存在相关权限表）
-- 这里假设有users表，给管理员添加权限
-- 实际项目中可能需要根据具体的权限表结构调整

-- 4. 添加字典数据（如果存在字典表）
-- 通知类型字典
-- INSERT INTO `dictionary` (`type`, `code`, `name`, `sort`, `addtime`) VALUES
-- ('tongzhileixing', '1', '预约成功通知', 1, NOW()),
-- ('tongzhileixing', '2', '就诊前一天提醒', 2, NOW()),
-- ('tongzhileixing', '3', '就诊当天提醒', 3, NOW()),
-- ('fasongzhuangtai', '0', '待发送', 1, NOW()),
-- ('fasongzhuangtai', '1', '发送成功', 2, NOW()),
-- ('fasongzhuangtai', '2', '发送失败', 3, NOW()),
-- ('jieshouzhuangtai', '0', '未接收', 1, NOW()),
-- ('jieshouzhuangtai', '1', '已接收', 2, NOW()),
-- ('jieshouzhuangtai', '2', '已读', 3, NOW());
