USE poplar_germplasm;

ALTER TABLE germplasm
ADD COLUMN img_main VARCHAR(255) NULL COMMENT '主图-整体形态',
ADD COLUMN img_leaf VARCHAR(255) NULL COMMENT '叶片照片',
ADD COLUMN img_trunk VARCHAR(255) NULL COMMENT '树干照片',
ADD COLUMN img_other VARCHAR(255) NULL COMMENT '其他形态图';
