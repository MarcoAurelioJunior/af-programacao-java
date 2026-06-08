package com.chamados.af.mainApp;

import com.chamados.af.auth.UsuarioRequest;
import com.chamados.af.auth.UsuarioResponse;
import com.chamados.af.user.AppUser;
import com.chamados.af.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UserRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioController(
            UserRepository repository,
            PasswordEncoder encoder
    ) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(user -> ResponseEntity.ok(toResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody UsuarioRequest request) {

        if (request.username() == null || request.username().isBlank()) {
            return ResponseEntity.badRequest().body("Username é obrigatório");
        }

        if (request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest().body("Senha é obrigatória");
        }

        if (request.role() == null) {
            return ResponseEntity.badRequest().body("Perfil é obrigatório");
        }

        if (repository.existsByUsername(request.username())) {
            return ResponseEntity.badRequest().body("Usuário já existe");
        }

        AppUser user = new AppUser(
                request.username(),
                encoder.encode(request.password()),
                request.role(),
                request.active() == null || request.active()
        );

        repository.save(user);

        return ResponseEntity.ok(toResponse(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody UsuarioRequest request
    ) {
        return repository.findById(id)
                .map(user -> {

                    if (request.username() != null && !request.username().isBlank()) {
                        user.setUsername(request.username());
                    }

                    if (request.password() != null && !request.password().isBlank()) {
                        user.setPassword(encoder.encode(request.password()));
                    }

                    if (request.role() != null) {
                        user.setRole(request.role());
                    }

                    if (request.active() != null) {
                        user.setActive(request.active());
                    }

                    repository.save(user);

                    return ResponseEntity.ok(toResponse(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {

        return repository.findById(id)
                .map(user -> {
                    user.setActive(false);
                    repository.save(user);

                    return ResponseEntity.ok("Usuário desativado");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private UsuarioResponse toResponse(AppUser user) {
        return new UsuarioResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.isActive()
        );
    }
}