package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.entity.Role;
import org.app.spotifake_java.entity.Song;
import org.app.spotifake_java.repository.PersonRepository;
import org.app.spotifake_java.repository.SongRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PersonService {
    public static final String DEFAULT_PFP = "default.png";

    private final PersonRepository personRepository;
    private final SongRepository songRepository;
    private final PasswordEncoder passwordEncoder;

    public PersonService(PersonRepository personRepository, SongRepository songRepository,
                         PasswordEncoder passwordEncoder) {
        this.personRepository = personRepository;
        this.songRepository = songRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Person> findAll() {
        return personRepository.findAllByAlbums();
    }

    @Transactional(readOnly = true)
    public Person findByUsername(String username) {
        return personRepository.findByUsername(username);
    }

    @Transactional
    public Person register(Person person, String pfpUrl) {
        person.setId(null);
        person.setPassword(passwordEncoder.encode(person.getPassword()));
        person.setRole(Role.USER);
        person.setTime(LocalTime.MIDNIGHT);
        person.setPfpUrl(pfpUrl != null ? pfpUrl : DEFAULT_PFP);
        return personRepository.save(person);
    }

    @Transactional(readOnly = true)
    public Person login(String username, String password) {
        Person person = personRepository.findByUsername(username);
        if (person != null && passwordEncoder.matches(password, person.getPassword())) {
            return person;
        }
        return null;
    }

    @Transactional
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        Person person = personRepository.findByUsername(username);
        if (person == null || !passwordEncoder.matches(oldPassword, person.getPassword())) {
            return false;
        }
        person.setPassword(passwordEncoder.encode(newPassword));
        return true;
    }

    @Transactional
    public boolean resetPassword(String username, String newPassword) {
        Person person = personRepository.findByUsername(username);
        if (person == null) {
            return false;
        }
        person.setPassword(passwordEncoder.encode(newPassword));
        return true;
    }

    @Transactional
    public Person becomeArtist(String username) {
        Person person = personRepository.findByUsername(username);
        if (person != null && person.getRole() == Role.USER) {
            person.setRole(Role.ARTIST);
        }
        return person;
    }

    @Transactional
    public Person makeAdmin(String targetUsername) {
        Person person = personRepository.findByUsername(targetUsername);
        if (person != null) {
            person.setRole(Role.ADMIN);
        }
        return person;
    }

    @Transactional
    public boolean like(String username, Long songId) {
        Person person = personRepository.findByUsername(username);
        Song song = songRepository.findById(songId).orElse(null);
        if (person == null || song == null) {
            return false;
        }
        person.getLikedSongs().add(song);
        return true;
    }

    @Transactional
    public boolean unlike(String username, Long songId) {
        Person person = personRepository.findByUsername(username);
        if (person == null) {
            return false;
        }
        person.getLikedSongs().removeIf(s -> s.getId().equals(songId));
        return true;
    }

    @Transactional(readOnly = true)
    public List<Song> likedSongs(String username) {
        Person person = personRepository.findByUsername(username);
        return person == null ? null : new ArrayList<>(person.getLikedSongs());
    }

    @Transactional
    public Person updateProfile(String username, String newUsername, String pfpUrl) {
        Person person = personRepository.findByUsername(username);
        if (person == null) {
            return null;
        }
        if (newUsername != null && !newUsername.equals(person.getUsername())) {
            if (personRepository.findByUsername(newUsername) != null) {
                throw new IllegalStateException("username taken");
            }
            person.setUsername(newUsername);
        }
        if (pfpUrl != null) {
            person.setPfpUrl(pfpUrl);
        }
        return personRepository.saveAndFlush(person);
    }

    @Transactional
    public Person addListeningTime(String username, long seconds) {
        Person person = personRepository.findByUsername(username);
        if (person == null) {
            return null;
        }
        // La colonna TIME arriva al massimo a 23:59:59
        long total = Math.min(LocalTime.MAX.toSecondOfDay(),
                (person.getTime() == null ? 0 : person.getTime().toSecondOfDay()) + seconds);
        person.setTime(LocalTime.ofSecondOfDay(total));
        return person;
    }
    @Transactional
    public boolean deleteAccount(String username, String password) {
        Person person = personRepository.findByUsername(username);
        if (person == null || !passwordEncoder.matches(password, person.getPassword())) {
            return false;
        }
        personRepository.delete(person);
        personRepository.flush();
        return true;
    }
}

