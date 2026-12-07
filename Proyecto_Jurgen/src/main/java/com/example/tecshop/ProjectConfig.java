package com.example.tecshop;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import com.example.tecshop.service.RutaService;
import org.springframework.context.annotation.Lazy;

@Configuration
public class ProjectConfig implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        var slr = new SessionLocaleResolver();
        slr.setDefaultLocale(Locale.getDefault());
        slr.setLocaleAttributeName("session.current.locale");
        slr.setTimeZoneAttributeName("session.current.timezone");
        return slr;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        var lci = new LocaleChangeInterceptor();
        lci.setParamName("lang");
        return lci;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(localeChangeInterceptor());
    }

    @Bean("messageSource")
    public MessageSource messageSource() {
        var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/login").setViewName("login");
    }

   @Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http, @Lazy RutaService rutaService) throws Exception {

    var rutas = rutaService.getRutas();

    http.authorizeHttpRequests(request -> {
        request.requestMatchers("/consultas/**", "/img/**").permitAll();

        request.requestMatchers("/categoria/listado", "/producto/listado")
                .hasAnyRole("ADMIN", "VENDEDOR");

        for (var ruta : rutas) {
            if (ruta.isRequiereRol()) {
                request.requestMatchers(ruta.getRuta())
                        .hasRole(ruta.getRol().getRol());
            } else {
                request.requestMatchers(ruta.getRuta()).permitAll();
            }
        }

        request.requestMatchers("/categoria/**", "/producto/**").hasRole("ADMIN");
        request.anyRequest().authenticated();
    }).formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .defaultSuccessUrl("/", true)
            .failureUrl("/login?error=true")
            .permitAll()
    ).logout(logout -> logout
            .logoutSuccessUrl("/login?logout=true")
            .permitAll()
    );

    return http.build();
}

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}