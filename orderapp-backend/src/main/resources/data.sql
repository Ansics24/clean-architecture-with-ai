INSERT INTO dish (id, name, price_cents) VALUES
    (1, 'Margherita Pizza', 1290),
    (2, 'Caesar Salad', 890),
    (3, 'Spaghetti Carbonara', 1190),
    (4, 'Tiramisu', 650),
    (5, 'Cola', 350),
    (6, 'Sparkling Water', 290),
    (7, 'Draft Beer', 420)
ON CONFLICT (id) DO NOTHING;

UPDATE dish SET drink = TRUE WHERE id IN (5, 6, 7);
