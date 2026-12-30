package com.cognevance.sms.service;

import com.cognevance.sms.dao.StudentDAO;
import com.cognevance.sms.exception.DuplicateEmailException;
import com.cognevance.sms.exception.ResourceNotFoundException;
import com.cognevance.sms.exception.ValidationException;
import com.cognevance.sms.model.Student;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class StudentService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10,15}$");

    private static final List<String> ALLOWED_GENDERS =
            List.of("Male", "Female", "Other");

    private final StudentDAO studentDAO;

    // Constructor Injection
    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    // CREATE
    public Student addStudent(Student student) {

        validateAndNormalize(student);

        if (studentDAO.emailExists(student.getEmail())) {
            throw new DuplicateEmailException("A student with this email already exists");
        }

        try {
            int newId = studentDAO.addStudent(student);
            student.setStudentId(newId);
        } catch (DuplicateKeyException ex) {
            throw new DuplicateEmailException("A student with this email already exists");
        }

        return student;
    }

    // READ ALL
    public List<Student> getAllStudents() {

        return studentDAO.getAllStudents();
    }

    // READ BY ID
    public Student getStudentById(int id) {

        return studentDAO.getStudentById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with id: " + id
                ));
    }

    // UPDATE
    public Student updateStudent(int id, Student student) {

        if (studentDAO.getStudentById(id).isEmpty()) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }

        validateAndNormalize(student);

        if (studentDAO.emailExistsForOtherStudent(student.getEmail(), id)) {
            throw new DuplicateEmailException("A student with this email already exists");
        }

        try {
            studentDAO.updateStudent(id, student);
        } catch (DuplicateKeyException ex) {
            throw new DuplicateEmailException("A student with this email already exists");
        }

        student.setStudentId(id);
        return student;
    }

    // DELETE
    public void deleteStudent(int id) {

        int rows = studentDAO.deleteStudent(id);

        if (rows == 0) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
    }

    private void validateAndNormalize(Student student) {

        if (student == null) {
            throw new ValidationException("Student data is required");
        }

        student.setFirstName(trimToNull(student.getFirstName()));
        student.setLastName(trimToNull(student.getLastName()));
        student.setEmail(trimToNull(student.getEmail()));
        student.setPhone(trimToNull(student.getPhone()));
        student.setGender(trimToNull(student.getGender()));
        student.setCourse(trimToNull(student.getCourse()));
        student.setAddress(trimToNull(student.getAddress()));

        if (student.getFirstName() == null) {
            throw new ValidationException("First name is required");
        }
        if (student.getFirstName().length() > 50) {
            throw new ValidationException("First name must not exceed 50 characters");
        }

        if (student.getLastName() == null) {
            throw new ValidationException("Last name is required");
        }
        if (student.getLastName().length() > 50) {
            throw new ValidationException("Last name must not exceed 50 characters");
        }

        if (student.getEmail() == null) {
            throw new ValidationException("Email is required");
        }
        if (student.getEmail().length() > 100) {
            throw new ValidationException("Email must not exceed 100 characters");
        }

        student.setEmail(student.getEmail().toLowerCase(Locale.ROOT));

        if (!EMAIL_PATTERN.matcher(student.getEmail()).matches()) {
            throw new ValidationException("Invalid email format");
        }

        if (student.getPhone() != null
                && !PHONE_PATTERN.matcher(student.getPhone()).matches()) {
            throw new ValidationException("Phone number must contain 10 to 15 digits");
        }

        if (student.getGender() != null
                && !ALLOWED_GENDERS.contains(student.getGender())) {
            throw new ValidationException("Gender must be Male, Female, or Other");
        }

        if (student.getDateOfBirth() != null
                && student.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new ValidationException("Date of birth cannot be in the future");
        }

        if (student.getCourse() == null) {
            throw new ValidationException("Course is required");
        }
        if (student.getCourse().length() > 100) {
            throw new ValidationException("Course must not exceed 100 characters");
        }

        if (student.getAddress() != null
                && student.getAddress().length() > 255) {
            throw new ValidationException("Address must not exceed 255 characters");
        }
    }

    private String trimToNull(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }
}
