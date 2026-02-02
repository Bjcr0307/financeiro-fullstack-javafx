package com.financeiro.backend.service;

import com.financeiro.backend.model.Transacao;
import com.financeiro.backend.model.TipoTransacao;
import com.financeiro.backend.repository.CategoriaRepository;
import com.financeiro.backend.repository.TransacaoRepository;
import com.financeiro.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepo;
    private final UsuarioRepository usuarioRepo;
    private final CategoriaRepository categoriaRepo;

    public TransacaoService(TransacaoRepository transacaoRepo, UsuarioRepository usuarioRepo, CategoriaRepository categoriaRepo) {
        this.transacaoRepo = transacaoRepo;
        this.usuarioRepo = usuarioRepo;
        this.categoriaRepo = categoriaRepo;
    }

    public Transacao registrar(Long usuarioId, Long categoriaId, Transacao t) {
        t.setUsuario(usuarioRepo.findById(usuarioId).orElseThrow(() -> new RuntimeException("Usuário não encontrado")));
        t.setCategoria(categoriaRepo.findById(categoriaId).orElseThrow(() -> new RuntimeException("Categoria não encontrada")));
        if (t.getData() == null) t.setData(LocalDate.now());
        return transacaoRepo.save(t);
    }

    public List<Transacao> listarPorUsuario(Long usuarioId) {
        return transacaoRepo.findByUsuarioIdOrderByDataDescIdDesc(usuarioId);
    }

    public BigDecimal saldo(Long usuarioId) {
        return listarPorUsuario(usuarioId).stream()
                .map(t -> t.getTipo() == TipoTransacao.RECEITA ? t.getValor() : t.getValor().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
