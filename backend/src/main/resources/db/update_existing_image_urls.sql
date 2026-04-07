USE poplar_germplasm;

UPDATE germplasm
SET img_main = CONCAT('https://picsum.photos/seed/poplar-main-', id, '/600/400'),
    img_leaf = CONCAT('https://picsum.photos/seed/poplar-leaf-', id, '/600/400'),
    img_trunk = CONCAT('https://picsum.photos/seed/poplar-trunk-', id, '/600/400'),
    img_other = CONCAT('https://picsum.photos/seed/poplar-other-', id, '/600/400')
WHERE (img_main IS NULL OR img_main = '')
   OR (img_leaf IS NULL OR img_leaf = '')
   OR (img_trunk IS NULL OR img_trunk = '')
   OR (img_other IS NULL OR img_other = '');
