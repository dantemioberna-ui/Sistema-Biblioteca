package com.utp.biblioteca.service;

import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.model.Categoria;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("No existe la categoría con id " + id));
    }

    public Categoria buscarPorNombre(String nombre) {
        return categoriaRepository.findByNombreIgnoreCase(nombre)
                .orElseThrow(() -> new ReglaNegocioException("No existe la categoría '" + nombre + "'"));
    }

    public OperacionResultado<Categoria> guardar(Categoria categoria) {
        if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
            throw new ReglaNegocioException("Ya existe la categoría '" + categoria.getNombre() + "'");
        }
        Categoria guardada = categoriaRepository.save(categoria);
        return OperacionResultado.ok(guardada, "Categoría '" + guardada.getNombre() + "' registrada");
    }
}