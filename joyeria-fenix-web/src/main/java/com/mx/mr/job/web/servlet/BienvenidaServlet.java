package com.mx.mr.job.web.servlet;

import com.mx.mr.job.web.Dto.CarritoItemDto;
import com.mx.mr.job.web.Dto.ProductoDto;
import com.mx.mr.job.web.RepositoryImpl.ProductoRepositoryImpl;
import com.mx.mr.job.web.config.ThymeleafConfig;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/")
public class BienvenidaServlet extends HttpServlet {

    private TemplateEngine templateEngine;
    private ProductoRepositoryImpl productoRepositoryImpl; // Instanciamos el DAO

    @Override
    public void init() {
        this.templateEngine = (TemplateEngine) getServletContext().getAttribute(ThymeleafConfig.TEMPLATE_ENGINE_KEY);
        this.productoRepositoryImpl = new ProductoRepositoryImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");

        // 1. Capturar parámetros (Filtros laterales + Buscador superior)
        String categoria = request.getParameter("cat");
        String precioStr = request.getParameter("precioMax");
        String textoBuscar = request.getParameter("txtBuscar"); // <-- Nuevo parámetro
        
        Double precioMax = (precioStr != null && !precioStr.isEmpty()) ? Double.parseDouble(precioStr) : null;
		// 2. Usar tu repositorio ProductoRepositoryImpl
        // (Asumo que lo tienes instanciado como 'productoRepo')
        List<ProductoDto> lista = productoRepositoryImpl.listarConFiltros(categoria, precioMax, textoBuscar);

        // 3. Thymeleaf
        JavaxServletWebApplication application = JavaxServletWebApplication.buildApplication(getServletContext());
        IWebExchange exchange = application.buildExchange(request, response);
        WebContext ctx = new WebContext(exchange, request.getLocale());
        
        ctx.setVariable("productos", lista);
        templateEngine.process("bienvenida", ctx, response.getWriter());
        
        // OBTENER EL CONTEO DEL CARRITO
        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
		List<CarritoItemDto> carrito = (List<CarritoItemDto>) session.getAttribute("carrito");
        int conteo = (carrito != null) ? carrito.size() : 0;

        // PASAR EL CONTEO A THYMELEAF
        //WebContext ctx = new WebContext(exchange, request.getLocale());
        Object listaProductos = null;
		ctx.setVariable("productos", listaProductos);
        ctx.setVariable("carritoCount", conteo); // <--- Esta es la clave

        templateEngine.process("bienvenida", ctx, response.getWriter());
       
    }
    
}