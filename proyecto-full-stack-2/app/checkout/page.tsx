"use client";
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { usarTienda } from '../../components/TiendaProvider';
import { api, Orden } from '../../lib/api';
import { formatoCLP } from '../../data/catalogo';
export default function Checkout() {
  const { carrito, productos, vaciar, usuario, recargar } = usarTienda();
  const [datos, setDatos] = useState({ nombre: '', apellido: '', correo: '', direccion: '', comuna: '', region: 'Metropolitana', entrega: 'domicilio' });
  const [error, setError] = useState('');
  const [enviando,setEnviando]=useState(false);
  const router = useRouter();
  const total = carrito.reduce((s, x) => s + (productos.find(p => p.id === x.id)?.precio || 0) * x.cantidad, 0);
  async function enviar(e: React.FormEvent) {
    e.preventDefault();
    if (!carrito.length) {
      setError('El carrito está vacío');
      return;
    }
    if (!usuario) {setError('Debes iniciar sesión para comprar');return;}
    setEnviando(true);setError('');
    try {
      const orden=await api<Orden>('/ordenes',{method:'POST',body:JSON.stringify({datos,items:carrito})});
      sessionStorage.setItem('sting_ultima_orden',JSON.stringify(orden));
      vaciar();await recargar();router.push('/compra-exitosa');
    }catch(e){setError(e instanceof Error?e.message:'No se pudo registrar la compra');await recargar();}
    finally{setEnviando(false);}
  }
  ;
  return <>
    <h1>
      Finalizar compra
    </h1>
    <p className="alert alert-warning">
      Simulación académica: no se realizan cobros ni envíos reales.
    </p>{error && <p role="alert" className="alert alert-danger">
      {error}
    </p>}
    {!usuario&&<p className="alert alert-info">Para confirmar la compra, <Link href="/login">inicia sesión</Link>.</p>}
    <form onSubmit={enviar} className="card p-4">
      <h2 className="h5">
        Datos del cliente
      </h2>
      <div className="row g-3">
        {([['nombre', 'Nombre'], ['apellido', 'Apellido'], ['correo', 'Correo electrónico'], ['direccion', 'Dirección'], ['comuna', 'Comuna']] as const).map(([k, label]) => <div className="col-md-6" key={k}>
          <label className="form-label" htmlFor={k}>
            {label}
          </label>
          <input id={k} className="form-control" type={k === 'correo' ? 'email' : 'text'} required minLength={k === 'correo' ? undefined : 2} value={datos[k]} onChange={e => setDatos({ ...datos, [k]: e.target.value })} />
        </div>)}
        <div className="col-md-6">
          <label className="form-label">
            Región
            <select className="form-select" value={datos.region} onChange={e => setDatos({ ...datos, region: e.target.value })}>
              <option>
                Metropolitana
              </option>
              <option>
                Valparaíso
              </option>
              <option>
                Biobío
              </option>
              <option>
                Otra región
              </option>
            </select>
          </label>
        </div>
        <div className="col-md-6">
          <label className="form-label">
            Entrega
            <select className="form-select" value={datos.entrega} onChange={e => setDatos({ ...datos, entrega: e.target.value })}>
              <option value="domicilio">
                Despacho a domicilio (demo)
              </option>
              <option value="retiro">
                Retiro (demo)
              </option>
            </select>
          </label>
        </div>
      </div>
      <hr />
      <h3 className="h5">
        Total: {formatoCLP(total)}
      </h3>
      <div className="d-flex gap-2">
        <Link className="btn btn-outline-secondary" href="/carrito">
          Volver
        </Link>
        <button className="btn btn-success" disabled={!carrito.length || !usuario || enviando}>
          Confirmar compra simulada
        </button>
      </div>
    </form>
  </>;
}
