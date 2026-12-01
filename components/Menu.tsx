"use client";
import Link from 'next/link';
import {useRouter} from 'next/navigation';
import {usarTienda} from './TiendaProvider';
export default function Menu(){
 const {carrito,usuario,logout,sesionLista}=usarTienda();const router=useRouter();const vendedor=usuario?.rol==='VENDEDOR';const admin=usuario?.rol==='ADMIN';
 return <><div className="topbar">🔧 Servicio técnico profesional · Venta de componentes</div><header className="sticky-top bg-white border-bottom shadow-sm"><nav className="container navbar navbar-expand-lg gap-3"><Link className="navbar-brand d-flex align-items-center gap-2 fw-bold" href={vendedor?'/admin':'/'}><img src="/logo.png" alt="Logo Sting Tech" width="52" height="52" style={{objectFit:'contain'}}/>Sting Tech</Link><div className="d-flex flex-wrap gap-3 align-items-center ms-lg-auto navlinks">
 {!vendedor&&<><Link href="/">Inicio</Link><Link href="/servicios">Servicios</Link><Link href="/productos">Productos</Link><Link href="/ofertas">Ofertas</Link><Link href="/nosotros">Nosotros</Link><Link href="/contacto">Contacto</Link><Link className="btn btn-primary btn-sm text-white" href="/carrito">🛒 Carrito ({carrito.reduce((s,x)=>s+x.cantidad,0)})</Link></>}
 {(admin||vendedor)&&<><Link href="/admin">{vendedor?'Inventario':'Administración'}</Link><Link href="/ordenes">Órdenes</Link></>}{admin&&<><Link href="/usuarios">Usuarios</Link><Link href="/categorias">Categorías</Link></>}
 {sesionLista&&(usuario?<><span className="small">{usuario.nombre} · {usuario.rol}</span><button className="btn btn-outline-secondary btn-sm" onClick={async()=>{try{await logout();router.push('/login');}catch(e){alert(e instanceof Error?e.message:'No se pudo cerrar sesión');}}}>Salir</button></>:<><Link href="/login">Iniciar sesión</Link><Link href="/registro">Registrarse</Link></>)}
 </div></nav></header></>;
}
