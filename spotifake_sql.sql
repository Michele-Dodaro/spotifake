CREATE TYPE role AS ENUM('ADMIN', 'ARTIST', 'USER');

CREATE TABLE person (
    id SERIAL PRIMARY KEY,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    time TIME(0) NOT NULL,
    role role NOT NULL DEFAULT 'USER'
);

CREATE TABLE genre (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE album (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    image_url TEXT,
    id_person INT NOT NULL,
    CONSTRAINT fk_person FOREIGN KEY (id_person) REFERENCES person (id)
);

CREATE TABLE song (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    image_url TEXT NOT NULL,
    song_url TEXT NOT NULL,
    duration INTERVAL NOT NULL,
    id_album INT NOT NULL,
    id_genre INT NOT NULL,
    CONSTRAINT fk_album FOREIGN KEY (id_album) REFERENCES album(id),
    CONSTRAINT fk_genre FOREIGN KEY (id_genre) REFERENCES genre(id)
);

CREATE TABLE likes (
  id_person INT NOT NULL,
  id_song INT NOT NULL,
  CONSTRAINT pk_like PRIMARY KEY (id_person, id_song),
  CONSTRAINT fk_person FOREIGN KEY (id_person) REFERENCES  person(id),
    CONSTRAINT fk_song FOREIGN KEY (id_song) REFERENCES  song(id)
);

-- MODIFICA: Inserimento dei 15 generi musicali incluso Podcast
INSERT INTO genre (name) VALUES
('Pop'),
('Rock'),
('Hip Hop'),
('R&B'),
('Electronic'),
('Jazz'),
('Classical'),
('Indie'),
('Alternative'),
('Metal'),
('Reggaeton'),
('Soul'),
('Funk'),
('Blues'),
('Podcast');

-- MODIFICA: Inserimento di 3 ADMIN (id 1-3), 10 USER (id 4-13) e 30 ARTIST reali (id 14-43)
INSERT INTO person (username, password, time, role) VALUES
-- 3 ADMIN (ID: 1 - 3)
('admin_marco', 'hashed_pass_admin1', '08:30:00', 'ADMIN'),
('admin_giulia', 'hashed_pass_admin2', '09:15:00', 'ADMIN'),
('admin_luca', 'hashed_pass_admin3', '10:00:00', 'ADMIN'),

-- 10 USER (ID: 4 - 13)
('user_alessandro', 'hashed_pass_user1', '14:20:00', 'USER'),
('user_sofia', 'hashed_pass_user2', '15:45:00', 'USER'),
('user_matteo', 'hashed_pass_user3', '16:10:00', 'USER'),
('user_chiara', 'hashed_pass_user4', '17:05:00', 'USER'),
('user_lorenzo', 'hashed_pass_user5', '18:30:00', 'USER'),
('user_aurora', 'hashed_pass_user6', '19:12:00', 'USER'),
('user_davide', 'hashed_pass_user7', '20:00:00', 'USER'),
('user_alice', 'hashed_pass_user8', '21:15:00', 'USER'),
('user_simone', 'hashed_pass_user9', '22:40:00', 'USER'),
('user_elena', 'hashed_pass_user10', '23:55:00', 'USER'),

-- 30 ARTIST reali (ID: 14 - 43)
('The Weeknd', 'hashed_pass_art1', '12:00:00', 'ARTIST'),       -- id 14
('Daft Punk', 'hashed_pass_art2', '12:05:00', 'ARTIST'),        -- id 15
('Kendrick Lamar', 'hashed_pass_art3', '12:10:00', 'ARTIST'),   -- id 16
('Pink Floyd', 'hashed_pass_art4', '12:15:00', 'ARTIST'),       -- id 17
('Taylor Swift', 'hashed_pass_art5', '12:20:00', 'ARTIST'),
('Drake', 'hashed_pass_art6', '12:25:00', 'ARTIST'),
('Radiohead', 'hashed_pass_art7', '12:30:00', 'ARTIST'),
('Billie Eilish', 'hashed_pass_art8', '12:35:00', 'ARTIST'),
('Arctic Monkeys', 'hashed_pass_art9', '12:40:00', 'ARTIST'),
('Frank Ocean', 'hashed_pass_art10', '12:45:00', 'ARTIST'),
('Tame Impala', 'hashed_pass_art11', '12:50:00', 'ARTIST'),
('Queen', 'hashed_pass_art12', '12:55:00', 'ARTIST'),
('Nirvana', 'hashed_pass_art13', '13:00:00', 'ARTIST'),
('David Bowie', 'hashed_pass_art14', '13:05:00', 'ARTIST'),
('Kanye West', 'hashed_pass_art15', '13:10:00', 'ARTIST'),
('Lana Del Rey', 'hashed_pass_art16', '13:15:00', 'ARTIST'),
('Gorillaz', 'hashed_pass_art17', '13:20:00', 'ARTIST'),
('Dua Lipa', 'hashed_pass_art18', '13:25:00', 'ARTIST'),
('Metallica', 'hashed_pass_art19', '13:30:00', 'ARTIST'),
('Bad Bunny', 'hashed_pass_art20', '13:35:00', 'ARTIST'),
('Rosalia', 'hashed_pass_art21', '13:40:00', 'ARTIST'),
('Tyler, The Creator', 'hashed_pass_art22', '13:45:00', 'ARTIST'),
('SZA', 'hashed_pass_art23', '13:50:00', 'ARTIST'),
('Coldplay', 'hashed_pass_art24', '13:55:00', 'ARTIST'),
('Muse', 'hashed_pass_art25', '14:00:00', 'ARTIST'),
('Depeche Mode', 'hashed_pass_art26', '14:05:00', 'ARTIST'),
('The Beatles', 'hashed_pass_art27', '14:10:00', 'ARTIST'),
('Led Zeppelin', 'hashed_pass_art28', '14:15:00', 'ARTIST'),
('Miles Davis', 'hashed_pass_art29', '14:20:00', 'ARTIST'),
('Joe Rogan', 'hashed_pass_art30', '14:25:00', 'ARTIST');

-- MODIFICA: Inserimento di 4 album reali collegati ai primi 4 artisti (id 14, 15, 16, 17)
INSERT INTO album (name, image_url, id_person) VALUES
('After Hours', 'https://example.com/covers/after_hours.jpg', 14),                 -- id 1 (The Weeknd)
('Random Access Memories', 'https://example.com/covers/ram.jpg', 15),              -- id 2 (Daft Punk)
('DAMN.', 'https://example.com/covers/damn.jpg', 16),                              -- id 3 (Kendrick Lamar)
('The Dark Side of the Moon', 'https://example.com/covers/dark_side.jpg', 17);     -- id 4 (Pink Floyd)

-- MODIFICA: Inserimento delle tracce reali dei 4 album con durata reale e genere associato
INSERT INTO song (name, image_url, song_url, duration, id_album, id_genre) VALUES
-- Album 1: After Hours (The Weeknd) - Genere 1 (Pop) / 4 (R&B)
('Alone Again', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/alone_again.mp3', '00:04:10', 1, 4),
('Too Late', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/too_late.mp3', '00:03:59', 1, 4),
('Hardest To Love', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/hardest_to_love.mp3', '00:03:31', 1, 1),
('Scared To Live', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/scared_to_live.mp3', '00:03:11', 1, 1),
('Snowchild', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/snowchild.mp3', '00:04:07', 1, 4),
('Escape From LA', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/escape_from_la.mp3', '00:05:55', 1, 4),
('Heartless', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/heartless.mp3', '00:03:18', 1, 4),
('Faith', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/faith.mp3', '00:04:43', 1, 4),
('Blinding Lights', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/blinding_lights.mp3', '00:03:20', 1, 1),
('In Your Eyes', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/in_your_eyes.mp3', '00:03:57', 1, 1),
('Save Your Tears', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/save_your_tears.mp3', '00:03:35', 1, 1),
('Repeat After Me (Interlude)', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/repeat_after_me.mp3', '00:03:15', 1, 4),
('After Hours', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/after_hours.mp3', '00:06:01', 1, 4),
('Until I Bleed Out', 'https://example.com/covers/after_hours.jpg', 'https://example.com/audio/until_i_bleed_out.mp3', '00:03:10', 1, 4),

-- Album 2: Random Access Memories (Daft Punk) - Genere 5 (Electronic) / 13 (Funk)
('Give Life Back to Music', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/give_life_back.mp3', '00:04:34', 2, 13),
('The Game of Love', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/game_of_love.mp3', '00:05:22', 2, 5),
('Giorgio by Moroder', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/giorgio.mp3', '00:09:04', 2, 5),
('Within', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/within.mp3', '00:03:48', 2, 5),
('Instant Crush', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/instant_crush.mp3', '00:05:37', 2, 5),
('Lose Yourself to Dance', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/lose_yourself.mp3', '00:05:53', 2, 13),
('Touch', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/touch.mp3', '00:08:18', 2, 5),
('Get Lucky', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/get_lucky.mp3', '00:06:09', 2, 13),
('Beyond', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/beyond.mp3', '00:04:50', 2, 5),
('Motherboard', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/motherboard.mp3', '00:05:41', 2, 5),
('Fragments of Time', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/fragments_of_time.mp3', '00:04:39', 2, 5),
('Doin'' It Right', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/doin_it_right.mp3', '00:04:11', 2, 5),
('Contact', 'https://example.com/covers/ram.jpg', 'https://example.com/audio/contact.mp3', '00:06:21', 2, 5),

-- Album 3: DAMN. (Kendrick Lamar) - Genere 3 (Hip Hop)
('BLOOD.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/blood.mp3', '00:01:58', 3, 3),
('DNA.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/dna.mp3', '00:03:05', 3, 3),
('YAH.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/yah.mp3', '00:02:40', 3, 3),
('ELEMENT.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/element.mp3', '00:03:28', 3, 3),
('FEEL.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/feel.mp3', '00:03:34', 3, 3),
('LOYALTY.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/loyalty.mp3', '00:03:47', 3, 3),
('PRIDE.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/pride.mp3', '00:04:35', 3, 3),
('HUMBLE.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/humble.mp3', '00:02:57', 3, 3),
('LUST.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/lust.mp3', '00:05:07', 3, 3),
('LOVE.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/love.mp3', '00:03:33', 3, 3),
('XXX.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/xxx.mp3', '00:04:14', 3, 3),
('FEAR.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/fear.mp3', '00:07:40', 3, 3),
('GOD.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/god.mp3', '00:04:08', 3, 3),
('DUCKWORTH.', 'https://example.com/covers/damn.jpg', 'https://example.com/audio/duckworth.mp3', '00:04:08', 3, 3),

-- Album 4: The Dark Side of the Moon (Pink Floyd) - Genere 2 (Rock)
('Speak to Me', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/speak_to_me.mp3', '00:01:05', 4, 2),
('Breathe (In the Air)', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/breathe.mp3', '00:02:49', 4, 2),
('On the Run', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/on_the_run.mp3', '00:03:45', 4, 5),
('Time', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/time.mp3', '00:06:53', 4, 2),
('The Great Gig in the Sky', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/great_gig.mp3', '00:04:43', 4, 2),
('Money', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/money.mp3', '00:06:22', 4, 2),
('Us and Them', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/us_and_them.mp3', '00:07:49', 4, 2),
('Any Colour You Like', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/any_colour.mp3', '00:03:26', 4, 2),
('Brain Damage', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/brain_damage.mp3', '00:03:46', 4, 2),
('Eclipse', 'https://example.com/covers/dark_side.jpg', 'https://example.com/audio/eclipse.mp3', '00:02:12', 4, 2);

-- MODIFICA: Inserimento dei likes distribuiti su tutti i 43 utenti (Admin, User e Artist)
INSERT INTO likes (id_person, id_song) VALUES
-- Likes dagli ADMIN (ID: 1 - 3)
(1, 9), (1, 22), (1, 47),
(2, 11), (2, 19), (2, 35),
(3, 29), (3, 45), (3, 51),

-- Likes dagli USER (ID: 4 - 13)
(4, 1), (4, 9), (4, 11), (4, 22),
(5, 3), (5, 10), (5, 19), (5, 37),
(6, 7), (6, 29), (6, 33), (6, 35),
(7, 15), (7, 17), (7, 20), (7, 22),
(8, 43), (8, 45), (8, 47), (8, 48),
(9, 9), (9, 13), (9, 34), (9, 41),
(10, 2), (10, 8), (10, 18), (10, 25),
(11, 11), (11, 21), (11, 31), (11, 46),
(12, 16), (12, 24), (12, 27), (12, 49),
(13, 6), (13, 14), (13, 39), (13, 50),

-- Likes dagli ARTIST (ID: 14 - 43)
(14, 19), (14, 35),
(15, 9), (15, 45),
(16, 13), (16, 47),
(17, 17), (17, 21),
(18, 9), (18, 11),
(19, 29), (19, 35),
(20, 45), (20, 48),
(21, 9), (21, 19),
(22, 19), (22, 47),
(23, 13), (23, 34),
(24, 17), (24, 22),
(25, 45), (25, 51),
(26, 43), (26, 47),
(27, 45), (27, 48),
(28, 29), (28, 39),
(29, 9), (29, 10),
(30, 15), (30, 20),
(31, 9), (31, 22),
(32, 45), (32, 47),
(33, 29), (33, 37),
(34, 11), (34, 33),
(35, 29), (35, 35),
(36, 7), (36, 37),
(37, 22), (37, 48),
(38, 45), (38, 47),
(39, 15), (39, 17),
(40, 43), (40, 51),
(41, 45), (41, 47),
(42, 17), (42, 48),
(43, 29), (43, 47);

-- MODIFICA: Aggiunta di podcaster reali nella tabella person (ID 44 - 45)
INSERT INTO person (username, password, time, role) VALUES
('Lex Fridman', 'hashed_pass_art31', '14:30:00', 'ARTIST'),              -- id 44
('Alessandro Barbero', 'hashed_pass_art32', '14:35:00', 'ARTIST');      -- id 45

-- MODIFICA: Creazione dei 3 show podcast come album (ID 5 - 7) collegati a Joe Rogan (43), Lex Fridman (44) e Alessandro Barbero (45)
INSERT INTO album (name, image_url, id_person) VALUES
('The Joe Rogan Experience', 'https://example.com/covers/jre_podcast.jpg', 43),          -- id 5
('Lex Fridman Podcast', 'https://example.com/covers/lex_podcast.jpg', 44),               -- id 6
('Il Podcast di Alessandro Barbero', 'https://example.com/covers/barbero_pod.jpg', 45);  -- id 7

-- MODIFICA: Inserimento di 10 episodi podcast lunghi minimo mezz'ora (genere 15 = Podcast)
INSERT INTO song (name, image_url, song_url, duration, id_album, id_genre) VALUES
-- Show 5: The Joe Rogan Experience
('#2054 - Elon Musk', 'https://example.com/covers/jre_podcast.jpg', 'https://example.com/audio/jre_2054.mp3', '02:41:15', 5, 15),
('#1976 - James Fox', 'https://example.com/covers/jre_podcast.jpg', 'https://example.com/audio/jre_1976.mp3', '03:12:40', 5, 15),
('#2109 - Quentin Tarantino', 'https://example.com/covers/jre_podcast.jpg', 'https://example.com/audio/jre_2109.mp3', '02:55:10', 5, 15),

-- Show 6: Lex Fridman Podcast
('#400 - Elon Musk: War, AI, Aliens, Politics, Physics', 'https://example.com/covers/lex_podcast.jpg', 'https://example.com/audio/lex_400.mp3', '02:16:33', 6, 15),
('#367 - Sam Altman: OpenAI CEO on GPT-4, ChatGPT, and the Future of AI', 'https://example.com/covers/lex_podcast.jpg', 'https://example.com/audio/lex_367.mp3', '02:23:54', 6, 15),
('#300 - Joe Rogan: Comedy, Controversy, Aliens, UFOs, Freedom', 'https://example.com/covers/lex_podcast.jpg', 'https://example.com/audio/lex_300.mp3', '02:02:18', 6, 15),

-- Show 7: Il Podcast di Alessandro Barbero
('La battaglia di Waterloo', 'https://example.com/covers/barbero_pod.jpg', 'https://example.com/audio/barbero_waterloo.mp3', '01:14:20', 7, 15),
('Federico II di Svevia: Stupor Mundi', 'https://example.com/covers/barbero_pod.jpg', 'https://example.com/audio/barbero_federico2.mp3', '00:58:45', 7, 15),
('La caduta dell''Impero Romano d''Occidente', 'https://example.com/covers/barbero_pod.jpg', 'https://example.com/audio/barbero_roma.mp3', '01:05:30', 7, 15),
('Dante Alighieri e la Firenze del Trecento', 'https://example.com/covers/barbero_pod.jpg', 'https://example.com/audio/barbero_dante.mp3', '00:46:12', 7, 15);

-- MODIFICA: Aggiunta di likes sui nuovi episodi podcast (ID song 52 - 61)
INSERT INTO likes (id_person, id_song) VALUES
(1, 52), (1, 58),
(4, 52), (4, 55), (4, 58),
(6, 53), (6, 59),
(8, 58), (8, 60), (8, 61),
(11, 54), (11, 56),
(13, 55), (13, 58),
(15, 55), (24, 58),
(43, 57), (44, 52), (45, 59);
