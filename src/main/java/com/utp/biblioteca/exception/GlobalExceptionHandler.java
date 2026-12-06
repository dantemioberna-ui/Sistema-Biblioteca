package com.utp.biblioteca.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejador global de excepciones para las vistas Thymeleaf.
 * Traduce las excepciones en mensajes claros y una vista de error.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /** Credenciales inválidas -> vuelve a la pantalla de login con el mensaje. */
    @ExceptionHandler(CredencialesInvalidasException.class)
    public String manejarCredenciales(CredencialesInvalidasException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("tipo", "credenciales");
        return "login";
    }

    /**
     * Reglas de negocio (incluye LibroNoDisponibleException y UsuarioSancionadoException
     * por ser subclases) -> vista de error de negocio.
     */
    @ExceptionHandler(ReglaNegocioException.class)
    public String manejarReglasDeNegocio(ReglaNegocioException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("tipo", "negocio");
        return "error/negocio";
    }

    /** Cualquier otra excepción no controlada. */
    @ExceptionHandler(Exception.class)
    public String manejarGeneral(Exception ex, Model model, HttpServletRequest request) {
        model.addAttribute("error", "Ocurrió un error inesperado: " + ex.getMessage());
        model.addAttribute("tipo", "general");
        model.addAttribute("ruta", request.getRequestURI());
        return "error/general";
    }
}