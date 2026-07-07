package de.tum.in.ase.eist;

import de.tum.in.ase.eist.model.Person;
import de.tum.in.ase.eist.repository.PersonRepository;
import de.tum.in.ase.eist.service.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatusCode;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureMockMvc
class PersonServiceTest {
    @Autowired
    private PersonService personService;
    @Autowired
    private PersonRepository personRepository;

    @Test
    void testAddPerson() {
        var person = new Person();
        person.setFirstName("Max");
        person.setLastName("Mustermann");
        person.setBirthday(LocalDate.now());

        personService.save(person);

        assertEquals(1, personRepository.findAll().size());
    }

    @Test
    void testDeletePerson() {
        var person = new Person();
        person.setFirstName("Max");
        person.setLastName("Mustermann");
        person.setBirthday(LocalDate.now());

        person = personRepository.save(person);

        personService.delete(person);

        assertTrue(personRepository.findAll().isEmpty());
    }

    // TODO: Add more test cases here
    @Test
    void testAddParent(){
        Person child = new Person();
        child.setFirstName("Mojtaba");
        child.setLastName("PesareEmamHassan");

        Person parent = new Person();
        parent.setFirstName("Abas");
        parent.setLastName("Buazar");

        personRepository.save(child);
        personRepository.save(parent);

        personService.addParent(child, parent);

        assertTrue(child.getParents().contains(parent));
        assertTrue(parent.getChildren().contains(child));
    }

    @Test
    void testAddThreeParents(){
        Person child = new Person();
        child.setFirstName("abdolah");
        child.setLastName("koskeshian");
        
        Person parent1 = new Person();
        parent1.setFirstName("koksal");
        parent1.setLastName("baba");

        Person parent2 = new Person();
        parent2.setFirstName("ali");
        parent2.setLastName("bagheri");
        
        Person parent3 = new Person();
        parent3.setFirstName("hashem");
        parent3.setLastName("noshadi");

        personRepository.save(parent1);
        personRepository.save(parent2);
        personRepository.save(parent3);

        personService.addParent(child, parent1);
        personService.addParent(child, parent2);
        assertTrue(child.getParents().contains(parent1));
        assertTrue(child.getParents().contains(parent2));
        

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> personService.addParent(child, parent1));

        assertEquals(HttpStatusCode.valueOf(400), exception.getStatusCode());

        assertFalse(child.getParents().contains(parent3));

    }

}
