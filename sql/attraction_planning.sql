-- ============================================================================
--  远行 · 旅行规划   完整建库建表 + 种子数据脚本（单文件版）
--
--  合并自：
--    sql/region.sql                   全国旅游地区目录
--    sql/destination_attraction.sql   目的地 / 景点 / 旅游清单
--    sql/user.sql                     用户表与体验账号
--    sql/attraction_add_lnglat.sql    景点经纬度补列与回填（老库兼容）
--    attraction_planning.sql          操作审计日志表
--
--  数据源：application-dev.properties -> jdbc:mysql://localhost:3306/attraction_planning
--
--  执行方式：
--    1. 命令行：mysql --default-character-set=utf8mb4 -uroot -p < attraction_planning.sql
--    2. IDEA Database 控制台：打开 attraction_planning 连接后整段执行
--    3. Navicat / DBeaver：新建查询，粘贴后运行
--
--  说明：
--    - 目标库为 MySQL 5.7+，字符集统一 utf8mb4 / utf8mb4_general_ci。
--    - 业务主键统一由 SnowflakeUtil 在 Java 里生成，库里不自增；
--      种子数据使用固定大整数 ID，便于脚本重复执行。
--    - 脚本可重复执行：建表 IF NOT EXISTS，种子数据 ON DUPLICATE KEY UPDATE；
--      经纬度补列用 information_schema 判断后再 ALTER。
--    - 逻辑删除统一 deleted=0/1，业务查询都要带 deleted=0。
-- ============================================================================

SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

-- ---------------------------------------------------------------------------
-- 0. 建库（与 spring.datasource.url 中的库名保持一致，已存在则跳过）
-- ---------------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS `attraction_planning`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

ALTER DATABASE `attraction_planning`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE `attraction_planning`;

