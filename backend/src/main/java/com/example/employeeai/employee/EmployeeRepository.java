package com.example.employeeai.employee;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    Optional<Employee> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "skills")
    List<Employee> findAllByStatus(EmployeeStatus status);

    @Query("select e.department, count(e) from Employee e group by e.department order by count(e) desc")
    List<Object[]> countByDepartment();

    @Query("select e.status, count(e) from Employee e group by e.status")
    List<Object[]> countByStatus();

    @Query("select s, count(s) from Employee e join e.skills s group by s order by count(s) desc")
    List<Object[]> topSkills(Pageable pageable);
}
