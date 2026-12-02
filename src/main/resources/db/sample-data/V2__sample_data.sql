INSERT INTO customer_order (order_number, status, created_at)
VALUES ('ORD-2026-0001', 'NEW', '2026-11-30 10:15:00+02'),
       ('ORD-2026-0002', 'PAID', '2026-11-29 14:02:00+02'),
       ('ORD-2026-0003', 'SHIPPED', '2026-11-28 09:40:00+02');

INSERT INTO order_product (order_id, name, quantity, unit_price)
SELECT o.id, v.name, v.quantity, v.unit_price
FROM (VALUES ('ORD-2026-0001', 'Juhtmevaba hiir', 1, 24.99),
             ('ORD-2026-0001', 'Hiirematt', 2, 7.50),
             ('ORD-2026-0002', 'Mehaaniline klaviatuur', 1, 89.00),
             ('ORD-2026-0003', 'USB-C kaabel 1m', 3, 9.90),
             ('ORD-2026-0003', 'Laadija 65W', 1, 39.95)) AS v(order_number, name, quantity, unit_price)
         JOIN customer_order o ON o.order_number = v.order_number;

SELECT setval('order_number_seq', 3);