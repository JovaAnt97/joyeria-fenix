package com.mx.mr.job.web.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.mx.mr.job.web.Dto.UsuarioDto;
import com.mx.mr.job.web.Dto.PedidoDto;

@WebServlet("/mis-pedidos")
public class MisPedidosServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuarioLogueado");

        if (usuario == null) {
            response.sendRedirect("login.html");
            return;
        }

        List<PedidoDto> listaPedidos = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "USER", "PASS")) {
            // Buscamos los pedidos del usuario, del más reciente al más antiguo
            String sql = "SELECT ID_PEDIDO, TO_CHAR(FECHA_PEDIDO, 'DD/MM/YYYY HH24:MI') as FECHA, TOTAL, ESTADO, METODO_PAGO " +
                         "FROM PEDIDOS_FENIX WHERE ID_USUARIO = ? ORDER BY FECHA_PEDIDO DESC";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, usuario.getIdUsuario());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                listaPedidos.add(new PedidoDto(
                    rs.getInt("ID_PEDIDO"),
                    rs.getString("FECHA"),
                    rs.getDouble("TOTAL"),
                    rs.getString("ESTADO"),
                    rs.getString("METODO_PAGO")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("pedidos", listaPedidos);
        request.getRequestDispatcher("mis-pedidos.html").forward(request, response);
    }
}