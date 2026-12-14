package ro.unibuc.transitmate.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // pagini publice: vizitatorul nu are nevoie de cont
                        .requestMatchers("/", "/register", "/login", "/tickets", "/stops", "/stops/**", "/route",
                                "/css/**", "/error").permitAll()
                        // fiecare rol are acces doar la zona lui
                        .requestMatchers("/rider/**").hasRole("RIDER")
                        .requestMatchers("/driver/**").hasRole("DRIVER")
                        .requestMatchers("/inspector/**").hasRole("INSPECTOR")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/home", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"));
        return http.build();
    }
}
