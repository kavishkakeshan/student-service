package com.ousl.student;

import com.ousl.student.controller.StudentController;
import com.ousl.student.model.Student;
import com.ousl.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentTest {

    private StudentRepository repository;
    private StudentController controller;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(StudentRepository.class);
        controller = new StudentController(repository);
    }

    @Test
    void entityGettersAndSettersWork() {
        Student s = new Student();
        s.setId(1L);
        s.setName("Kamal");
        s.setEmail("kamal@test.com");
        s.setCourse("Software Engineering");

        assertEquals(1L, s.getId());
        assertEquals("Kamal", s.getName());
        assertEquals("kamal@test.com", s.getEmail());
        assertEquals("Software Engineering", s.getCourse());
    }

    @Test
    void constructorSetsFields() {
        Student s = new Student("Nimali", "nimali@test.com", "Cloud");
        assertEquals("Nimali", s.getName());
        assertEquals("Cloud", s.getCourse());
        assertNull(s.getId());
    }

    @Test
    void getAllReturnsStudents() {
        when(repository.findAll()).thenReturn(List.of(new Student("A", "a@t.com", "X")));
        assertEquals(1, controller.getAll().size());
    }

    @Test
    void getByIdReturnsStudentWhenFound() {
        Student s = new Student("A", "a@t.com", "X");
        when(repository.findById(1L)).thenReturn(Optional.of(s));

        ResponseEntity<Student> response = controller.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("A", response.getBody().getName());
    }

    @Test
    void getByIdReturns404WhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND, controller.getById(99L).getStatusCode());
    }

    @Test
    void createReturns201() {
        Student input = new Student("A", "a@t.com", "X");
        when(repository.save(any(Student.class))).thenReturn(input);

        ResponseEntity<Student> response = controller.create(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(repository).save(input);
    }

    @Test
    void updateReturns200WhenExists() {
        Student input = new Student("B", "b@t.com", "Y");
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(any(Student.class))).thenReturn(input);

        ResponseEntity<Student> response = controller.update(1L, input);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, input.getId());
    }

    @Test
    void updateReturns404WhenMissing() {
        when(repository.existsById(5L)).thenReturn(false);
        assertEquals(HttpStatus.NOT_FOUND,
                controller.update(5L, new Student()).getStatusCode());
    }

    @Test
    void deleteReturns204WhenExists() {
        when(repository.existsById(1L)).thenReturn(true);

        ResponseEntity<Void> response = controller.delete(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteReturns404WhenMissing() {
        when(repository.existsById(7L)).thenReturn(false);
        assertTrue(controller.delete(7L).getStatusCode().is4xxClientError());
    }
}