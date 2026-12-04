package org.app.spotifake_java.Controller;

import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.service.PersonService;
import org.app.spotifake_java.service.SongService;
import org.app.spotifake_java.service.PublicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "http://localhost:4200")
public class SongController {

    private final SongService songService;
    private final PersonService personService;
    private final PublicationService publicationService;
    private final Path uploadDir;

    @Autowired
    public SongController(SongService songService, PersonService personService, PublicationService publicationService) {
        this(songService, personService, publicationService, Paths.get("uploads", "songs").toAbsolutePath());
    }

    SongController(SongService songService, PersonService personService, PublicationService publicationService, Path uploadDir) {
        this.songService = songService;
        this.personService = personService;
        this.publicationService = publicationService;
        this.uploadDir = uploadDir;
    }

    @GetMapping
    public ResponseEntity<java.util.List<Song>> getAllSongs() {
        return ResponseEntity.ok(songService.findAll());
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Void> like(@PathVariable Long id, Authentication auth) {
        return personService.like(auth.getName(), id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}/like")
    public ResponseEntity<Void> unlike(@PathVariable Long id, Authentication auth) {
        return personService.unlike(auth.getName(), id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamAudio(@PathVariable Long id) {
        Song song = songService.findById(id);
        if (song == null || song.getSongUrl() == null || song.getSongUrl().isBlank()
                || song.getSongUrl().contains("/") || song.getSongUrl().contains("\\")) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(uploadDir.resolve(song.getSongUrl()));
        if (!resource.isFile() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(resource);
    }

    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Song> createSong(@RequestPart("song") Song song, @RequestPart("file") MultipartFile file,
                                           @RequestPart("image") MultipartFile image, Authentication auth) {
        Long albumId = song.getAlbum() == null ? null : song.getAlbum().getId();
        Long genreId = song.getGenre() == null ? null : song.getGenre().getId();
        return ResponseEntity.ok(publicationService.publishSong(auth.getName(), albumId,
                new PublicationService.Track(song.getName(), genreId), file, image));
    }
    @DeleteMapping("/{id}/stream")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) throws IOException {
        Song song = songService.findById(id);
        if (song == null) {
            return ResponseEntity.notFound().build();
        }

        songService.deleteSong(song);
        if (song.getSongUrl() != null && !song.getSongUrl().contains("/") && !song.getSongUrl().contains("\\")) {
            Files.deleteIfExists(uploadDir.resolve(song.getSongUrl()));
        }
        return ResponseEntity.noContent().build();
    }
}
