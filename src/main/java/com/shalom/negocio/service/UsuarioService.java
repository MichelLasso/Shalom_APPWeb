package com.shalom.negocio.service;

import org.springframework.stereotype.Service;

import com.shalom.negocio.entity.Usuario;
import com.shalom.negocio.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario guardar(Usuario usuario){
        return usuarioRepository.save(usuario);
    }
    
}
