package com.btvn.ss6test.controller;

import com.btvn.ss6test.model.dto.response.ApiDataResponse;
import com.btvn.ss6test.model.entity.Student;
import com.btvn.ss6test.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<ApiDataResponse<List<Student>>> getAllStudents() {
        List<Student> students = studentRepository.findAll();

        ApiDataResponse<List<Student>> response = ApiDataResponse.<List<Student>>builder()
                .success(true)
                .message("Lấy danh sách sinh viên thành công")
                .data(students)
                .status(HttpStatus.OK)
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Student>> getStudentById(@PathVariable Long id) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                    .success(false)
                    .message("Không tìm thấy sinh viên với id = " + id)
                    .data(null)
                    .status(HttpStatus.NOT_FOUND)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                .success(true)
                .message("Lấy thông tin sinh viên thành công")
                .data(studentOptional.get())
                .status(HttpStatus.OK)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiDataResponse<Student>> createStudent(@RequestBody Student student) {
        student.setId(null);
        Student savedStudent = studentRepository.save(student);

        ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                .success(true)
                .message("Thêm mới sinh viên thành công")
                .data(savedStudent)
                .status(HttpStatus.CREATED)
                .build();

        return new ResponseEntity<>(response, HttpStatus.CREATED); // Trả về mã 201
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Student>> updateStudent(@PathVariable Long id, @RequestBody Student studentDetails) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                    .success(false)
                    .message("Cập nhật thất bại. Không tìm thấy sinh viên với id = " + id)
                    .data(null)
                    .status(HttpStatus.NOT_FOUND)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        Student existingStudent = studentOptional.get();
        existingStudent.setFullName(studentDetails.getFullName());
        existingStudent.setEmail(studentDetails.getEmail());
        existingStudent.setGpa(studentDetails.getGpa());
        Student updatedStudent = studentRepository.save(existingStudent);

        ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                .success(true)
                .message("Cập nhật toàn bộ thông tin sinh viên thành công")
                .data(updatedStudent)
                .status(HttpStatus.OK)
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Student>> patchStudent(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isEmpty()) {
            ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                    .success(false)
                    .message("Cập nhật thất bại. Không tìm thấy sinh viên với id = " + id)
                    .data(null)
                    .status(HttpStatus.NOT_FOUND)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        Student student = studentOptional.get();

        if (updates.containsKey("fullName")) {
            student.setFullName((String) updates.get("fullName"));
        }
        if (updates.containsKey("email")) {
            student.setEmail((String) updates.get("email"));
        }
        if (updates.containsKey("gpa")) {
            Object gpaValue = updates.get("gpa");
            if (gpaValue != null) {
                student.setGpa(Double.valueOf(gpaValue.toString()));
            }
        }

        Student updatedStudent = studentRepository.save(student);

        ApiDataResponse<Student> response = ApiDataResponse.<Student>builder()
                .success(true)
                .message("Cập nhật một phần thông tin sinh viên thành công")
                .data(updatedStudent)
                .status(HttpStatus.OK)
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Void>> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            ApiDataResponse<Void> response = ApiDataResponse.<Void>builder()
                    .success(false)
                    .message("Xóa thất bại. Không tìm thấy sinh viên với id = " + id)
                    .data(null)
                    .status(HttpStatus.NOT_FOUND)
                    .build();
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        studentRepository.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}