-- ---------------------------------------------------------------------------
-- 1. 全国旅游地区目录表 region
--    type：PROVINCE 省级行政区 / CITY 城市（province 记录所属省级行政区）
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `region`
(
    `id`          BIGINT       NOT NULL COMMENT '主键（固定种子ID）',
    `name`        VARCHAR(64)  NOT NULL COMMENT '地区名称，如：成都',
    `type`        VARCHAR(16)  NOT NULL DEFAULT 'CITY' COMMENT '类型：PROVINCE 省级 / CITY 城市',
    `province`    VARCHAR(64)           DEFAULT NULL COMMENT '所属省级行政区，如：四川',
    `summary`     VARCHAR(255)          DEFAULT NULL COMMENT '一句话简介',
    `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_region_type` (`type`),
    KEY `idx_region_province` (`province`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='全国旅游地区目录';

-- ---------------------------------------------------------------------------
-- 2. 目的地总表 destination：如“北京”“上海”
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `destination`
(
    `id`          BIGINT       NOT NULL COMMENT '主键，java 雪花算法生成',
    `name`        VARCHAR(64)  NOT NULL COMMENT '目的地名称，如：北京',
    `country`     VARCHAR(64)           DEFAULT '中国' COMMENT '国家',
    `province`    VARCHAR(64)           DEFAULT NULL COMMENT '省份/直辖市',
    `city`        VARCHAR(64)           DEFAULT NULL COMMENT '城市',
    `summary`     VARCHAR(500)          DEFAULT NULL COMMENT '一句话简介',
    `cover_image` VARCHAR(255)          DEFAULT NULL COMMENT '封面图地址',
    `hot`         TINYINT      NOT NULL DEFAULT 0 COMMENT '是否热门：1 热门 / 0 普通',
    `state`       VARCHAR(16)  NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED 可推荐 / DISABLED 停用',
    `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除 / 1 已删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_destination_name` (`name`),
    KEY `idx_destination_state` (`state`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='目的地总表';

-- ---------------------------------------------------------------------------
-- 3. 景点表 attraction：属于某个目的地
--    (destination_id, name) 唯一，避免同一目的地出现重名景点
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `attraction`
(
    `id`             BIGINT        NOT NULL COMMENT '主键，java 雪花算法生成',
    `destination_id` BIGINT        NOT NULL COMMENT '所属目的地 id，对应 destination.id',
    `name`           VARCHAR(128)  NOT NULL COMMENT '景点名称，如：故宫博物院',
    `description`    VARCHAR(1000)          DEFAULT NULL COMMENT '景点简介，也作为 AI 推荐理由的兜底',
    `address`        VARCHAR(255)           DEFAULT NULL COMMENT '地址',
    `category`       VARCHAR(32)            DEFAULT NULL COMMENT '分类：人文 / 自然 / 美食 / 亲子 / 休闲',
    `ticket_price`   DECIMAL(10, 2)         DEFAULT NULL COMMENT '门票价格（元），免费填 0',
    `open_time`      VARCHAR(64)            DEFAULT NULL COMMENT '开放时间描述',
    `cover_image`    VARCHAR(255)           DEFAULT NULL COMMENT '封面图地址',
    `rating`         DECIMAL(3, 1)          DEFAULT 5.0 COMMENT '评分，0.0-5.0',
    `tags`           VARCHAR(255)           DEFAULT NULL COMMENT '标签，逗号分隔，如：历史,建筑',
    `longitude`      DECIMAL(10, 6)         DEFAULT NULL COMMENT '经度，GCJ02/WGS84',
    `latitude`       DECIMAL(10, 6)         DEFAULT NULL COMMENT '纬度，GCJ02/WGS84',
    `sort`           INT           NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    `state`          VARCHAR(16)   NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED 可推荐 / DISABLED 停用',
    `deleted`        TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除 / 1 已删除',
    `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_attraction_destination_name` (`destination_id`, `name`),
    KEY `idx_attraction_destination` (`destination_id`, `state`, `deleted`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='景点表';

-- ---------------------------------------------------------------------------
-- 4. 用户旅游清单 travel_list：一个用户在一个目的地只有一份清单
--    state：PLANNING 计划中 / TRAVELING 旅行中 / FINISHED 已结束
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `travel_list`
(
    `id`             BIGINT       NOT NULL COMMENT '主键，java 雪花算法生成',
    `user_id`        BIGINT       NOT NULL COMMENT '用户 id，对应 user.id',
    `destination_id` BIGINT       NOT NULL COMMENT '目的地 id，对应 destination.id',
    `title`          VARCHAR(128)          DEFAULT NULL COMMENT '清单标题，如：北京旅行清单',
    `state`          VARCHAR(16)  NOT NULL DEFAULT 'PLANNING' COMMENT 'PLANNING 计划中 / TRAVELING 旅行中 / FINISHED 已结束',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_travel_list_user_destination` (`user_id`, `destination_id`),
    KEY `idx_travel_list_user` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='用户旅游清单';

-- ---------------------------------------------------------------------------
-- 5. 清单项 travel_list_item：清单里选中了哪些景点
--    (travel_list_id, attraction_id) 唯一，同一景点重复加入只保留一条
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `travel_list_item`
(
    `id`             BIGINT       NOT NULL COMMENT '主键，java 雪花算法生成',
    `travel_list_id` BIGINT       NOT NULL COMMENT '所属清单 id，对应 travel_list.id',
    `attraction_id`  BIGINT       NOT NULL COMMENT '景点 id，对应 attraction.id',
    `sort`           INT          NOT NULL DEFAULT 0 COMMENT '排序值',
    `note`           VARCHAR(255)          DEFAULT NULL COMMENT '用户备注',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_item_list_attraction` (`travel_list_id`, `attraction_id`),
    KEY `idx_item_list` (`travel_list_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='旅游清单项';

-- ---------------------------------------------------------------------------
-- 6. 用户表 user
--    id 由 SnowflakeUtil 生成；password 存 MD5 32 位小写十六进制；
--    state / role / travel_state 存枚举名，对应 UserState / UserRole / TravelState。
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user`
(
    `id`           BIGINT       NOT NULL COMMENT 'primary key, generated by SnowflakeUtil',
    `username`     VARCHAR(16)  NOT NULL COMMENT 'login name, 1-6 chars (Chinese/letters/digits/underscore)',
    `password`     CHAR(32)     NOT NULL COMMENT 'MD5 lowercase hex of password',
    `phone`        VARCHAR(11)  NOT NULL COMMENT 'mobile number, used as Redis token key',
    `avatar`       VARCHAR(255)          DEFAULT NULL COMMENT 'avatar url, nullable',
    `state`        VARCHAR(16)  NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL or ILLEGAL',
    `role`         VARCHAR(16)  NOT NULL DEFAULT 'USER' COMMENT 'USER or ADMIN',
    `travel_state` VARCHAR(16)  NOT NULL DEFAULT 'PLANNING' COMMENT 'PLANNING / TRAVELING / FINISHED',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'created at',
    `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated at',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    UNIQUE KEY `uk_user_phone` (`phone`),
    KEY `idx_user_travel_state` (`travel_state`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='user account';

-- ---------------------------------------------------------------------------
-- 7. 操作审计日志 audit_log
--    由 AuditLogAspect 异步写入，初始化脚本只建表，不造历史日志数据。
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `audit_log`
(
    `id`          BIGINT       NOT NULL COMMENT '日志ID（雪花算法生成，非自增）',
    `trace_id`    VARCHAR(64)           DEFAULT NULL COMMENT '链路追踪ID，便于关联同一次请求',
    `user_id`     BIGINT                DEFAULT NULL COMMENT '操作人ID',
    `username`    VARCHAR(50)           DEFAULT NULL COMMENT '操作人用户名',
    `module`      VARCHAR(32)  NOT NULL COMMENT '业务模块：admin_user / song / playlist ...',
    `action`      VARCHAR(64)  NOT NULL COMMENT '操作动作：修改用户状态 / 登录 ...',
    `method`      VARCHAR(128)          DEFAULT NULL COMMENT 'Java 方法签名',
    `uri`         VARCHAR(255)          DEFAULT NULL COMMENT '请求路径',
    `ip`          VARCHAR(64)           DEFAULT NULL COMMENT '客户端IP',
    `params`      VARCHAR(2000)         DEFAULT NULL COMMENT '脱敏后的请求参数',
    `result_code` INT                   DEFAULT NULL COMMENT '业务返回码，1=成功',
    `success`     TINYINT               DEFAULT NULL COMMENT '是否成功：1 成功 / 0 失败',
    `cost`        BIGINT                DEFAULT NULL COMMENT '耗时（毫秒）',
    `create_time` DATETIME              DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    PRIMARY KEY (`id`),
    KEY `idx_audit_user` (`user_id`, `create_time`),
    KEY `idx_audit_module` (`module`, `create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='操作审计日志';

-- ---------------------------------------------------------------------------
-- 8. 老库兼容：attraction 缺少经纬度列时补列（幂等）
--    新建库执行的建表语句已包含 longitude / latitude，这里会自动跳过。
-- ---------------------------------------------------------------------------
SET @has_lng := (SELECT COUNT(*) FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attraction' AND COLUMN_NAME = 'longitude');
SET @ddl_lng := IF(@has_lng = 0,
    'ALTER TABLE `attraction` ADD COLUMN `longitude` DECIMAL(10,6) NULL DEFAULT NULL COMMENT ''经度'' AFTER `tags`',
    'SELECT 1');
PREPARE stmt_lng FROM @ddl_lng;
EXECUTE stmt_lng;
DEALLOCATE PREPARE stmt_lng;

SET @has_lat := (SELECT COUNT(*) FROM information_schema.COLUMNS
                 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attraction' AND COLUMN_NAME = 'latitude');
SET @ddl_lat := IF(@has_lat = 0,
    'ALTER TABLE `attraction` ADD COLUMN `latitude` DECIMAL(10,6) NULL DEFAULT NULL COMMENT ''纬度'' AFTER `longitude`',
    'SELECT 1');
PREPARE stmt_lat FROM @ddl_lat;
EXECUTE stmt_lat;
DEALLOCATE PREPARE stmt_lat;

-- ---------------------------------------------------------------------------
-- 9. 种子数据：省级行政区（34 个）
-- ---------------------------------------------------------------------------
INSERT INTO `region` (`id`, `name`, `type`, `province`, `summary`, `sort`)
VALUES (1101, '北京', 'PROVINCE', '北京', '首都，历史人文与京味美食', 1),
       (1102, '天津', 'PROVINCE', '天津', '海河风情与相声曲艺', 2),
       (1103, '河北', 'PROVINCE', '河北', '长城、草原与古城', 3),
       (1104, '山西', 'PROVINCE', '山西', '表里山河，古建与晋商文化', 4),
       (1105, '内蒙古', 'PROVINCE', '内蒙古', '草原、沙漠与马背风光', 5),
       (1106, '辽宁', 'PROVINCE', '辽宁', '海滨城市与工业历史', 6),
       (1107, '吉林', 'PROVINCE', '吉林', '雾凇、滑雪与长白山', 7),
       (1108, '黑龙江', 'PROVINCE', '黑龙江', '冰城雪乡与北国风光', 8),
       (1109, '上海', 'PROVINCE', '上海', '魔都，摩登都市与万国建筑', 9),
       (1110, '江苏', 'PROVINCE', '江苏', '江南水乡与园林古镇', 10),
       (1111, '浙江', 'PROVINCE', '浙江', '西湖、海岛与古镇', 11),
       (1112, '安徽', 'PROVINCE', '安徽', '黄山云海与徽派古村', 12),
       (1113, '福建', 'PROVINCE', '福建', '山海画廊与闽南风情', 13),
       (1114, '江西', 'PROVINCE', '江西', '庐山、婺源与瓷都', 14),
       (1115, '山东', 'PROVINCE', '山东', '泰山、海滨与齐鲁文化', 15),
       (1116, '河南', 'PROVINCE', '河南', '中原古都，少林与龙门', 16),
       (1117, '湖北', 'PROVINCE', '湖北', '长江三峡与荆楚文化', 17),
       (1118, '湖南', 'PROVINCE', '湖南', '张家界山水与湘味美食', 18),
       (1119, '广东', 'PROVINCE', '广东', '岭南风情与粤式美食', 19),
       (1120, '广西', 'PROVINCE', '广西', '桂林山水与东盟风情', 20),
       (1121, '海南', 'PROVINCE', '海南', '热带海岛与度假胜地', 21),
       (1122, '重庆', 'PROVINCE', '重庆', '山城夜景与麻辣火锅', 22),
       (1123, '四川', 'PROVINCE', '四川', '熊猫、美食与川西风光', 23),
       (1124, '贵州', 'PROVINCE', '贵州', '喀斯特瀑布与多彩民族', 24),
       (1125, '云南', 'PROVINCE', '云南', '丽江大理与彩云之南', 25),
       (1126, '西藏', 'PROVINCE', '西藏', '雪域高原与藏地圣湖', 26),
       (1127, '陕西', 'PROVINCE', '陕西', '十三朝古都与秦岭', 27),
       (1128, '甘肃', 'PROVINCE', '甘肃', '河西走廊与丝路石窟', 28),
       (1129, '青海', 'PROVINCE', '青海', '青海湖与高原风光', 29),
       (1130, '宁夏', 'PROVINCE', '宁夏', '大漠黄河与西夏文化', 30),
       (1131, '新疆', 'PROVINCE', '新疆', '天山草原与西域风情', 31),
       (1132, '香港', 'PROVINCE', '香港', '维港夜景与购物美食', 32),
       (1133, '澳门', 'PROVINCE', '澳门', '葡式风情与博彩娱乐', 33),
       (1134, '台湾', 'PROVINCE', '台湾', '宝岛山海与夜市小吃', 34)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`),
                        `type` = VALUES(`type`),
                        `province` = VALUES(`province`),
                        `summary` = VALUES(`summary`),
                        `sort` = VALUES(`sort`);

-- ---------------------------------------------------------------------------
-- 10. 种子数据：热门旅游城市（按省份）
-- ---------------------------------------------------------------------------
INSERT INTO `region` (`id`, `name`, `type`, `province`, `summary`, `sort`)
VALUES (2001, '成都', 'CITY', '四川', '熊猫基地、宽窄巷子与美食之都', 101),
       (2002, '乐山', 'CITY', '四川', '乐山大佛与峨眉山', 102),
       (2003, '九寨沟', 'CITY', '四川', '童话世界般的彩池与瀑布', 103),
       (2004, '昆明', 'CITY', '云南', '春城，滇池与石林', 104),
       (2005, '丽江', 'CITY', '云南', '古城、雪山与束河古镇', 105),
       (2006, '大理', 'CITY', '云南', '苍山洱海与白族风情', 106),
       (2007, '西双版纳', 'CITY', '云南', '热带雨林与傣族风情', 107),
       (2008, '杭州', 'CITY', '浙江', '西湖、灵隐与江南古韵', 108),
       (2009, '乌镇', 'CITY', '浙江', '江南水乡古镇', 109),
       (2010, '舟山', 'CITY', '浙江', '海岛与普陀山', 110),
       (2011, '南京', 'CITY', '江苏', '六朝古都，中山陵与夫子庙', 111),
       (2012, '苏州', 'CITY', '江苏', '园林古镇与水乡', 112),
       (2013, '无锡', 'CITY', '江苏', '太湖鼋头渚与灵山', 113),
       (2014, '扬州', 'CITY', '江苏', '瘦西湖与淮扬美食', 114),
       (2015, '广州', 'CITY', '广东', '早茶、岭南建筑与珠江夜景', 115),
       (2016, '深圳', 'CITY', '广东', '现代都市与主题乐园', 116),
       (2017, '珠海', 'CITY', '广东', '海滨城市与长隆海洋王国', 117),
       (2018, '厦门', 'CITY', '福建', '鼓浪屿与环岛海岸', 118),
       (2019, '泉州', 'CITY', '福建', '世遗古城与闽南文化', 119),
       (2020, '武夷山', 'CITY', '福建', '丹霞山水与岩茶', 120),
       (2021, '青岛', 'CITY', '山东', '红瓦绿树、碧海蓝天', 121),
       (2022, '济南', 'CITY', '山东', '泉城，趵突泉与大明湖', 122),
       (2023, '烟台', 'CITY', '山东', '海滨与蓬莱阁', 123),
       (2024, '大连', 'CITY', '辽宁', '滨海广场与浪漫之都', 124),
       (2025, '沈阳', 'CITY', '辽宁', '清故宫与工业历史', 125),
       (2026, '长春', 'CITY', '吉林', '净月潭与电影城', 126),
       (2027, '哈尔滨', 'CITY', '黑龙江', '冰雕雪雕与欧式建筑', 127),
       (2028, '漠河', 'CITY', '黑龙江', '中国最北与极光', 128),
       (2029, '长沙', 'CITY', '湖南', '橘子洲、岳麓山与湘菜', 129),
       (2030, '张家界', 'CITY', '湖南', '奇峰三千与玻璃栈道', 130),
       (2031, '凤凰古城', 'CITY', '湖南', '沱江吊脚楼与苗寨', 131),
       (2032, '武汉', 'CITY', '湖北', '黄鹤楼、东湖与热干面', 132),
       (2033, '宜昌', 'CITY', '湖北', '三峡大坝与清江画廊', 133),
       (2034, '恩施', 'CITY', '湖北', '大峡谷与土家风情', 134),
       (2035, '西安', 'CITY', '陕西', '兵马俑、城墙与回民街', 135),
       (2036, '延安', 'CITY', '陕西', '革命圣地与黄土高原', 136),
       (2037, '华山', 'CITY', '陕西', '奇险天下第一山', 137),
       (2038, '兰州', 'CITY', '甘肃', '黄河风情与牛肉面', 138),
       (2039, '敦煌', 'CITY', '甘肃', '莫高窟、鸣沙山月牙泉', 139),
       (2040, '张掖', 'CITY', '甘肃', '七彩丹霞与马蹄寺', 140),
       (2041, '西宁', 'CITY', '青海', '塔尔寺与高原门户', 141),
       (2042, '青海湖', 'CITY', '青海', '中国最大内陆咸水湖', 142),
       (2043, '三亚', 'CITY', '海南', '天涯海角与热带海滨', 143),
       (2044, '海口', 'CITY', '海南', '骑楼老街与假日海滩', 144),
       (2045, '桂林', 'CITY', '广西', '山水甲天下与漓江', 145),
       (2046, '阳朔', 'CITY', '广西', '漓江竹筏与田园风光', 146),
       (2047, '南宁', 'CITY', '广西', '绿城与壮乡风情', 147),
       (2048, '贵阳', 'CITY', '贵州', '避暑之都与甲秀楼', 148),
       (2049, '黄果树', 'CITY', '贵州', '黄果树大瀑布', 149),
       (2050, '荔波', 'CITY', '贵州', '小七孔与喀斯特森林', 150),
       (2051, '黄山', 'CITY', '安徽', '奇松怪石云海与徽州古村', 151),
       (2052, '合肥', 'CITY', '安徽', '包公故里与巢湖', 152),
       (2053, '南昌', 'CITY', '江西', '滕王阁与赣江夜景', 153),
       (2054, '景德镇', 'CITY', '江西', '千年瓷都与陶溪川', 154),
       (2055, '婺源', 'CITY', '江西', '油菜花与徽派村落', 155),
       (2056, '郑州', 'CITY', '河南', '少林寺与中原文化', 156),
       (2057, '洛阳', 'CITY', '河南', '龙门石窟与牡丹', 157),
       (2058, '开封', 'CITY', '河南', '清明上河园与宋都', 158),
       (2059, '承德', 'CITY', '河北', '避暑山庄与外八庙', 159),
       (2060, '秦皇岛', 'CITY', '河北', '北戴河与山海关', 160),
       (2061, '太原', 'CITY', '山西', '晋祠与双塔寺', 161),
       (2062, '平遥', 'CITY', '山西', '平遥古城与晋商票号', 162),
       (2063, '大同', 'CITY', '山西', '云冈石窟与悬空寺', 163),
       (2064, '呼和浩特', 'CITY', '内蒙古', '草原门户与大召寺', 164),
       (2065, '呼伦贝尔', 'CITY', '内蒙古', '大草原与额尔古纳', 165),
       (2066, '乌鲁木齐', 'CITY', '新疆', '天山天池与西域风情', 166),
       (2067, '喀什', 'CITY', '新疆', '古城与帕米尔高原', 167),
       (2068, '吐鲁番', 'CITY', '新疆', '火焰山与葡萄沟', 168),
       (2069, '拉萨', 'CITY', '西藏', '布达拉宫与八廓街', 169),
       (2070, '林芝', 'CITY', '西藏', '雅鲁藏布大峡谷与桃花', 170),
       (2071, '银川', 'CITY', '宁夏', '西夏王陵与贺兰山', 171),
       (2072, '中卫', 'CITY', '宁夏', '沙坡头与腾格里沙漠', 172),
       (2073, '台北', 'CITY', '台湾', '故宫、夜市与101大楼', 173),
       (2074, '高雄', 'CITY', '台湾', '西子湾与爱河', 174)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`),
                        `type` = VALUES(`type`),
                        `province` = VALUES(`province`),
                        `summary` = VALUES(`summary`),
                        `sort` = VALUES(`sort`);

-- ---------------------------------------------------------------------------
-- 11. 种子数据：目的地（北京、上海）
--     固定 ID：北京 2000000000000000001 / 上海 2000000000000000002
-- ---------------------------------------------------------------------------
INSERT INTO `destination` (`id`, `name`, `country`, `province`, `city`, `summary`, `cover_image`, `hot`, `state`, `sort`)
VALUES (2000000000000000001, '北京', '中国', '北京市', '北京',
        '六朝古都，历史人文与京味美食交织的城市', NULL, 1, 'ENABLED', 1),
       (2000000000000000002, '上海', '中国', '上海市', '上海',
        '魔都，外滩万国建筑与摩登都市夜景并存', NULL, 1, 'ENABLED', 2)
ON DUPLICATE KEY UPDATE `summary` = VALUES(`summary`),
                        `hot`     = VALUES(`hot`),
                        `state`   = VALUES(`state`),
                        `sort`    = VALUES(`sort`);

-- ---------------------------------------------------------------------------
-- 12. 种子数据：北京景点（destination_id = 2000000000000000001）
-- ---------------------------------------------------------------------------
INSERT INTO `attraction` (`id`, `destination_id`, `name`, `description`, `address`, `category`,
                          `ticket_price`, `open_time`, `cover_image`, `rating`, `tags`, `sort`, `state`)
VALUES (2100000000000000001, 2000000000000000001, '故宫博物院',
        '明清两代皇家宫殿建筑群，世界文化遗产，藏品与建筑都值得细看', '北京市东城区景山前街4号', '人文',
        60.00, '08:30-17:00（周一闭馆）', NULL, 4.9, '历史,皇家,建筑', 1, 'ENABLED'),
       (2100000000000000002, 2000000000000000001, '八达岭长城',
        '明长城精华段，可登高远眺，适合徒步与历史爱好者', '北京市延庆区G6京藏高速58号出口', '自然',
        40.00, '06:30-19:00', NULL, 4.8, '长城,徒步,历史', 2, 'ENABLED'),
       (2100000000000000003, 2000000000000000001, '颐和园',
        '清代皇家园林，昆明湖与万寿山相映成趣', '北京市海淀区新建宫门路19号', '人文',
        30.00, '06:30-18:00', NULL, 4.8, '园林,湖景,历史', 3, 'ENABLED'),
       (2100000000000000004, 2000000000000000001, '天坛公园',
        '明清皇帝祭天祈谷的场所，古建筑与古柏相映', '北京市东城区天坛内东里7号', '人文',
        15.00, '06:00-21:00', NULL, 4.7, '历史,建筑,公园', 4, 'ENABLED'),
       (2100000000000000005, 2000000000000000001, '南锣鼓巷',
        '老北京胡同与创意小店、京味小吃聚集地', '北京市东城区南锣鼓巷', '美食',
        0.00, '全天开放', NULL, 4.5, '胡同,美食,文艺', 5, 'ENABLED'),
       (2100000000000000006, 2000000000000000001, '北京环球度假区',
        '大型主题乐园，适合亲子与影迷体验各类主题园区', '北京市通州区环球大道1号', '亲子',
        418.00, '09:00-20:00', NULL, 4.7, '主题乐园,亲子,娱乐', 6, 'ENABLED'),
       (2100000000000000007, 2000000000000000001, '什刹海',
        '前海后海一带的湖景与胡同，夜晚酒吧与小吃热闹', '北京市西城区羊房胡同', '休闲',
        0.00, '全天开放', NULL, 4.6, '湖景,夜生活,胡同', 7, 'ENABLED'),
       (2100000000000000008, 2000000000000000001, '中国国家博物馆',
        '馆藏丰富的综合性博物馆，适合系统了解中国历史', '北京市东城区东长安街16号', '人文',
        0.00, '09:00-17:00（周一闭馆）', NULL, 4.8, '博物馆,历史,免费', 8, 'ENABLED')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`),
                        `address`     = VALUES(`address`),
                        `category`    = VALUES(`category`),
                        `ticket_price`= VALUES(`ticket_price`),
                        `open_time`   = VALUES(`open_time`),
                        `rating`      = VALUES(`rating`),
                        `tags`        = VALUES(`tags`),
                        `sort`        = VALUES(`sort`),
                        `state`       = VALUES(`state`);

-- ---------------------------------------------------------------------------
-- 13. 种子数据：上海景点（destination_id = 2000000000000000002）
-- ---------------------------------------------------------------------------
INSERT INTO `attraction` (`id`, `destination_id`, `name`, `description`, `address`, `category`,
                          `ticket_price`, `open_time`, `cover_image`, `rating`, `tags`, `sort`, `state`)
VALUES (2100000000000000101, 2000000000000000002, '外滩',
        '黄浦江畔万国建筑博览群，夜景是上海标志性画面', '上海市黄浦区中山东一路', '人文',
        0.00, '全天开放', NULL, 4.8, '夜景,建筑,江景', 1, 'ENABLED'),
       (2100000000000000102, 2000000000000000002, '上海迪士尼乐园',
        '大型主题乐园，适合亲子与朋友结伴游玩', '上海市浦东新区川沙新镇黄赵路310号', '亲子',
        475.00, '08:30-20:30', NULL, 4.7, '主题乐园,亲子', 2, 'ENABLED'),
       (2100000000000000103, 2000000000000000002, '豫园',
        '明代江南古典园林，周边城隍庙小吃集中', '上海市黄浦区福佑路168号', '人文',
        40.00, '09:00-16:30', NULL, 4.6, '园林,历史,美食', 3, 'ENABLED'),
       (2100000000000000104, 2000000000000000002, '东方明珠广播电视塔',
        '上海地标，高空观光层可俯瞰城市天际线', '上海市浦东新区世纪大道1号', '人文',
        199.00, '09:00-21:00', NULL, 4.6, '地标,观景', 4, 'ENABLED'),
       (2100000000000000105, 2000000000000000002, '武康路',
        '梧桐树下的历史风貌街区，咖啡与老建筑适合漫步', '上海市徐汇区武康路', '休闲',
        0.00, '全天开放', NULL, 4.7, '街区,文艺,咖啡', 5, 'ENABLED')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`),
                        `address`     = VALUES(`address`),
                        `category`    = VALUES(`category`),
                        `ticket_price`= VALUES(`ticket_price`),
                        `open_time`   = VALUES(`open_time`),
                        `rating`      = VALUES(`rating`),
                        `tags`        = VALUES(`tags`),
                        `sort`        = VALUES(`sort`),
                        `state`       = VALUES(`state`);

-- ---------------------------------------------------------------------------
-- 14. 种子数据：体验账号
--     林间晚风 / travel@2026   普通用户，PLANNING
--     沐秋     / admin@2026    管理员，  TRAVELING
--     用户名用 UTF-8 十六进制写入，避免客户端编码导致中文乱码；
--     密码用 MySQL MD5() 生成，与后端 DigestUtils.md5DigestAsHex 一致。
-- ---------------------------------------------------------------------------
DELETE FROM `user`
 WHERE `id` IN (1000000000000000001, 1000000000000000002)
   AND CHAR_LENGTH(`username`) = 0;

INSERT INTO `user` (`id`, `username`, `password`, `phone`, `avatar`,
                    `state`, `role`, `travel_state`, `create_time`, `update_time`)
VALUES (1000000000000000001, CONVERT(0xE69E97E997B4E6999AE9A38E USING utf8mb4), MD5('travel@2026'), '15564312157', NULL,
        'NORMAL', 'USER', 'PLANNING', NOW(), NOW()),
       (1000000000000000002, CONVERT(0xE6B290E7A78B USING utf8mb4), MD5('admin@2026'), '15564312158', NULL,
        'NORMAL', 'ADMIN', 'TRAVELING', NOW(), NOW())
ON DUPLICATE KEY UPDATE `username`     = VALUES(`username`),
                        `password`     = VALUES(`password`),
                        `phone`        = VALUES(`phone`),
                        `state`        = VALUES(`state`),
                        `role`         = VALUES(`role`),
                        `travel_state` = VALUES(`travel_state`),
                        `update_time`  = NOW();

-- ---------------------------------------------------------------------------
-- 15. 回填示例景点经纬度（按目的地 + 名称，存在则更新）
-- ---------------------------------------------------------------------------
UPDATE `attraction` SET `longitude` = 116.397026, `latitude` = 39.918058
WHERE `destination_id` = 2000000000000000001 AND `name` = '故宫博物院';
UPDATE `attraction` SET `longitude` = 116.016707, `latitude` = 40.361513
WHERE `destination_id` = 2000000000000000001 AND `name` = '八达岭长城';
UPDATE `attraction` SET `longitude` = 116.275519, `latitude` = 39.999930
WHERE `destination_id` = 2000000000000000001 AND `name` = '颐和园';
UPDATE `attraction` SET `longitude` = 116.410244, `latitude` = 39.881902
WHERE `destination_id` = 2000000000000000001 AND `name` = '天坛公园';
UPDATE `attraction` SET `longitude` = 116.403126, `latitude` = 39.937050
WHERE `destination_id` = 2000000000000000001 AND `name` = '南锣鼓巷';
UPDATE `attraction` SET `longitude` = 116.671200, `latitude` = 39.855600
WHERE `destination_id` = 2000000000000000001 AND `name` = '北京环球度假区';
UPDATE `attraction` SET `longitude` = 116.383000, `latitude` = 39.940000
WHERE `destination_id` = 2000000000000000001 AND `name` = '什刹海';
UPDATE `attraction` SET `longitude` = 116.401272, `latitude` = 39.906767
WHERE `destination_id` = 2000000000000000001 AND `name` = '中国国家博物馆';
UPDATE `attraction` SET `longitude` = 121.490000, `latitude` = 31.240000
WHERE `destination_id` = 2000000000000000002 AND `name` = '外滩';
UPDATE `attraction` SET `longitude` = 121.660000, `latitude` = 31.145000
WHERE `destination_id` = 2000000000000000002 AND `name` = '上海迪士尼乐园';
UPDATE `attraction` SET `longitude` = 121.492000, `latitude` = 31.228000
WHERE `destination_id` = 2000000000000000002 AND `name` = '豫园';
UPDATE `attraction` SET `longitude` = 121.499700, `latitude` = 31.239700
WHERE `destination_id` = 2000000000000000002 AND `name` = '东方明珠广播电视塔';
UPDATE `attraction` SET `longitude` = 121.438000, `latitude` = 31.209000
WHERE `destination_id` = 2000000000000000002 AND `name` = '武康路';

-- AI 已生成但缺坐标的景点（坐标为近似值，可按实际校正）
UPDATE `attraction` SET `longitude` = 116.397590, `latitude` = 39.908722
WHERE `destination_id` = 2000000000000000001 AND `name` = '天安门广场';
UPDATE `attraction` SET `longitude` = 116.383000, `latitude` = 39.940000
WHERE `destination_id` = 2000000000000000001 AND `name` = '什刹海（前海·后海）';

UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.355600, a.`latitude` = 43.903600 WHERE a.`name` = '伪满皇宫博物院';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.289000, a.`latitude` = 43.861000 WHERE a.`name` = '长影旧址博物馆';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.450000, a.`latitude` = 43.780000 WHERE a.`name` = '净月潭国家森林公园';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.420000, a.`latitude` = 43.760000 WHERE a.`name` = '长影世纪城';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.305000, a.`latitude` = 43.856000 WHERE a.`name` = '南湖公园';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.320000, a.`latitude` = 43.880000 WHERE a.`name` = '吉林省博物院';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.285000, a.`latitude` = 43.855000 WHERE a.`name` = '这有山';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.283000, a.`latitude` = 43.830000 WHERE a.`name` = '长春理工大学朝阳校区';
UPDATE `attraction` a JOIN `destination` d ON d.id = a.destination_id AND d.name = '长春'
SET a.`longitude` = 125.300000, a.`latitude` = 43.860000 WHERE a.`name` = '桂林路美食街';

-- ---------------------------------------------------------------------------
-- 16. 执行结果自检（取消注释即可查看）
-- ---------------------------------------------------------------------------
-- SELECT type, COUNT(*) FROM region GROUP BY type;
-- SELECT id, name, province FROM region ORDER BY sort LIMIT 20;
-- SELECT d.name AS destination, a.name AS attraction, a.category, a.ticket_price
-- FROM destination d JOIN attraction a ON a.destination_id = d.id AND a.deleted = 0
-- WHERE d.deleted = 0 ORDER BY d.sort, a.sort;
-- SELECT id, username, HEX(username) AS username_utf8_hex, phone, role FROM `user`;