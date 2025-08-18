-- Migration để loại bỏ cột stock và image_url khỏi bảng products
-- Vì thông tin này đã được chuyển sang bảng product_variants

-- Loại bỏ cột stock
ALTER TABLE products DROP COLUMN stock;

-- Loại bỏ cột image_url
ALTER TABLE products DROP COLUMN image_url; 