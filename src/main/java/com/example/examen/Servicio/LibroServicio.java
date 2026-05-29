package com.example.examen.Servicio;

import com.example.examen.Objeto.Libro;
import com.example.examen.Repositorio.LibroRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroServicio {

    @Autowired
    private LibroRepositorio libroRepositorio;

    public Libro guardarLibro(Libro libro) {

        if (libro.getTitulo() == null || libro.getTitulo().trim().isEmpty()) {
            throw new RuntimeException("El título del libro es obligatorio");
        }

        if (libro.getAutor() == null || libro.getAutor().trim().isEmpty()) {
            throw new RuntimeException("El autor del libro es obligatorio");
        }

        if (libro.getCategoria() == null || libro.getCategoria().trim().isEmpty()) {
            throw new RuntimeException("La categoría del libro es obligatoria");
        }

        if (libro.getIsbn() == null || libro.getIsbn().trim().isEmpty()) {
            throw new RuntimeException("El ISBN del libro es obligatorio");
        }

        if (libroRepositorio.existsByIsbn(libro.getIsbn())) {
            throw new RuntimeException("Ya existe un libro registrado con ese ISBN");
        }

        if (libro.getAnioPublicacion() == null || libro.getAnioPublicacion() < 1000) {
            throw new RuntimeException("El año de publicación no es válido");
        }

        libro.setEstado("DISPONIBLE");

        return libroRepositorio.save(libro);
    }

    public List<Libro> listarLibros() {
        return libroRepositorio.findAll();
    }

    public Optional<Libro> buscarPorId(Long id) {
        return libroRepositorio.findById(id);
    }

    public Libro actualizarLibro(Long id, Libro libroActualizado) {

        Libro libroExistente = libroRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("El libro no existe"));

        if (libroActualizado.getTitulo() == null || libroActualizado.getTitulo().trim().isEmpty()) {
            throw new RuntimeException("El título del libro es obligatorio");
        }

        if (libroActualizado.getAutor() == null || libroActualizado.getAutor().trim().isEmpty()) {
            throw new RuntimeException("El autor del libro es obligatorio");
        }

        if (libroActualizado.getCategoria() == null || libroActualizado.getCategoria().trim().isEmpty()) {
            throw new RuntimeException("La categoría del libro es obligatoria");
        }

        if (libroActualizado.getIsbn() == null || libroActualizado.getIsbn().trim().isEmpty()) {
            throw new RuntimeException("El ISBN del libro es obligatorio");
        }

        if (libroActualizado.getAnioPublicacion() == null || libroActualizado.getAnioPublicacion() < 1000) {
            throw new RuntimeException("El año de publicación no es válido");
        }

        libroExistente.setTitulo(libroActualizado.getTitulo());
        libroExistente.setAutor(libroActualizado.getAutor());
        libroExistente.setCategoria(libroActualizado.getCategoria());
        libroExistente.setIsbn(libroActualizado.getIsbn());
        libroExistente.setAnioPublicacion(libroActualizado.getAnioPublicacion());

        if (libroActualizado.getEstado() != null && !libroActualizado.getEstado().trim().isEmpty()) {
            libroExistente.setEstado(libroActualizado.getEstado());
        }

        return libroRepositorio.save(libroExistente);
    }

    public void eliminarLibro(Long id) {

        Libro libro = libroRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("El libro no existe"));

        if ("PRESTADO".equalsIgnoreCase(libro.getEstado())) {
            throw new RuntimeException("No se puede eliminar un libro que está prestado");
        }

        libroRepositorio.deleteById(id);
    }

    public List<Libro> buscarLibros(String texto) {
        return libroRepositorio.findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCaseOrCategoriaContainingIgnoreCase(
                texto,
                texto,
                texto
        );
    }

    public List<Libro> listarPorEstado(String estado) {
        return libroRepositorio.findByEstado(estado.toUpperCase());
    }
}