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
import javax.servlet.http.HttpSession;

import com.mx.mr.job.web.Dto.UsuarioDto;
import com.mx.mr.job.web.Dto.CarritoItemDto;

@WebServlet("/finalizarCompra")
public class ProcesarCompraServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        
        // 1. Obtener datos de la sesión
        UsuarioDto usuario = (UsuarioDto) session.getAttribute("usuarioLogueado");
        List<CarritoItemDto> carrito = (List<CarritoItemDto>) session.getAttribute("carrito");

        if (usuario == null) {
            response.sendRedirect("login.html"); // Seguridad: debe estar logueado
            return;
        }

        double total = carrito.stream().mapToDouble(CarritoItemDto::getPrecio).sum();

        Connection conn = null;
        try {
            conn = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "USER", "PASS");
            conn.setAutoCommit(false); // Iniciar Transacción

            // 2. Insertar el Pedido Maestro
            String sqlPedido = "INSERT INTO PEDIDOS_FENIX (ID_PEDIDO, ID_USUARIO, TOTAL, METODO_PAGO) VALUES (SC_PEDIDO.NEXTVAL, ?, ?, 'CREDITO_FENIX')";
            
            // Queremos recuperar el ID generado para los detalles
            String generatedColumns[] = {"ID_PEDIDO"};
            PreparedStatement psPedido = conn.prepareStatement(sqlPedido, generatedColumns);
            psPedido.setInt(1, usuario.getIdUsuario());
            psPedido.setDouble(2, total);
            psPedido.executeUpdate();

            ResultSet rs = psPedido.getGeneratedKeys();
            long idPedidoGenerado = 0;
            if (rs.next()) { idPedidoGenerado = rs.getLong(1); }

            // 3. Insertar los detalles del Carrito
            String sqlDetalle = "INSERT INTO DETALLES_PEDIDO (ID_DETALLE, ID_PEDIDO, PRODUCTO_NOMBRE, PRECIO_UNITARIO, TIPO_ARTICULO) VALUES (SC_DETALLE_PEDIDO.NEXTVAL, ?, ?, ?, ?)";
            PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);

            for (CarritoItemDto item : carrito) {
                psDetalle.setLong(1, idPedidoGenerado);
                psDetalle.setString(2, item.getNombre());
                psDetalle.setDouble(3, item.getPrecio());
                psDetalle.setString(4, item.getTipo());
                psDetalle.addBatch(); // Optimización para muchos items
            }
            psDetalle.executeBatch();

            conn.commit(); // Guardar todo permanentemente en Oracle

            // 4. Limpiar carrito y guardar el folio para la confirmación
            session.setAttribute("carrito", new ArrayList<>());
            session.setAttribute("ultimoFolio", idPedidoGenerado);

            response.sendRedirect(request.getContextPath() + "/confirmacion-exitosa");

        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            response.sendRedirect("error.html");
        }
    }
}