package com.student.service.impl;

import com.student.dto.request.StudentRequest;
import com.student.dto.response.StudentResponse;
import com.student.entity.Student;
import com.student.exception.StudentNotFoundException;
import com.student.mapper.StudentMapper;
import com.student.repository.StudentRepository;
import com.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {


    private final StudentRepository studentRepository;

    private final StudentMapper studentMapper;

//    public StudentServiceImpl(StudentRepository studentRepository,StudentMapper studentMapper ){
//        this.studentRepository= studentRepository;
//        this.studentMapper = studentMapper;
//    }

    //    Create a new student
    @Override
    public StudentResponse createStudent(StudentRequest request) {
        Student student = studentMapper.toEntity(request);
        Student savedStudent = studentRepository.save(student);

        return studentMapper.toResponse(savedStudent);

    }

    //    Get all students
    @Override
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    // Get student by ID

    @Override
    public StudentResponse getStudentById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException("Student not found with id: " + id)
                );
        return studentMapper.toResponse(student);
    }

    // Update student details
    @Override
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException("Student not found with id: " + id)
                );

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setAge(request.getAge());
        student.setDepartment(request.getDepartment());

        Student updatedStudent = studentRepository.save(student);

        return studentMapper.toResponse(updatedStudent);

    }

    // Delete student by ID
    @Override
    public void deleteStudent(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException("Student not found with id: " + id)
                );

        studentRepository.delete(student);
    }

}
