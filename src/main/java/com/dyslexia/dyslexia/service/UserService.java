package com.dyslexia.dyslexia.service;

import com.dyslexia.dyslexia.dto.GuardianSignUpRequestDto;
import com.dyslexia.dyslexia.dto.SignUpResponseDto;
import com.dyslexia.dyslexia.dto.StudentSignUpRequestDto;
import com.dyslexia.dyslexia.dto.UserInfoDto;
import com.dyslexia.dyslexia.dto.StudentInfoDto;
import com.dyslexia.dyslexia.dto.GuardianInfoDto;
import com.dyslexia.dyslexia.entity.Interest;
import com.dyslexia.dyslexia.entity.Student;
import com.dyslexia.dyslexia.entity.Guardian;
import com.dyslexia.dyslexia.enums.Grade;
import com.dyslexia.dyslexia.enums.UserType;
import com.dyslexia.dyslexia.exception.ApplicationException;
import com.dyslexia.dyslexia.exception.ExceptionCode;
import com.dyslexia.dyslexia.mapper.StudentMapper;
import com.dyslexia.dyslexia.mapper.GuardianMapper;
import com.dyslexia.dyslexia.repository.InterestRepository;
import com.dyslexia.dyslexia.repository.StudentRepository;
import com.dyslexia.dyslexia.repository.GuardianRepository;
import com.dyslexia.dyslexia.util.JwtTokenProvider;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String DEMO_GUARDIAN_CLIENT_ID = "demo-guardian";
    private static final String DEMO_STUDENT_CLIENT_ID = "demo-student";

    private final GuardianRepository guardianRepository;
    private final StudentRepository studentRepository;
    private final InterestRepository interestRepository;
    private final GuardianMapper guardianMapper;
    private final StudentMapper studentMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final DemoDataService demoDataService;

    @Transactional
    public SignUpResponseDto registerGuardian(GuardianSignUpRequestDto dto) {
        if (guardianRepository.existsByClientId(dto.clientId())) {
            throw new ApplicationException(ExceptionCode.USER_ALREADY_EXISTS);
        }

        Guardian guardian = guardianRepository.save(guardianMapper.toEntity(dto));

        guardian.generateMatchCode();

        while (guardianRepository.existsByMatchCodeAndIdNot(guardian.getMatchCode(),
            guardian.getId())) {
            guardian.generateMatchCode();
        }

        String accessToken = jwtTokenProvider.createAccessToken(guardian.getClientId(),
            UserType.GUARDIAN.name());
        String refreshToken = jwtTokenProvider.createRefreshToken(guardian.getClientId());

        return SignUpResponseDto.builder().id(guardian.getId()).name(guardian.getName())
            .userType(UserType.GUARDIAN).accessToken(accessToken).refreshToken(refreshToken).build();
    }

    @Transactional
    public SignUpResponseDto registerStudent(StudentSignUpRequestDto dto, Optional<String> code) {
        if (studentRepository.existsByClientId(dto.clientId())) {
            throw new ApplicationException(ExceptionCode.USER_ALREADY_EXISTS);
        }

        Student student = studentMapper.toEntity(dto);

        if (dto.interests() != null && !dto.interests().isEmpty()) {

            List<Interest> interests = interestRepository.findAllById(dto.interests());

            student.addInterests(interests);
        }

        code.ifPresent(matchCode -> {
            Guardian guardian = guardianRepository.findByMatchCode(matchCode)
                .orElseThrow(() -> new ApplicationException(ExceptionCode.GUARDIAN_NOT_FOUND));

            guardian.addStudent(student);
        });

        Student savedstudent = studentRepository.save(student);

        String accessToken = jwtTokenProvider.createAccessToken(savedstudent.getClientId(),
            UserType.STUDENT.name());
        String refreshToken = jwtTokenProvider.createRefreshToken(savedstudent.getClientId());

        return SignUpResponseDto.builder().id(savedstudent.getId()).name(student.getName())
            .userType(UserType.STUDENT).accessToken(accessToken).refreshToken(refreshToken).build();
    }

    @Transactional(readOnly = true)
    public UserInfoDto getMyInfo(String clientId, UserType userType) {
        return switch (userType) {
            case STUDENT -> {
                Student student = studentRepository.findByClientId(clientId)
                    .orElseThrow(() -> new ApplicationException(ExceptionCode.STUDENT_NOT_FOUND));
                yield new StudentInfoDto(student);
            }
            case GUARDIAN -> {
                Guardian guardian = guardianRepository.findByClientId(clientId)
                    .orElseThrow(() -> new ApplicationException(ExceptionCode.GUARDIAN_NOT_FOUND));
                yield new GuardianInfoDto(guardian);
            }
            default -> throw new ApplicationException(ExceptionCode.INVALID_ARGUMENT);
        };
    }

    @Transactional
    public synchronized SignUpResponseDto demoLogin(UserType userType) {
        Guardian guardian = getOrCreateDemoGuardian();
        Student student = getOrCreateDemoStudent(guardian);
        demoDataService.ensureDemoData(guardian, student);

        if (userType == UserType.STUDENT) {
            return buildAuthResponse(student.getId(), student.getName(), UserType.STUDENT, student.getClientId());
        }

        return buildAuthResponse(guardian.getId(), guardian.getName(), UserType.GUARDIAN, guardian.getClientId());
    }

    private Guardian getOrCreateDemoGuardian() {
        return guardianRepository.findByClientId(DEMO_GUARDIAN_CLIENT_ID)
            .orElseGet(() -> {
                Guardian guardian = Guardian.builder()
                    .clientId(DEMO_GUARDIAN_CLIENT_ID)
                    .name("데모 보호자")
                    .organization("리딩브릿지 데모")
                    .profileImageUrl(null)
                    .build();
                guardian.generateMatchCode();
                while (guardianRepository.findByMatchCode(guardian.getMatchCode()).isPresent()) {
                    guardian.generateMatchCode();
                }
                return guardianRepository.save(guardian);
            });
    }

    private Student getOrCreateDemoStudent(Guardian guardian) {
        return studentRepository.findByClientId(DEMO_STUDENT_CLIENT_ID)
            .orElseGet(() -> studentRepository.save(Student.builder()
                .clientId(DEMO_STUDENT_CLIENT_ID)
                .name("데모 학생")
                .guardian(guardian)
                .grade(Grade.GRADE_3)
                .type("데모")
                .state("ACTIVE")
                .profileImageUrl(null)
                .build()));
    }

    private SignUpResponseDto buildAuthResponse(Long id, String name, UserType userType, String clientId) {
        String accessToken = jwtTokenProvider.createAccessToken(clientId, userType.name());
        String refreshToken = jwtTokenProvider.createRefreshToken(clientId);

        return SignUpResponseDto.builder()
            .id(id)
            .name(name)
            .userType(userType)
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .build();
    }
}
