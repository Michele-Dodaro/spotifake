package org.app.spotifake_java.Controller;

import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.service.PersonService;
import org.app.spotifake_java.service.SongService;
import org.springframework.security.core.Authentication;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/songs")
@CrossOrigin(origins = "http://localhost:4200")
public class SongController {

    private final SongService songService;
    private final PersonService personService;
    private final Path uploadDir = Paths.get("uploads/songs").toAbsolutePath();

    public SongController(SongService songService, PersonService personService) {
        this.songService = songService;
        this.personService = personService;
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
        if (song == null || song.getSongUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(uploadDir.resolve(song.getSongUrl()));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(resource);
    }

    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Song> createSong(@RequestPart("song") Song song, @RequestPart("file") MultipartFile file) throws Exception {
        if (file.isEmpty() || file.getOriginalFilename() == null || !file.getOriginalFilename().toLowerCase().endsWith(".mp3")) {
            return ResponseEntity.badRequest().build();
        }

        Files.createDirectories(uploadDir);
        String fileName = UUID.randomUUID() + ".mp3";
        Path targetPath = uploadDir.resolve(fileName);
        file.transferTo(targetPath);

        AudioFile audioFile = AudioFileIO.read(targetPath.toFile());
        int seconds = audioFile.getAudioHeader().getTrackLength();
        song.setDuration(Duration.ofSeconds(seconds));

        song.setSongUrl(fileName);
        return ResponseEntity.ok(songService.newSong(song));
    }
    @DeleteMapping("/{id}/stream")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) throws IOException {
        Song song = songService.findById(id);
        if (song == null) {
            return ResponseEntity.notFound().build();
        }

        if (song.getSongUrl() != null) {
            Files.deleteIfExists(uploadDir.resolve(song.getSongUrl()));
        }
        songService.deleteSong(song);
        return ResponseEntity.noContent().build();
    }
}
