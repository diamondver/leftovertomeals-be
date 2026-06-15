-- Seed Users
INSERT INTO users (id, name, email, password, birthdate, is_agree) VALUES
(1, 'Nazeeh', 'nazeeh@email.com', '$argon2id$v=19$m=16384,t=2,p=1$m/rhrfMxFC4edPDN0ogAug$pWHk2EvNCQ/Lxly4tk1FTCLQTy4+VZyjmqgr7feXyR4', '2000-01-01', true),
(2, 'Agung', 'agung@email.com', '$argon2id$v=19$m=16384,t=2,p=1$m/rhrfMxFC4edPDN0ogAug$pWHk2EvNCQ/Lxly4tk1FTCLQTy4+VZyjmqgr7feXyR4', '2000-01-01', true);

-- Seed Ingredients
INSERT INTO ingredients (id, name, category, default_unit) VALUES
(1, 'Tomato', 'Vegetables', 'pcs'),
(2, 'Onion', 'Vegetables', 'pcs'),
(3, 'Chicken Breast', 'Meat', 'grams'),
(4, 'Garlic', 'Vegetables', 'cloves'),
(5, 'Olive Oil', 'Pantry', 'ml'),
(6, 'Egg', 'Dairy', 'pcs'),
(7, 'Rice', 'Grain', 'grams');

-- Seed Recipes
INSERT INTO recipes (id, title, description, instructions, prep_time_seconds, cook_time_seconds, servings, category) VALUES
(1, 'Tomato Chicken Stir-fry', 'A quick and delicious stir-fry combining juicy chicken and tomatoes.', '1. Cut chicken into bite-sized pieces. 2. Chop tomatoes and onions. 3. Heat olive oil, saute garlic and onions. 4. Add chicken, cook until done. 5. Add tomatoes, cook until soft. 6. Season and serve.', 300, 900, 2, 'Meat'),
(2, 'Garlic Fried Rice', 'Simple yet aromatic fried rice with garlic.', '1. Heat olive oil in a pan. 2. Sauté minced garlic until fragrant. 3. Add cooked rice and stir well. 4. Crack in the egg, scramble, and mix. 5. Season and serve.', 300, 600, 1, 'Rice'),
(3, 'Garlic Chicken', 'Savory chicken sautéed with plenty of garlic.', '1. Heat olive oil in a pan. 2. Sear chicken breast until golden. 3. Add sliced garlic and cook until aromatic. 4. Serve hot.', 200, 800, 2, 'Meat');

-- Seed Recipe Ingredients
INSERT INTO recipe_ingredients (id, recipe_id, ingredient_id, amount, unit, optional) VALUES
-- Tomato Chicken Stir-fry
(1, 1, 1, 2.0, 'pcs', false),
(2, 1, 2, 1.0, 'pcs', false),
(3, 1, 3, 200.0, 'grams', false),
(4, 1, 4, 3.0, 'cloves', false),
(5, 1, 5, 15.0, 'ml', false),
-- Garlic Fried Rice
(6, 2, 7, 200.0, 'grams', false),
(7, 2, 4, 2.0, 'cloves', false),
(8, 2, 6, 1.0, 'pcs', false),
(9, 2, 5, 10.0, 'ml', false),
-- Garlic Chicken
(10, 3, 3, 300.0, 'grams', false),
(11, 3, 4, 4.0, 'cloves', false),
(12, 3, 5, 20.0, 'ml', false);

-- Seed Pantry Items for User 1 (Missing Chicken Breast and Rice/Egg, has Tomato, Onion, Garlic, Olive Oil)
INSERT INTO pantry_items (id, user_id, ingredient_id, amount, unit, expiration_date) VALUES
(1, 1, 1, 4.0, 'pcs', '2026-06-20'),
(2, 1, 2, 2.0, 'pcs', '2026-06-25'),
(3, 1, 4, 10.0, 'cloves', '2026-07-01'),
(4, 1, 5, 250.0, 'ml', '2026-12-31');

-- Seed Favorites
INSERT INTO favorites (id, user_id, recipe_id, added_at) VALUES
(1, 1, 1, CURRENT_TIMESTAMP);

-- Adjust sequence values since we set explicit IDs
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('ingredients_id_seq', (SELECT MAX(id) FROM ingredients));
SELECT setval('recipes_id_seq', (SELECT MAX(id) FROM recipes));
SELECT setval('recipe_ingredients_id_seq', (SELECT MAX(id) FROM recipe_ingredients));
SELECT setval('pantry_items_id_seq', (SELECT MAX(id) FROM pantry_items));
SELECT setval('favorites_id_seq', (SELECT MAX(id) FROM favorites));
