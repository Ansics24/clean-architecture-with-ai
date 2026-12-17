-- Seeds the menu only when there are no dishes yet, so existing data is never changed.
INSERT INTO dish (name, price_cents, drink)
SELECT v.name, v.price_cents, v.drink
FROM (VALUES
    ('Caesar Salad',         890, false),
    ('Margherita Pizza',    1190, false),
    ('Spaghetti Carbonara', 1350, false),
    ('Beef Burger',         1490, false),
    ('Espresso',             280, true),
    ('Cola',                 390, true),
    ('Lemonade',             420, true),
    ('Beer',                 490, true)
) AS v (name, price_cents, drink)
WHERE NOT EXISTS (SELECT 1 FROM dish);
