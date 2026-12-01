package cl.stingtech.api;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
interface UsuarioRepo extends JpaRepository<Usuario,Long>{ Optional<Usuario> findByCorreo(String correo); }
interface CategoriaRepo extends JpaRepository<Categoria,Long>{ Optional<Categoria> findByNombreIgnoreCase(String nombre); }
interface ProductoRepo extends JpaRepository<Producto,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Producto p where p.id=:id") Optional<Producto> bloquear(@Param("id") Long id);
 boolean existsByCategoriaId(Long id);
}
interface BoletaRepo extends JpaRepository<Boleta,Long>{ List<Boleta> findAllByOrderByIdDesc(); boolean existsByUsuarioId(Long id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select b from Boleta b where b.id=:id") Optional<Boleta> bloquear(@Param("id") Long id);
}
interface DetalleRepo extends JpaRepository<DetalleBoleta,Long>{ boolean existsByProductoId(Long id); }
