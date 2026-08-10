package com.shalom.negocio.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shalom.negocio.dto.UsuarioRequest;
import com.shalom.negocio.dto.UsuarioResponse;
import com.shalom.negocio.entity.Usuario;
import com.shalom.negocio.service.UsuarioService;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public Usuario guardar(@Valid @RequestBody UsuarioRequest usuarioRequest) {
        return usuarioService.guardar(usuarioRequest);
    }

    @GetMapping
    public List<UsuarioResponse> listar(){
        return usuarioService.listar();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarId(@PathVariable Integer id){

        Optional<Usuario> usuario = usuarioService.buscarId(id);

        if(usuario.isPresent()){

            return ResponseEntity.ok(usuario.get());

        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizarUsuari(@PathVariable Integer id, @RequestBody Usuario usuario) {
        Usuario usuarioActualizado = usuarioService.UsuarioActualizar(id, usuario);

        return ResponseEntity.ok(usuarioActualizado);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id){
        usuarioService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}