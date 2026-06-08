
package com.chamados.af.mainApp.RespostaChamado;

import com.chamados.af.mainApp.Chamado.ChamadoRepository;
import com.chamados.af.mainApp.Chamado.Chamados;
import com.chamados.af.user.AppUser;
import com.chamados.af.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/chamados/{chamadoId}/respostas")
public class RespostaChamadoController {

    private final RespostaChamadoRepository respostaRepository;
    private final ChamadoRepository chamadoRepository;
    private final UserRepository userRepository;

    public RespostaChamadoController(
            RespostaChamadoRepository respostaRepository,
            ChamadoRepository chamadoRepository,
            UserRepository userRepository
    ) {
        this.respostaRepository = respostaRepository;
        this.chamadoRepository = chamadoRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> registrarResposta(
            @PathVariable Long chamadoId,
            @RequestBody RespostaChamadoRequest request,
            Authentication authentication
    ) {
        if (request.mensagem() == null || request.mensagem().isBlank()) {
            return ResponseEntity.badRequest().body("Mensagem é obrigatória");
        }

        Chamados chamado = chamadoRepository.findById(chamadoId)
                .orElse(null);

        if (chamado == null) {
            return ResponseEntity.notFound().build();
        }

        AppUser autor = userRepository.findByUsername(authentication.getName())
                .orElseThrow();

        RespostaChamados resposta = new RespostaChamados();
        resposta.setMensagem(request.mensagem());
        resposta.setChamado(chamado);
        resposta.setAutor(autor);
        resposta.setDataResposta(LocalDateTime.now());

        respostaRepository.save(resposta);

        chamado.setDataAtualizacao(LocalDateTime.now());
        chamadoRepository.save(chamado);

        return ResponseEntity.ok(toResponse(resposta));
    }

    @GetMapping
    public ResponseEntity<List<RespostaChamadoResponse>> listarRespostas(
            @PathVariable Long chamadoId
    ) {
        if (!chamadoRepository.existsById(chamadoId)) {
            return ResponseEntity.notFound().build();
        }

        List<RespostaChamadoResponse> respostas =
                respostaRepository.findByChamadoId(chamadoId)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(respostas);
    }

    private RespostaChamadoResponse toResponse(RespostaChamados resposta) {
        return new RespostaChamadoResponse(
                resposta.getId(),
                resposta.getMensagem(),
                resposta.getChamado().getId(),
                resposta.getAutor().getUsername(),
                resposta.getDataResposta()
        );
    }
}