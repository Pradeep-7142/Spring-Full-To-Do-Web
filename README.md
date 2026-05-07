# TodoRails Elite — Full-Stack Task Management App

A full-stack **To-Do / Task Management** web application built with **Spring Boot 3**, **Spring Security**, **Spring Data JPA**, **Thymeleaf**, and **PostgreSQL** as the final project of the Advanced Java Spring Development (AJSD) course.

---

## What I Built

A secure, multi-user task management system where authenticated users can create, view, update, complete, and delete tasks — with a clean server-rendered UI and a REST API layer.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.5 |
| Security | Spring Security 6 |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| View Layer | Thymeleaf |
| Build Tool | Maven |
| Testing | JUnit 5 + Spring Boot Test |

---

## Key Backend Concepts Demonstrated

### 1. Spring Boot Application Architecture (Layered Design)
The project follows a clean **Controller → Service → Repository** layered architecture:
- `TaskController` / `UserController` / `AuthController` — handle HTTP requests
- `TaskService` / `UserService` — contain all business logic
- `TaskRepository` / `UserRepository` — data access via Spring Data JPA

This separation of concerns makes the codebase maintainable and testable.

---

### 2. Spring Security — Authentication & Authorization
Implemented a full **form-based authentication** flow using Spring Security 6:

- Custom `SecurityFilterChain` bean with fine-grained URL-level access control
- Public routes (`/login`, `/register`, `/css/**`, `/js/**`) vs. authenticated routes
- Custom login page with redirect on success (`defaultSuccessUrl`)
- Logout with session invalidation and cookie cleanup (`JSESSIONID`)
- **BCryptPasswordEncoder** for secure password hashing (configurable strength)
- **`HiddenHttpMethodFilter`** to support `PUT` and `DELETE` in HTML forms (browsers only support GET/POST natively)

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/register").permitAll()
            .anyRequest().authenticated()
        )
        .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
        .logout(logout -> logout.logoutUrl("/logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
        .build();
}
```

---

### 3. Custom `UserDetailsService` with JPA
Instead of in-memory users, I implemented a **JPA-backed `UserDetailsService`**:

- `JpaUserDetailsService` loads users from PostgreSQL via `UserRepository`
- `SecurityUser` wraps the `User` entity and implements Spring Security's `UserDetails` interface
- This bridges the domain model with Spring Security's authentication mechanism

```java
@Override
public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findByUsername(username)
        .map(SecurityUser::new)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
}
```

---

### 4. Spring Data JPA & Hibernate ORM
- Entities (`Task`, `User`) mapped to PostgreSQL tables using JPA annotations (`@Entity`, `@Table`, `@Column`, `@Id`, `@GeneratedValue`)
- `TaskRepository` and `UserRepository` extend `JpaRepository` — zero boilerplate CRUD
- Custom derived query method: `findByTitle(String title)` and `findByUsername(String username)`
- `spring.jpa.hibernate.ddl-auto=update` for automatic schema management

---

### 5. Bean Validation (Jakarta Validation API)
Model-level validation using `jakarta.validation` constraints on the `Task` entity:

- `@NotNull` and `@NotBlank` on `title` and `description`
- `@FutureOrPresent` on `dueDate` — ensures tasks can't be created with past due dates
- Validation also applied at the service layer using `@NotNull` on method parameters

---

### 6. RESTful API with `@RestController`
`TaskController` exposes a REST API alongside the MVC layer:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tasks/all` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| GET | `/api/tasks/title/{title}` | Get task by title |
| GET | `/api/tasks/pending` | Get incomplete tasks |
| GET | `/api/tasks/completed` | Get completed tasks |
| GET | `/api/tasks/today` | Get tasks due today |
| POST | `/api/tasks/add` | Create a new task |
| POST | `/api/tasks/update` | Update a task |
| DELETE | `/api/tasks/delete/{id}` | Delete a task |

Used `ResponseEntity<T>` for proper HTTP response wrapping and status codes.

---

### 7. Global Exception Handling with `@ControllerAdvice`
Centralized exception handling using `@ControllerAdvice` and `@ExceptionHandler`:

```java
@ControllerAdvice
public class Globalexceptionhandling {
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
```

This avoids scattering try-catch blocks across controllers and provides a single place to manage error responses.

---

### 8. Thymeleaf Server-Side Rendering
- Thymeleaf templates for all pages: `login`, `register`, `tasks`, `add`, `edit`, `profile`, `dashboard`
- Reusable layout fragments (`sidebar.html`, `dashboard.html`) to avoid HTML duplication
- `ModelAndView` used in controllers to pass data to templates and handle redirects

---

### 9. Constructor Injection (Dependency Injection Best Practice)
All dependencies are injected via **constructor injection** (not field injection), which:
- Makes dependencies explicit and immutable
- Improves testability (easy to mock in unit tests)
- Follows Spring's recommended best practice

```java
@Autowired
public TaskService(TaskRepository taskRepository) {
    this.taskRepository = taskRepository;
}
```

---

### 10. Java Stream API for Business Logic
Used Java Streams in `TaskService` for filtering tasks without writing SQL queries:

```java
// Get only pending tasks
return allTasks.stream()
    .filter(task -> !task.isCompleted())
    .toList();

// Get tasks due today
return allTasks.stream()
    .filter(task -> !task.isCompleted())
    .filter(task -> task.getDueDate().isEqual(LocalDate.now()))
    .toList();
```

---

### 11. Unit & Integration Testing
Test coverage across multiple layers:

- `SolutionApplicationTests` — Spring context load test (`@SpringBootTest`)
- `TaskControllerTest` — Controller layer tests
- `TaskServiceTest` — Service layer unit tests
- `TaskValidationTest` — Model validation tests
- `Errorhandlingtest` — Global exception handler tests

---

## Project Structure

```
src/main/java/com/todo/rails/elite/solution/
├── config/          # SecurityConfig — Spring Security setup
├── controller/
│   ├── auth/        # AuthController — registration flow
│   ├── TaskController.java
│   ├── UserController.java
│   └── PageController.java
├── exception/       # GlobalExceptionHandling — @ControllerAdvice
├── model/
│   ├── security/    # SecurityUser — UserDetails implementation
│   ├── Task.java
│   └── User.java
├── repository/      # JPA Repositories
├── service/
│   ├── security/    # JpaUserDetailsService
│   ├── TaskService.java
│   └── UserService.java
└── SolutionApplication.java
```

---

## How to Run

**Prerequisites:** Java 21, Maven, PostgreSQL

1. Create a PostgreSQL database named `todorails`
2. Update `src/main/resources/application.properties` with your DB credentials
3. Run the app:
```bash
./mvnw spring-boot:run
```
4. Open `http://localhost:8080` — register an account and start managing tasks

---

## What I Learned

- How Spring Security's filter chain works and how to customize it
- The difference between `@Controller` (MVC) and `@RestController` (REST API)
- How JPA/Hibernate maps Java objects to relational database tables
- How to implement a custom `UserDetailsService` backed by a database
- How `@ControllerAdvice` centralizes error handling across the entire application
- How to use Bean Validation to enforce data integrity at the model level
- The importance of constructor injection for testable, maintainable code
