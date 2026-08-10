package com.shalom.negocio.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.UsuarioRequest;
import com.shalom.negocio.dto.UsuarioResponse;
import com.shalom.negocio.entity.Usuario;
import com.shalom.negocio.enums.Rol;
import com.shalom.negocio.exception.CorreoYaRegistradoException;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    public  UsuarioResponse convertirRespuesta(Usuario usuario) {

        UsuarioResponse response = new UsuarioResponse();

        response.setId(usuario.getId());
        response.setNombre1(usuario.getNombre1());
        response.setNombre2(usuario.getNombre2());
        response.setApellido1(usuario.getApellido1());
        response.setApellido2(usuario.getApellido2());
        response.setCorreo(usuario.getCorreo());
        response.setTelefono(usuario.getTelefono());
        response.setRol(usuario.getRol());
        response.setFechaRegistro(usuario.getFechaRegistro());

        return response;
    }
    
    // crear un usuario
    public Usuario guardar(UsuarioRequest usuarioRequest){

        // Verificar si el correo ya existe
        if (usuarioRepository.existsByCorreo(usuarioRequest.getCorreo())) {
            throw new CorreoYaRegistradoException("El correo ya está registrado");
        }
        Usuario usuario= new Usuario();
        
        usuario.setNombre1(usuarioRequest.getNombre1());
        usuario.setNombre2(usuarioRequest.getNombre2());
        usuario.setApellido1(usuarioRequest.getApellido1());
        usuario.setApellido2(usuarioRequest.getApellido2());
        usuario.setCorreo(usuarioRequest.getCorreo());
        usuario.setContraseña(usuarioRequest.getContraseña());
        usuario.setTelefono(usuarioRequest.getTelefono());
        usuario.setRol(Rol.CLIENTE);

        return usuarioRepository.save(usuario);
    }
    
    //listar usuarios
    public List<UsuarioResponse> listar(){
        List<Usuario> usuarios= usuarioRepository.findAll();

        return usuarios.stream().map(this::convertirRespuesta).toList();
    }

    //buscar usuario por id
    public Optional<Usuario> buscarId(Integer id){
        return usuarioRepository.findById(id);
    }


    //actualizar usuario
    public Usuario UsuarioActualizar (Integer id, Usuario usuario){

        Optional<Usuario> usuarioExistente= usuarioRepository.findById(id);
        
        if (usuarioExistente.isPresent()) {

            Usuario usuarioActual= usuarioExistente.get();

            usuarioActual.setNombre1(usuario.getNombre1());
            usuarioActual.setCorreo(usuario.getCorreo());
            usuarioActual.setTelefono(usuario.getTelefono());

            return usuarioRepository.save(usuarioActual);
        }
        //excepción
        throw new RecursoNoEncontradoException("Usuario no encontrado");

    }


    //elimiar usuario
    public void eliminar(Integer id){

        if (usuarioRepository.existsById(id)) {

            usuarioRepository.deleteById(id);
            
        } else{
            throw new RecursoNoEncontradoException("Usuario no encontrado");
        }
    }


}
