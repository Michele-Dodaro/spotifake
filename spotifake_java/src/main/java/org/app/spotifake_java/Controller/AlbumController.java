package org.app.spotifake_java.Controller;

import org.app.spotifake_java.entity.Album;
import org.app.spotifake_java.entity.Genre;
import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.service.AlbumService;
import org.app.spotifake_java.service.GenreService;
import org.app.spotifake_java.service.PersonService;
import org.app.spotifake_java.service.PublicationService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/albums")
@CrossOrigin(origins = "http://localhost:4200")
public class AlbumController {

    private final AlbumService albumService;
    private final PersonService personService;
    private final GenreService genreService;
    private final PublicationService publicationService;

    public AlbumController(AlbumService albumService, PersonService personService, GenreService genreService,
                           PublicationService publicationService) {
        this.albumService = albumService;
        this.personService = personService;
        this.genreService = genreService;
        this.publicationService = publicationService;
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

    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Album> createAlbum(@RequestPart("album") PublicationService.AlbumRequest album,
                                             @RequestPart("cover") MultipartFile cover,
                                             @RequestPart("audio") List<MultipartFile> audio,
                                             @RequestPart("images") List<MultipartFile> images,
                                             Authentication auth) {
        return ResponseEntity.ok(publicationService.publishAlbum(auth.getName(), album, cover, audio, images));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlbum(@PathVariable Long id, @RequestBody(required = false) PersonController.DeleteRequest request,
                                            Authentication auth) {
        if (request == null || request.password() == null
                || personService.login(auth.getName(), request.password()) == null) {
            return ResponseEntity.status(403).build();
        }
        Album album = albumService.findById(id);
        if (album == null) {
            return ResponseEntity.notFound().build();
        }
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean owner = album.getPerson() != null && auth.getName().equals(album.getPerson().getUsername());
        if (!admin && !owner) {
            return ResponseEntity.status(403).build();
        }
        albumService.deleteAlbum(album);
        return ResponseEntity.noContent().build();
    }
}