package com.utp.biblioteca.repository;

import com.utp.biblioteca.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByUsername(String username);

    Optional<Persona> findByDocumento(String documento);

    boolean existsByUsername(String username);

    List<Persona> findByApellidoContainingIgnoreCase(String apellido);
}