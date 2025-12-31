package com.mx.mr.job.web.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/finalizarSolicitud")
public class FinalizarSolicitudServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 1. Obtener la foto en Base64
        String fotoBase64 = request.getParameter("fotoBase64");

        // 2. Aquí recuperarías los datos personales guardados en el paso anterior (vía Session)
        // Ejemplo simplificado del INSERT:
        String sql = "INSERT INTO SOLICITUDES_CREDITO (ID_SOLICITUD, ID_USUARIO, NOMBRES, FOTO_VERIFICACION) " +
                     "VALUES (SC_SOLICITUD.NEXTVAL, ?, ?, ?)";

        String url = null;
		String user = null;
		String pass = null;
		try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            int idUsuarioLogueado = 0;
			ps.setInt(1, idUsuarioLogueado);
            String nombresDelPasoAnterior = null;
			ps.setString(2, nombresDelPasoAnterior);
            ps.setString(3, fotoBase64); // Guardamos el texto de la imagen

            ps.executeUpdate();
            
            // Redirigir a una página de "Éxito"
            response.sendRedirect("exito.html");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("error.html");
        }
    }
}
