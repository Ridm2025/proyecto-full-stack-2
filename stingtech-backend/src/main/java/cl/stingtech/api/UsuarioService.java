package cl.stingtech.api;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import java.util.*;
import static cl.stingtech.api.ApiErrores.error;
@Service @Transactional public class UsuarioService {
 final UsuarioRepo usuarios; final BoletaRepo ordenes; final PasswordEncoder encoder;
 UsuarioService(UsuarioRepo u,BoletaRepo o,PasswordEncoder e){usuarios=u;ordenes=o;encoder=e;}
 static String correo(String s){return s.trim().toLowerCase(Locale.ROOT);}
 private String hash(String s){if(s==null||s.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw error(HttpStatus.BAD_REQUEST,"Contraseña inválida (máximo 72 bytes)");return encoder.encode(s);}
 public Dtos.UsuarioSalida registrar(Dtos.Registro d){if(usuarios.findByCorreo(correo(d.correo())).isPresent())throw error(HttpStatus.CONFLICT,"Correo ya registrado");return Dtos.UsuarioSalida.de(usuarios.save(new Usuario(d.nombre().trim(),correo(d.correo()),hash(d.password()),Rol.CLIENTE)));}
 @Transactional(readOnly=true) public Usuario autenticar(Dtos.Login d){var u=usuarios.findByCorreo(correo(d.correo())).orElseThrow(()->error(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas"));if(d.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72||!encoder.matches(d.password(),u.password))throw error(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas");return u;}
 @Transactional(readOnly=true) public List<Dtos.UsuarioSalida> listar(){return usuarios.findAll().stream().map(Dtos.UsuarioSalida::de).toList();}
 @Transactional(readOnly=true) public Dtos.UsuarioSalida ver(Long id){return Dtos.UsuarioSalida.de(buscar(id));}
 private Usuario buscar(Long id){return usuarios.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Usuario no encontrado"));}
 public Dtos.UsuarioSalida guardar(Long id,Dtos.UsuarioEntrada d,String actor){var u=id==null?new Usuario():buscar(id);if(id==null&&d.password()==null)throw error(HttpStatus.BAD_REQUEST,"Contraseña requerida");if(id!=null&&u.correo.equals(actor)&&(!u.correo.equals(correo(d.correo()))||d.rol()!=Rol.ADMIN))throw error(HttpStatus.CONFLICT,"No puedes cambiar tu propio correo o rol");var existente=usuarios.findByCorreo(correo(d.correo()));if(existente.isPresent()&&!Objects.equals(existente.get().id,id))throw error(HttpStatus.CONFLICT,"Correo ya registrado");u.nombre=d.nombre().trim();u.correo=correo(d.correo());u.rol=d.rol();if(d.password()!=null)u.password=hash(d.password());if(id!=null)u.versionSesion++;return Dtos.UsuarioSalida.de(usuarios.save(u));}
 public void eliminar(Long id,String actor){var u=buscar(id);if(u.correo.equals(actor)||ordenes.existsByUsuarioId(id))throw error(HttpStatus.CONFLICT,"No se puede eliminar tu cuenta o una cuenta con órdenes");usuarios.delete(u);}
 public void revocar(String correo){usuarios.findByCorreo(correo).ifPresent(u->u.versionSesion++);}
 @Transactional(readOnly = true)
public Optional<Usuario> buscarPorCorreo(String correo) {
    return usuarios.findByCorreo(correo);
}
}
