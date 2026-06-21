-- 龙城郎溪数据库初始化脚本（MySQL 5.7）
-- 字符集：utf8mb4，排序规则：utf8mb4_unicode_ci
-- 说明：本脚本面向 APP 游客展示端和 Web 后台管理端，APP 只展示已审核内容，后台负责发帖、审核、公告和账号管理。

CREATE DATABASE IF NOT EXISTS `longcheng_langxi`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `longcheng_langxi`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =========================
-- 1) 账号用户表（Web后台登录）
-- 对应：Web后台管理员账号和队伍账号；普通游客APP不登录
-- =========================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`              VARCHAR(36)  NOT NULL COMMENT '主键UUID',
  `account`         VARCHAR(64)  NOT NULL COMMENT '登录账号，如admin、dragon_001、horse_001、lion_boat_001、opera_001',
  `password_hash`   VARCHAR(255) NOT NULL COMMENT '密码哈希（MD5）',
  `role`            VARCHAR(32)  NOT NULL COMMENT '角色：admin/dragon_team/horse_team/lion_boat_team/opera_team',
  `team_id`         VARCHAR(64)  DEFAULT NULL COMMENT '关联队伍ID（队伍账号可用，管理员为空）',
  `status`          TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_account` (`account`),
  KEY `idx_sys_user_role` (`role`),
  KEY `idx_sys_user_team_id` (`team_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';


-- =========================
-- 2) 队伍档案表
-- 对应：TeamModel、team_service
-- =========================
DROP TABLE IF EXISTS `heritage_team`;
CREATE TABLE `heritage_team` (
  `id`                   VARCHAR(64)  NOT NULL COMMENT '队伍ID，如dragon_001',
  `name`                 VARCHAR(128) NOT NULL COMMENT '队伍名称',
  `account_type`         VARCHAR(32)  NOT NULL COMMENT '账号主体：龙灯/马灯/狮船/戏曲',
  `category`             VARCHAR(64)  NOT NULL COMMENT '分类属性：七星阵法龙/老龙翻山/青狮等',
  `slogan`               VARCHAR(30)  DEFAULT '' COMMENT '账号主页15字口号',
  `description`          VARCHAR(255) DEFAULT '' COMMENT '队伍简介',
  `avatar`               VARCHAR(255) DEFAULT '' COMMENT '头像URL',
  `cover_image`          VARCHAR(255) DEFAULT '' COMMENT '封面图URL',
  `custom_info`          VARCHAR(40)  DEFAULT '' COMMENT '账号主页20字自定义信息',
  `is_ritual_enabled`    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否允许点光请神/圆灯送神（龙灯、马灯为1）',
  `created_at`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_heritage_team_account_type` (`account_type`),
  KEY `idx_heritage_team_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='非遗队伍档案表';


-- =========================
-- 3) 帖子/演出主表
-- 对应：LocalPost / PostModel / TimelineEntity
-- =========================
DROP TABLE IF EXISTS `heritage_post`;
CREATE TABLE `heritage_post` (
  `id`               VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `team_id`          VARCHAR(64)  NOT NULL COMMENT '队伍ID',
  `team_name`        VARCHAR(128) NOT NULL COMMENT '队伍名称（冗余）',
  `account_type`     VARCHAR(32)  NOT NULL COMMENT '账号主体：龙灯/马灯/狮船/戏曲',
  `category`         VARCHAR(64)  NOT NULL COMMENT '分类属性',
  `title`            VARCHAR(255) NOT NULL COMMENT '标题',
  `activity_type`    VARCHAR(32)  NOT NULL COMMENT '活动类型显示名（兼容旧数据）',
  `activity_type_code` VARCHAR(32) NOT NULL COMMENT '活动类型编码，关联 dict_activity_type.code',
  `content`          TEXT         NOT NULL COMMENT '内容说明',
  `date`             DATE         NOT NULL COMMENT '活动日期',
  `start_time`       TIME         NOT NULL COMMENT '开始时间',
  `end_time`         TIME         NOT NULL COMMENT '结束时间',
  `country`          VARCHAR(64)  NOT NULL DEFAULT '中国' COMMENT '国家',
  `province`         VARCHAR(64)  NOT NULL DEFAULT '安徽省' COMMENT '省份',
  `city_county`      VARCHAR(64)  NOT NULL COMMENT '市县',
  `town`             VARCHAR(64)  NOT NULL COMMENT '乡镇',
  `address_detail`   VARCHAR(255) NOT NULL COMMENT '详细地址',
  `has_venue`        TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否有功场：1有，0无',
  `firework_level`   VARCHAR(32)  NOT NULL COMMENT '烟花等级：禁放区/有烟花/震撼5万+/夯到爆10万+',
  `interactions_json` TEXT        NOT NULL COMMENT '非遗互动标签JSON数组（MySQL5.7兼容）',
  `lat`              DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
  `lng`              DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
  `like_count`       INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
  `share_count`      INT          NOT NULL DEFAULT 0 COMMENT '转发数',
  `pinned`           TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `review_status`    VARCHAR(32)  NOT NULL DEFAULT 'pending' COMMENT '审核状态：pending待审核/approved已通过/rejected已驳回/offline已下架/deleted已删除',
  `reviewed_by`      VARCHAR(64)  DEFAULT NULL COMMENT '最后审核/处理人账号ID',
  `reviewed_at`      DATETIME     DEFAULT NULL COMMENT '最后审核/处理时间',
  `reject_reason`    VARCHAR(255) DEFAULT NULL COMMENT '最后驳回原因',
  `offline_reason`   VARCHAR(255) DEFAULT NULL COMMENT '最后下架原因',
  `created_by`       VARCHAR(64)  DEFAULT NULL COMMENT '兼容字段：创建人账号ID，建议与actual_publisher_id保持一致',
  `actual_publisher_id` VARCHAR(64) DEFAULT NULL COMMENT '实际发布人账号ID：队伍自行发布为队伍账号，管理员代发为管理员账号',
  `actual_publisher_role` VARCHAR(32) DEFAULT NULL COMMENT '实际发布人角色：admin/dragon_team/horse_team/lion_boat_team/opera_team',
  `is_admin_proxy`   TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否管理员代发：1是，0否',
  `proxy_admin_id`   VARCHAR(64)  DEFAULT NULL COMMENT '代发管理员账号ID，仅is_admin_proxy=1时填写',
  `proxy_admin_name` VARCHAR(128) DEFAULT NULL COMMENT '代发管理员显示名称，仅后台审计使用，APP前台不展示',
  `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_team_id` (`team_id`),
  KEY `idx_post_date` (`date`),
  KEY `idx_post_activity_type` (`activity_type`),
  KEY `idx_post_activity_type_code` (`activity_type_code`),
  KEY `idx_post_account_type` (`account_type`),
  KEY `idx_post_firework_level` (`firework_level`),
  KEY `idx_post_review_status_date` (`review_status`, `date`),
  KEY `idx_post_type_date` (`account_type`, `date`),
  KEY `idx_post_like_count` (`like_count`),
  KEY `idx_post_share_count` (`share_count`),
  KEY `idx_post_actual_publisher` (`actual_publisher_id`),
  KEY `idx_post_admin_proxy` (`is_admin_proxy`, `proxy_admin_id`),
  CONSTRAINT `fk_post_team` FOREIGN KEY (`team_id`) REFERENCES `heritage_team` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='演出帖子表';


-- =========================
-- 4) 帖子点赞表
-- 对应：POST /posts/:id/like、DELETE /posts/:id/like；按用户或设备防重复点赞
-- =========================
DROP TABLE IF EXISTS `post_like`;
CREATE TABLE `post_like` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '点赞记录ID',
  `post_id`         VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `user_id`         VARCHAR(64)  DEFAULT NULL COMMENT '用户账号ID，登录用户填写',
  `device_id`       VARCHAR(128) DEFAULT NULL COMMENT '游客设备ID，未登录游客填写',
  `actor_key`       VARCHAR(160) NOT NULL COMMENT '点赞去重身份：user:{user_id}或device:{device_id}',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_like_actor` (`post_id`, `actor_key`),
  KEY `idx_post_like_post_id` (`post_id`),
  KEY `idx_post_like_user_id` (`user_id`),
  KEY `idx_post_like_device_id` (`device_id`),
  CONSTRAINT `fk_post_like_post` FOREIGN KEY (`post_id`) REFERENCES `heritage_post` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子点赞表';


-- =========================
-- 5) 帖子转发表
-- 对应：POST /posts/:id/share；记录每次转发并汇总到heritage_post.share_count
-- =========================
DROP TABLE IF EXISTS `post_share`;
CREATE TABLE `post_share` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '转发记录ID',
  `post_id`         VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `user_id`         VARCHAR(64)  DEFAULT NULL COMMENT '用户账号ID，登录用户填写',
  `device_id`       VARCHAR(128) DEFAULT NULL COMMENT '游客设备ID，未登录游客填写',
  `channel`         VARCHAR(64)  DEFAULT NULL COMMENT '转发渠道，如wechat/session/timeline/link',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '转发时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_share_post_id` (`post_id`),
  KEY `idx_post_share_user_id` (`user_id`),
  KEY `idx_post_share_device_id` (`device_id`),
  KEY `idx_post_share_channel` (`channel`),
  KEY `idx_post_share_created_at` (`created_at`),
  CONSTRAINT `fk_post_share_post` FOREIGN KEY (`post_id`) REFERENCES `heritage_post` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子转发表';


