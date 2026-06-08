
package com.chamados.af.mainApp.Chamado;

import com.chamados.af.mainApp.Categoria.Categoria;
import com.chamados.af.mainApp.Categoria.CategoriaRepository;
import com.chamados.af.user.AppUser;
import com.chamados.af.user.StatusChamado;
import com.chamados.af.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository chamadoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UserRepository userRepository;

    public ChamadoController(
            ChamadoRepository chamadoRepository,
            CategoriaRepository categoriaRepository,
            UserRepository userRepository
    ) {
        this.chamadoRepository = chamadoRepository;
        this.categoriaRepository = categoriaRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> criar(
            @RequestBody ChamadoRequest request,
            Authentication authentication
    ) {
        AppUser solicitante = userRepository.findByUsername(authentication.getName())
                .orElseThrow();

        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElse(null);

        if (categoria == null) {
            return ResponseEntity.badRequest().body("Categoria não encontrada");
        }

        Chamados chamado = new Chamados();
        chamado.setTitulo(request.titulo());
        chamado.setDescricao(request.descricao());
        chamado.setCategoria(categoria);
        chamado.setPrioridade(request.prioridade());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setSolicitante(solicitante);
        chamado.setDataAbertura(LocalDateTime.now());
        chamado.setDataAtualizacao(LocalDateTime.now());

        chamadoRepository.save(chamado);

        return ResponseEntity.ok(chamado);
    }

    @GetMapping
    public List<Chamados> listar() {
        return chamadoRepository.findAll();
    }

    @GetMapping("/meus")
    public List<Chamados> listarMeus(Authentication authentication) {
        AppUser usuario = userRepository.findByUsername(authentication.getName())
                .orElseThrow();

        return chamadoRepository.findBySolicitante(usuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Chamados> buscar(@PathVariable Long id) {
        return chamadoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody ChamadoRequest request
    ) {
        return chamadoRepository.findById(id)
                .map(chamado -> {
                    chamado.setTitulo(request.titulo());
                    chamado.setDescricao(request.descricao());
                    chamado.setPrioridade(request.prioridade());
                    chamado.setDataAtualizacao(LocalDateTime.now());

                    if (request.categoriaId() != null) {
                        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                                .orElse(null);

                        if (categoria != null) {
                            chamado.setCategoria(categoria);
                        }
                    }

                    chamadoRepository.save(chamado);

                    return ResponseEntity.ok(chamado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> alterarStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request
    ) {
        return chamadoRepository.findById(id)
                .map(chamado -> {
                    chamado.setStatus(request.status());
                    chamado.setDataAtualizacao(LocalDateTime.now());

                    chamadoRepository.save(chamado);

                    return ResponseEntity.ok(chamado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!chamadoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        chamadoRepository.deleteById(id);

        return ResponseEntity.ok("Chamado excluído");
    }
}