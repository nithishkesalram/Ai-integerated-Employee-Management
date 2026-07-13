package com.example.employeeai.config;

import com.example.employeeai.employee.Employee;
import com.example.employeeai.employee.EmployeeRepository;
import com.example.employeeai.employee.EmployeeStatus;
import com.example.employeeai.employee.EmploymentType;
import com.example.employeeai.product.Product;
import com.example.employeeai.product.ProductRepository;
import com.example.employeeai.security.AppUser;
import com.example.employeeai.security.UserRepository;
import com.example.employeeai.security.UserRole;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;

@Configuration
@Profile("!test")
public class DataSeeder {

    @Bean
    ApplicationRunner seedData(UserRepository userRepository,
                               EmployeeRepository employeeRepository,
                               ProductRepository productRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new AppUser("Admin User", "admin@example.com",
                        passwordEncoder.encode("admin123"), UserRole.ADMIN));
                userRepository.save(new AppUser("HR User", "hr@example.com",
                        passwordEncoder.encode("hr12345"), UserRole.HR));
            }
            if (employeeRepository.count() == 0) {
                employeeRepository.saveAll(sampleEmployees());
            }
            if (productRepository.count() == 0) {
                productRepository.saveAll(sampleProducts());
            }
        };
    }

    private List<Product> sampleProducts() {
        return List.of(
                product("HR-SUITE-STARTER", "HR Suite Starter", "Employee profile, attendance, and dashboard package for small teams.", "4999.00", 25),
                product("AI-RAG-ADDON", "AI RAG Assistant Add-on", "Knowledge base assistant with document upload, retrieval, and cited answers.", "7999.00", 15),
                product("MCP-TOOLS-PACK", "MCP Tools Pack", "Tool gateway for exposing employee, product, order, and RAG actions to AI clients.", "6999.00", 10),
                product("ENTERPRISE-SUPPORT", "Enterprise Support", "Priority onboarding, monitoring, and production support for HR systems.", "12999.00", 8)
        );
    }

    private List<Employee> sampleEmployees() {
        return List.of(
                employee("EMP-1001", "Aarav", "Sharma", "aarav.sharma@example.com", "Engineering",
                        "Senior Java Developer", "Priya Menon", "Bengaluru", EmployeeStatus.ACTIVE,
                        "Spring Boot microservices lead with strong REST API, MySQL, and cloud deployment experience.",
                        "Java", "Spring Boot", "MySQL", "Docker", "AWS"),
                employee("EMP-1002", "Meera", "Iyer", "meera.iyer@example.com", "AI Labs",
                        "AI Engineer", "Nikhil Rao", "Hyderabad", EmployeeStatus.ACTIVE,
                        "Builds RAG workflows, embeddings pipelines, prompt templates, and evaluation datasets.",
                        "Python", "RAG", "Embeddings", "OpenAI", "Vector Search"),
                employee("EMP-1003", "Kabir", "Khan", "kabir.khan@example.com", "Product",
                        "Product Manager", "Ananya Das", "Mumbai", EmployeeStatus.ACTIVE,
                        "Owns HR analytics roadmap and converts stakeholder needs into measurable product outcomes.",
                        "Analytics", "Roadmapping", "SQL", "Stakeholder Management"),
                employee("EMP-1004", "Sara", "Fernandes", "sara.fernandes@example.com", "Design",
                        "UX Designer", "Ananya Das", "Pune", EmployeeStatus.ON_LEAVE,
                        "Designs accessible dashboards, data-heavy workflows, and employee self-service screens.",
                        "Figma", "UX Research", "Accessibility", "Design Systems"),
                employee("EMP-1005", "Dev", "Patel", "dev.patel@example.com", "Engineering",
                        "Frontend Developer", "Priya Menon", "Bengaluru", EmployeeStatus.ACTIVE,
                        "Creates React dashboards, reusable components, state management, and API integrations.",
                        "React", "TypeScript", "Material UI", "REST APIs"),
                employee("EMP-1006", "Isha", "Verma", "isha.verma@example.com", "People Ops",
                        "HR Business Partner", "Ritu Nair", "Delhi", EmployeeStatus.ACTIVE,
                        "Leads performance cycles, employee engagement, onboarding, and policy communication.",
                        "Performance Reviews", "Employee Relations", "Communication", "HR Analytics"),
                employee("EMP-1007", "Rohan", "Gupta", "rohan.gupta@example.com", "Data",
                        "Data Analyst", "Nikhil Rao", "Chennai", EmployeeStatus.ACTIVE,
                        "Builds department metrics, SQL reporting, dashboards, and retention trend analysis.",
                        "SQL", "Power BI", "Python", "Statistics"),
                employee("EMP-1008", "Tara", "Singh", "tara.singh@example.com", "Engineering",
                        "QA Automation Engineer", "Priya Menon", "Remote", EmployeeStatus.INACTIVE,
                        "Automates API and UI regression suites with quality gates in CI pipelines.",
                        "Selenium", "JUnit", "API Testing", "CI/CD")
        );
    }

    private Employee employee(String code,
                              String firstName,
                              String lastName,
                              String email,
                              String department,
                              String jobTitle,
                              String manager,
                              String location,
                              EmployeeStatus status,
                              String summary,
                              String... skills) {
        Employee employee = new Employee();
        employee.setEmployeeCode(code);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setJobTitle(jobTitle);
        employee.setManagerName(manager);
        employee.setLocation(location);
        employee.setStatus(status);
        employee.setEmploymentType(EmploymentType.FULL_TIME);
        employee.setDateOfJoining(LocalDate.now().minusMonths(18));
        employee.setSalary(new BigDecimal("1200000"));
        employee.setSummary(summary);
        employee.setSkills(new LinkedHashSet<>(List.of(skills)));
        return employee;
    }

    private Product product(String sku, String name, String description, String price, int stockQuantity) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stockQuantity);
        product.setActive(true);
        return product;
    }
}
