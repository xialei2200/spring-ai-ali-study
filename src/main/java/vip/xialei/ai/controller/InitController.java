package vip.xialei.ai.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.xialei.ai.model.dto.Result;

/**
 * 数据库初始化控制器
 */
@RestController
@RequestMapping("/init")
public class InitController {

    private final JdbcTemplate jdbcTemplate;

    public InitController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping("/create-table")
    public Result<String> createTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS `user` (
                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                `username` VARCHAR(50) NOT NULL COMMENT '用户名',
                `password` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码',
                `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
                `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
                `status` TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
                `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                PRIMARY KEY (`id`),
                UNIQUE KEY `uk_username` (`username`),
                KEY `idx_email` (`email`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表'
            """;
        jdbcTemplate.execute(sql);
        return Result.success("表创建成功", null);
    }

    @PostMapping("/fix-password")
    public Result<String> fixPasswordColumn() {
        try {
            String alterSql = "ALTER TABLE `user` MODIFY COLUMN `password` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码'";
            jdbcTemplate.execute(alterSql);
            return Result.success("password字段已修复", null);
        } catch (Exception e) {
            return Result.success("password字段修复失败: " + e.getMessage(), null);
        }
    }
}
