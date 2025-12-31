package com.mx.mr.job.web.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;

import com.mx.mr.job.web.Dto.CarritoItemDto;
import com.mx.mr.job.web.config.ThymeleafConfig;

@WebServlet("/carrito")
public class CarritoServlet extends HttpServlet {
    private TemplateEngine templateEngine;

    @Override
    public void init() {
        this.templateEngine = (TemplateEngine) getServletContext().getAttribute(ThymeleafConfig.TEMPLATE_ENGINE_KEY);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        List<CarritoItemDto> carrito = (List<CarritoItemDto>) session.getAttribute("carrito");
        
        if (carrito == null) {
            carrito = new ArrayList<>();
        }

        CarritoItemDto item = new CarritoItemDto();
        item.setNombre(request.getParameter("nombre"));
        item.setPrecio(Double.parseDouble(request.getParameter("precio")));
        item.setTipo(request.getParameter("tipo")); 
        item.setImagen(request.getParameter("imagen"));

        carrito.add(item);
        session.setAttribute("carrito", carrito);

        response.sendRedirect(request.getContextPath() + "/?status=success");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        List<CarritoItemDto> carrito = (List<CarritoItemDto>) session.getAttribute("carrito");

        if (carrito == null) {
            carrito = new ArrayList<>();
        }

        // --- OPCIÓN B: LÓGICA DE CÁLCULO EN JAVA ---
        double total = 0;
        boolean sugerirCadena = false;

        for (CarritoItemDto item : carrito) {
            total += item.getPrecio();
            // Si hay un dije, sugerimos cadena
            if ("dije".equals(item.getTipo())) {
                sugerirCadena = true;
            }
        }

        JavaxServletWebApplication application = JavaxServletWebApplication.buildApplication(getServletContext());
        IWebExchange exchange = application.buildExchange(request, response);
        WebContext ctx = new WebContext(exchange, request.getLocale());

        // Pasamos las variables calculadas
        ctx.setVariable("items", carrito);
        ctx.setVariable("totalCarrito", total); // <--- Variable clave
        ctx.setVariable("sugerirCadena", sugerirCadena);

        templateEngine.process("carrito", ctx, response.getWriter());
    }
}