INSERT INTO users (name, email, password, role, status) VALUES
('System Admin', 'admin@cinema.com', '$2a$10$vK3zY4l7k0aF258B8r27EuM.E9J8fK6J.0PZ.csw95Cg/63aX0Fpe', 'ADMIN', 'ACTIVE'),
('John Doe', 'user@cinema.com', '$2a$10$vK3zY4l7k0aF258B8r27EuM.E9J8fK6J.0PZ.csw95Cg/63aX0Fpe', 'USER', 'ACTIVE'),
('Jane Smith', 'jane@cinema.com', '$2a$10$vK3zY4l7k0aF258B8r27EuM.E9J8fK6J.0PZ.csw95Cg/63aX0Fpe', 'USER', 'ACTIVE');

INSERT INTO theaters (name, location) VALUES
('PVR Cinemas', 'Downtown Mall, City Center'),
('IMAX Theater', 'Science Park Road'),
('Cineplex', 'West Side Shopping Plaza');

INSERT INTO screens (theater_id, name, total_seats) VALUES
(1, 'Screen 1 (IMAX)', 60),
(1, 'Screen 2 (Dolby Atmos)', 60),
(2, 'IMAX Main Screen', 100),
(3, 'Screen 1', 40);

INSERT INTO movies (title, genre, language, duration, description, rating, image_path, release_date) VALUES
('The Matrix Resurrections', 'Action, Sci-Fi', 'English', 148, 'Return to a world of two realities: one, everyday life; the other, what lies behind it.', 8.5, 'uploads/posters/matrix.jpg', '2026-05-15'),
('Inception', 'Sci-Fi, Thriller', 'English', 148, 'A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea.', 9.0, 'uploads/posters/inception.jpg', '2026-06-01'),
('The Conjuring', 'Horror, Mystery', 'English', 112, 'Paranormal investigators Ed and Lorraine Warren work to help a family terrorized by a dark presence in their farmhouse.', 7.8, 'uploads/posters/conjuring.jpg', '2026-06-10'),
('The Dark Knight', 'Action, Crime, Drama', 'English', 152, 'When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.', 9.2, 'uploads/posters/dark_knight.jpg', '2026-04-20'),
('Spirited Away', 'Animation, Fantasy', 'Japanese', 125, 'During her family'''s move to the suburbs, a sullen 10-year-old girl wanders into a world ruled by gods, witches, and spirits, and where humans are changed into beasts.', 8.6, 'uploads/posters/spirited_away.jpg', '2026-03-10');

INSERT INTO shows (movie_id, screen_id, show_time, price) VALUES
(1, 1, '2026-07-05 14:00:00', 12.50),
(1, 1, '2026-07-05 18:00:00', 15.00),
(2, 2, '2026-07-05 15:30:00', 10.00),
(2, 3, '2026-07-05 20:00:00', 18.00),
(3, 4, '2026-07-06 21:00:00', 9.50),
(4, 2, '2026-07-06 17:00:00', 12.00),
(5, 4, '2026-07-06 13:00:00', 8.00);

INSERT INTO seats (show_id, seat_number, status) VALUES
(1, 'A1', 'AVAILABLE'), (1, 'A2', 'AVAILABLE'), (1, 'A3', 'AVAILABLE'), (1, 'A4', 'AVAILABLE'), (1, 'A5', 'AVAILABLE'),
(1, 'B1', 'AVAILABLE'), (1, 'B2', 'AVAILABLE'), (1, 'B3', 'AVAILABLE'), (1, 'B4', 'BOOKED'), (1, 'B5', 'AVAILABLE'),
(1, 'C1', 'AVAILABLE'), (1, 'C2', 'AVAILABLE'), (1, 'C3', 'RESERVED'), (1, 'C4', 'AVAILABLE'), (1, 'C5', 'AVAILABLE');
