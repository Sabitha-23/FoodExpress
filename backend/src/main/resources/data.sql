-- Optional seed data. Spring will only run this if spring.sql.init.mode=always is set,
-- or you can run it manually against food_ordering_db after the app creates the tables.
--
-- Sample restaurant owner password (plain text before hashing): Owner@123
-- Sample customer password (plain text before hashing): Customer@123
-- NOTE: Passwords must be BCrypt hashes to work with login. Easiest way to get valid
-- hashes is to just register users through POST /api/auth/register instead of using
-- this file directly.

-- Example structure (uncomment and adjust after you have real BCrypt hashes if you want to pre-seed):

-- INSERT INTO users (id, name, email, password, phone, address, role) VALUES
-- (1, 'Spice Garden Owner', 'owner@spicegarden.com', '$2a$10$REPLACE_WITH_BCRYPT_HASH', '9998887770', 'Coimbatore', 'RESTAURANT_OWNER');

-- INSERT INTO restaurants (id, name, description, address, cuisine_type, image_url, rating, active, owner_id) VALUES
-- (1, 'Spice Garden', 'Authentic South Indian cuisine', 'RS Puram, Coimbatore', 'South Indian', NULL, 4.5, true, 1);

-- INSERT INTO menu_items (id, name, description, price, category, image_url, available, restaurant_id) VALUES
-- (1, 'Masala Dosa', 'Crispy dosa with potato filling', 90.00, 'Breakfast', NULL, true, 1),
-- (2, 'Paneer Butter Masala', 'Rich creamy paneer curry', 220.00, 'Main Course', NULL, true, 1);
