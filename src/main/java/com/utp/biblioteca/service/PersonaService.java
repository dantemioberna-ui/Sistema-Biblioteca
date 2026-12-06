package com.utp.biblioteca.service;

import com.utp.biblioteca.model.Sancionable;
import org.springframework.transaction.annotation.Transactional;
import com.utp.biblioteca.exception.CredencialesInvalidasException;
import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.model.Persona;
import com.utp.biblioteca.model.Prestatario;
import com.utp.biblioteca.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonaService {

    private final PersonaRepository personaRepository;

    public List<Persona> listarTodos() {
        return personaRepository.findAll();
    }

    public Persona buscarPorId(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("No existe la persona con id " + id));
    }

    /** Autenticación por username + password. */
    public OperacionResultado<Persona> autenticar(String username, String password) {
        Persona persona = personaRepository.findByUsername(username)
                .filter(p -> p.getPassword() != null && p.getPassword().equals(password))
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));

        return OperacionResultado.ok(persona, "Bienvenido, " + persona.getNombre());
    }

    /** Personas habilitadas para préstamo (polimorfismo con Prestatario). */
    public List<Prestatario> listarPrestatarios() {
        return personaRepository.findAll().stream()
                .filter(Persona::estaHabilitadaParaPrestamo)
                .map(Persona::comoPrestatario)
                .collect(Collectors.toList());
    }

    /** Agrupa las personas por el tipo concreto (Estudiante, Docente, Bibliotecario). */
    public Map<String, Long> contarPorTipo() {
        return personaRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getClass().getSimpleName(),
                        Collectors.counting()));
    }

    public List<Persona> buscarPorApellido(String apellido) {
        if (apellido == null || apellido.isBlank()) {
            return personaRepository.findAll();
        }
        return personaRepository.findByApellidoContainingIgnoreCase(apellido);
    }

        public OperacionResultado<Persona> guardar(Persona persona) {
        if (persona.getId() == null && personaRepository.existsByUsername(persona.getUsername())) {
            throw new ReglaNegocioException("Ya existe un usuario con el username '" + persona.getUsername() + "'");
        }
        Persona guardada = personaRepository.save(persona);
        return OperacionResultado.ok(guardada, "Usuario '" + guardada.getUsername() + "' registrado correctamente");
    }

    @Transactional
    public OperacionResultado<Persona> aplicarSancion(Long personaId, java.math.BigDecimal monto, String motivo) {
        Persona persona = buscarPorId(personaId);
        if (persona instanceof Sancionable sancionable) {
            sancionable.aplicarSancion(monto, motivo);
            personaRepository.save(persona);
            return OperacionResultado.ok(persona, "Sanción aplicada a " + persona.getNombre());
        }
        throw new ReglaNegocioException("La persona seleccionada no puede ser sancionada");
    }

    @Transactional
    public OperacionResultado<Persona> levantarSancion(Long personaId) {
        Persona persona = buscarPorId(personaId);
        if (persona instanceof Sancionable sancionable) {
            sancionable.levantarSancion();
            personaRepository.save(persona);
            return OperacionResultado.ok(persona, "Sanción levantada a " + persona.getNombre());
        }
        throw new ReglaNegocioException("La persona seleccionada no puede ser sancionada");
    }
    
        @Transactional
    public OperacionResultado<Persona> cambiarPassword(Long personaId, String passwordActual, String nuevaPassword, String confirmarPassword) {
        Persona persona = buscarPorId(personaId);
        if (persona.getPassword() == null || !persona.getPassword().equals(passwordActual)) {
            throw new ReglaNegocioException("La contraseña actual ingresada es incorrecta.");
        }
        if (nuevaPassword == null || nuevaPassword.trim().length() < 4) {
            throw new ReglaNegocioException("La nueva contraseña debe tener al menos 4 caracteres.");
        }
        if (!nuevaPassword.equals(confirmarPassword)) {
            throw new ReglaNegocioException("La nueva contraseña y su confirmación no coinciden.");
        }
        persona.setPassword(nuevaPassword.trim());
        personaRepository.save(persona);
        return OperacionResultado.ok(persona, "Contraseña actualizada correctamente.");
    }

    @Transactional
    public OperacionResultado<Persona> restablecerPassword(String username, String documento, String nuevaPassword) {
        Persona persona = personaRepository.findByUsername(username)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró ningún usuario con el código '" + username + "'."));

        if (persona.getDocumento() == null || !persona.getDocumento().equalsIgnoreCase(documento.trim())) {
            throw new ReglaNegocioException("El número de DNI / documento no coincide con el titular de la cuenta.");
        }
        if (nuevaPassword == null || nuevaPassword.trim().length() < 4) {
            throw new ReglaNegocioException("La nueva contraseña debe tener al menos 4 caracteres.");
        }
        persona.setPassword(nuevaPassword.trim());
        personaRepository.save(persona);
        return OperacionResultado.ok(persona, "Contraseña restablecida con éxito. Ya puedes iniciar sesión.");
    }

}