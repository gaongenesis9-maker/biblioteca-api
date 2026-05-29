package com.example.examen.Controlador;

import com.example.examen.Objeto.Libro;
import com.example.examen.Servicio.LibroServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/libros")
@CrossOrigin(origins = "*")
public class LibroControlador {

    @Autowired
    private LibroServicio libroServicio;

    @PostMapping
    public ResponseEntity<?> guardarLibro(@RequestBody Libro libro) {
        try {
            Libro nuevoLibro = libroServicio.guardarLibro(libro);
            return ResponseEntity.ok(nuevoLibro);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listarLibros() {
        return ResponseEntity.ok(libroServicio.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarLibroPorId(@PathVariable Long id) {
        return libroServicio.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarLibro(@PathVariable Long id, @RequestBody Libro libro) {
        try {
            Libro libroActualizado = libroServicio.actualizarLibro(id, libro);
            return ResponseEntity.ok(libroActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarLibro(@PathVariable Long id) {
        try {
            libroServicio.eliminarLibro(id);
            return ResponseEntity.ok(Map.of("mensaje", "Libro eliminado correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/buscar")
    public ResponseEntity<?> buscarLibros(@RequestParam String texto) {
        return ResponseEntity.ok(libroServicio.buscarLibros(texto));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(libroServicio.listarPorEstado(estado));
    }
}