-- =========================
-- 6) 帖子媒体表
-- 对应：APP LocalPost.imageUrls/videoUrls；正式上传后按URL、类型、排序存储
-- =========================
DROP TABLE IF EXISTS `post_media`;
CREATE TABLE `post_media` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '媒体ID',
  `post_id`         VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `media_type`      VARCHAR(16)  NOT NULL COMMENT '媒体类型：image/video',
  `url`             VARCHAR(512) NOT NULL COMMENT '媒体URL',
  `cover_url`       VARCHAR(512) DEFAULT NULL COMMENT '视频封面URL，图片可为空',
  `sort_order`      INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `status`          VARCHAR(32)  NOT NULL DEFAULT 'approved' COMMENT '媒体状态：pending/approved/rejected/deleted',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_media_post_sort` (`post_id`, `sort_order`),
  KEY `idx_post_media_type` (`media_type`),
  KEY `idx_post_media_status` (`status`),
  CONSTRAINT `fk_post_media_post` FOREIGN KEY (`post_id`) REFERENCES `heritage_post` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子媒体表';


-- =========================
-- 7) 帖子发布记录表
-- 对应：Web后台查看发布记录；队伍自发、管理员代发都要留痕
-- =========================
DROP TABLE IF EXISTS `post_publish_log`;
CREATE TABLE `post_publish_log` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '发布记录ID',
  `post_id`         VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `post_title`      VARCHAR(255) NOT NULL COMMENT '帖子标题快照',
  `team_id`         VARCHAR(64)  NOT NULL COMMENT '前台归属队伍ID',
  `team_name`       VARCHAR(128) NOT NULL COMMENT '前台归属队伍名称快照',
  `account_type`    VARCHAR(32)  NOT NULL COMMENT '账号主体快照：龙灯/马灯/狮船/戏曲',
  `category`        VARCHAR(64)  NOT NULL COMMENT '分类属性快照',
  `publish_type`    VARCHAR(32)  NOT NULL COMMENT '发布类型：team_self队伍自发/admin_proxy管理员代发',
  `publisher_id`    VARCHAR(64)  DEFAULT NULL COMMENT '实际发布人账号ID',
  `publisher_role`  VARCHAR(32)  DEFAULT NULL COMMENT '实际发布人角色：admin/dragon_team/horse_team/lion_boat_team/opera_team',
  `publisher_name`  VARCHAR(128) DEFAULT NULL COMMENT '实际发布人显示名称',
  `proxy_admin_id`  VARCHAR(64)  DEFAULT NULL COMMENT '代发管理员账号ID，仅管理员代发时填写',
  `proxy_admin_name` VARCHAR(128) DEFAULT NULL COMMENT '代发管理员显示名称，仅后台审计使用',
  `review_status`   VARCHAR(32)  NOT NULL DEFAULT 'pending' COMMENT '发布后初始审核状态，通常为pending或approved',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_publish_log_post_id` (`post_id`),
  KEY `idx_post_publish_log_team` (`team_id`, `created_at`),
  KEY `idx_post_publish_log_publisher` (`publisher_id`, `created_at`),
  KEY `idx_post_publish_log_proxy_admin` (`proxy_admin_id`, `created_at`),
  KEY `idx_post_publish_log_created_at` (`created_at`),
  CONSTRAINT `fk_publish_log_post` FOREIGN KEY (`post_id`) REFERENCES `heritage_post` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子发布记录表';


