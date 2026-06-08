
package com.chamados.af.mainApp.Categoria;

import com.chamados.af.mainApp.Categoria.Categoria;
import com.chamados.af.mainApp.Categoria.CategoriaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaRepository repository;

    public CategoriaController(CategoriaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> buscar(@PathVariable Long id) {
        return repository.findById(id)
                .map(categoria -> ResponseEntity.ok(toResponse(categoria)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody CategoriaRequest request) {

        if (request.nome() == null || request.nome().isBlank()) {
            return ResponseEntity.badRequest().body("Nome da categoria é obrigatório");
        }

        if (repository.existsByNome(request.nome())) {
            return ResponseEntity.badRequest().body("Categoria já existe");
        }

        Categoria categoria = new Categoria(request.nome());

        if (request.active() != null) {
            categoria.setActive(request.active());
        }

        repository.save(categoria);

        return ResponseEntity.ok(toResponse(categoria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody CategoriaRequest request
    ) {
        return repository.findById(id)
                .map(categoria -> {

                    if (request.nome() != null && !request.nome().isBlank()) {
                        categoria.setNome(request.nome());
                    }

                    if (request.active() != null) {
                        categoria.setActive(request.active());
                    }

                    repository.save(categoria);

                    return ResponseEntity.ok(toResponse(categoria));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        return repository.findById(id)
                .map(categoria -> {
                    categoria.setActive(false);
                    repository.save(categoria);

                    return ResponseEntity.ok("Categoria desativada");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.isActive()
        );
    }
}
