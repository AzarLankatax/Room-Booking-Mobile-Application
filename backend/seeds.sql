-- EcoStay Retreat - Seed data for testing
-- Run this in phpMyAdmin AFTER importing database.sql (select ecostay database first).
-- Run once; re-running will add duplicate rooms/activities unless you clear those tables first.
--
-- Test guest (after seeding): email = guest@test.com, password = password
-- Sample bookings will appear under "My Bookings" when logged in as this guest.

USE ecostay;

-- ========== ROOMS ==========
INSERT INTO rooms (name, type, description, price_per_night, image_url) VALUES
('Pine Forest Cabin', 'Cabin', 'Cozy wooden cabin surrounded by pine trees. Solar-powered, rainwater harvesting. Perfect for couples.', 4500.00, NULL),
('Mountain View EcoPod', 'EcoPod', 'Modern eco-pod with panoramic mountain views. Low carbon footprint, composting toilet, solar heating.', 5500.00, NULL),
('Riverside Cabin', 'Cabin', 'Quiet cabin by the stream. Wake up to the sound of water. Eco-friendly amenities included.', 4200.00, NULL),
('Stargazer EcoPod', 'EcoPod', 'Dome-shaped pod with skylight for stargazing. Ideal for nature lovers. Off-grid design.', 5000.00, NULL),
('Valley Cabin', 'Cabin', 'Spacious cabin in the valley. Great for families. Local materials, energy-efficient.', 4800.00, NULL),
('Sunrise EcoPod', 'EcoPod', 'East-facing pod for early risers. Stunning sunrise views. Rainwater shower, solar power.', 5200.00, NULL);

-- ========== ACTIVITIES ==========
INSERT INTO activities (name, description, price, available_date, max_participants) VALUES
('Guided Forest Walk', '2-hour guided walk through the nature reserve. Learn about local flora and fauna.', 350.00, CURDATE() + INTERVAL 7 DAY, 15),
('Bird Watching Trail', 'Morning bird watching with an expert. Binoculars provided. Best in spring.', 400.00, CURDATE() + INTERVAL 3 DAY, 10),
('Yoga at Dawn', 'Outdoor yoga session at sunrise. All levels welcome. Mats provided.', 250.00, CURDATE() + INTERVAL 1 DAY, 20),
('Organic Farm Tour', 'Tour of our organic farm. See sustainable farming practices and taste fresh produce.', 300.00, CURDATE() + INTERVAL 5 DAY, 12),
('Campfire Stories', 'Evening around the campfire with local tales and marshmallows. Family-friendly.', 200.00, CURDATE() + INTERVAL 2 DAY, 25),
('Mountain Trek', 'Half-day trek to the nearest peak. Stunning views. Bring sturdy shoes.', 600.00, CURDATE() + INTERVAL 10 DAY, 8),
('Recycling Workshop', 'Hands-on workshop on waste reduction and recycling. Take home tips for daily life.', 150.00, CURDATE() + INTERVAL 4 DAY, 20),
('Meditation Retreat', '2-hour guided meditation in the forest. Beginners welcome.', 280.00, CURDATE() + INTERVAL 6 DAY, 15);

-- ========== SAMPLE GUEST USER (optional - for testing My Bookings) ==========
-- Password = password
INSERT INTO users (name, email, password, role) VALUES
('Test Guest', 'guest@test.com', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'guest')
ON DUPLICATE KEY UPDATE name = name;

-- ========== SAMPLE BOOKINGS (only if guest user exists; adjust user_id if needed) ==========
-- Get the guest user id (usually 2 if admin is 1) and create a couple of bookings
SET @guest_id = (SELECT id FROM users WHERE email = 'guest@test.com' LIMIT 1);

INSERT INTO room_bookings (user_id, room_id, check_in, check_out, guests, status)
SELECT @guest_id, 1, CURDATE() + INTERVAL 5 DAY, CURDATE() + INTERVAL 7 DAY, 2, 'Booked'
WHERE @guest_id IS NOT NULL
LIMIT 1;

INSERT INTO room_bookings (user_id, room_id, check_in, check_out, guests, status)
SELECT @guest_id, 3, CURDATE() + INTERVAL 14 DAY, CURDATE() + INTERVAL 16 DAY, 4, 'Booked'
WHERE @guest_id IS NOT NULL
LIMIT 1;

INSERT INTO activity_reservations (user_id, activity_id, reservation_date, participants, status)
SELECT @guest_id, 1, CURDATE() + INTERVAL 7 DAY, 2, 'Reserved'
WHERE @guest_id IS NOT NULL
LIMIT 1;

INSERT INTO activity_reservations (user_id, activity_id, reservation_date, participants, status)
SELECT @guest_id, 3, CURDATE() + INTERVAL 1 DAY, 1, 'Reserved'
WHERE @guest_id IS NOT NULL
LIMIT 1;
