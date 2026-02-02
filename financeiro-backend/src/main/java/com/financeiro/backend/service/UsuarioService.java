package com.financeiro.backend.service;

import com.financeiro.backend.model.Usuario;
import com.financeiro.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public Usuario criar(Usuario u) {
        return repo.save(u);
    }

    public List<Usuario> listar() {
        return repo.findAll();
    }

    public Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public Usuario atualizar(Long id, Usuario u) {
        Usuario e = buscar(id);
        e.setNome(u.getNome());
        e.setEmail(u.getEmail());
        return repo.save(e);
    }

    public void deletar(Long id) {
        repo.deleteById(id);
    }
}
