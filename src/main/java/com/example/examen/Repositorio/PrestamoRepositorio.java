package com.example.examen.Repositorio;

import com.example.examen.Objeto.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestamoRepositorio extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, String estado);

    List<Prestamo> findByEstado(String estado);
}