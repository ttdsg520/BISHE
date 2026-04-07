-- 迁移：4 张图片字段合并为 image_url，并新增抗性/冠幅/材积字段
-- 适用于已存在旧版 germplasm 表的数据库；可重复执行（已存在列则跳过）
USE poplar_germplasm;

SET @has_img := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'image_url'
);
SET @has_main := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'img_main'
);

SET @sql := IF(@has_img = 0,
    'ALTER TABLE germplasm ADD COLUMN image_url VARCHAR(255) NULL COMMENT ''主图-整体形态'' AFTER description',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql := IF(@has_main > 0,
    'UPDATE germplasm SET image_url = img_main WHERE (image_url IS NULL OR image_url = '''') AND img_main IS NOT NULL AND img_main != ''''',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'img_leaf') > 0,
    'ALTER TABLE germplasm DROP COLUMN img_leaf', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'img_trunk') > 0,
    'ALTER TABLE germplasm DROP COLUMN img_trunk', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'img_other') > 0,
    'ALTER TABLE germplasm DROP COLUMN img_other', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'img_main') > 0,
    'ALTER TABLE germplasm DROP COLUMN img_main', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'cold_resistance') = 0,
    'ALTER TABLE germplasm ADD COLUMN cold_resistance VARCHAR(32) NULL COMMENT ''抗寒性'' AFTER image_url',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'disease_resistance') = 0,
    'ALTER TABLE germplasm ADD COLUMN disease_resistance VARCHAR(32) NULL COMMENT ''抗病性'' AFTER cold_resistance',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'crown_width') = 0,
    'ALTER TABLE germplasm ADD COLUMN crown_width DECIMAL(10,2) NULL COMMENT ''冠幅(m)'' AFTER disease_resistance',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'germplasm' AND COLUMN_NAME = 'volume') = 0,
    'ALTER TABLE germplasm ADD COLUMN volume DECIMAL(10,4) NULL COMMENT ''材积(m³)'' AFTER crown_width',
    'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
