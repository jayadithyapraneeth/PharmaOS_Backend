package com.springboot.pharmaos.pharmaos_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(auth ->
                        auth.requestMatchers("/",//this line points to the root folder URL = "/", an index.html inside the static folder is required or a @Controller class with a @GetMapping("/") method should return the index.html file
                                        "/*.html",//this line points to static folder and accepts the .html files
                                        "/*.js",//this line points to static folder and accepts the .js files
                                        "/*.css",//this line points to static folder and accepts the .css files
                                        "/*.jpeg", "/*.jpg", "/*.png",
                                        "/css/*.css",//this line points to /css folder and accepts all .css the files in it
                                        "/js/*.js",//this line points to /js folder and accepts all the .js files in it
                                        //using "/image/**" along with format specification is redundant
                                        "/images/**",//this line points to /images folder and accepts all the files in it including any subfolders
                                        "/images/*.jpeg",//this line points to /images folder and accepts only the .jpeg files in it
                                        "/images/*.png",//this line points to /images folder and accepts only the .png files in it including
                                        "/images/*.jpg"//this line points to /images folder and accepts only the .jpg files in it
                                ).permitAll()// it allows the browser to pull ANY HTML, CSS, or JS file from the static folder
                                .requestMatchers(
                                        "/api/auth/**",
                                        "/api/registration/**",
                                        "/api/products/**",
                                        "/api/user/**",
                                        "/api/orders/**"
                                ).permitAll()
                        .anyRequest().authenticated()
                );
                //.formLogin(form -> form.permitAll());

        return http.build();
    }

}

