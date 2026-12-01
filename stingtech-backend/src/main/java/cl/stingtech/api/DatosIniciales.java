package cl.stingtech.api;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class DatosIniciales {
 @Bean CommandLineRunner demo(UsuarioRepo u,CategoriaRepo c,ProductoRepo p,PasswordEncoder e,@Value("${app.demo}") boolean activo,@Value("${app.demo-password}") String password){return args->{if(!activo)return;
 for(var rol:Rol.values()){String correo=rol.name().toLowerCase()+"@stingtech.cl";if(u.findByCorreo(correo).isEmpty())u.save(new Usuario(rol.name(),correo,e.encode(password),rol));}
 var comp=c.findByNombreIgnoreCase("Componentes").orElseGet(()->c.save(new Categoria("Componentes")));var alm=c.findByNombreIgnoreCase("Almacenamiento").orElseGet(()->c.save(new Categoria("Almacenamiento")));var per=c.findByNombreIgnoreCase("Periféricos").orElseGet(()->c.save(new Categoria("Periféricos")));
 if(p.count()==0){crear(p,comp,"Memoria RAM 16 GB DDR4",34990,12,true,"🧠");crear(p,alm,"SSD 1 TB",65990,8,true,"💾");crear(p,per,"Teclado mecánico",49990,14,false,"⌨️");crear(p,per,"Mouse gamer",22990,20,true,"🖱️");crear(p,comp,"Fuente de poder 650W",59990,6,false,"⚡");crear(p,alm,"Pendrive USB 64GB",9990,30,false,"🔌");}
 };}
 private void crear(ProductoRepo repo,Categoria c,String n,long precio,int stock,boolean oferta,String emoji){var p=new Producto();p.actualizar(new Dtos.ProductoEntrada(n,c.nombre,precio,stock,oferta,emoji),c);repo.save(p);}
}
