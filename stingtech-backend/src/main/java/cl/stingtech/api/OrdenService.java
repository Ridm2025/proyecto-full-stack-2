package cl.stingtech.api;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import java.util.*;
import static cl.stingtech.api.ApiErrores.error;
@Service @Transactional public class OrdenService {
 private final BoletaRepo ordenes; private final ProductoRepo productos; private final UsuarioRepo usuarios;
 OrdenService(BoletaRepo o,ProductoRepo p,UsuarioRepo u){ordenes=o;productos=p;usuarios=u;}
 public Dtos.OrdenSalida comprar(String correo,Dtos.Compra compra){var b=new Boleta();b.usuario=usuarios.findByCorreo(correo).orElseThrow();var d=compra.datos();b.nombre=d.nombre();b.apellido=d.apellido();b.correo=d.correo();b.direccion=d.direccion();b.comuna=d.comuna();b.region=d.region();b.entrega=d.entrega();
 var cantidades=new TreeMap<Long,Integer>();for(var i:compra.items()) cantidades.merge(i.id(),i.cantidad(),Math::addExact);
 for(var item:cantidades.entrySet()){var p=productos.bloquear(item.getKey()).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Producto no encontrado"));int n=item.getValue();if(n>p.stock)throw error(HttpStatus.CONFLICT,"Stock insuficiente: "+p.nombre);p.stock-=n;var det=new DetalleBoleta();det.boleta=b;det.producto=p;det.nombreProducto=p.nombre;det.cantidad=n;det.precioUnitario=p.precio;b.detalles.add(det);b.total=Math.addExact(b.total,Math.multiplyExact(p.precio,(long)n));}
 return Dtos.OrdenSalida.de(ordenes.save(b));}
 @Transactional(readOnly=true) public List<Dtos.OrdenSalida> listar(){return ordenes.findAllByOrderByIdDesc().stream().map(Dtos.OrdenSalida::de).toList();}
 @Transactional(readOnly=true) public Dtos.OrdenSalida ver(Long id){return Dtos.OrdenSalida.de(ordenes.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Orden no encontrada")));}
 public Dtos.OrdenSalida anular(Long id){var b=ordenes.bloquear(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Orden no encontrada"));if(b.anulada)throw error(HttpStatus.CONFLICT,"Orden ya anulada");b.detalles.stream().sorted(Comparator.comparing(d->d.producto.id)).forEach(d->{var p=productos.bloquear(d.producto.id).orElseThrow();p.stock=Math.addExact(p.stock,d.cantidad);});b.anulada=true;return Dtos.OrdenSalida.de(b);}
}
