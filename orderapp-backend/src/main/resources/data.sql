INSERT INTO dish (id, name, category, price_cents) VALUES
    (1, 'Tomato Soup',        'Starters', 650),
    (2, 'Caesar Salad',       'Starters', 850),
    (3, 'Margherita Pizza',   'Mains',   1200),
    (4, 'Beef Burger',        'Mains',   1550),
    (5, 'Spaghetti Carbonara','Mains',   1400),
    (6, 'Tiramisu',           'Desserts', 700),
    (7, 'Cola',               'Drinks',   350),
    (8, 'Beer',               'Drinks',   450)
ON CONFLICT (id) DO NOTHING;
