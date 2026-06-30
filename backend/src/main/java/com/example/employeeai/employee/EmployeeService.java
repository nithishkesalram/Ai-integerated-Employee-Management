package com.example.employeeai.employee;

import com.example.employeeai.employee.dto.EmployeeRequest;
import com.example.employeeai.employee.dto.EmployeeResponse;
import com.example.employeeai.exception.ApiException;
import jakarta.persistence.criteria.JoinType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class EmployeeService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final Path uploadDir;

    public EmployeeService(EmployeeRepository employeeRepository,
                           EmployeeMapper employeeMapper,
                           @Value("${app.upload-dir}") String uploadDir) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(String query, String department, EmployeeStatus status, Pageable pageable) {
        return employeeRepository.findAll(specification(query, department, status), pageable)
                .map(employeeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        return employeeMapper.toResponse(findById(id));
    }

    public EmployeeResponse create(EmployeeRequest request) {
        ensureUnique(request.email(), request.employeeCode(), null);
        Employee employee = new Employee();
        employeeMapper.updateEntity(employee, request);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findById(id);
        ensureUnique(request.email(), request.employeeCode(), id);
        employeeMapper.updateEntity(employee, request);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    public void delete(Long id) {
        Employee employee = findById(id);
        employeeRepository.delete(employee);
    }

    public EmployeeResponse uploadProfilePicture(Long id, MultipartFile file) {
        Employee employee = findById(id);
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Profile picture is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG, and WEBP images are supported");
        }
        try {
            Files.createDirectories(uploadDir);
            String extension = extensionFor(contentType);
            String filename = employee.getId() + "-" + UUID.randomUUID() + extension;
            Path destination = uploadDir.resolve(filename).normalize();
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            employee.setProfilePictureUrl("/uploads/profile-pictures/" + filename);
            employee.touch();
            return employeeMapper.toResponse(employeeRepository.save(employee));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save profile picture");
        }
    }

    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    private void ensureUnique(String email, String employeeCode, Long currentEmployeeId) {
        employeeRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentEmployeeId)) {
                throw new ApiException(HttpStatus.CONFLICT, "Employee email already exists");
            }
        });
        employeeRepository.findAll((root, query, cb) -> cb.equal(cb.lower(root.get("employeeCode")), employeeCode.toLowerCase(Locale.ROOT)))
                .stream()
                .filter(existing -> !existing.getId().equals(currentEmployeeId))
                .findFirst()
                .ifPresent(existing -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Employee code already exists");
                });
    }

    private Specification<Employee> specification(String query, String department, EmployeeStatus status) {
        Specification<Employee> spec = Specification.where(null);
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, criteriaQuery, cb) -> {
                criteriaQuery.distinct(true);
                jakarta.persistence.criteria.SetJoin<Employee, String> skills = root.joinSet("skills", JoinType.LEFT);
                return cb.or(
                        cb.like(cb.lower(root.get("firstName")), like),
                        cb.like(cb.lower(root.get("lastName")), like),
                        cb.like(cb.lower(root.get("email")), like),
                        cb.like(cb.lower(root.get("employeeCode")), like),
                        cb.like(cb.lower(root.get("department")), like),
                        cb.like(cb.lower(root.get("jobTitle")), like),
                        cb.like(cb.lower(root.get("summary")), like),
                        cb.like(cb.lower(skills), like)
                );
            });
        }
        if (department != null && !department.isBlank()) {
            spec = spec.and((root, criteriaQuery, cb) ->
                    cb.equal(cb.lower(root.get("department")), department.trim().toLowerCase(Locale.ROOT)));
        }
        if (status != null) {
            spec = spec.and((root, criteriaQuery, cb) -> cb.equal(root.get("status"), status));
        }
        return spec;
    }

    private String extensionFor(String contentType) {
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}
