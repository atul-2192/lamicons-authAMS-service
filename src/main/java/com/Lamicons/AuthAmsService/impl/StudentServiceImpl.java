package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.dto.request.StudentRequestDto;
import com.Lamicons.AuthAmsService.dto.response.StudentResponseDto;
import com.Lamicons.AuthAmsService.entity.Batch;
import com.Lamicons.AuthAmsService.entity.Student;
import com.Lamicons.AuthAmsService.exception.BadRequestException;
import com.Lamicons.AuthAmsService.exception.ResourceNotFoundException;
import com.Lamicons.AuthAmsService.repository.BatchRepository;
import com.Lamicons.AuthAmsService.repository.StudentRepository;
import com.Lamicons.AuthAmsService.service.StudentService;
import com.Lamicons.AuthAmsService.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final BatchRepository batchRepository;

    @Override
    @Transactional
    public StudentResponseDto createStudent(StudentRequestDto studentRequestDto) {
        log.info("StudentServiceImpl :: createStudent() :: validating :: university ID: {} for batch ID: {}", 
                studentRequestDto.getUniversityId(), studentRequestDto.getBatchId());
        
        // Validate batch exists
        Batch batch = batchRepository.findById(studentRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("StudentServiceImpl :: createStudent() :: batch_not_found :: batch ID: {}", studentRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", studentRequestDto.getBatchId());
                });

        log.debug("StudentServiceImpl :: createStudent() :: batch_found :: batch: {}", batch.getBatchName());

        // Check if university ID already exists
        if (studentRepository.existsByUniversityId(studentRequestDto.getUniversityId())) {
            log.warn("StudentServiceImpl :: createStudent() :: validation_failed :: university ID already exists: {}", studentRequestDto.getUniversityId());
            throw new BadRequestException("Student with university ID '" + studentRequestDto.getUniversityId() + "' already exists");
        }

        // Check if email already exists
        if (studentRepository.existsByEmail(studentRequestDto.getEmail())) {
            log.warn("StudentServiceImpl :: createStudent() :: validation_failed :: email already exists: {}", studentRequestDto.getEmail());
            throw new BadRequestException("Student with email '" + studentRequestDto.getEmail() + "' already exists");
        }

        log.debug("StudentServiceImpl :: createStudent() :: mapping :: request DTO to entity");
        Student student = MapperUtil.toStudentEntity(studentRequestDto, batch);
        
        log.info("StudentServiceImpl :: createStudent() :: saving :: student entity: {}", student.getName());
        Student savedStudent = studentRepository.save(student);
        
        log.info("StudentServiceImpl :: createStudent() :: completed :: student created with ID: {}", savedStudent.getId());
        return MapperUtil.toStudentResponseDto(savedStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(UUID id) {
        log.info("StudentServiceImpl :: getStudentById() :: fetching :: student with ID: {}", id);
        
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("StudentServiceImpl :: getStudentById() :: not_found :: student with ID: {}", id);
                    return new ResourceNotFoundException("Student", "id", id);
                });
        
        log.info("StudentServiceImpl :: getStudentById() :: completed :: student found: {}", student.getName());
        return MapperUtil.toStudentResponseDto(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getAllStudents() {
        log.info("StudentServiceImpl :: getAllStudents() :: fetching :: all students");
        
        List<Student> students = studentRepository.findAll();
        log.info("StudentServiceImpl :: getAllStudents() :: mapping :: {} students found", students.size());
        
        List<StudentResponseDto> responseList = students.stream()
                .map(MapperUtil::toStudentResponseDto)
                .toList();
        
        log.info("StudentServiceImpl :: getAllStudents() :: completed :: {} student DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getStudentsByBatchId(UUID batchId) {
        log.info("StudentServiceImpl :: getStudentsByBatchId() :: fetching :: students for batch ID: {}", batchId);
        
        // Validate batch exists
        if (!batchRepository.existsById(batchId)) {
            log.error("StudentServiceImpl :: getStudentsByBatchId() :: batch_not_found :: batch ID: {}", batchId);
            throw new ResourceNotFoundException("Batch", "id", batchId);
        }

        List<Student> students = studentRepository.findByBatchId(batchId);
        log.info("StudentServiceImpl :: getStudentsByBatchId() :: mapping :: {} students found for batch", students.size());
        
        List<StudentResponseDto> responseList = students.stream()
                .map(MapperUtil::toStudentResponseDto)
                .toList();
        
        log.info("StudentServiceImpl :: getStudentsByBatchId() :: completed :: {} student DTOs mapped", responseList.size());
        return responseList;
    }

    @Override
    @Transactional
    public StudentResponseDto updateStudent(UUID id, StudentRequestDto studentRequestDto) {
        log.info("StudentServiceImpl :: updateStudent() :: updating :: student with ID: {} to name: {}", id, studentRequestDto.getName());
        
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("StudentServiceImpl :: updateStudent() :: not_found :: student with ID: {}", id);
                    return new ResourceNotFoundException("Student", "id", id);
                });

        // Validate batch exists
        Batch batch = batchRepository.findById(studentRequestDto.getBatchId())
                .orElseThrow(() -> {
                    log.error("StudentServiceImpl :: updateStudent() :: batch_not_found :: batch ID: {}", studentRequestDto.getBatchId());
                    return new ResourceNotFoundException("Batch", "id", studentRequestDto.getBatchId());
                });

        log.debug("StudentServiceImpl :: updateStudent() :: validating :: university ID and email uniqueness");
        
        // Check if the new university ID conflicts with another student
        if (!existingStudent.getUniversityId().equals(studentRequestDto.getUniversityId()) &&
            studentRepository.existsByUniversityId(studentRequestDto.getUniversityId())) {
            log.warn("StudentServiceImpl :: updateStudent() :: validation_failed :: university ID already exists: {}", studentRequestDto.getUniversityId());
            throw new BadRequestException("Student with university ID '" + studentRequestDto.getUniversityId() + "' already exists");
        }

        // Check if the new email conflicts with another student
        if (!existingStudent.getEmail().equals(studentRequestDto.getEmail()) &&
            studentRepository.existsByEmail(studentRequestDto.getEmail())) {
            log.warn("StudentServiceImpl :: updateStudent() :: validation_failed :: email already exists: {}", studentRequestDto.getEmail());
            throw new BadRequestException("Student with email '" + studentRequestDto.getEmail() + "' already exists");
        }

        log.debug("StudentServiceImpl :: updateStudent() :: updating_fields :: student: {}", existingStudent.getName());
        existingStudent.setUniversityId(studentRequestDto.getUniversityId());
        existingStudent.setName(studentRequestDto.getName());
        existingStudent.setEmail(studentRequestDto.getEmail());
        existingStudent.setAverageScore(studentRequestDto.getAverageScore());
        existingStudent.setAttendanceRate(studentRequestDto.getAttendanceRate());
        existingStudent.setConsistencyScore(studentRequestDto.getConsistencyScore());
        existingStudent.setBatch(batch);

        log.info("StudentServiceImpl :: updateStudent() :: saving :: updated student");
        Student updatedStudent = studentRepository.save(existingStudent);
        
        log.info("StudentServiceImpl :: updateStudent() :: completed :: student updated with ID: {}", updatedStudent.getId());
        return MapperUtil.toStudentResponseDto(updatedStudent);
    }

    @Override
    @Transactional
    public void deleteStudent(UUID id) {
        log.info("StudentServiceImpl :: deleteStudent() :: deleting :: student with ID: {}", id);
        
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("StudentServiceImpl :: deleteStudent() :: not_found :: student with ID: {}", id);
                    return new ResourceNotFoundException("Student", "id", id);
                });

        log.debug("StudentServiceImpl :: deleteStudent() :: removing :: student: {}", student.getName());
        studentRepository.delete(student);
        log.info("StudentServiceImpl :: deleteStudent() :: completed :: student deleted with ID: {}", id);
    }
}