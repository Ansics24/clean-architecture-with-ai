-- Seeds the menu only when there are no dishes yet, so existing data is never changed.
INSERT INTO dish (name, price_cents)
SELECT v.name, v.price_cents
FROM (VALUES
    ('Caesar Salad',         890),
    ('Margherita Pizza',    1190),
    ('Spaghetti Carbonara', 1350),
    ('Beef Burger',         1490),
    ('Espresso',             280),
    ('Cola',                 390),
    ('Lemonade',             420),
    ('Beer',                 490)
) AS v (name, price_cents)
WHERE NOT EXISTS (SELECT 1 FROM dish);
