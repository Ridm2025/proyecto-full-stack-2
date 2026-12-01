package cl.stingtech.api;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.oauth2.jwt.JwtException;
@Configuration public class Seguridad {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean CorsConfigurationSource cors(@Value("${app.frontend-origin}") String frontend){var c=new CorsConfiguration();c.setAllowedOrigins(List.of(frontend));c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Content-Type","Authorization"));c.setAllowCredentials(true);var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/**",c);return source;}
 @Bean SecurityFilterChain chain(HttpSecurity http,JwtService jwt,UsuarioRepo usuarios,@Value("${app.frontend-origin}") String frontend,@Value("${server.port}") String port)throws Exception{
  http.cors(c->c.configurationSource(cors(frontend))).csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).exceptionHandling(e->e.authenticationEntryPoint((q,r,x)->respuesta(r,401,"No autenticado")).accessDeniedHandler((q,r,x)->respuesta(r,403,"Acceso denegado")));
  http.authorizeHttpRequests(a->a.requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/error").permitAll().requestMatchers(HttpMethod.POST,"/api/v1/auth/login","/api/v1/auth/registro","/api/v1/auth/refresh","/api/v1/auth/logout").permitAll().requestMatchers("/api/v1/auth/me").authenticated().requestMatchers(HttpMethod.GET,"/api/v1/productos/**","/api/v1/categorias/**").permitAll().requestMatchers("/api/v1/productos/**","/api/v1/categorias/**","/api/v1/usuarios/**").hasRole("ADMIN").requestMatchers(HttpMethod.GET,"/api/v1/ordenes/**").hasAnyRole("ADMIN","VENDEDOR").requestMatchers(HttpMethod.POST,"/api/v1/ordenes").hasAnyRole("ADMIN","CLIENTE").requestMatchers("/api/v1/ordenes/**").hasRole("ADMIN").anyRequest().denyAll());
  http.addFilterBefore(new OncePerRequestFilter(){protected void doFilterInternal(HttpServletRequest q,HttpServletResponse r,FilterChain chain)throws ServletException,IOException{
   String origin=q.getHeader("Origin");if(!List.of("GET","HEAD","OPTIONS").contains(q.getMethod())&&origin!=null&&!origin.equals(frontend)&&!origin.equals("http://localhost:"+port)){respuesta(r,403,"Origen no permitido");return;}
   String token=cookie(q,"sting_access");String auth=q.getHeader("Authorization");if(auth!=null&&auth.startsWith("Bearer "))token=auth.substring(7);
   if(token!=null)try{var t=jwt.leer(token,"access");usuarios.findByCorreo(t.getSubject()).filter(u->jwt.coincide(t,u)).ifPresent(u->SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u.correo,null,List.of(new SimpleGrantedAuthority("ROLE_"+u.rol.name())))));}catch(JwtException|IllegalArgumentException ignored){}
   chain.doFilter(q,r);
  }},UsernamePasswordAuthenticationFilter.class);return http.build();
 }
 static String cookie(HttpServletRequest q,String name){if(q.getCookies()!=null)for(var c:q.getCookies())if(c.getName().equals(name))return c.getValue();return null;}
 static void respuesta(HttpServletResponse r,int status,String mensaje)throws IOException{r.setStatus(status);r.setContentType("application/json;charset=UTF-8");r.getWriter().write("{\"message\":\""+mensaje+"\"}");}
}
