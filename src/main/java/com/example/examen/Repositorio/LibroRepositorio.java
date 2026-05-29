package com.example.examen.Repositorio;

import com.example.examen.Objeto.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepositorio extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);

    List<Libro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCaseOrCategoriaContainingIgnoreCase(
            String titulo,
            String autor,
            String categoria
    );

    List<Libro> findByEstado(String estado);
}