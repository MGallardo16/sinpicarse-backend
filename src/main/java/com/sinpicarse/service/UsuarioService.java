package com.sinpicarse.service;
import com.sinpicarse.dto.RegistroRequest;
import com.sinpicarse.model.Rol;
import com.sinpicarse.model.Usuario;
import com.sinpicarse.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    public Usuario crearUsuarioConRol(RegistroRequest request, Rol rolPorDefecto) {
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .correo(request.getCorreo())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(request.getRol() != null ? request.getRol() : rolPorDefecto)
                .build();
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarPerfil(Long id, String nombre, String correo, String password) {
        Usuario usuario = obtenerPorId(id);
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        if (password != null && !password.isBlank()) {
            usuario.setPassword(passwordEncoder.encode(password));
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarDatosPropios(Long id, Map<String, String> datos) {
        Usuario usuario = obtenerPorId(id);
        if (datos.get("nombre") != null && !datos.get("nombre").isBlank()) {
            usuario.setNombre(datos.get("nombre"));
        }
        if (datos.get("password") != null && !datos.get("password").isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.get("password")));
        }
        usuario.setCalle(datos.get("calle"));
        usuario.setDepartamento(datos.get("departamento"));
        usuario.setRegion(datos.get("region"));
        usuario.setComuna(datos.get("comuna"));
        usuario.setTelefono(datos.get("telefono"));
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }
}