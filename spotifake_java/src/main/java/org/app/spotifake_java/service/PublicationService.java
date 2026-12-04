package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.entity.Role;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.repository.AlbumRepository;
import org.app.spotifake_java.repository.GenreRepository;
import org.app.spotifake_java.repository.PersonRepository;
import org.app.spotifake_java.repository.SongRepository;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.exceptions.CannotReadException;
import org.jaudiotagger.audio.exceptions.InvalidAudioFrameException;
import org.jaudiotagger.audio.exceptions.ReadOnlyFileException;
import org.jaudiotagger.audio.mp3.MP3File;
import org.jaudiotagger.tag.TagException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PublicationService {
    public record Track(String name, Long genreId) {}
    public record AlbumRequest(String name, List<Track> tracks) {}

    private static final Logger log = LoggerFactory.getLogger(PublicationService.class);
    private final AlbumRepository albums;
    private final SongRepository songs;
    private final GenreRepository genres;
    private final PersonRepository persons;
    private final TransactionTemplate transactions;
    private final Path songDir;
    private final Path imageDir;

    @Autowired
    public PublicationService(AlbumRepository albums, SongRepository songs, GenreRepository genres,
                              PersonRepository persons, TransactionTemplate transactions) {
        this(albums, songs, genres, persons, transactions, Paths.get("uploads").toAbsolutePath());
    }

    PublicationService(AlbumRepository albums, SongRepository songs, GenreRepository genres,
                       PersonRepository persons, TransactionTemplate transactions, Path uploadDir) {
        this.albums = albums;
        this.songs = songs;
        this.genres = genres;
        this.persons = persons;
        this.transactions = transactions;
        this.songDir = uploadDir.resolve("songs");
        this.imageDir = uploadDir.resolve("images");
    }

    public Album publishAlbum(String username, AlbumRequest request, MultipartFile cover,
                              List<MultipartFile> audio, List<MultipartFile> images) {
        if (request == null || request.name() == null || request.name().isBlank()
                || request.tracks() == null || request.tracks().isEmpty()
                || audio == null || images == null
                || audio.size() != request.tracks().size() || images.size() != request.tracks().size()) {
            throw badRequest("L'album deve avere un titolo e almeno un brano completo.");
        }
        return withFiles(files -> transactions.execute(status -> {
            Person artist = artist(username);
            Album album = new Album();
            album.setName(request.name().trim());
            album.setPerson(artist);
            album.setImageUrl(saveImage(cover, files));
            album = albums.save(album);
            for (int i = 0; i < request.tracks().size(); i++) {
                saveTrack(album, request.tracks().get(i), audio.get(i), images.get(i), files);
            }
            return album;
        }));
    }

    public Song publishSong(String username, Long albumId, Track track, MultipartFile audio, MultipartFile image) {
        return withFiles(files -> transactions.execute(status -> {
            Person artist = artist(username);
            if (albumId == null) throw badRequest("Seleziona un album.");
            Album album = albums.findById(albumId)
                    .orElseThrow(() -> badRequest("Album non trovato."));
            if (!album.getPerson().getId().equals(artist.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Puoi pubblicare solo nei tuoi album.");
            }
            return saveTrack(album, track, audio, image, files);
        }));
    }

    private Person artist(String username) {
        Person person = persons.findByUsername(username);
        if (person == null || person.getRole() != Role.ARTIST) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo gli artisti possono pubblicare.");
        }
        return person;
    }

    private Song saveTrack(Album album, Track track, MultipartFile audio, MultipartFile image, List<Path> files) {
        if (track == null || track.name() == null || track.name().isBlank() || track.genreId() == null) {
            throw badRequest("Ogni brano deve avere un titolo e un genere.");
        }
        Genre genre = genres.findById(track.genreId()).orElseThrow(() -> badRequest("Genere non valido."));
        if (audio == null || audio.isEmpty() || audio.getOriginalFilename() == null
                || !audio.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".mp3")) {
            throw badRequest("Ogni brano deve essere un file MP3.");
        }
        Path target = saveFile(audio, songDir, ".mp3", files);
        Duration duration;
        try {
            var parsed = AudioFileIO.read(target.toFile());
            if (!(parsed instanceof MP3File) || parsed.getAudioHeader().getTrackLength() <= 0) {
                throw badRequest("File MP3 non valido.");
            }
            duration = Duration.ofSeconds(parsed.getAudioHeader().getTrackLength());
        } catch (CannotReadException | IOException | TagException | ReadOnlyFileException | InvalidAudioFrameException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File MP3 non valido.", e);
        }
        Song song = new Song();
        song.setName(track.name().trim());
        song.setAlbum(album);
        song.setGenre(genre);
        song.setSongUrl(target.getFileName().toString());
        song.setImageUrl(saveImage(image, files));
        song.setDuration(duration);
        return songs.save(song);
    }

    private String saveImage(MultipartFile image, List<Path> files) {
        if (image == null || image.isEmpty()) throw badRequest("Ogni immagine è obbligatoria.");
        String extension = switch (image.getContentType() == null ? "" : image.getContentType()) {
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            case "image/gif" -> ".gif";
            default -> throw badRequest("Le immagini devono essere PNG, JPEG o GIF.");
        };
        Path target = saveFile(image, imageDir, extension, files);
        try {
            if (ImageIO.read(target.toFile()) == null) throw badRequest("Immagine non valida.");
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Immagine non valida.", e);
        }
        return "/uploaded-images/" + target.getFileName();
    }

    private Path saveFile(MultipartFile file, Path directory, String extension, List<Path> files) {
        try {
            Files.createDirectories(directory);
            Path target = directory.resolve(UUID.randomUUID() + extension);
            files.add(target);
            file.transferTo(target);
            return target;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Impossibile salvare il file.", e);
        }
    }

    private <T> T withFiles(java.util.function.Function<List<Path>, T> action) {
        List<Path> files = new ArrayList<>();
        try {
            return action.apply(files);
        } catch (RuntimeException e) {
            for (Path file : files) {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException cleanupError) {
                    log.error("Impossibile eliminare il file {} dopo la pubblicazione fallita", file, cleanupError);
                }
            }
            throw e;
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
