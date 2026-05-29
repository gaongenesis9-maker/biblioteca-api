package com.example.examen.Controlador;

import com.example.examen.Objeto.Prestamo;
import com.example.examen.Servicio.PrestamoServicio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/prestamos")
@CrossOrigin(origins = "*")
public class PrestamoControlador {

    @Autowired
    private PrestamoServicio prestamoServicio;

    @PostMapping("/prestar")
    public ResponseEntity<?> prestarLibro(
            @RequestParam Long usuarioId,
            @RequestParam Long libroId
    ) {
        try {
            Prestamo prestamo = prestamoServicio.prestarLibro(usuarioId, libroId);
            return ResponseEntity.ok(prestamo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/solicitar-devolucion/{prestamoId}")
    public ResponseEntity<?> solicitarDevolucion(@PathVariable Long prestamoId) {
        try {
            Prestamo prestamo = prestamoServicio.solicitarDevolucion(prestamoId);
            return ResponseEntity.ok(prestamo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/devolver/{prestamoId}")
    public ResponseEntity<?> devolverLibro(@PathVariable Long prestamoId) {
        try {
            Prestamo prestamo = prestamoServicio.devolverLibro(prestamoId);
            return ResponseEntity.ok(prestamo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listarPrestamos() {
        return ResponseEntity.ok(prestamoServicio.listarPrestamos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPrestamoPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(prestamoServicio.buscarPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/estudiante/{usuarioId}")
    public ResponseEntity<?> listarPrestamosPorEstudiante(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(prestamoServicio.listarPrestamosPorEstudiante(usuarioId));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(prestamoServicio.listarPorEstado(estado));
    }
}