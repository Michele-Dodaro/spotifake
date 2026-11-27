package org.app.spotifake_java.service;

import org.app.spotifake_java.entity.Person;
import org.app.spotifake_java.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonService {
    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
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
    public Person newPerson(Person person) {
        return personRepository.save(person);
    }

    @Transactional(readOnly = true)
    public Person login(String username, String password) {
        Person person = personRepository.findByUsername(username);
        if (person != null && person.getPassword() != null && person.getPassword().equals(password)) {
            return person;
        }
        return null;
    }

    @Transactional
    public void deletePerson(Person person) {
        personRepository.delete(person);
    }
}