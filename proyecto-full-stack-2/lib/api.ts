export const API = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';
export type Rol = 'ADMIN' | 'VENDEDOR' | 'CLIENTE';
export type Usuario = { id:number; nombre:string; correo:string; rol:Rol };
export type Producto = {id:number; nombre:string; categoria:string; precio:number; stock:number; oferta:boolean; emoji:string};
export type Categoria = {id:number; nombre:string};
export type Orden = {id:number; fecha:string; total:number; anulada:boolean; datos:{nombre:string;apellido:string;correo:string;direccion:string;comuna:string;region:string;entrega:string};items:{productoId:number;nombre:string;cantidad:number;precioUnitario:number;subtotal:number}[]};
let refrescando: Promise<boolean> | null = null;
export async function api<T>(ruta:string, opciones:RequestInit={}, reintentar=true):Promise<T> {
 const enviar = () => fetch(API+ruta,{...opciones,credentials:'include',headers:{'Content-Type':'application/json',...opciones.headers},cache:'no-store'});
 let r = await enviar();
 if(r.status===401 && reintentar){
   if(!refrescando) refrescando=fetch(API+'/auth/refresh',{method:'POST',credentials:'include'}).then(x=>x.ok).catch(()=>false).finally(()=>{refrescando=null;});
   if(await refrescando) r=await enviar();
   if(r.status===401 && typeof window!=='undefined') window.dispatchEvent(new Event('sting-session-expired'));
 }
 if(!r.ok){let mensaje=`Error HTTP ${r.status}`;try{mensaje=(await r.json()).message||mensaje;}catch{}throw new Error(mensaje);}
 if(r.status===204)return undefined as T;
 return r.json() as Promise<T>;
}
