package com.financeiro.backend.repository;

import com.financeiro.backend.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByUsuarioIdOrderByDataDescIdDesc(Long usuarioId);
}
