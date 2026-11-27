CREATE TYPE role AS ENUM('ADMIN', 'USER');

CREATE TABLE person (
    id SERIAL PRIMARY KEY,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    role role NOT NULL DEFAULT 'USER'
);

CREATE TABLE genre (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE album (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    id_person INT NOT NULL,
    CONSTRAINT fk_person FOREIGN KEY (id_person) REFERENCES person (id)
);

CREATE TABLE song (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    song_url TEXT NOT NULL,
    duration INTERVAL NOT NULL,
    id_album INT NOT NULL,
    id_genre INT NOT NULL,
    CONSTRAINT fk_album FOREIGN KEY (id_album) REFERENCES album(id),
    CONSTRAINT fk_genre FOREIGN KEY (id_genre) REFERENCES genre(id)
);


-- MODIFICA: Inserimento di 3 utenti ADMIN e 30 utenti USER con nomi reali
INSERT INTO person (username, password, role) VALUES
    ('alessandro.conti', 'AdminPass2026!', 'ADMIN'),
    ('chiara.ferrari', 'AdminSecure#1', 'ADMIN'),
    ('matteo.moretti', 'RootMusic$99', 'ADMIN'),
    ('luca.rossi', 'Lr88!musica', 'USER'),
    ('giulia.bianchi', 'Gb92@sound', 'USER'),
    ('marco.esposito', 'Me79#rock', 'USER'),
    ('sofia.romano', 'Sr95$pop', 'USER'),
    ('andrea.colombo', 'Ac84!jazz', 'USER'),
    ('martina.ricci', 'Mr91@indie', 'USER'),
    ('davide.marino', 'Dm87#beats', 'USER'),
    ('elena.greco', 'Eg93$soul', 'USER'),
    ('lorenzo.bruno', 'Lb81!blues', 'USER'),
    ('francesca.gallo', 'Fg96@vibe', 'USER'),
    ('simone.costa', 'Sc85#bass', 'USER'),
    ('valentina.fontana', 'Vf90$melody', 'USER'),
    ('federico.caruso', 'Fc88!guitar', 'USER'),
    ('sara.mancini', 'Sm94@synth', 'USER'),
    ('gabriele.rizzo', 'Gr83#drums', 'USER'),
    ('alice.lombardi', 'Al97$piano', 'USER'),
    ('riccardo.morelli', 'Rm86!vinyl', 'USER'),
    ('beatrice.barbieri', 'Bb92@chords', 'USER'),
    ('tommaso.serra', 'Ts89#tempo', 'USER'),
    ('giorgia.santoro', 'Gs95$acoustic', 'USER'),
    ('nicola.mariani', 'Nm82!studio', 'USER'),
    ('camilla.rinaldi', 'Cr91@live', 'USER'),
    ('edoardo.leone', 'El84#track', 'USER'),
    ('noemi.longo', 'Nl98$harmony', 'USER'),
    ('filippo.gentile', 'Fg87!rhythm', 'USER'),
    ('rebecca.martinelli', 'Rm93@voice', 'USER'),
    ('stefano.vitale', 'Sv80#mix', 'USER'),
    ('greta.de_luca', 'Gd96$stage', 'USER'),
    ('christian.coppola', 'Cc89!echo', 'USER'),
    ('aurora.parisi', 'Ap94@wave', 'USER');

-- MODIFICA: Inserimento di 10 generi musicali
INSERT INTO genre (name) VALUES
    ('Rock'),
    ('Pop'),
    ('Jazz'),
    ('Hip Hop'),
    ('Electronic'),
    ('Classical'),
    ('Blues'),
    ('Reggae'),
    ('Metal'),
    ('Indie');

-- MODIFICA: Inserimento di 40 album reali (4 per ognuno dei primi 10 utenti con id 4..13)
INSERT INTO album (name, id_person) VALUES
    -- id_person = 4 (luca.rossi - Rock / Classici)
    ('The Dark Side of the Moon', 4),
    ('Led Zeppelin IV', 4),
    ('Nevermind', 4),
    ('OK Computer', 4),
    -- id_person = 5 (giulia.bianchi - Pop / R&B)
    ('Thriller', 5),
    ('21', 5),
    ('Future Nostalgia', 5),
    ('1989', 5),
    -- id_person = 6 (marco.esposito - Rock Italiano & Cantautorato)
    ('La voce del padrone', 6),
    ('Anima latina', 6),
    ('Bollicine', 6),
    ('Buon compleanno Elvis', 6),
    -- id_person = 7 (sofia.romano - Indie / Alternative)
    ('AM', 7),
    ('Currents', 7),
    ('Melodrama', 7),
    ('Born to Die', 7),
    -- id_person = 8 (andrea.colombo - Jazz)
    ('Kind of Blue', 8),
    ('A Love Supreme', 8),
    ('Time Out', 8),
    ('Head Hunters', 8),
    -- id_person = 9 (martina.ricci - Electronic)
    ('Random Access Memories', 9),
    ('Discovery', 9),
    ('Mezzanine', 9),
    ('Selected Ambient Works 85-92', 9),
    -- id_person = 10 (davide.marino - Hip Hop)
    ('Illmatic', 10),
    ('To Pimp a Butterfly', 10),
    ('The Chronic', 10),
    ('My Beautiful Dark Twisted Fantasy', 10),
    -- id_person = 11 (elena.greco - Metal)
    ('Master of Puppets', 11),
    ('Paranoid', 11),
    ('The Number of the Beast', 11),
    ('Rust in Peace', 11),
    -- id_person = 12 (lorenzo.bruno - Blues & Reggae)
    ('Texas Flood', 12),
    ('Live at the Regal', 12),
    ('Legend', 12),
    ('Catch a Fire', 12),
    -- id_person = 13 (francesca.gallo - Classica & Colonne Sonore)
    ('The Four Seasons', 13),
    ('Goldberg Variations', 13),
    ('Nocturnes', 13),
    ('The Planets', 13);

-- MODIFICA: Inserimento di 240 canzoni reali (6 tracce per ciascuno dei 40 album)
INSERT INTO song (name, song_url, duration, id_album, id_genre) VALUES
    -- 1. The Dark Side of the Moon
    ('Speak to Me', 'https://stream.musicdb.it/tracks/speak-to-me.mp3', '00:01:13', 1, 1),
    ('Breathe', 'https://stream.musicdb.it/tracks/breathe.mp3', '00:02:43', 1, 1),
    ('Time', 'https://stream.musicdb.it/tracks/time.mp3', '00:06:53', 1, 1),
    ('The Great Gig in the Sky', 'https://stream.musicdb.it/tracks/great-gig-in-the-sky.mp3', '00:04:43', 1, 1),
    ('Money', 'https://stream.musicdb.it/tracks/money.mp3', '00:06:22', 1, 1),
    ('Us and Them', 'https://stream.musicdb.it/tracks/us-and-them.mp3', '00:07:49', 1, 1),

    -- 2. Led Zeppelin IV
    ('Black Dog', 'https://stream.musicdb.it/tracks/black-dog.mp3', '00:04:54', 2, 1),
    ('Rock and Roll', 'https://stream.musicdb.it/tracks/rock-and-roll.mp3', '00:03:40', 2, 1),
    ('The Battle of Evermore', 'https://stream.musicdb.it/tracks/battle-of-evermore.mp3', '00:05:51', 2, 1),
    ('Stairway to Heaven', 'https://stream.musicdb.it/tracks/stairway-to-heaven.mp3', '00:08:02', 2, 1),
    ('Misty Mountain Hop', 'https://stream.musicdb.it/tracks/misty-mountain-hop.mp3', '00:04:38', 2, 1),
    ('Going to California', 'https://stream.musicdb.it/tracks/going-to-california.mp3', '00:03:31', 2, 1),

    -- 3. Nevermind
    ('Smells Like Teen Spirit', 'https://stream.musicdb.it/tracks/smells-like-teen-spirit.mp3', '00:05:01', 3, 1),
    ('In Bloom', 'https://stream.musicdb.it/tracks/in-bloom.mp3', '00:04:14', 3, 1),
    ('Come as You Are', 'https://stream.musicdb.it/tracks/come-as-you-are.mp3', '00:03:39', 3, 1),
    ('Breed', 'https://stream.musicdb.it/tracks/breed.mp3', '00:03:03', 3, 1),
    ('Lithium', 'https://stream.musicdb.it/tracks/lithium.mp3', '00:04:17', 3, 1),
    ('Polly', 'https://stream.musicdb.it/tracks/polly.mp3', '00:02:57', 3, 1),

    -- 4. OK Computer
    ('Airbag', 'https://stream.musicdb.it/tracks/airbag.mp3', '00:04:44', 4, 10),
    ('Paranoid Android', 'https://stream.musicdb.it/tracks/paranoid-android.mp3', '00:06:23', 4, 10),
    ('Subterranean Homesick Alien', 'https://stream.musicdb.it/tracks/subterranean-homesick-alien.mp3', '00:04:27', 4, 10),
    ('Exit Music (For a Film)', 'https://stream.musicdb.it/tracks/exit-music.mp3', '00:04:24', 4, 10),
    ('Let Down', 'https://stream.musicdb.it/tracks/let-down.mp3', '00:04:59', 4, 10),
    ('Karma Police', 'https://stream.musicdb.it/tracks/karma-police.mp3', '00:04:21', 4, 10),

    -- 5. Thriller
    ('Wanna Be Startin Somethin', 'https://stream.musicdb.it/tracks/wanna-be-startin-somethin.mp3', '00:06:03', 5, 2),
    ('The Girl Is Mine', 'https://stream.musicdb.it/tracks/the-girl-is-mine.mp3', '00:03:42', 5, 2),
    ('Thriller', 'https://stream.musicdb.it/tracks/thriller.mp3', '00:05:57', 5, 2),
    ('Beat It', 'https://stream.musicdb.it/tracks/beat-it.mp3', '00:04:18', 5, 2),
    ('Billie Jean', 'https://stream.musicdb.it/tracks/billie-jean.mp3', '00:04:54', 5, 2),
    ('Human Nature', 'https://stream.musicdb.it/tracks/human-nature.mp3', '00:04:06', 5, 2),

    -- 6. 21
    ('Rolling in the Deep', 'https://stream.musicdb.it/tracks/rolling-in-the-deep.mp3', '00:03:48', 6, 2),
    ('Rumour Has It', 'https://stream.musicdb.it/tracks/rumour-has-it.mp3', '00:03:43', 6, 2),
    ('Turning Tables', 'https://stream.musicdb.it/tracks/turning-tables.mp3', '00:04:10', 6, 2),
    ('Dont You Remember', 'https://stream.musicdb.it/tracks/dont-you-remember.mp3', '00:04:03', 6, 2),
    ('Set Fire to the Rain', 'https://stream.musicdb.it/tracks/set-fire-to-the-rain.mp3', '00:04:02', 6, 2),
    ('Someone Like You', 'https://stream.musicdb.it/tracks/someone-like-you.mp3', '00:04:45', 6, 2),

    -- 7. Future Nostalgia
    ('Future Nostalgia', 'https://stream.musicdb.it/tracks/future-nostalgia.mp3', '00:03:04', 7, 2),
    ('Dont Start Now', 'https://stream.musicdb.it/tracks/dont-start-now.mp3', '00:03:03', 7, 2),
    ('Cool', 'https://stream.musicdb.it/tracks/cool.mp3', '00:03:29', 7, 2),
    ('Physical', 'https://stream.musicdb.it/tracks/physical.mp3', '00:03:13', 7, 2),
    ('Levitating', 'https://stream.musicdb.it/tracks/levitating.mp3', '00:03:23', 7, 2),
    ('Break My Heart', 'https://stream.musicdb.it/tracks/break-my-heart.mp3', '00:03:41', 7, 2),

    -- 8. 1989
    ('Welcome to New York', 'https://stream.musicdb.it/tracks/welcome-to-new-york.mp3', '00:03:32', 8, 2),
    ('Blank Space', 'https://stream.musicdb.it/tracks/blank-space.mp3', '00:03:51', 8, 2),
    ('Style', 'https://stream.musicdb.it/tracks/style.mp3', '00:03:51', 8, 2),
    ('Out of the Woods', 'https://stream.musicdb.it/tracks/out-of-the-woods.mp3', '00:03:55', 8, 2),
    ('Shake It Off', 'https://stream.musicdb.it/tracks/shake-it-off.mp3', '00:03:39', 8, 2),
    ('Wildest Dreams', 'https://stream.musicdb.it/tracks/wildest-dreams.mp3', '00:03:40', 8, 2),

    -- 9. La voce del padrone
    ('Summer on a Solitary Beach', 'https://stream.musicdb.it/tracks/summer-on-a-solitary-beach.mp3', '00:04:53', 9, 2),
    ('Bandiera bianca', 'https://stream.musicdb.it/tracks/bandiera-bianca.mp3', '00:05:19', 9, 2),
    ('Gli uccelli', 'https://stream.musicdb.it/tracks/gli-uccelli.mp3', '00:04:43', 9, 2),
    ('Cuccurucucu', 'https://stream.musicdb.it/tracks/cuccurucucu.mp3', '00:04:09', 9, 2),
    ('Segnali di vita', 'https://stream.musicdb.it/tracks/segnali-di-vita.mp3', '00:03:37', 9, 2),
    ('Centro di gravita permanente', 'https://stream.musicdb.it/tracks/centro-di-gravita.mp3', '00:03:55', 9, 2),

    -- 10. Anima latina
    ('Abbracciala abbracciali abbracciati', 'https://stream.musicdb.it/tracks/abbracciala.mp3', '00:07:05', 10, 2),
    ('Due mondi', 'https://stream.musicdb.it/tracks/due-mondi.mp3', '00:05:14', 10, 2),
    ('Anima latina', 'https://stream.musicdb.it/tracks/anima-latina.mp3', '00:06:36', 10, 2),
    ('Il mio bambino', 'https://stream.musicdb.it/tracks/il-mio-bambino.mp3', '00:05:06', 10, 2),
    ('Macchina del tempo', 'https://stream.musicdb.it/tracks/macchina-del-tempo.mp3', '00:06:58', 10, 2),
    ('Separazione naturale', 'https://stream.musicdb.it/tracks/separazione-naturale.mp3', '00:01:27', 10, 2),

    -- 11. Bollicine
    ('Bollicine', 'https://stream.musicdb.it/tracks/bollicine.mp3', '00:05:38', 11, 1),
    ('Una canzone per te', 'https://stream.musicdb.it/tracks/una-canzone-per-te.mp3', '00:03:30', 11, 1),
    ('Portatemi Dio', 'https://stream.musicdb.it/tracks/portatemi-dio.mp3', '00:05:36', 11, 1),
    ('Vita spericolata', 'https://stream.musicdb.it/tracks/vita-spericolata.mp3', '00:04:43', 11, 1),
    ('Deviazioni', 'https://stream.musicdb.it/tracks/deviazioni.mp3', '00:04:43', 11, 1),
    ('Giocala', 'https://stream.musicdb.it/tracks/giocala.mp3', '00:05:37', 11, 1),

    -- 12. Buon compleanno Elvis
    ('Vivo morto o X', 'https://stream.musicdb.it/tracks/vivo-morto-o-x.mp3', '00:04:33', 12, 1),
    ('Seduto in riva al fosso', 'https://stream.musicdb.it/tracks/seduto-in-riva-al-fosso.mp3', '00:03:54', 12, 1),
    ('Buon compleanno Elvis', 'https://stream.musicdb.it/tracks/buon-compleanno-elvis.mp3', '00:03:44', 12, 1),
    ('La forza della banda', 'https://stream.musicdb.it/tracks/la-forza-della-banda.mp3', '00:04:55', 12, 1),
    ('Hai un momento Dio', 'https://stream.musicdb.it/tracks/hai-un-momento-dio.mp3', '00:04:22', 12, 1),
    ('Certe notti', 'https://stream.musicdb.it/tracks/certe-notti.mp3', '00:04:30', 12, 1),

    -- 13. AM
    ('Do I Wanna Know?', 'https://stream.musicdb.it/tracks/do-i-wanna-know.mp3', '00:04:32', 13, 10),
    ('R U Mine?', 'https://stream.musicdb.it/tracks/r-u-mine.mp3', '00:03:21', 13, 10),
    ('One for the Road', 'https://stream.musicdb.it/tracks/one-for-the-road.mp3', '00:03:26', 13, 10),
    ('Arabella', 'https://stream.musicdb.it/tracks/arabella.mp3', '00:03:27', 13, 10),
    ('Why d You Only Call Me When You re High?', 'https://stream.musicdb.it/tracks/whyd-you-only-call-me.mp3', '00:02:41', 13, 10),
    ('Knee Socks', 'https://stream.musicdb.it/tracks/knee-socks.mp3', '00:04:17', 13, 10),

    -- 14. Currents
    ('Let It Happen', 'https://stream.musicdb.it/tracks/let-it-happen.mp3', '00:07:46', 14, 10),
    ('Nangs', 'https://stream.musicdb.it/tracks/nangs.mp3', '00:01:47', 14, 10),
    ('The Moment', 'https://stream.musicdb.it/tracks/the-moment.mp3', '00:04:15', 14, 10),
    ('Yes Im Changing', 'https://stream.musicdb.it/tracks/yes-im-changing.mp3', '00:04:30', 14, 10),
    ('Eventually', 'https://stream.musicdb.it/tracks/eventually.mp3', '00:05:19', 14, 10),
    ('The Less I Know the Better', 'https://stream.musicdb.it/tracks/the-less-i-know-the-better.mp3', '00:03:36', 14, 10),

    -- 15. Melodrama
    ('Green Light', 'https://stream.musicdb.it/tracks/green-light.mp3', '00:03:54', 15, 2),
    ('Sober', 'https://stream.musicdb.it/tracks/sober.mp3', '00:03:17', 15, 2),
    ('Homemade Dynamite', 'https://stream.musicdb.it/tracks/homemade-dynamite.mp3', '00:03:09', 15, 2),
    ('The Louvre', 'https://stream.musicdb.it/tracks/the-louvre.mp3', '00:04:31', 15, 2),
    ('Liability', 'https://stream.musicdb.it/tracks/liability.mp3', '00:02:52', 15, 2),
    ('Perfect Places', 'https://stream.musicdb.it/tracks/perfect-places.mp3', '00:03:41', 15, 2),

    -- 16. Born to Die
    ('Born to Die', 'https://stream.musicdb.it/tracks/born-to-die.mp3', '00:04:46', 16, 10),
    ('Off to the Races', 'https://stream.musicdb.it/tracks/off-to-the-races.mp3', '00:05:00', 16, 10),
    ('Blue Jeans', 'https://stream.musicdb.it/tracks/blue-jeans.mp3', '00:03:30', 16, 10),
    ('Video Games', 'https://stream.musicdb.it/tracks/video-games.mp3', '00:04:42', 16, 10),
    ('Diet Mountain Dew', 'https://stream.musicdb.it/tracks/diet-mountain-dew.mp3', '00:03:43', 16, 10),
    ('Summertime Sadness', 'https://stream.musicdb.it/tracks/summertime-sadness.mp3', '00:04:25', 16, 10),

    -- 17. Kind of Blue
    ('So What', 'https://stream.musicdb.it/tracks/so-what.mp3', '00:09:22', 17, 3),
    ('Freddie Freeloader', 'https://stream.musicdb.it/tracks/freddie-freeloader.mp3', '00:09:46', 17, 3),
    ('Blue in Green', 'https://stream.musicdb.it/tracks/blue-in-green.mp3', '00:05:37', 17, 3),
    ('All Blues', 'https://stream.musicdb.it/tracks/all-blues.mp3', '00:11:33', 17, 3),
    ('Flamenco Sketches', 'https://stream.musicdb.it/tracks/flamenco-sketches.mp3', '00:09:26', 17, 3),
    ('Flamenco Sketches (Alternate Take)', 'https://stream.musicdb.it/tracks/flamenco-sketches-alt.mp3', '00:09:32', 17, 3),

    -- 18. A Love Supreme
    ('Acknowledgement', 'https://stream.musicdb.it/tracks/acknowledgement.mp3', '00:07:42', 18, 3),
    ('Resolution', 'https://stream.musicdb.it/tracks/resolution.mp3', '00:07:19', 18, 3),
    ('Pursuance', 'https://stream.musicdb.it/tracks/pursuance.mp3', '00:10:41', 18, 3),
    ('Psalm', 'https://stream.musicdb.it/tracks/psalm.mp3', '00:07:02', 18, 3),
    ('Acknowledgement (Alternate)', 'https://stream.musicdb.it/tracks/acknowledgement-alt.mp3', '00:09:24', 18, 3),
    ('Resolution (Alternate)', 'https://stream.musicdb.it/tracks/resolution-alt.mp3', '00:07:25', 18, 3),

    -- 19. Time Out
    ('Blue Rondo a la Turk', 'https://stream.musicdb.it/tracks/blue-rondo-a-la-turk.mp3', '00:06:44', 19, 3),
    ('Strange Meadow Lark', 'https://stream.musicdb.it/tracks/strange-meadow-lark.mp3', '00:07:22', 19, 3),
    ('Take Five', 'https://stream.musicdb.it/tracks/take-five.mp3', '00:05:24', 19, 3),
    ('Three to Get Ready', 'https://stream.musicdb.it/tracks/three-to-get-ready.mp3', '00:05:24', 19, 3),
    ('Kathys Waltz', 'https://stream.musicdb.it/tracks/kathys-waltz.mp3', '00:04:48', 19, 3),
    ('Everybodys Jumpin', 'https://stream.musicdb.it/tracks/everybodys-jumpin.mp3', '00:04:23', 19, 3),

    -- 20. Head Hunters
    ('Chameleon', 'https://stream.musicdb.it/tracks/chameleon.mp3', '00:15:41', 20, 3),
    ('Watermelon Man', 'https://stream.musicdb.it/tracks/watermelon-man.mp3', '00:06:29', 20, 3),
    ('Sly', 'https://stream.musicdb.it/tracks/sly.mp3', '00:10:18', 20, 3),
    ('Vein Melter', 'https://stream.musicdb.it/tracks/vein-melter.mp3', '00:09:10', 20, 3),
    ('Palm Grease', 'https://stream.musicdb.it/tracks/palm-grease.mp3', '00:10:38', 20, 3),
    ('Actual Proof', 'https://stream.musicdb.it/tracks/actual-proof.mp3', '00:09:42', 20, 3),

    -- 21. Random Access Memories
    ('Give Life Back to Music', 'https://stream.musicdb.it/tracks/give-life-back-to-music.mp3', '00:04:34', 21, 5),
    ('Giorgio by Moroder', 'https://stream.musicdb.it/tracks/giorgio-by-moroder.mp3', '00:09:04', 21, 5),
    ('Instant Crush', 'https://stream.musicdb.it/tracks/instant-crush.mp3', '00:05:37', 21, 5),
    ('Lose Yourself to Dance', 'https://stream.musicdb.it/tracks/lose-yourself-to-dance.mp3', '00:05:53', 21, 5),
    ('Get Lucky', 'https://stream.musicdb.it/tracks/get-lucky.mp3', '00:06:09', 21, 5),
    ('Contact', 'https://stream.musicdb.it/tracks/contact.mp3', '00:06:21', 21, 5),

    -- 22. Discovery
    ('One More Time', 'https://stream.musicdb.it/tracks/one-more-time.mp3', '00:05:20', 22, 5),
    ('Aerodynamic', 'https://stream.musicdb.it/tracks/aerodynamic.mp3', '00:03:27', 22, 5),
    ('Digital Love', 'https://stream.musicdb.it/tracks/digital-love.mp3', '00:04:58', 22, 5),
    ('Harder Better Faster Stronger', 'https://stream.musicdb.it/tracks/harder-better-faster-stronger.mp3', '00:03:45', 22, 5),
    ('Something About Us', 'https://stream.musicdb.it/tracks/something-about-us.mp3', '00:03:51', 22, 5),
    ('Veridis Quo', 'https://stream.musicdb.it/tracks/veridis-quo.mp3', '00:05:45', 22, 5),

    -- 23. Mezzanine
    ('Angel', 'https://stream.musicdb.it/tracks/angel.mp3', '00:06:18', 23, 5),
    ('Risingson', 'https://stream.musicdb.it/tracks/risingson.mp3', '00:04:58', 23, 5),
    ('Teardrop', 'https://stream.musicdb.it/tracks/teardrop.mp3', '00:05:29', 23, 5),
    ('Inertia Creeps', 'https://stream.musicdb.it/tracks/inertia-creeps.mp3', '00:05:56', 23, 5),
    ('Exchange', 'https://stream.musicdb.it/tracks/exchange.mp3', '00:04:11', 23, 5),
    ('Dissolved Girl', 'https://stream.musicdb.it/tracks/dissolved-girl.mp3', '00:06:07', 23, 5),

    -- 24. Selected Ambient Works 85-92
    ('Xtal', 'https://stream.musicdb.it/tracks/xtal.mp3', '00:04:54', 24, 5),
    ('Tha', 'https://stream.musicdb.it/tracks/tha.mp3', '00:09:06', 24, 5),
    ('Pulsewidth', 'https://stream.musicdb.it/tracks/pulsewidth.mp3', '00:03:46', 24, 5),
    ('Ageispolis', 'https://stream.musicdb.it/tracks/ageispolis.mp3', '00:05:23', 24, 5),
    ('Heliosphan', 'https://stream.musicdb.it/tracks/heliosphan.mp3', '00:04:51', 24, 5),
    ('We Are the Music Makers', 'https://stream.musicdb.it/tracks/we-are-the-music-makers.mp3', '00:07:43', 24, 5),

    -- 25. Illmatic
    ('N.Y. State of Mind', 'https://stream.musicdb.it/tracks/ny-state-of-mind.mp3', '00:04:54', 25, 4),
    ('Lifes a Bitch', 'https://stream.musicdb.it/tracks/lifes-a-bitch.mp3', '00:03:30', 25, 4),
    ('The World Is Yours', 'https://stream.musicdb.it/tracks/the-world-is-yours.mp3', '00:04:50', 25, 4),
    ('Halftime', 'https://stream.musicdb.it/tracks/halftime.mp3', '00:04:20', 25, 4),
    ('Memory Lane (Sittin in da Park)', 'https://stream.musicdb.it/tracks/memory-lane.mp3', '00:04:08', 25, 4),
    ('It Aint Hard to Tell', 'https://stream.musicdb.it/tracks/it-aint-hard-to-tell.mp3', '00:03:22', 25, 4),

    -- 26. To Pimp a Butterfly
    ('Wesley s Theory', 'https://stream.musicdb.it/tracks/wesleys-theory.mp3', '00:04:47', 26, 4),
    ('King Kunta', 'https://stream.musicdb.it/tracks/king-kunta.mp3', '00:03:54', 26, 4),
    ('Institutionalized', 'https://stream.musicdb.it/tracks/institutionalized.mp3', '00:04:31', 26, 4),
    ('These Walls', 'https://stream.musicdb.it/tracks/these-walls.mp3', '00:05:00', 26, 4),
    ('Alright', 'https://stream.musicdb.it/tracks/alright.mp3', '00:03:39', 26, 4),
    ('The Blacker the Berry', 'https://stream.musicdb.it/tracks/the-blacker-the-berry.mp3', '00:05:28', 26, 4),

    -- 27. The Chronic
    ('Fuck wit Dre Day', 'https://stream.musicdb.it/tracks/dre-day.mp3', '00:04:52', 27, 4),
    ('Let Me Ride', 'https://stream.musicdb.it/tracks/let-me-ride.mp3', '00:04:21', 27, 4),
    ('The Day the Niggaz Took Over', 'https://stream.musicdb.it/tracks/day-took-over.mp3', '00:04:33', 27, 4),
    ('Nuthin but a G Thang', 'https://stream.musicdb.it/tracks/nuthin-but-a-g-thang.mp3', '00:03:58', 27, 4),
    ('Deeez Nuuuts', 'https://stream.musicdb.it/tracks/deeez-nuuuts.mp3', '00:05:06', 27, 4),
    ('Bitches Aint Shit', 'https://stream.musicdb.it/tracks/bitches-aint-shit.mp3', '00:04:48', 27, 4),

    -- 28. My Beautiful Dark Twisted Fantasy
    ('Dark Fantasy', 'https://stream.musicdb.it/tracks/dark-fantasy.mp3', '00:04:40', 28, 4),
    ('Gorgeous', 'https://stream.musicdb.it/tracks/gorgeous.mp3', '00:05:57', 28, 4),
    ('Power', 'https://stream.musicdb.it/tracks/power.mp3', '00:04:52', 28, 4),
    ('All of the Lights', 'https://stream.musicdb.it/tracks/all-of-the-lights.mp3', '00:04:59', 28, 4),
    ('Monster', 'https://stream.musicdb.it/tracks/monster.mp3', '00:06:18', 28, 4),
    ('Runaway', 'https://stream.musicdb.it/tracks/runaway.mp3', '00:09:07', 28, 4),

    -- 29. Master of Puppets
    ('Battery', 'https://stream.musicdb.it/tracks/battery.mp3', '00:05:12', 29, 9),
    ('Master of Puppets', 'https://stream.musicdb.it/tracks/master-of-puppets.mp3', '00:08:35', 29, 9),
    ('The Thing That Should Not Be', 'https://stream.musicdb.it/tracks/thing-that-should-not-be.mp3', '00:06:36', 29, 9),
    ('Welcome Home (Sanitarium)', 'https://stream.musicdb.it/tracks/sanitarium.mp3', '00:06:27', 29, 9),
    ('Disposable Heroes', 'https://stream.musicdb.it/tracks/disposable-heroes.mp3', '00:08:16', 29, 9),
    ('Orion', 'https://stream.musicdb.it/tracks/orion.mp3', '00:08:27', 29, 9),

    -- 30. Paranoid
    ('War Pigs', 'https://stream.musicdb.it/tracks/war-pigs.mp3', '00:07:57', 30, 9),
    ('Paranoid', 'https://stream.musicdb.it/tracks/paranoid.mp3', '00:02:48', 30, 9),
    ('Planet Caravan', 'https://stream.musicdb.it/tracks/planet-caravan.mp3', '00:04:32', 30, 9),
    ('Iron Man', 'https://stream.musicdb.it/tracks/iron-man.mp3', '00:05:56', 30, 9),
    ('Electric Funeral', 'https://stream.musicdb.it/tracks/electric-funeral.mp3', '00:04:53', 30, 9),
    ('Hand of Doom', 'https://stream.musicdb.it/tracks/hand-of-doom.mp3', '00:07:08', 30, 9),

    -- 31. The Number of the Beast
    ('Invaders', 'https://stream.musicdb.it/tracks/invaders.mp3', '00:03:24', 31, 9),
    ('Children of the Damned', 'https://stream.musicdb.it/tracks/children-of-the-damned.mp3', '00:04:35', 31, 9),
    ('The Prisoner', 'https://stream.musicdb.it/tracks/the-prisoner.mp3', '00:06:02', 31, 9),
    ('22 Acacia Avenue', 'https://stream.musicdb.it/tracks/22-acacia-avenue.mp3', '00:06:36', 31, 9),
    ('The Number of the Beast', 'https://stream.musicdb.it/tracks/number-of-the-beast.mp3', '00:04:50', 31, 9),
    ('Hallowed Be Thy Name', 'https://stream.musicdb.it/tracks/hallowed-be-thy-name.mp3', '00:07:11', 31, 9),

    -- 32. Rust in Peace
    ('Holy Wars... The Punishment Due', 'https://stream.musicdb.it/tracks/holy-wars.mp3', '00:06:32', 32, 9),
    ('Hangar 18', 'https://stream.musicdb.it/tracks/hangar-18.mp3', '00:05:11', 32, 9),
    ('Take No Prisoners', 'https://stream.musicdb.it/tracks/take-no-prisoners.mp3', '00:03:26', 32, 9),
    ('Five Magics', 'https://stream.musicdb.it/tracks/five-magics.mp3', '00:05:38', 32, 9),
    ('Lucretia', 'https://stream.musicdb.it/tracks/lucretia.mp3', '00:03:56', 32, 9),
    ('Tornado of Souls', 'https://stream.musicdb.it/tracks/tornado-of-souls.mp3', '00:05:19', 32, 9),

    -- 33. Texas Flood
    ('Love Struck Baby', 'https://stream.musicdb.it/tracks/love-struck-baby.mp3', '00:02:19', 33, 7),
    ('Pride and Joy', 'https://stream.musicdb.it/tracks/pride-and-joy.mp3', '00:03:39', 33, 7),
    ('Texas Flood', 'https://stream.musicdb.it/tracks/texas-flood.mp3', '00:05:21', 33, 7),
    ('Tell Me', 'https://stream.musicdb.it/tracks/tell-me.mp3', '00:02:48', 33, 7),
    ('Testify', 'https://stream.musicdb.it/tracks/testify.mp3', '00:03:20', 33, 7),
    ('Lenny', 'https://stream.musicdb.it/tracks/lenny.mp3', '00:05:00', 33, 7),

    -- 34. Live at the Regal
    ('Every Day I Have the Blues', 'https://stream.musicdb.it/tracks/every-day-i-have-the-blues.mp3', '00:02:38', 34, 7),
    ('Sweet Little Angel', 'https://stream.musicdb.it/tracks/sweet-little-angel.mp3', '00:04:12', 34, 7),
    ('Its My Own Fault', 'https://stream.musicdb.it/tracks/its-my-own-fault.mp3', '00:03:29', 34, 7),
    ('How Blue Can You Get', 'https://stream.musicdb.it/tracks/how-blue-can-you-get.mp3', '00:03:44', 34, 7),
    ('Please Love Me', 'https://stream.musicdb.it/tracks/please-love-me.mp3', '00:03:01', 34, 7),
    ('Worry Worry', 'https://stream.musicdb.it/tracks/worry-worry.mp3', '00:06:24', 34, 7),

    -- 35. Legend
    ('Is This Love', 'https://stream.musicdb.it/tracks/is-this-love.mp3', '00:03:52', 35, 8),
    ('No Woman No Cry', 'https://stream.musicdb.it/tracks/no-woman-no-cry.mp3', '00:07:08', 35, 8),
    ('Could You Be Loved', 'https://stream.musicdb.it/tracks/could-you-be-loved.mp3', '00:03:57', 35, 8),
    ('Three Little Birds', 'https://stream.musicdb.it/tracks/three-little-birds.mp3', '00:03:00', 35, 8),
    ('Buffalo Soldier', 'https://stream.musicdb.it/tracks/buffalo-soldier.mp3', '00:04:17', 35, 8),
    ('Redemption Song', 'https://stream.musicdb.it/tracks/redemption-song.mp3', '00:03:47', 35, 8),

    -- 36. Catch a Fire
    ('Concrete Jungle', 'https://stream.musicdb.it/tracks/concrete-jungle.mp3', '00:04:13', 36, 8),
    ('Slave Driver', 'https://stream.musicdb.it/tracks/slave-driver.mp3', '00:02:53', 36, 8),
    ('400 Years', 'https://stream.musicdb.it/tracks/400-years.mp3', '00:02:45', 36, 8),
    ('Stop That Train', 'https://stream.musicdb.it/tracks/stop-that-train.mp3', '00:03:55', 36, 8),
    ('Stir It Up', 'https://stream.musicdb.it/tracks/stir-it-up.mp3', '00:05:32', 36, 8),
    ('Kinky Reggae', 'https://stream.musicdb.it/tracks/kinky-reggae.mp3', '00:03:37', 36, 8),

    -- 37. The Four Seasons
    ('Spring - Allegro', 'https://stream.musicdb.it/tracks/spring-allegro.mp3', '00:03:32', 37, 6),
    ('Spring - Largo', 'https://stream.musicdb.it/tracks/spring-largo.mp3', '00:02:35', 37, 6),
    ('Summer - Presto', 'https://stream.musicdb.it/tracks/summer-presto.mp3', '00:02:56', 37, 6),
    ('Autumn - Allegro', 'https://stream.musicdb.it/tracks/autumn-allegro.mp3', '00:05:05', 37, 6),
    ('Winter - Allegro non molto', 'https://stream.musicdb.it/tracks/winter-allegro.mp3', '00:03:29', 37, 6),
    ('Winter - Largo', 'https://stream.musicdb.it/tracks/winter-largo.mp3', '00:02:13', 37, 6),

    -- 38. Goldberg Variations
    ('Aria', 'https://stream.musicdb.it/tracks/goldberg-aria.mp3', '00:03:05', 38, 6),
    ('Variation 1 a 1 Clav.', 'https://stream.musicdb.it/tracks/goldberg-var-1.mp3', '00:01:10', 38, 6),
    ('Variation 2 a 1 Clav.', 'https://stream.musicdb.it/tracks/goldberg-var-2.mp3', '00:00:55', 38, 6),
    ('Variation 3 Canone all Unisono', 'https://stream.musicdb.it/tracks/goldberg-var-3.mp3', '00:01:28', 38, 6),
    ('Variation 4 a 1 Clav.', 'https://stream.musicdb.it/tracks/goldberg-var-4.mp3', '00:00:52', 38, 6),
    ('Variation 25 a 2 Clav.', 'https://stream.musicdb.it/tracks/goldberg-var-25.mp3', '00:05:45', 38, 6),

    -- 39. Nocturnes
    ('Nocturne in B-flat minor Op. 9 No. 1', 'https://stream.musicdb.it/tracks/nocturne-op9-no1.mp3', '00:05:32', 39, 6),
    ('Nocturne in E-flat major Op. 9 No. 2', 'https://stream.musicdb.it/tracks/nocturne-op9-no2.mp3', '00:04:33', 39, 6),
    ('Nocturne in B major Op. 9 No. 3', 'https://stream.musicdb.it/tracks/nocturne-op9-no3.mp3', '00:06:24', 39, 6),
    ('Nocturne in F major Op. 15 No. 1', 'https://stream.musicdb.it/tracks/nocturne-op15-no1.mp3', '00:04:41', 39, 6),
    ('Nocturne in F-sharp major Op. 15 No. 2', 'https://stream.musicdb.it/tracks/nocturne-op15-no2.mp3', '00:03:45', 39, 6),
    ('Nocturne in C-sharp minor Op. 27 No. 1', 'https://stream.musicdb.it/tracks/nocturne-op27-no1.mp3', '00:05:18', 39, 6),

    -- 40. The Planets
    ('Mars the Bringer of War', 'https://stream.musicdb.it/tracks/mars-bringer-of-war.mp3', '00:07:08', 40, 6),
    ('Venus the Bringer of Peace', 'https://stream.musicdb.it/tracks/venus-bringer-of-peace.mp3', '00:08:12', 40, 6),
    ('Mercury the Winged Messenger', 'https://stream.musicdb.it/tracks/mercury-winged-messenger.mp3', '00:03:56', 40, 6),
    ('Jupiter the Bringer of Jollity', 'https://stream.musicdb.it/tracks/jupiter-bringer-of-jollity.mp3', '00:07:38', 40, 6),
    ('Saturn the Bringer of Old Age', 'https://stream.musicdb.it/tracks/saturn-bringer-of-old-age.mp3', '00:09:15', 40, 6),
    ('Neptune the Mystic', 'https://stream.musicdb.it/tracks/neptune-the-mystic.mp3', '00:07:52', 40, 6);

