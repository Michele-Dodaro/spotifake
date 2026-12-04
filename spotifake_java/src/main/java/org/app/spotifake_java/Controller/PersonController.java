package org.app.spotifake_java.Controller;

import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.service.PersonService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/persons")
@CrossOrigin(origins = "http://localhost:4200")
public class PersonController {

    private static final Map<String, String> IMAGE_TYPES = Map.of(
            "image/png", ".png", "image/jpeg", ".jpg", "image/webp", ".webp", "image/gif", ".gif");

    private final PersonService personService;
    private final Path pfpDir = Paths.get("uploads/pfp").toAbsolutePath();

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    public record LoginRequest(String username, String password) {}
    public record DeleteRequest(String password) {}
    public record ChangePasswordRequest(String oldPassword, String newPassword) {}
    public record ResetPasswordRequest(String username, String newPassword) {}

    @GetMapping
    public ResponseEntity<List<Person>> getAllPersons() {
        return ResponseEntity.ok(personService.findAll());
    }

    @GetMapping("/{username}")
    public ResponseEntity<Person> getPersonByUsername(@PathVariable String username) {
        Person person = personService.findByUsername(username);
        if (person == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(person);
    }

    @PostMapping(value = "/registration", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Person> createPerson(@RequestPart("person") Person person,
                                               @RequestPart(value = "file", required = false) MultipartFile file)
            throws IOException {
        if (person.getUsername() == null || person.getUsername().isBlank()
                || person.getPassword() == null || person.getPassword().isBlank()
                || personService.findByUsername(person.getUsername()) != null) {
            return ResponseEntity.badRequest().build();
        }

        String pfpUrl = null;
        if (file != null && !file.isEmpty()) {
            String ext = IMAGE_TYPES.get(file.getContentType());
            if (ext == null) {
                return ResponseEntity.badRequest().build();
            }
            Files.createDirectories(pfpDir);
            pfpUrl = UUID.randomUUID() + ext;
            file.transferTo(pfpDir.resolve(pfpUrl));
        }
        return ResponseEntity.ok(personService.register(person, pfpUrl));
    }

    @PostMapping("/login")
    public ResponseEntity<Person> login(@RequestBody LoginRequest request) {
        Person person = personService.login(request.username(), request.password());
        if (person == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(person);
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(Authentication auth, @RequestBody ChangePasswordRequest request) {
        if (request.newPassword() == null || request.newPassword().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        boolean ok = personService.changePassword(auth.getName(), request.oldPassword(), request.newPassword());
        return ok ? ResponseEntity.noContent().build() : ResponseEntity.status(403).build();
    }

    @PutMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        if (request.username() == null || request.newPassword() == null || request.newPassword().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return personService.resetPassword(request.username(), request.newPassword())
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    public record ListeningRequest(long seconds) {}

    @PutMapping(value = "/me/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Person> updateProfile(Authentication auth,
                                                @RequestParam(value = "username", required = false) String username,
                                                @RequestPart(value = "file", required = false) MultipartFile file)
            throws IOException {
        String newUsername = username == null ? null : username.trim();
        if (newUsername != null && (newUsername.isEmpty() || newUsername.length() > 30)) {
            return ResponseEntity.badRequest().build();
        }
        String pfpUrl = null;
        if (file != null && !file.isEmpty()) {
            String ext = IMAGE_TYPES.get(file.getContentType());
            if (ext == null) {
                return ResponseEntity.badRequest().build();
            }
            Files.createDirectories(pfpDir);
            pfpUrl = UUID.randomUUID() + ext;
            file.transferTo(pfpDir.resolve(pfpUrl));
        }
        Person before = personService.findByUsername(auth.getName());
        String oldPfp = before == null ? null : before.getPfpUrl();
        Person updated;
        try {
            updated = personService.updateProfile(auth.getName(), newUsername, pfpUrl);
        } catch (IllegalStateException e) {
            if (pfpUrl != null) Files.deleteIfExists(pfpDir.resolve(pfpUrl));
            return ResponseEntity.status(409).build();
        }
        if (updated == null) {
            if (pfpUrl != null) Files.deleteIfExists(pfpDir.resolve(pfpUrl));
            return ResponseEntity.notFound().build();
        }
        if (pfpUrl != null && oldPfp != null && !oldPfp.equals(PersonService.DEFAULT_PFP)
                && !oldPfp.matches("^https?://.*") && !oldPfp.contains("/") && !oldPfp.contains("\\")) {
            Files.deleteIfExists(pfpDir.resolve(oldPfp));
        }
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/me/listening")
    public ResponseEntity<Person> addListening(Authentication auth, @RequestBody ListeningRequest request) {
        if (request.seconds() <= 0 || request.seconds() > 3600) {
            return ResponseEntity.badRequest().build();
        }
        Person person = personService.addListeningTime(auth.getName(), request.seconds());
        return person == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(person);
    }

    @PutMapping("/me/artist")
    public ResponseEntity<Person> becomeArtist(Authentication auth) {
        Person person = personService.becomeArtist(auth.getName());
        return person == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(person);
    }

    @PutMapping("/{username}/admin")
    public ResponseEntity<Person> makeAdmin(@PathVariable String username) {
        Person person = personService.makeAdmin(username);
        return person == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(person);
    }

    @GetMapping("/me/likes")
    public ResponseEntity<List<Song>> myLikes(Authentication auth) {
        List<Song> songs = personService.likedSongs(auth.getName());
        return songs == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(songs);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(Authentication auth, @RequestBody DeleteRequest request) throws IOException {
        Person person = personService.findByUsername(auth.getName());
        if (person == null) {
            return ResponseEntity.notFound().build();
        }
        String pfp = person.getPfpUrl();
        try {
            if (request.password() == null || !personService.deleteAccount(auth.getName(), request.password())) {
                return ResponseEntity.status(403).build();
            }
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).build();
        }
        if (pfp != null && !pfp.equals(PersonService.DEFAULT_PFP)) {
            Files.deleteIfExists(pfpDir.resolve(pfp));
        }
        return ResponseEntity.noContent().build();
    }
}


