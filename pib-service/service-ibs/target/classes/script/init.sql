CREATE TABLE `ibs_admin_info` (
                                  `admin_id` bigint NOT NULL AUTO_INCREMENT COMMENT '管理员唯一标识',
                                  `username` varchar(50) NOT NULL COMMENT '管理员账号',
                                  `password` varchar(255) NOT NULL COMMENT '密码（BCrypt加密）',
                                  `real_name` varchar(50) DEFAULT NULL COMMENT '管理员姓名',
                                  `status` tinyint DEFAULT '1' COMMENT '账户状态：1-正常，0-禁用',
                                  `login_error_count` int DEFAULT '0' COMMENT '连续登录错误次数',
                                  `lock_time` datetime DEFAULT NULL COMMENT '账户锁定时间',
                                  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  PRIMARY KEY (`admin_id`),
                                  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员信息表';
