-- 通知发送记录表
DROP TABLE IF EXISTS `tongzhi_send_record`;
CREATE TABLE `tongzhi_send_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhi_id` bigint(20) NULL DEFAULT NULL COMMENT '通知ID',
  `tongzhibianhao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知编号',
  `zhanghao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机',
  `send_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送状态',
  `retry_count` int(11) NULL DEFAULT 0 COMMENT '重试次数',
  `last_send_time` datetime(0) NULL DEFAULT NULL COMMENT '最后发送时间',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息',
  `send_type` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送类型',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知发送记录表' ROW_FORMAT = Dynamic;

-- 为就诊通知表添加新字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `send_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送状态' AFTER `tongzhibeizhu`,
ADD COLUMN `retry_count` int(11) NULL DEFAULT 0 COMMENT '重试次数' AFTER `send_status`,
ADD COLUMN `tongzhi_type` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知类型' AFTER `retry_count`;
