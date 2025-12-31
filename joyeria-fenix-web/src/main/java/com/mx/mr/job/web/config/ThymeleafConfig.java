package com.mx.mr.job.web.config;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class ThymeleafConfig implements ServletContextListener {

    public static final String TEMPLATE_ENGINE_KEY = "TemplateEngine";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        
        // Usamos ClassLoaderTemplateResolver que es más estable en entornos EAR/WAR
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        
        // IMPORTANTE: Ahora las plantillas deben estar en src/main/resources/templates/
        templateResolver.setPrefix("templates/"); 
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setCacheable(false); // Cambiar a true en producción

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);

        context.setAttribute(TEMPLATE_ENGINE_KEY, templateEngine);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) { }
}