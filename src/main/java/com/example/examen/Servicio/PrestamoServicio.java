package com.example.examen.Servicio;

import com.example.examen.Objeto.Libro;
import com.example.examen.Objeto.Prestamo;
import com.example.examen.Objeto.Usuario;
import com.example.examen.Repositorio.LibroRepositorio;
import com.example.examen.Repositorio.PrestamoRepositorio;
import com.example.examen.Repositorio.UsuarioRepositorio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoServicio {

    @Autowired
    private PrestamoRepositorio prestamoRepositorio;

    @Autowired
    private LibroRepositorio libroRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public Prestamo prestarLibro(Long usuarioId, Long libroId) {

        Usuario usuario = usuarioRepositorio.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("El usuario no existe"));

        Libro libro = libroRepositorio.findById(libroId)
                .orElseThrow(() -> new RuntimeException("El libro no existe"));

        if (!"ESTUDIANTE".equalsIgnoreCase(usuario.getRol())) {
            throw new RuntimeException("Solo los estudiantes pueden solicitar préstamos");
        }

        if (!"DISPONIBLE".equalsIgnoreCase(libro.getEstado())) {
            throw new RuntimeException("El libro no está disponible para préstamo");
        }

        boolean yaTienePrestamo = prestamoRepositorio.existsByUsuarioIdAndLibroIdAndEstado(
                usuarioId,
                libroId,
                "ACTIVO"
        );

        if (yaTienePrestamo) {
            throw new RuntimeException("El estudiante ya tiene este libro en préstamo activo");
        }

        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setFechaDevolucion(LocalDate.now().plusDays(7));
        prestamo.setEstado("ACTIVO");

        libro.setEstado("PRESTADO");
        libroRepositorio.save(libro);

        return prestamoRepositorio.save(prestamo);
    }

    public Prestamo solicitarDevolucion(Long prestamoId) {

        Prestamo prestamo = prestamoRepositorio.findById(prestamoId)
                .orElseThrow(() -> new RuntimeException("El préstamo no existe"));

        if (!"ACTIVO".equalsIgnoreCase(prestamo.getEstado())) {
            throw new RuntimeException("Solo se puede solicitar devolución de préstamos activos");
        }

        prestamo.setEstado("SOLICITUD_DEVOLUCION");

        return prestamoRepositorio.save(prestamo);
    }

    public Prestamo devolverLibro(Long prestamoId) {

        Prestamo prestamo = prestamoRepositorio.findById(prestamoId)
                .orElseThrow(() -> new RuntimeException("El préstamo no existe"));

        if ("DEVUELTO".equalsIgnoreCase(prestamo.getEstado())) {
            throw new RuntimeException("Este préstamo ya fue devuelto");
        }

        prestamo.setEstado("DEVUELTO");

        Libro libro = prestamo.getLibro();
        libro.setEstado("DISPONIBLE");
        libroRepositorio.save(libro);

        return prestamoRepositorio.save(prestamo);
    }

    public List<Prestamo> listarPrestamos() {
        return prestamoRepositorio.findAll();
    }

    public List<Prestamo> listarPrestamosPorEstudiante(Long usuarioId) {
        return prestamoRepositorio.findByUsuarioId(usuarioId);
    }

    public List<Prestamo> listarPorEstado(String estado) {
        return prestamoRepositorio.findByEstado(estado.toUpperCase());
    }

    public Prestamo buscarPorId(Long id) {
        return prestamoRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("El préstamo no existe"));
    }
}