package com.financeiro.backend.service;

import com.financeiro.backend.model.Categoria;
import com.financeiro.backend.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repo;

    public CategoriaService(CategoriaRepository repo) {
        this.repo = repo;
    }

    public Categoria criar(Categoria c) {
        return repo.save(c);
    }

    public List<Categoria> listar() {
        return repo.findAll();
    }

    public Categoria buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
    }
}
