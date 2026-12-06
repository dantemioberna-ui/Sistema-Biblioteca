package com.utp.biblioteca.service;

import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.model.Promocion;
import com.utp.biblioteca.repository.PromocionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PromocionService {

    private final PromocionRepository promocionRepository;

    public List<Promocion> listarTodas() {
        return promocionRepository.findAll();
    }

    public List<Promocion> listarVigentes() {
        LocalDate hoy = LocalDate.now();
        return promocionRepository.findByActivaTrue().stream()
                .filter(p -> (p.getFechaInicio() == null || !hoy.isBefore(p.getFechaInicio()))
                          && (p.getFechaFin() == null || !hoy.isAfter(p.getFechaFin())))
                .collect(Collectors.toList());
    }

    public OperacionResultado<Promocion> guardar(Promocion promocion) {
        if (promocion.getNombre() == null || promocion.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre de la promoción es obligatorio");
        }
        Promocion guardada = promocionRepository.save(promocion);
        return OperacionResultado.ok(guardada, "Promoción '" + guardada.getNombre() + "' registrada");
    }
}