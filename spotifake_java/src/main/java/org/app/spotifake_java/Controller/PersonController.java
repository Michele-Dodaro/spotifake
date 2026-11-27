package org.app.spotifake_java.controller;

import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
@CrossOrigin(origins = "http://localhost:4200")
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    public record LoginRequest(String username, String password) {}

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

    @PostMapping("/registration")
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        if (personService.findByUsername(person.getUsername()) != null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(personService.newPerson(person));
    }

    @PostMapping("/login")
    public ResponseEntity<Person> login(@RequestBody LoginRequest request) {
        Person person = personService.login(request.username(), request.password());
        if (person == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(person);
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deletePerson(@PathVariable String username) {
        Person person = personService.findByUsername(username);
        if (person == null) {
            return ResponseEntity.notFound().build();
        }
        personService.deletePerson(person);
        return ResponseEntity.noContent().build();
    }
}