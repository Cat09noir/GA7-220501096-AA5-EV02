package com.mascotaspino.web;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mascotaspino.servicio.AutenticacionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** API REST: POST /api/auth/registro y POST /api/auth/login. */
@WebServlet(urlPatterns = {"/api/auth/registro", "/api/auth/login"})
public class AutenticacionApiServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AutenticacionApiServlet.class.getName());
    private final AutenticacionService servicio = new AutenticacionService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        try {
            // Se reciben las propiedades usuario y contraseña en el cuerpo JSON.
            JsonObject datos = gson.fromJson(request.getReader(), JsonObject.class);
            if (datos == null || !datos.has("usuario") || !datos.has("contrasena")) {
                responder(response, 400, "Debe enviar usuario y contraseña."); return;
            }
            String usuario = datos.get("usuario").getAsString();
            String clave = datos.get("contrasena").getAsString();
            if (request.getServletPath().endsWith("/registro")) {
                servicio.registrar(usuario, clave);
                responder(response, 201, "Registro satisfactorio.");
            } else if (servicio.autenticar(usuario, clave)) {
                responder(response, 200, "Autenticación satisfactoria");
            } else {
                responder(response, 401, "Error en la autenticación");
            }
        } catch (IllegalArgumentException | JsonSyntaxException ex) {
            responder(response, 400, ex.getMessage() == null ? "Datos inválidos." : ex.getMessage());
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Error SQL en el servicio de autenticación.", ex);
            responder(response, 500, "Error al acceder a la base de datos.");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error inesperado en el servicio de autenticación.", ex);
            responder(response, 500, "No fue posible procesar la solicitud.");
        }
    }

    // Devuelve siempre una respuesta JSON con el mensaje y el código HTTP correspondiente.
    private void responder(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.getWriter().write(gson.toJson(Map.of("mensaje", mensaje)));
    }
}
