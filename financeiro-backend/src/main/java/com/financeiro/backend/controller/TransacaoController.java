package com.financeiro.backend.controller;

import com.financeiro.backend.model.Transacao;
import com.financeiro.backend.service.TransacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transacoes")
@CrossOrigin
public class TransacaoController {

    private final TransacaoService service;

    public TransacaoController(TransacaoService service) {
        this.service = service;
    }

    @PostMapping
    public Transacao registrar(@RequestParam Long usuarioId,
                               @RequestParam Long categoriaId,
                               @RequestBody Transacao t) {

        // ===== Validações =====
        if (usuarioId == null || usuarioId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "usuarioId inválido.");
        }

        if (categoriaId == null || categoriaId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "categoriaId inválido.");
        }

        if (t == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body da transação é obrigatório.");
        }

        // valor > 0
        if (t.getValor() == null || t.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O valor da transação deve ser maior que zero.");
        }

        // data obrigatória
        if (t.getData() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data da transação é obrigatória.");
        }

        // tipo obrigatório (evita null)
        if (t.getTipo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O tipo da transação é obrigatório (RECEITA/DESPESA).");
        }

        // descrição opcional, mas evita null e strings "vazias"
        if (t.getDescricao() == null || t.getDescricao().trim().isEmpty()) {
            t.setDescricao("(sem descrição)");
        } else {
            t.setDescricao(t.getDescricao().trim());
        }
        // ======================

        return service.registrar(usuarioId, categoriaId, t);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Transacao> listarPorUsuario(@PathVariable Long usuarioId) {
        return service.listarPorUsuario(usuarioId);
    }

    @GetMapping("/saldo/{usuarioId}")
    public BigDecimal saldo(@PathVariable Long usuarioId) {
        return service.saldo(usuarioId);
    }
}
