ALTER TABLE combo_items ADD COLUMN product_variant_id INT;
ALTER TABLE combo_items 
ADD CONSTRAINT fk_combo_items_product_variant 
FOREIGN KEY (product_variant_id) REFERENCES product_variants(id) ON DELETE SET NULL; 