package com.Lamicons.AuthAmsService.util;

import com.Lamicons.AuthAmsService.dto.request.*;
import com.Lamicons.AuthAmsService.dto.response.*;
import com.Lamicons.AuthAmsService.entity.*;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public class MapperUtil {

    // Course mappings
    public static CourseResponseDto toCourseResponseDto(Course course) {
        if (course == null) {
            log.debug("MapperUtil :: toCourseResponseDto() :: null_input :: returning null");
            return null;
        }
        
        log.debug("MapperUtil :: toCourseResponseDto() :: mapping :: course: {}", course.getName());
        CourseResponseDto result = CourseResponseDto.builder()
                .id(course.getId())
                .name(course.getName())
                .description(course.getDescription())
                .totalModules(course.getTotalModules())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
        log.debug("MapperUtil :: toCourseResponseDto() :: completed :: mapped course DTO");
        return result;
    }

    public static Course toCourseEntity(CourseRequestDto requestDto) {
        if (requestDto == null) {
            log.debug("MapperUtil :: toCourseEntity() :: null_input :: returning null");
            return null;
        }
        
        log.debug("MapperUtil :: toCourseEntity() :: mapping :: course request: {}", requestDto.getName());
        Course result = Course.builder()
                .name(requestDto.getName())
                .description(requestDto.getDescription())
                .totalModules(requestDto.getTotalModules())
                .build();
        log.debug("MapperUtil :: toCourseEntity() :: completed :: mapped course entity");
        return result;
    }

    // Batch mappings
    public static BatchResponseDto toBatchResponseDto(Batch batch) {
        if (batch == null) {
            log.debug("MapperUtil :: toBatchResponseDto() :: null_input :: returning null");
            return null;
        }
        
        log.debug("MapperUtil :: toBatchResponseDto() :: mapping :: batch: {}", batch.getBatchName());
        BatchResponseDto result = BatchResponseDto.builder()
                .id(batch.getId())
                .batchName(batch.getBatchName())
                .startDate(batch.getStartDate())
                .endDate(batch.getEndDate())
                .createdAt(batch.getCreatedAt())
                .updatedAt(batch.getUpdatedAt())
                .courseId(batch.getCourse() != null ? batch.getCourse().getId() : null)
                .courseName(batch.getCourse() != null ? batch.getCourse().getName() : null)
                .build();
        log.debug("MapperUtil :: toBatchResponseDto() :: completed :: mapped batch DTO");
        return result;
    }

    public static Batch toBatchEntity(BatchRequestDto requestDto, Course course) {
        if (requestDto == null) {
            log.debug("MapperUtil :: toBatchEntity() :: null_input :: returning null");
            return null;
        }
        
        log.debug("MapperUtil :: toBatchEntity() :: mapping :: batch request: {} for course: {}", 
                requestDto.getBatchName(), course != null ? course.getName() : "null");
        Batch result = Batch.builder()
                .batchName(requestDto.getBatchName())
                .startDate(requestDto.getStartDate())
                .endDate(requestDto.getEndDate())
                .course(course)
                .build();
        log.debug("MapperUtil :: toBatchEntity() :: completed :: mapped batch entity");
        return result;
    }

    // Student mappings
    public static StudentResponseDto toStudentResponseDto(Student student) {
        if (student == null) return null;
        
        return StudentResponseDto.builder()
                .id(student.getId())
                .universityId(student.getUniversityId())
                .name(student.getName())
                .email(student.getEmail())
                .averageScore(student.getAverageScore())
                .attendanceRate(student.getAttendanceRate())
                .consistencyScore(student.getConsistencyScore())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .batchId(student.getBatch() != null ? student.getBatch().getId() : null)
                .batchName(student.getBatch() != null ? student.getBatch().getBatchName() : null)
                .build();
    }

    public static Student toStudentEntity(StudentRequestDto requestDto, Batch batch) {
        if (requestDto == null) return null;
        
        return Student.builder()
                .universityId(requestDto.getUniversityId())
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .averageScore(requestDto.getAverageScore())
                .attendanceRate(requestDto.getAttendanceRate())
                .consistencyScore(requestDto.getConsistencyScore())
                .batch(batch)
                .build();
    }

    // Assessment mappings
    public static AssessmentResponseDto toAssessmentResponseDto(Assessment assessment) {
        if (assessment == null) return null;
        
        return AssessmentResponseDto.builder()
                .id(assessment.getId())
                .title(assessment.getTitle())
                .date(assessment.getDate())
                .createdAt(assessment.getCreatedAt())
                .updatedAt(assessment.getUpdatedAt())
                .batchId(assessment.getBatch() != null ? assessment.getBatch().getId() : null)
                .batchName(assessment.getBatch() != null ? assessment.getBatch().getBatchName() : null)
                .build();
    }

    public static Assessment toAssessmentEntity(AssessmentRequestDto requestDto, Batch batch) {
        if (requestDto == null) return null;
        
        return Assessment.builder()
                .title(requestDto.getTitle())
                .date(requestDto.getDate())
                .batch(batch)
                .build();
    }

    // StudentAssessment mappings
    public static StudentAssessmentResponseDto toStudentAssessmentResponseDto(StudentAssessment studentAssessment) {
        if (studentAssessment == null) return null;
        
        return StudentAssessmentResponseDto.builder()
                .id(studentAssessment.getId())
                .score(studentAssessment.getScore())
                .passed(studentAssessment.getPassed())
                .createdAt(studentAssessment.getCreatedAt())
                .updatedAt(studentAssessment.getUpdatedAt())
                .studentId(studentAssessment.getStudent() != null ? studentAssessment.getStudent().getId() : null)
                .studentName(studentAssessment.getStudent() != null ? studentAssessment.getStudent().getName() : null)
                .assessmentId(studentAssessment.getAssessment() != null ? studentAssessment.getAssessment().getId() : null)
                .assessmentTitle(studentAssessment.getAssessment() != null ? studentAssessment.getAssessment().getTitle() : null)
                .build();
    }

    public static StudentAssessment toStudentAssessmentEntity(StudentAssessmentRequestDto requestDto, Student student, Assessment assessment) {
        if (requestDto == null) return null;
        
        return StudentAssessment.builder()
                .score(requestDto.getScore())
                .passed(requestDto.getPassed())
                .student(student)
                .assessment(assessment)
                .build();
    }

    // StudentAttendance mappings
    public static AttendanceResponseDto toAttendanceResponseDto(StudentAttendance attendance) {
        if (attendance == null) return null;
        
        return AttendanceResponseDto.builder()
                .id(attendance.getId())
                .date(attendance.getDate())
                .present(attendance.getPresent())
                .createdAt(attendance.getCreatedAt())
                .updatedAt(attendance.getUpdatedAt())
                .studentId(attendance.getStudent() != null ? attendance.getStudent().getId() : null)
                .studentName(attendance.getStudent() != null ? attendance.getStudent().getName() : null)
                .batchId(attendance.getBatch() != null ? attendance.getBatch().getId() : null)
                .batchName(attendance.getBatch() != null ? attendance.getBatch().getBatchName() : null)
                .build();
    }

    public static StudentAttendance toStudentAttendanceEntity(AttendanceRequestDto requestDto, Student student, Batch batch) {
        if (requestDto == null) return null;
        
        return StudentAttendance.builder()
                .date(requestDto.getDate())
                .present(requestDto.getPresent())
                .student(student)
                .batch(batch)
                .build();
    }

    // Session mappings
    public static SessionResponseDto toSessionResponseDto(Session session) {
        if (session == null) return null;
        
        return SessionResponseDto.builder()
                .id(session.getId())
                .sessionDate(session.getSessionDate())
                .topic(session.getTopic())
                .instructorName(session.getInstructor() != null ? 
                    session.getInstructor().getName() : session.getInstructorName())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .batchId(session.getBatch() != null ? session.getBatch().getId() : null)
                .batchName(session.getBatch() != null ? session.getBatch().getBatchName() : null)
                .build();
    }

    public static Session toSessionEntity(SessionRequestDto requestDto, Batch batch) {
        if (requestDto == null) return null;
        
        return Session.builder()
                .sessionDate(requestDto.getSessionDate())
                .topic(requestDto.getTopic())
                .instructorName(requestDto.getInstructorName()) // Temporary until proper instructor assignment
                .batch(batch)
                .build();
    }

    // Resource mappings
    public static ResourceResponseDto toResourceResponseDto(Resource resource) {
        if (resource == null) return null;
        
        return ResourceResponseDto.builder()
                .id(resource.getId())
                .title(resource.getTitle())
                .type(resource.getType())
                .url(resource.getUrl())
                .createdAt(resource.getCreatedAt())
                .updatedAt(resource.getUpdatedAt())
                .batchId(resource.getBatch() != null ? resource.getBatch().getId() : null)
                .batchName(resource.getBatch() != null ? resource.getBatch().getBatchName() : null)
                .build();
    }

    public static Resource toResourceEntity(ResourceRequestDto requestDto, Batch batch) {
        if (requestDto == null) return null;
        
        return Resource.builder()
                .title(requestDto.getTitle())
                .type(requestDto.getType())
                .url(requestDto.getUrl())
                .batch(batch)
                .build();
    }
}