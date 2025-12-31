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

import com.mx.mr.job.web.Dto.ProductoDto;
import com.mx.mr.job.web.RepositoryImpl.ProductoRepositoryImpl;
import com.mx.mr.job.web.config.ThymeleafConfig;

@WebServlet("/detalle")
public class DetalleServlet extends HttpServlet {

    private TemplateEngine templateEngine;
    private ProductoRepositoryImpl productoRepo;

    @Override
    public void init() {
        this.templateEngine = (TemplateEngine) getServletContext().getAttribute(ThymeleafConfig.TEMPLATE_ENGINE_KEY);
        this.productoRepo = new ProductoRepositoryImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");

        // 1. Obtener el ID que viene en la URL (ej: /detalle?id=5)
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        int id = Integer.parseInt(idStr);

        // 2. Buscar el producto en Oracle
        ProductoDto producto = productoRepo.buscarPorId(id);

        // 3. Pasar a Thymeleaf
        JavaxServletWebApplication application = JavaxServletWebApplication.buildApplication(getServletContext());
        IWebExchange exchange = application.buildExchange(request, response);
        WebContext ctx = new WebContext(exchange, request.getLocale());
        
        ctx.setVariable("p", producto); // Lo pasamos como "p" para que sea corto
        
        templateEngine.process("detalle", ctx, response.getWriter());
    }
}