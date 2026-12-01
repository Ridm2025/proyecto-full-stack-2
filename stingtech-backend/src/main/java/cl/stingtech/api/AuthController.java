package cl.stingtech.api;
import jakarta.validation.Valid;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import static cl.stingtech.api.ApiErrores.error;
@RestController @RequestMapping("/api/v1/auth") public class AuthController {
 private final UsuarioService usuarios;private final JwtService jwt;private final boolean secure;
 AuthController(UsuarioService u,JwtService j,@Value("${app.secure-cookie}") boolean secure){usuarios=u;jwt=j;this.secure=secure;}
 @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED) Dtos.UsuarioSalida registro(@Valid @RequestBody Dtos.Registro d){return usuarios.registrar(d);}
 @PostMapping("/login") Dtos.UsuarioSalida login(@Valid @RequestBody Dtos.Login d,HttpServletResponse r){var u=usuarios.autenticar(d);emitir(u,r);return Dtos.UsuarioSalida.de(u);}
 @GetMapping("/me") Dtos.UsuarioSalida me(Principal p){return Dtos.UsuarioSalida.de(usuarios.buscarPorCorreo(p.getName()).orElseThrow());}
 @PostMapping("/refresh") Dtos.UsuarioSalida refresh(HttpServletRequest q,HttpServletResponse r){var u=sesionRefresh(q);emitir(u,r);return Dtos.UsuarioSalida.de(u);}
 @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) void logout(HttpServletRequest q,HttpServletResponse r,Principal p){if(p!=null)usuarios.revocar(p.getName());else try{usuarios.revocar(sesionRefresh(q).correo);}catch(org.springframework.web.server.ResponseStatusException ignored){}cookie(r,"sting_access","",0);cookie(r,"sting_refresh","",0);}
 private Usuario sesionRefresh(HttpServletRequest q){String t=Seguridad.cookie(q,"sting_refresh");if(t==null)throw error(HttpStatus.UNAUTHORIZED,"Sesión expirada");try{var j=jwt.leer(t,"refresh");return usuarios.buscarPorCorreo(j.getSubject()).filter(u->jwt.coincide(j,u)).orElseThrow(()->error(HttpStatus.UNAUTHORIZED,"Sesión expirada"));}catch(JwtException|IllegalArgumentException e){throw error(HttpStatus.UNAUTHORIZED,"Sesión expirada");}}
 private void emitir(Usuario u,HttpServletResponse r){cookie(r,"sting_access",jwt.crear(u,"access",900),900);cookie(r,"sting_refresh",jwt.crear(u,"refresh",604800),604800);}
 private void cookie(HttpServletResponse r,String name,String value,long edad){r.addHeader(HttpHeaders.SET_COOKIE,ResponseCookie.from(name,value).httpOnly(true).secure(secure).sameSite("Strict").path(name.equals("sting_refresh")?"/api/v1/auth":"/").maxAge(edad).build().toString());}
}
