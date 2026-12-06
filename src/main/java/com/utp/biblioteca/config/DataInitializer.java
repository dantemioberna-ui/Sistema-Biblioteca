package com.utp.biblioteca.config;

import com.utp.biblioteca.model.Bibliotecario;
import com.utp.biblioteca.model.Categoria;
import com.utp.biblioteca.model.Docente;
import com.utp.biblioteca.model.Estudiante;
import com.utp.biblioteca.model.Libro;
import com.utp.biblioteca.repository.CategoriaRepository;
import com.utp.biblioteca.repository.LibroRepository;
import com.utp.biblioteca.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Carga datos de ejemplo al iniciar la aplicación, solo si la base de datos está vacía.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PersonaRepository personaRepository;
    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;

    @Override
    public void run(String... args) {

        // Solo cargar si la BD está vacía
        if (personaRepository.count() > 0 || libroRepository.count() > 0) {
            return;
        }

        // ============================
        // Categorías
        // ============================
        Categoria ciencias = crearCategoria("Ciencias", "Física, química, biología y afines");
        Categoria literatura = crearCategoria("Literatura", "Novela, cuento, poesía y ensayo");
        Categoria tecnologia = crearCategoria("Tecnología", "Informática, ingeniería y software");
        Categoria matematicas = crearCategoria("Matemáticas", "Álgebra, cálculo, estadística");

        categoriaRepository.save(ciencias);
        categoriaRepository.save(literatura);
        categoriaRepository.save(tecnologia);
        categoriaRepository.save(matematicas);

        // ============================
        // Libros (8)
        // ============================
        libroRepository.save(crearLibro("978-607-32-2248-8", "Física Universitaria",
                "Sears Zemansky", "Pearson", 2018, 5, new BigDecimal("180.00"), ciencias));

        libroRepository.save(crearLibro("978-84-282-1538-9", "Biología Molecular de la Célula",
                "Bruce Alberts", "Omega", 2016, 4, new BigDecimal("240.00"), ciencias));

        libroRepository.save(crearLibro("978-84-376-0494-7", "Cien Años de Soledad",
                "Gabriel García Márquez", "Sudamericana", 1967, 6, new BigDecimal("95.00"), literatura));

        libroRepository.save(crearLibro("978-84-663-2190-4", "La Ciudad y los Perros",
                "Mario Vargas Llosa", "Alfaguara", 1963, 5, new BigDecimal("89.00"), literatura));

        libroRepository.save(crearLibro("978-0-13-235088-4", "Clean Code",
                "Robert C. Martin", "Prentice Hall", 2008, 7, new BigDecimal("160.00"), tecnologia));

        libroRepository.save(crearLibro("978-1-61729-254-5", "Spring Boot in Action",
                "Craig Walls", "Manning", 2015, 6, new BigDecimal("150.00"), tecnologia));

        libroRepository.save(crearLibro("978-607-522-231-4", "Cálculo de una Variable",
                "James Stewart", "Cengage", 2018, 5, new BigDecimal("210.00"), matematicas));

        libroRepository.save(crearLibro("978-970-10-3291-4", "Álgebra Lineal",
                "Stanley Grossman", "McGraw-Hill", 2012, 4, new BigDecimal("130.00"), matematicas));

        // ============================
        // Personas
        // ============================
        Bibliotecario adm = new Bibliotecario();
        adm.setNombre("Administrador");
        adm.setApellido("Sistema");
        adm.setDocumento("70000001");
        adm.setEmail("admin@biblioteca.utp.pe");
        adm.setTelefono("999111222");
        adm.setUsername("ADM001");
        adm.setPassword("1234");
        adm.setCodigoEmpleado("ADM001");
        adm.setTurno("Mañana");
        personaRepository.save(adm);

        Docente docente = new Docente();
        docente.setNombre("María");
        docente.setApellido("López");
        docente.setDocumento("70000002");
        docente.setEmail("maria.lopez@utp.pe");
        docente.setTelefono("999333444");
        docente.setUsername("DOC001");
        docente.setPassword("1234");
        docente.setEspecialidad("Ingeniería de Software");
        docente.setDepartamento("Sistemas");
        personaRepository.save(docente);

        Estudiante estudiante = new Estudiante();
        estudiante.setNombre("Juan");
        estudiante.setApellido("Pérez");
        estudiante.setDocumento("70000003");
        estudiante.setEmail("juan.perez@utp.pe");
        estudiante.setTelefono("999555666");
        estudiante.setUsername("U25221077");
        estudiante.setPassword("1234");
        estudiante.setCarrera("Ingeniería de Sistemas");
        estudiante.setCiclo(5);
        estudiante.setCodigoEstudiante("U25221077");
        personaRepository.save(estudiante);
    }

    private Categoria crearCategoria(String nombre, String descripcion) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        return categoria;
    }

    private Libro crearLibro(String isbn, String titulo, String autor, String editorial,
                             int anio, int stock, BigDecimal precio, Categoria categoria) {
        Libro libro = new Libro();
        libro.setIsbn(isbn);
        libro.setTitulo(titulo);
        libro.setAutor(autor);
        libro.setEditorial(editorial);
        libro.setAnioPublicacion(anio);
        libro.setStock(stock);
        libro.setStockDisponible(stock);
        libro.setPrecio(precio);
        libro.setCategoria(categoria);
        return libro;
    }
}