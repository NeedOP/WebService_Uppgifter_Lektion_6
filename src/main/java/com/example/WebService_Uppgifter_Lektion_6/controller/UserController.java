package com.example.WebService_Uppgifter_Lektion_6.controller;

import com.example.WebService_Uppgifter_Lektion_6.model.UserEntity;
import com.example.WebService_Uppgifter_Lektion_6.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserRepository repo;

    public UserController(UserRepository repo) {
        this.repo = repo;
    }

    // --- READ all ---
    @GetMapping
    public List<UserEntity> getAll() {
        return repo.findAll();
    }

    // ---- READ one ----
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        return repo.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "user not found")));
    }

    // --- CREATE ---
    public static class CreateUserRequest {
        public String username;
        public String password;
        public Boolean isEnabled;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateUserRequest body) {
        if (body.username == null || body.username.isBlank())
            return badRequest("username is required");
        if (body.password == null || body.password.isBlank())
            return badRequest("password is required");
        if (body.isEnabled == null)
            return badRequest("isEnabled is required");

        if (repo.existsByUsername(body.username))
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "username already exists"));

        UserEntity saved = repo.save(new UserEntity(null, body.username, body.password, body.isEnabled));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // --- DELETE ---
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id))
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "user not found"));

        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "deleted", "id", id));
    }

    // --- UPDATE ---
    public static class UpdateUserRequest {
        public String username;
        public String password;
        public Boolean isEnabled;
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody UpdateUserRequest body) {
        Optional<UserEntity> existingOpt = repo.findById(id);
        if (existingOpt.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "user not found"));

        if (body.username == null || body.username.isBlank())
            return badRequest("username is required");
        if (body.password == null || body.password.isBlank())
            return badRequest("password is required");
        if (body.isEnabled == null)
            return badRequest("isEnabled is required");

        UserEntity existing = existingOpt.get();
        if (!existing.getUsername().equals(body.username) && repo.existsByUsername(body.username)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "username already exists"));
        }

        existing.setUsername(body.username);
        existing.setPassword(body.password);
        existing.setEnabled(body.isEnabled);

        UserEntity saved = repo.save(existing);
        return ResponseEntity.ok(saved);
    }

    // --- Helper for bad requests ---
    private ResponseEntity<Map<String, String>> badRequest(String msg) {
        return ResponseEntity.badRequest().body(Map.of("message", msg));
    }
}
