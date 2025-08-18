-- Insert sample customer tiers if they don't exist
INSERT INTO customer_tiers (tier_name, min_points, discount_percent) VALUES
('Bronze', 0, 0.00),
('Silver', 1000, 2.50),
('Gold', 5000, 5.00),
('Platinum', 15000, 7.50),
('Diamond', 30000, 10.00)
ON DUPLICATE KEY UPDATE 
tier_name = VALUES(tier_name),
min_points = VALUES(min_points),
discount_percent = VALUES(discount_percent); 
 