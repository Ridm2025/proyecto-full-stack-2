"use client";
import { usePathname,useRouter } from 'next/navigation';
import { useEffect } from 'react';
import { usarTienda } from './TiendaProvider';
export default function Acceso({children}:{children:React.ReactNode}){
 const {usuario,sesionLista,errorCatalogo,recargar}=usarTienda();const path=usePathname(),router=useRouter();
 const staff=path==='/admin'||path==='/ordenes',soloAdmin=path==='/usuarios'||path==='/categorias';
 const destino=!sesionLista?null:usuario?.rol==='VENDEDOR'&&!staff?'/admin':(staff||soloAdmin)&&!usuario?'/login':(staff&&usuario?.rol==='CLIENTE')||(soloAdmin&&usuario?.rol!=='ADMIN')?'/':null;
 useEffect(()=>{if(destino)router.replace(destino);},[destino,router]);
 if(!sesionLista||destino)return <p className="alert alert-info">Verificando acceso…</p>;
 return <>{errorCatalogo&&<div className="alert alert-danger">{errorCatalogo} <button className="btn btn-sm btn-outline-danger" onClick={()=>void recargar()}>Reintentar</button></div>}{children}</>;
}
