package com.mx.mr.job.web.RepositoryImpl;

import com.mx.mr.job.web.Dto.ProductoDto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepositoryImpl {
    // Datos de conexión (Ajusta según tu DBeaver)
    private static String url = "jdbc:oracle:thin:@localhost:1521:xe"; // o :orcl
    private static String user = "jfenix"; 
    private static String pass = "12345";

    public static List<ProductoDto> listarTodos() {
        List<ProductoDto> lista = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTOS";

        try {
            // Cargar Driver (Importante para WebSphere)
            Class.forName("oracle.jdbc.driver.OracleDriver");
            
            try (Connection conn = DriverManager.getConnection(url, user, pass);
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    ProductoDto p = new ProductoDto();
                    p.setId(rs.getInt("ID_PRODUCTO"));
                    p.setNombre(rs.getString("NOMBRE"));
                    p.setDescripcion(rs.getString("DESCRIPCION"));
                    p.setPrecio(rs.getBigDecimal("PRECIO"));
                    p.setImagenUrl(rs.getString("IMAGEN_URL"));
                    p.setCategoria(rs.getString("CATEGORIA"));
                    lista.add(p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public List<ProductoDto> listarConFiltros(String categoria, Double precioMax, String busqueda) {
        List<ProductoDto> lista = new ArrayList<>();
        
        // SQL Dinámico con LIKE para el nombre
        // Usamos UPPER para que no importe si escriben en mayúsculas o minúsculas
        StringBuilder sql = new StringBuilder("SELECT * FROM PRODUCTOS WHERE 1=1");
        
        if (categoria != null && !categoria.isEmpty()) { sql.append(" AND CATEGORIA = ?"); }
        if (precioMax != null) { sql.append(" AND PRECIO <= ?"); }
        if (busqueda != null && !busqueda.isEmpty()) { sql.append(" AND UPPER(NOMBRE) LIKE UPPER(?)"); }

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(url, user, pass);
                 PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                
                int index = 1;
                if (categoria != null && !categoria.isEmpty()) { ps.setString(index++, categoria); }
                if (precioMax != null) { ps.setDouble(index++, precioMax); }
                if (busqueda != null && !busqueda.isEmpty()) { 
                    // El símbolo % es para que busque la palabra en cualquier parte del nombre
                    ps.setString(index++, "%" + busqueda + "%"); 
                }

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    ProductoDto p = new ProductoDto(
                        rs.getInt("ID_PRODUCTO"),
                        rs.getString("NOMBRE"),
                        rs.getString("DESCRIPCION"),
                        rs.getBigDecimal("PRECIO"),
                        rs.getString("IMAGEN_URL"),
                        rs.getString("CATEGORIA")
                    );
                    lista.add(p);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return lista;
    }
    
    public ProductoDto buscarPorId(int id) {
        ProductoDto p = null;
        String sql = "SELECT * FROM PRODUCTOS WHERE ID_PRODUCTO = ?";

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(url, user, pass);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    p = new ProductoDto();
                    p.setId(rs.getInt("ID_PRODUCTO"));
                    p.setNombre(rs.getString("NOMBRE"));
                    p.setDescripcion(rs.getString("DESCRIPCION"));
                    p.setPrecio(rs.getBigDecimal("PRECIO"));
                    p.setImagenUrl(rs.getString("IMAGEN_URL"));
                    p.setCategoria(rs.getString("CATEGORIA"));
                    // Si agregaste la columna STOCK en Oracle:
                    // p.setStock(rs.getInt("STOCK")); 
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return p;
    }
}