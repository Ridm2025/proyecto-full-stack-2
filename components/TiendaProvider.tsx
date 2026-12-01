"use client";
import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api, Producto, Usuario } from '../lib/api';
type Item = {id:number;cantidad:number};
type Contexto = {productos:Producto[]; recargar:()=>Promise<void>; errorCatalogo:string; cargandoCatalogo:boolean; carrito:Item[]; agregar:(id:number)=>void; cambiarCantidad:(id:number,n:number)=>void; vaciar:()=>void; usuario:Usuario|null; sesionLista:boolean; login:(correo:string,password:string)=>Promise<Usuario>; logout:()=>Promise<void>};
const C=createContext<Contexto|null>(null);
export function TiendaProvider({children}:{children:React.ReactNode}){
 const [productos,setProductos]=useState<Producto[]>([]),[carrito,setCarrito]=useState<Item[]>([]),[listo,setListo]=useState(false),[usuario,setUsuario]=useState<Usuario|null>(null),[sesionLista,setSesionLista]=useState(false),[errorCatalogo,setErrorCatalogo]=useState(''),[cargandoCatalogo,setCargandoCatalogo]=useState(true);
 const recargar=useCallback(async()=>{setCargandoCatalogo(true);try{setProductos(await api<Producto[]>('/productos'));setErrorCatalogo('');}catch(e){setErrorCatalogo('No se pudo conectar al catálogo. '+(e instanceof Error?e.message:''));}finally{setCargandoCatalogo(false);}},[]);
 useEffect(()=>{try{const b=localStorage.getItem('sting_carrito');if(b)setCarrito(JSON.parse(b));}catch{}setListo(true);void recargar();},[recargar]);
 useEffect(()=>{let activo=true;const expirar=()=>setUsuario(null);window.addEventListener('sting-session-expired',expirar);api<Usuario>('/auth/me').then(u=>{if(activo)setUsuario(u);}).catch(()=>{}).finally(()=>{if(activo)setSesionLista(true);});return()=>{activo=false;window.removeEventListener('sting-session-expired',expirar);};},[]);
 useEffect(()=>{if(listo)localStorage.setItem('sting_carrito',JSON.stringify(carrito));},[carrito,listo]);
 async function login(correo:string,password:string){const u=await api<Usuario>('/auth/login',{method:'POST',body:JSON.stringify({correo,password})},false);setUsuario(u);return u;}
 async function logout(){await api('/auth/logout',{method:'POST'},false);setUsuario(null);setCarrito([]);sessionStorage.removeItem('sting_ultima_orden');}
 function agregar(id:number){const p=productos.find(x=>x.id===id);if(!p)return;setCarrito(old=>{const n=old.find(x=>x.id===id)?.cantidad||0;if(n>=p.stock)return old;return n?old.map(x=>x.id===id?{...x,cantidad:n+1}:x):[...old,{id,cantidad:1}];});}
 function cambiarCantidad(id:number,n:number){const cantidad=Math.min(Math.floor(n),productos.find(p=>p.id===id)?.stock||0);setCarrito(old=>cantidad<=0||!Number.isFinite(cantidad)?old.filter(x=>x.id!==id):old.map(x=>x.id===id?{...x,cantidad}:x));}
 return <C.Provider value={{productos,recargar,errorCatalogo,cargandoCatalogo,carrito,agregar,cambiarCantidad,vaciar:()=>setCarrito([]),usuario,sesionLista,login,logout}}>{children}</C.Provider>;
}
export function usarTienda(){const v=useContext(C);if(!v)throw Error('TiendaProvider requerido');return v;}
