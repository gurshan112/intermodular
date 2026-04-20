package com.inmobiliaria.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

import com.inmobiliaria.interceptor.AuthInterceptor;
import com.inmobiliaria.interceptor.RoleInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final RoleInterceptor roleInterceptor;

    public WebConfig(AuthInterceptor authInterceptor, RoleInterceptor roleInterceptor) {
        this.authInterceptor = authInterceptor;
        this.roleInterceptor = roleInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Rutas de admin: requieren sesión activa Y rol ADMIN
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/admin/**");
        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/api/admin/**");
    }
}
