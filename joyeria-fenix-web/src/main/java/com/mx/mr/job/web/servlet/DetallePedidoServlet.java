package com.mx.mr.job.web.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/detalle-pedido")
public class DetallePedidoServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int idPedido = Integer.parseInt(request.getParameter("id"));
        List<String> detalles = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "USER", "PASS")) {
            String sql = "SELECT PRODUCTO_NOMBRE, PRECIO_UNITARIO FROM DETALLES_PEDIDO WHERE ID_PEDIDO = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idPedido);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                detalles.add(rs.getString("PRODUCTO_NOMBRE") + " ($" + rs.getDouble("PRECIO_UNITARIO") + ")");
            }
        } catch (Exception e) { e.printStackTrace(); }

        // Convertir a JSON simple (puedes usar Gson si lo tienes, sino así manualmente)
        response.setContentType("application/json");
        response.getWriter().write("[\"" + String.join("\",\"", detalles) + "\"]");
    }
}