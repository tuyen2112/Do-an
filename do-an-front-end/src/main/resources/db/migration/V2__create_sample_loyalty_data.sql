-- Insert sample loyalty data for existing customers
INSERT INTO loyalty (customer_id, points) 
SELECT customer_id, FLOOR(RAND() * 10000) + 1000 
FROM customers 
WHERE customer_id IN (1, 2, 3, 4, 5);

-- Insert sample loyalty transactions
INSERT INTO loyalty_transactions (loyalty_id, points_earned, description, transaction_date) VALUES
(1, 500, 'Tích điểm từ đơn hàng #1001', '2024-01-15 10:30:00'),
(1, 300, 'Tích điểm từ đơn hàng #1002', '2024-01-20 14:20:00'),
(1, -200, 'Sử dụng điểm cho đơn hàng #1003', '2024-01-25 09:15:00'),
(2, 800, 'Tích điểm từ đơn hàng #1004', '2024-01-18 16:45:00'),
(2, 400, 'Tích điểm từ đơn hàng #1005', '2024-01-22 11:30:00'),
(3, 1200, 'Tích điểm từ đơn hàng #1006', '2024-01-16 13:20:00'),
(3, 600, 'Tích điểm từ đơn hàng #1007', '2024-01-24 15:10:00'),
(4, 900, 'Tích điểm từ đơn hàng #1008', '2024-01-19 12:00:00'),
(5, 1500, 'Tích điểm từ đơn hàng #1009', '2024-01-17 08:30:00'),
(5, 700, 'Tích điểm từ đơn hàng #1010', '2024-01-23 17:45:00'); 
 