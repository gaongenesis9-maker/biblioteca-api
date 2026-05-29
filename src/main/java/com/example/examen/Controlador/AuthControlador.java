package com.example.examen.Controlador;

import com.example.examen.Objeto.Usuario;
import com.example.examen.Servicio.UsuarioServicio;
import com.example.examen.Seguridad.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthControlador {

    @Autowired
    private UsuarioServicio usuarioServicio;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/registro")
    public ResponseEntity<?> registrarEstudiante(@RequestBody Usuario usuario) {
        try {
            Usuario nuevoUsuario = usuarioServicio.registrarEstudiante(usuario);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Estudiante registrado correctamente",
                    "id", nuevoUsuario.getId(),
                    "nombre", nuevoUsuario.getNombre(),
                    "apellido", nuevoUsuario.getApellido(),
                    "email", nuevoUsuario.getEmail(),
                    "rol", nuevoUsuario.getRol()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "mensaje", e.getMessage()
            ));
        }
    }

    @PostMapping("/registro-admin")
    public ResponseEntity<?> registrarAdmin(@RequestBody Usuario usuario) {
        try {
            Usuario nuevoAdmin = usuarioServicio.registrarAdmin(usuario);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Administrador registrado correctamente",
                    "id", nuevoAdmin.getId(),
                    "nombre", nuevoAdmin.getNombre(),
                    "apellido", nuevoAdmin.getApellido(),
                    "email", nuevoAdmin.getEmail(),
                    "rol", nuevoAdmin.getRol()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "mensaje", e.getMessage()
            ));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario usuario) {
        try {
            Usuario usuarioLogueado = usuarioServicio.login(
                    usuario.getEmail(),
                    usuario.getPassword()
            );

            String token = jwtUtil.generarToken(
                    usuarioLogueado.getEmail(),
                    usuarioLogueado.getRol()
            );

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Login correcto",
                    "token", token,
                    "id", usuarioLogueado.getId(),
                    "nombre", usuarioLogueado.getNombre(),
                    "apellido", usuarioLogueado.getApellido(),
                    "email", usuarioLogueado.getEmail(),
                    "rol", usuarioLogueado.getRol()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "mensaje", e.getMessage()
            ));
        }
    }

    @GetMapping("/usuarios")
    public ResponseEntity<?> listarUsuarios() {
        return ResponseEntity.ok(usuarioServicio.listarUsuarios());
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<?> buscarUsuarioPorId(@PathVariable Long id) {
        return usuarioServicio.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}