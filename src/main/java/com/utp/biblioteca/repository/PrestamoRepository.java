package com.utp.biblioteca.repository;

import com.utp.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByEstado(Prestamo.EstadoPrestamo estado);

    List<Prestamo> findByEstadoIn(Collection<Prestamo.EstadoPrestamo> estados);

    List<Prestamo> findByPrestatarioId(Long personaId);

    List<Prestamo> findByLibroId(Long libroId);

    long countByEstadoIn(Collection<Prestamo.EstadoPrestamo> estados);

    long countByPrestatarioIdAndEstadoIn(Long personaId, Collection<Prestamo.EstadoPrestamo> estados);
}