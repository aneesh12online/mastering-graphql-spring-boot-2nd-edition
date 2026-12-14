INSERT INTO seller (name, email) VALUES
    ('TechWorld', 'sales@techworld.example'),
    ('PageTurner Books', 'hello@pageturner.example'),
    ('HomeNest', 'support@homenest.example');

INSERT INTO product (name, description, category, price, seller_id, total_rating, review_count) VALUES
    ('Wireless Headphones', 'Over-ear, noise cancelling, 30-hour battery', 'ELECTRONICS', 129.99, 1, 4.5, 2),
    ('Smart Watch', 'Heart rate, GPS and sleep tracking', 'ELECTRONICS', 199.00, 1, 4.0, 1),
    ('USB-C Charger', '65 W fast charger with two ports', 'ELECTRONICS', 39.50, 1, 0, 0),
    ('GraphQL in Practice', 'A hands-on guide to API design', 'BOOKS', 34.90, 2, 5.0, 1),
    ('The Java Cookbook', 'Recipes for modern Java', 'BOOKS', 44.00, 2, 0, 0),
    ('Ceramic Coffee Mug', '350 ml, dishwasher safe', 'HOME', 12.00, 3, 3.0, 1),
    ('Desk Lamp', 'LED lamp with three brightness levels', 'HOME', 27.75, 3, 0, 0),
    ('Yoga Mat', 'Non-slip, 6 mm thick', 'SPORTS', 25.00, 3, 0, 0);

INSERT INTO review (product_id, reviewer, rating, comment, created_at) VALUES
    (1, 'maria', 5, 'Great sound and very comfortable.', TIMESTAMP WITH TIME ZONE '2026-11-02 09:30:00+00:00'),
    (1, 'tom', 4, 'Good, but the case is bulky.', TIMESTAMP WITH TIME ZONE '2026-11-05 18:10:00+00:00'),
    (2, 'li', 4, 'Battery lasts two days.', TIMESTAMP WITH TIME ZONE '2026-11-07 12:00:00+00:00'),
    (4, 'sam', 5, 'Clear and practical.', TIMESTAMP WITH TIME ZONE '2026-11-10 08:45:00+00:00'),
    (6, 'ana', 3, 'Nice colour, a bit small.', TIMESTAMP WITH TIME ZONE '2026-11-12 16:20:00+00:00');
