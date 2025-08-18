-- Migration để thêm cột product_variant_id vào bảng order_items
ALTER TABLE order_items ADD COLUMN product_variant_id INT;

-- Thêm foreign key constraint
ALTER TABLE order_items 
ADD CONSTRAINT fk_order_items_product_variant 
FOREIGN KEY (product_variant_id) REFERENCES product_variants(id) ON DELETE SET NULL; 