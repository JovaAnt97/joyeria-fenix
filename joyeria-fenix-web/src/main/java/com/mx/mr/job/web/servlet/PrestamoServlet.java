package com.mx.mr.job.web.servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;

import com.mx.mr.job.web.config.ThymeleafConfig;

@WebServlet("/prestamos")
public class PrestamoServlet extends HttpServlet {

    private TemplateEngine templateEngine;

    @Override
    public void init() {
        // Esto es vital para que Thymeleaf funcione en este Servlet
        this.templateEngine = (TemplateEngine) getServletContext().getAttribute(ThymeleafConfig.TEMPLATE_ENGINE_KEY);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");

        // Creamos el contexto de Thymeleaf
        JavaxServletWebApplication application = JavaxServletWebApplication.buildApplication(getServletContext());
        IWebExchange exchange = application.buildExchange(request, response);
        WebContext ctx = new WebContext(exchange, request.getLocale());

        String paso = request.getParameter("paso");

        if (paso == null) {
            // PROCESAR LA VISTA DE INTRODUCCIÓN
            templateEngine.process("prestamo-intro", ctx, response.getWriter());
        } else if (paso.equals("registro")) {
            templateEngine.process("registro", ctx, response.getWriter());
        } else if (paso.equals("solicitud")) {
            templateEngine.process("solicitud-credito", ctx, response.getWriter());
        }
    }
}