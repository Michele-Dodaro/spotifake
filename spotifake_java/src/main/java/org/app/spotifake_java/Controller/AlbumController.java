package org.app.spotifake_java.Controller;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.service.AlbumService;
import org.app.spotifake_java.service.GenreService;
import org.app.spotifake_java.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/albums")
@CrossOrigin(origins = "http://localhost:4200")
public class AlbumController {

    private final AlbumService albumService;
    private final PersonService personService;
    private final GenreService genreService;

    public AlbumController(AlbumService albumService, PersonService personService, GenreService genreService) {
        this.albumService = albumService;
        this.personService = personService;
        this.genreService = genreService;
    }

    @GetMapping
    public ResponseEntity<List<Album>> getAllAlbums() {
        return ResponseEntity.ok(albumService.findAll());
    }

    @GetMapping("/{name}")
    public ResponseEntity<Album> getAlbumByName(@PathVariable String name) {
        Album album = albumService.findByName(name);
        if (album == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(album);
    }

    @GetMapping("/person/{username}")
    public ResponseEntity<List<Album>> getAlbumsByPerson(@PathVariable String username) {
        Person person = personService.findByUsername(username);
        if (person == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(albumService.findByPerson(person));
    }

    @GetMapping("/genre/{genreId}")
    public ResponseEntity<List<Album>> getAlbumsByGenre(@PathVariable UUID genreId) {
        Genre genre = genreService.findAll().stream()
                .filter(g -> g.getId().equals(genreId))
                .findFirst()
                .orElse(null);

        if (genre == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(albumService.findByGenre(genre));
    }

    @PostMapping("/new")
    public ResponseEntity<Album> createAlbum(@RequestBody Album album) {
        return ResponseEntity.ok(albumService.newAlbum(album));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deleteAlbum(@PathVariable String name) {
        Album album = albumService.findByName(name);
        if (album == null) {
            return ResponseEntity.notFound().build();
        }
        albumService.deleteAlbum(album);
        return ResponseEntity.noContent().build();
    }
}