-- =========================
-- 8) 作品审核记录表
-- 对应：Web后台作品审核，通过/驳回/下架/恢复/删除都要留痕
-- =========================
DROP TABLE IF EXISTS `post_review_log`;
CREATE TABLE `post_review_log` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '审核记录ID',
  `post_id`         VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `from_status`     VARCHAR(32)  DEFAULT NULL COMMENT '变更前状态',
  `to_status`       VARCHAR(32)  NOT NULL COMMENT '变更后状态：pending/approved/rejected/offline/deleted',
  `reason`          VARCHAR(255) DEFAULT NULL COMMENT '原因说明，如驳回原因/下架原因',
  `reviewer_id`     VARCHAR(64)  NOT NULL COMMENT '操作人账号ID',
  `reviewer_name`   VARCHAR(128) DEFAULT NULL COMMENT '操作人显示名称',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_review_log_post_id` (`post_id`),
  KEY `idx_post_review_log_to_status` (`to_status`),
  KEY `idx_post_review_log_created_at` (`created_at`),
  CONSTRAINT `fk_review_log_post` FOREIGN KEY (`post_id`) REFERENCES `heritage_post` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作品审核记录表';


-- =========================
-- 9) 管理员操作记录表
-- 对应：Web后台查看操作记录；账号、帖子、公告、烟花等级等重要操作都记录
-- =========================
DROP TABLE IF EXISTS `admin_operation_log`;
CREATE TABLE `admin_operation_log` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '操作记录ID',
  `operator_id`     VARCHAR(64)  NOT NULL COMMENT '操作人账号ID',
  `operator_role`   VARCHAR(32)  NOT NULL COMMENT '操作人角色：admin/dragon_team/horse_team/lion_boat_team/opera_team',
  `operator_name`   VARCHAR(128) DEFAULT NULL COMMENT '操作人显示名称',
  `action`          VARCHAR(64)  NOT NULL COMMENT '操作类型，如post.publish/post.proxy_publish/post.approve/post.reject/post.offline/account.update/notice.publish',
  `target_type`     VARCHAR(64)  NOT NULL COMMENT '目标类型：post/account/notice/team/firework_level等',
  `target_id`       VARCHAR(64)  NOT NULL COMMENT '目标ID',
  `before_json`     TEXT         DEFAULT NULL COMMENT '操作前数据JSON（MySQL5.7兼容）',
  `after_json`      TEXT         DEFAULT NULL COMMENT '操作后数据JSON（MySQL5.7兼容）',
  `remark`          VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `ip_address`      VARCHAR(64)  DEFAULT NULL COMMENT '操作IP',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_admin_operation_operator` (`operator_id`, `created_at`),
  KEY `idx_admin_operation_target` (`target_type`, `target_id`),
  KEY `idx_admin_operation_action` (`action`),
  KEY `idx_admin_operation_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员操作记录表';


-- =========================
-- 10) 烟花等级字典表
-- 对应：Web后台烟花等级增删改查；帖子发布时从这里选择
-- =========================
DROP TABLE IF EXISTS `firework_level_dict`;
CREATE TABLE `firework_level_dict` (
  `id`            VARCHAR(64)  NOT NULL COMMENT '烟花等级ID，建议英文编码',
  `name`          VARCHAR(64)  NOT NULL COMMENT '等级名称：禁放区/有烟花/震撼5万+/夯到爆10万+',
  `admin_only`    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否仅管理员可设置：1是，0否',
  `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `enabled`       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0停用',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_firework_level_name` (`name`),
  KEY `idx_firework_level_sort` (`enabled`, `sort_order`),
  KEY `idx_firework_level_admin_only` (`admin_only`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='烟花等级字典';


-- =========================
-- 11) 帖子烟花等级变更记录表
-- 对应：记录谁把帖子烟花等级改成夯到爆10万+等关键操作
-- =========================
DROP TABLE IF EXISTS `post_firework_level_log`;
CREATE TABLE `post_firework_level_log` (
  `id`              VARCHAR(64)  NOT NULL COMMENT '变更记录ID',
  `post_id`         VARCHAR(64)  NOT NULL COMMENT '帖子ID',
  `from_level`      VARCHAR(64)  DEFAULT NULL COMMENT '变更前烟花等级',
  `to_level`        VARCHAR(64)  NOT NULL COMMENT '变更后烟花等级',
  `operator_id`     VARCHAR(64)  NOT NULL COMMENT '操作人账号ID',
  `operator_role`   VARCHAR(32)  NOT NULL COMMENT '操作人角色：admin/dragon_team/horse_team/lion_boat_team/opera_team',
  `operator_name`   VARCHAR(128) DEFAULT NULL COMMENT '操作人显示名称',
  `reason`          VARCHAR(255) DEFAULT NULL COMMENT '变更原因',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_firework_log_post_id` (`post_id`),
  KEY `idx_post_firework_log_to_level` (`to_level`),
  KEY `idx_post_firework_log_operator` (`operator_id`, `created_at`),
  KEY `idx_post_firework_log_created_at` (`created_at`),
  CONSTRAINT `fk_post_firework_log_post` FOREIGN KEY (`post_id`) REFERENCES `heritage_post` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子烟花等级变更记录表';


-- =========================
-- 12) 演出类型字典表（365筛选可配置）
-- =========================
DROP TABLE IF EXISTS `dict_activity_type`;
CREATE TABLE `dict_activity_type` (
  `code`           VARCHAR(32)  NOT NULL COMMENT '类型编码，如show_plan/charity/ritual_open',
  `name`           VARCHAR(64)  NOT NULL COMMENT '类型中文名，如出灯安排',
  `scope`          VARCHAR(32)  NOT NULL DEFAULT 'normal' COMMENT '类型分组：normal/ritual/extended',
  `sort_order`     INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `enabled`        TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0停用',
  `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`code`),
  UNIQUE KEY `uk_dict_activity_type_name` (`name`),
  KEY `idx_dict_activity_type_scope_sort` (`scope`, `sort_order`),
  KEY `idx_dict_activity_type_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='演出类型字典';


-- =========================
-- 13) 非遗互动标签字典表
-- 对应：Web后台互动标签管理；帖子发布时从这里选择，结果仍存heritage_post.interactions_json
-- =========================
DROP TABLE IF EXISTS `interaction_tag`;
CREATE TABLE `interaction_tag` (
  `id`            VARCHAR(64)  NOT NULL COMMENT '标签ID，建议英文编码',
  `name`          VARCHAR(64)  NOT NULL COMMENT '标签名称，如马灯/鱼灯/旱船/青狮/戏曲/醒狮/其他',
  `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `enabled`       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0停用',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_interaction_tag_name` (`name`),
  KEY `idx_interaction_tag_sort` (`enabled`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='非遗互动标签字典';


-- =========================
-- 14) 系统公告表
-- 对应：Notice
-- =========================
DROP TABLE IF EXISTS `system_notice`;
CREATE TABLE `system_notice` (
  `id`            VARCHAR(64)  NOT NULL COMMENT '公告ID',
  `title`         VARCHAR(255) NOT NULL COMMENT '公告标题',
  `content`       MEDIUMTEXT   NOT NULL COMMENT '公告正文',
  `status`        VARCHAR(32)  NOT NULL DEFAULT 'draft' COMMENT '公告状态：draft草稿/published已发布/offline已下架/deleted已删除',
  `enabled`       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0停用',
  `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序值，越大越靠前；同排序按发布时间倒序',
  `published_at`  DATETIME     DEFAULT NULL COMMENT '发布时间，草稿可为空',
  `offline_at`    DATETIME     DEFAULT NULL COMMENT '下架时间',
  `deleted_at`    DATETIME     DEFAULT NULL COMMENT '删除时间（软删除）',
  `is_urgent`     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否紧急',
  `nav_address`   VARCHAR(255) DEFAULT NULL COMMENT '导航地址（不填则不展示导航按钮）',
  `nav_label`     VARCHAR(128) DEFAULT NULL COMMENT '导航展示名称（如主会场）',
  `lng`           VARCHAR(32)  DEFAULT NULL COMMENT '经度',
  `lat`           VARCHAR(32)  DEFAULT NULL COMMENT '纬度',
  `share_count`   INT          NOT NULL DEFAULT 0 COMMENT '转发数',
  `publisher`     VARCHAR(128) NOT NULL DEFAULT '系统管理员' COMMENT '发布人',
  `image_urls_json`  TEXT      DEFAULT NULL COMMENT '公告图片URL数组JSON',
  `attachments_json` TEXT      DEFAULT NULL COMMENT '附件数组JSON，结构[{name,url}]',
  `created_by`    VARCHAR(64)  DEFAULT NULL COMMENT '发布人账号ID',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_notice_status_published` (`status`, `enabled`, `published_at`),
  KEY `idx_notice_home_sort` (`status`, `enabled`, `sort_order`, `published_at`),
  KEY `idx_notice_is_urgent` (`is_urgent`),
  KEY `idx_notice_deleted_at` (`deleted_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告';

INSERT INTO `system_notice` (`id`, `title`, `content`, `status`, `enabled`, `sort_order`, `published_at`, `is_urgent`, `nav_address`, `nav_label`, `lng`, `lat`, `share_count`, `publisher`, `image_urls_json`, `attachments_json`)
VALUES
  (
    'n001',
    '龙城郎溪非遗文化节即将开幕',
    '第七届龙城郎溪非物质文化遗产文化节将于2026年10月1日至10月7日在郎溪古城举办。届时将有七星龙灯巡游、老龙翻山表演、鱼化龙水上展演、建平马灯队夜间游演、青狮旱船巡游、梅渚旱船表演以及郎溪戏曲社经典剧目展演等丰富多彩的活动。欢迎广大市民和游客前来观赏，感受千年非遗文化的独特魅力。',
    'published',
    1,
    100,
    '2026-10-01 08:00:00',
    1,
    '安徽省宣城市郎溪县古城南门广场',
    '古城南门广场主会场',
    NULL,
    NULL,
    0,
    '郎溪县龙灯协会办公室',
    '["https://images.unsplash.com/photo-1531058020387-3be344556be6?w=1200","https://images.unsplash.com/photo-1521334884684-d80222895322?w=1200"]',
    '[{"name":"活动节目单.pdf","url":"https://example.com/files/2026_festival_program.pdf"},{"name":"交通指引.docx","url":"https://example.com/files/traffic_guide.docx"}]'
  ),
  (
    'n_agreement',
    '用户协议',
    '<h2>龙城郎溪用户协议</h2><p>欢迎使用龙城郎溪。请您在使用本应用前认真阅读并充分理解本协议全部内容。您开始访问、浏览或使用本应用，即视为已经阅读、理解并同意接受本协议约束。</p><h3>一、服务内容</h3><p>龙城郎溪为郎溪县非遗文化展示平台，向用户提供公告浏览、演出信息查看、队伍介绍、技艺分类展示等信息服务。</p><h3>二、使用规范</h3><p>您应当遵守法律法规和公序良俗，不得利用本应用发布、传播违法违规、有害、失实、侵权或扰乱平台秩序的信息。</p><p>未经平台书面许可，您不得对平台内容进行爬取、镜像、篡改、批量复制或用于任何商业用途。</p><h3>三、知识产权</h3><p>本应用展示的页面设计、图文内容、标识、数据整理结果及相关素材，除依法归第三方所有的内容外，其知识产权归龙城郎溪平台或权利人所有。未经授权不得擅自使用。</p><h3>四、服务变更与中断</h3><p>平台可根据运营安排、系统维护、内容调整或不可抗力因素，对部分服务进行升级、调整、中断或停止，但会尽量以合理方式提前提示。</p><h3>五、免责声明</h3><p>平台展示内容主要来源于已审核的公开文化活动与后台管理发布信息。平台会尽力保证信息准确、及时，但不对因第三方原因、网络环境、终端设备、不可抗力或信息时效性导致的偏差承担绝对保证责任。</p><h3>六、协议更新</h3><p>平台有权根据实际需要更新本协议。更新后的协议发布后即生效。您继续使用本应用，视为接受更新后的协议内容。</p><h3>七、联系我们</h3><p>如您对本协议有任何疑问，可通过关于页面中的联系方式与我们联系。</p>',
    'published',
    1,
    1000,
    '2026-05-31 08:00:00',
    0,
    NULL,
    NULL,
    NULL,
    NULL,
    0,
    '龙城郎溪平台',
    NULL,
    NULL
  ),
  (
    'n_privacy',
    '隐私政策',
    '<h2>龙城郎溪隐私政策</h2><p>龙城郎溪重视您的个人信息与隐私保护。本政策旨在说明我们如何收集、使用、保存和保护您的相关信息。</p><h3>一、我们收集的信息</h3><p>在您使用本应用过程中，我们可能收集以下信息：设备标识信息、基础访问日志、页面浏览行为、点赞与分享记录、系统错误日志，以及您主动触发的导航、外链打开等操作信息。</p><h3>二、信息使用目的</h3><p>我们收集信息主要用于：保障应用稳定运行、优化页面展示与访问性能、统计热门内容、排查故障、改进产品体验，以及满足必要的安全审计要求。</p><h3>三、信息共享与披露</h3><p>除法律法规要求，或为履行安全、合规义务外，我们不会向无关第三方出售您的个人信息。涉及地图导航、外部网页打开等场景时，相关服务可能由第三方提供，您在跳转后将受第三方隐私政策约束。</p><h3>四、信息存储与保护</h3><p>我们会采取合理的技术和管理措施保护您的信息安全，包括访问控制、日志审计、权限隔离和必要的数据备份机制。</p><h3>五、您的权利</h3><p>您有权了解本政策内容，并可通过联系我们对相关问题进行咨询与反馈。如法律法规赋予您更多权利，我们也将依法保障。</p><h3>六、未成年人保护</h3><p>如您为未成年人，请在监护人指导下使用本应用，并在必要情况下由监护人阅读并同意本政策。</p><h3>七、政策更新</h3><p>当隐私政策发生重要调整时，我们会通过合理方式进行提示。更新后您继续使用本应用，即视为接受更新后的隐私政策。</p>',
    'published',
    1,
    999,
    '2026-05-31 08:00:00',
    0,
    NULL,
    NULL,
    NULL,
    NULL,
    0,
    '龙城郎溪平台',
    NULL,
    NULL
  )
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `content` = VALUES(`content`),
  `status` = VALUES(`status`),
  `enabled` = VALUES(`enabled`),
  `sort_order` = VALUES(`sort_order`),
  `published_at` = VALUES(`published_at`),
  `is_urgent` = VALUES(`is_urgent`),
  `nav_address` = VALUES(`nav_address`),
  `nav_label` = VALUES(`nav_label`),
  `lng` = VALUES(`lng`),
  `lat` = VALUES(`lat`),
  `share_count` = VALUES(`share_count`),
  `publisher` = VALUES(`publisher`),
  `image_urls_json` = VALUES(`image_urls_json`),
  `attachments_json` = VALUES(`attachments_json`),
  `updated_at` = CURRENT_TIMESTAMP;


-- =========================
-- 15) 账号分类字典表
-- 对应：Web后台账号分类管理；龙灯、马灯、狮船、戏曲分类统一配置
-- =========================
DROP TABLE IF EXISTS `account_category`;
CREATE TABLE `account_category` (
  `id`            VARCHAR(64)  NOT NULL COMMENT '分类ID，建议英文编码',
  `account_type`  VARCHAR(32)  NOT NULL COMMENT '账号主体：龙灯/马灯/狮船/戏曲',
  `name`          VARCHAR(64)  NOT NULL COMMENT '分类名称，如老龙翻山/鱼化龙/旱船/青狮/戏曲',
  `selectable`    TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '后台创建/编辑账号时是否可选择：1可选，0灰色不可选',
  `display_label` VARCHAR(64)  DEFAULT '' COMMENT '后台展示标签，默认可与name一致',
  `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `enabled`       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0停用',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_category_type_name` (`account_type`, `name`),
  KEY `idx_account_category_type_sort` (`account_type`, `enabled`, `sort_order`),
  KEY `idx_account_category_selectable` (`selectable`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账号分类字典';


-- =========================
-- 16) 技艺分类首页配置表
-- 对应：home_page「技艺分类」区域；支持后台配置、排序、灰色不可选、跳转目标
-- =========================
DROP TABLE IF EXISTS `dragon_skill_category`;
CREATE TABLE `dragon_skill_category` (
  `id`            VARCHAR(64)  NOT NULL COMMENT '分类ID，建议英文编码',
  `name`          VARCHAR(64)  NOT NULL COMMENT '分类名称：南门古龙/老龙翻山/鱼化龙/七星阵法龙/其他绝技',
  `subtitle`      VARCHAR(64)  DEFAULT '' COMMENT '副标题，如"经典绝技"、"龙灯发源"',
  `icon`          VARCHAR(64)  NOT NULL DEFAULT 'category_outlined' COMMENT 'Material图标名称，如terrain_outlined',
  `show_on_home`  TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否在APP首页技艺分类区域展示：1展示，0不展示',
  `selectable`    TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否可点击/可作为账号分类选择：1可选，0灰色不可选',
  `target_type`   VARCHAR(32)  NOT NULL DEFAULT 'category' COMMENT '点击目标类型：category/page/disabled',
  `target_value`  VARCHAR(128) DEFAULT NULL COMMENT '点击目标值：分类名或页面路由；disabled时为空',
  `sort_order`    INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  `enabled`       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0停用',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dragon_skill_category_name` (`name`),
  KEY `idx_dragon_skill_category_home_sort` (`show_on_home`, `enabled`, `sort_order`),
  KEY `idx_dragon_skill_category_selectable` (`selectable`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='技艺分类首页配置';


-- =========================
-- 初始化示例数据（可按需保留/删除）
-- =========================

INSERT INTO `sys_user` (`id`, `account`, `password_hash`, `role`, `team_id`, `status`)
VALUES
  ('u_admin_001', 'admin', 'e10adc3949ba59abbe56e057f20f883e', 'admin', NULL, 1),
  ('u_dragon_001', 'dragon_001', 'e10adc3949ba59abbe56e057f20f883e', 'dragon_team', 'dragon_001', 1),
  ('u_horse_001', 'horse_001', 'e10adc3949ba59abbe56e057f20f883e', 'horse_team', 'madeng_001', 1),
  ('u_lion_boat_001', 'lion_boat_001', 'e10adc3949ba59abbe56e057f20f883e', 'lion_boat_team', 'shichuan_001', 1),
  ('u_opera_001', 'opera_001', 'e10adc3949ba59abbe56e057f20f883e', 'opera_team', 'xiqu_001', 1)
ON DUPLICATE KEY UPDATE `updated_at` = CURRENT_TIMESTAMP;

INSERT INTO `heritage_team` (`id`, `name`, `account_type`, `category`, `slogan`, `description`, `avatar`, `custom_info`, `is_ritual_enabled`)
VALUES
  ('dragon_001', '七星龙队', '龙灯', '七星阵法龙', '七星阵法，祈福安康', '七星阵法龙灯演出队伍，守艺多年，灯耀乡邻。', '', '守艺廿年，灯耀乡邻', 1),
  ('dragon_002', '老龙翻山队', '龙灯', '老龙翻山', '老龙翻山，气势如虹', '老龙翻山经典演出队伍。', '', '经典老龙翻山队伍', 1),
  ('dragon_003', '鱼化龙队', '龙灯', '鱼化龙', '鱼跃成龙，福满人间', '鱼化龙民俗绝技演出队伍。', '', '水上鱼化龙绝技', 1),
  ('madeng_001', '建平马灯队', '马灯', '马灯', '马灯踏春，灯火迎福', '马灯队伍，保留点光请神和圆灯送神入口。', '', '建平传统马灯队', 1),
  ('shichuan_001', '建平青狮队', '狮船', '青狮', '青狮开路，福到万家', '青狮民俗演出队伍。', '', '建平青狮民俗队', 0),
  ('shichuan_002', '梅渚旱船队', '狮船', '旱船', '旱船巡游，喜庆满街', '旱船民俗演出账号。', '', '梅渚旱船巡游队', 0),
  ('xiqu_001', '郎溪戏曲社', '戏曲', '戏曲', '唱念做打，戏韵郎溪', '戏曲非遗演出账号。', '', '郎溪本地戏曲社', 0)
ON DUPLICATE KEY UPDATE `updated_at` = CURRENT_TIMESTAMP;

INSERT INTO `firework_level_dict` (`id`, `name`, `admin_only`, `sort_order`, `enabled`)
VALUES
  ('firework_forbidden', '禁放区', 0, 1, 1),
  ('firework_normal', '有烟花', 0, 2, 1),
  ('firework_50k', '震撼5万+', 0, 3, 1),
  ('firework_100k', '夯到爆10万+', 1, 4, 1)
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `admin_only` = VALUES(`admin_only`),
  `sort_order` = VALUES(`sort_order`),
  `enabled` = VALUES(`enabled`),
  `updated_at` = CURRENT_TIMESTAMP;

INSERT INTO `dict_activity_type` (`code`, `name`, `scope`, `sort_order`, `enabled`)
VALUES
  ('show_plan', '出灯安排', 'normal', 1, 1),
  ('charity', '爱心公益', 'normal', 2, 1),
  ('ritual_open', '点光请神', 'ritual', 10, 1),
  ('ritual_close', '圆灯送神', 'ritual', 11, 1)
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `scope` = VALUES(`scope`),
  `sort_order` = VALUES(`sort_order`),
  `enabled` = VALUES(`enabled`),
  `updated_at` = CURRENT_TIMESTAMP;

INSERT INTO `interaction_tag` (`id`, `name`, `sort_order`, `enabled`)
VALUES
  ('madeng', '马灯', 1, 1),
  ('yudeng', '鱼灯', 2, 1),
  ('hanchuan', '旱船', 3, 1),
  ('qingshi', '青狮', 4, 1),
  ('xiqu', '戏曲', 5, 1),
  ('xingshi', '醒狮', 6, 1),
  ('other', '其他', 99, 1)
ON DUPLICATE KEY UPDATE
  `sort_order` = VALUES(`sort_order`),
  `enabled` = VALUES(`enabled`),
  `updated_at` = CURRENT_TIMESTAMP;

-- 历史数据迁移：将旧 activity_type 填充到 activity_type_code
UPDATE `heritage_post`
SET `activity_type_code` = CASE `activity_type`
  WHEN '出灯安排' THEN 'show_plan'
  WHEN '爱心公益' THEN 'charity'
  WHEN '点光请神' THEN 'ritual_open'
  WHEN '圆灯送神' THEN 'ritual_close'
  ELSE CONCAT('custom_', LOWER(HEX(MD5(`activity_type`))))
END
WHERE `activity_type_code` IS NULL OR `activity_type_code` = '';

INSERT INTO `account_category` (`id`, `account_type`, `name`, `selectable`, `display_label`, `sort_order`, `enabled`)
VALUES
  ('dragon_nanmen', '龙灯', '南门古龙', 0, '南门古龙', 0, 1),
  ('dragon_old', '龙灯', '老龙翻山', 1, '老龙翻山', 1, 1),
  ('dragon_yuhua', '龙灯', '鱼化龙', 1, '鱼化龙', 2, 1),
  ('dragon_qixing', '龙灯', '七星阵法龙', 1, '七星阵法龙', 3, 1),
  ('dragon_other', '龙灯', '其他绝技', 1, '其他绝技', 99, 1),
  ('madeng_default', '马灯', '马灯', 1, '马灯', 1, 1),
  ('shichuan_hanchuan', '狮船', '旱船', 1, '旱船', 1, 1),
  ('shichuan_qingshi', '狮船', '青狮', 1, '青狮', 2, 1),
  ('shichuan_xingshi', '狮船', '醒狮', 1, '醒狮', 3, 1),
  ('xiqu_default', '戏曲', '戏曲', 1, '戏曲', 1, 1)
ON DUPLICATE KEY UPDATE
  `selectable` = VALUES(`selectable`),
  `display_label` = VALUES(`display_label`),
  `sort_order` = VALUES(`sort_order`),
  `enabled` = VALUES(`enabled`),
  `updated_at` = CURRENT_TIMESTAMP;

INSERT INTO `dragon_skill_category` (`id`, `name`, `subtitle`, `icon`, `show_on_home`, `selectable`, `target_type`, `target_value`, `sort_order`, `enabled`)
VALUES
  ('dragon_nanmen', '南门古龙', '龙灯发源', 'temple_buddhist_outlined', 1, 0, 'disabled', NULL, 0, 1),
  ('dragon_old', '老龙翻山', '经典绝技', 'terrain_outlined', 1, 1, 'category', '老龙翻山', 1, 1),
  ('dragon_yuhua', '鱼化龙', '经典绝技', 'water_drop_outlined', 1, 1, 'category', '鱼化龙', 2, 1),
  ('dragon_qixing', '七星阵法龙', '经典绝技', 'auto_awesome', 1, 1, 'category', '七星阵法龙', 3, 1),
  ('dragon_other', '其他绝技', '更多绝技', 'category_outlined', 1, 1, 'category', '其他绝技', 99, 1)
ON DUPLICATE KEY UPDATE
  `subtitle` = VALUES(`subtitle`),
  `icon` = VALUES(`icon`),
  `show_on_home` = VALUES(`show_on_home`),
  `selectable` = VALUES(`selectable`),
  `target_type` = VALUES(`target_type`),
  `target_value` = VALUES(`target_value`),
  `sort_order` = VALUES(`sort_order`),
  `enabled` = VALUES(`enabled`),
  `updated_at` = CURRENT_TIMESTAMP;


-- =========================
-- 17) App 版本发布表
-- 对应：后台 App 版本管理；App 关于页手动检查更新
-- =========================
DROP TABLE IF EXISTS `app_version_release`;
CREATE TABLE `app_version_release` (
  `id`            VARCHAR(64)   NOT NULL COMMENT '版本记录ID',
  `platform`      VARCHAR(16)   NOT NULL COMMENT '平台：android/ios',
  `version_name`  VARCHAR(32)   NOT NULL COMMENT '版本名称，如1.0.1',
  `version_code`  INT           NOT NULL COMMENT '版本号，如11',
  `title`         VARCHAR(128)  DEFAULT '' COMMENT '更新标题',
  `release_notes` TEXT          DEFAULT NULL COMMENT '更新日志',
  `download_url`  VARCHAR(500)  DEFAULT NULL COMMENT '安卓APK下载地址',
  `store_url`     VARCHAR(500)  DEFAULT NULL COMMENT '应用商店地址',
  `apk_file_name` VARCHAR(255)  DEFAULT NULL COMMENT 'APK文件名',
  `file_size`     BIGINT        DEFAULT NULL COMMENT '文件大小，字节',
  `published`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否发布生效',
  `enabled`       TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '是否启用',
  `release_time`  DATETIME      DEFAULT NULL COMMENT '发布时间',
  `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_app_version_platform` (`platform`, `published`, `enabled`, `version_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='App版本发布';

INSERT INTO `app_version_release` (`id`, `platform`, `version_name`, `version_code`, `title`, `release_notes`, `download_url`, `store_url`, `apk_file_name`, `file_size`, `published`, `enabled`, `release_time`)
VALUES
  ('app_android_10010', 'android', '1.0.0', 10, '首个正式版本', '1. 支持公告浏览\n2. 支持队伍与技艺展示\n3. 支持关于页手动检查更新', '', '', NULL, NULL, 0, 1, '2026-06-04 10:00:00'),
  ('app_ios_10010', 'ios', '1.0.0', 10, '首个正式版本', '1. 支持公告浏览\n2. 支持队伍与技艺展示\n3. 支持关于页手动检查更新', NULL, '', NULL, NULL, 0, 1, '2026-06-04 10:00:00')
ON DUPLICATE KEY UPDATE
  `version_name` = VALUES(`version_name`),
  `version_code` = VALUES(`version_code`),
  `title` = VALUES(`title`),
  `release_notes` = VALUES(`release_notes`),
  `download_url` = VALUES(`download_url`),
  `store_url` = VALUES(`store_url`),
  `apk_file_name` = VALUES(`apk_file_name`),
  `file_size` = VALUES(`file_size`),
  `published` = VALUES(`published`),
  `enabled` = VALUES(`enabled`),
  `release_time` = VALUES(`release_time`),
  `updated_at` = CURRENT_TIMESTAMP;

SET FOREIGN_KEY_CHECKS = 1;
