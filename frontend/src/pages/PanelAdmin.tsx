import React, { useCallback, useEffect, useState } from 'react';
import { useSesion } from '../hooks/useSesion';
import {
  actualizarCategoria,
  actualizarParametro,
  crearCategoria,
  estadisticasIncidentes,
  estadisticasUsuarios,
  historialParametros,
  listarCategorias,
  listarParametros,
} from '../services/admin';
import type {
  CambioParametro,
  Categoria,
  DatosCategoria,
  EstadisticasIncidentes,
  EstadisticasUsuarios,
  Parametro,
} from '../types/admin';

type Pestana = 'parametros' | 'categorias' | 'estadisticas';
type Agrupacion = 'porDistrito' | 'porCategoria' | 'porEstado';

interface PanelAdminProps {
  onVolverAlMapa: () => void;
}

const hoy = () => new Date().toISOString().slice(0, 10);
const hace30Dias = () => new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().slice(0, 10);
const aIsoInicio = (fecha: string) => `${fecha}T00:00:00.000Z`;
const aIsoFin = (fecha: string) => `${fecha}T23:59:59.999Z`;

/** Dependency-free bar chart (keeps the frontend free of chart libraries). */
export const GraficoBarras: React.FC<{ datos: Record<string, number> }> = ({ datos }) => {
  const entradas = Object.entries(datos);
  const maximo = Math.max(1, ...entradas.map(([, valor]) => valor));
  if (entradas.length === 0) {
    return <p className="text-xs text-on-surface-variant py-6 text-center">Sin datos en el rango seleccionado.</p>;
  }
  return (
    <div className="flex items-end gap-2 h-44 pt-4" role="img" aria-label="Gráfico de barras">
      {entradas.map(([clave, valor]) => (
        <div key={clave} className="flex-1 min-w-0 flex flex-col items-center gap-1 h-full justify-end">
          <span className="text-[10px] font-bold text-on-surface">{valor}</span>
          <div
            className="w-full bg-primary rounded-t-md transition-all duration-300"
            style={{ height: `${Math.max(4, (valor / maximo) * 100)}%` }}
            title={`${clave}: ${valor}`}
          />
          <span className="text-[9px] text-on-surface-variant truncate w-full text-center" title={clave}>
            {clave}
          </span>
        </div>
      ))}
    </div>
  );
};

/** ADMIN-only panel: parameters, categories and statistics (Sprint 4). */
export const PanelAdmin: React.FC<PanelAdminProps> = ({ onVolverAlMapa }) => {
  const { token } = useSesion();
  const [pestana, setPestana] = useState<Pestana>('parametros');
  const [parametros, setParametros] = useState<Parametro[]>([]);
  const [historial, setHistorial] = useState<CambioParametro[]>([]);
  const [categorias, setCategorias] = useState<Categoria[]>([]);
  const [estadisticas, setEstadisticas] = useState<EstadisticasIncidentes | null>(null);
  const [usuarios, setUsuarios] = useState<EstadisticasUsuarios | null>(null);
  const [desde, setDesde] = useState(hace30Dias());
  const [hasta, setHasta] = useState(hoy());
  const [agrupacion, setAgrupacion] = useState<Agrupacion>('porDistrito');
  const [valoresEditados, setValoresEditados] = useState<Record<string, string>>({});
  const [nuevaCategoria, setNuevaCategoria] = useState({ codigo: '', nombre: '', icono: '', vigenciaMinutos: 120 });
  const [cargando, setCargando] = useState(false);
  const [mensaje, setMensaje] = useState<string | null>(null);

  const cargar = useCallback(async () => {
    if (!token) return;
    setCargando(true);
    try {
      if (pestana === 'parametros') {
        const [lista, auditoria] = await Promise.all([
          listarParametros(token),
          historialParametros(token),
        ]);
        setParametros(lista);
        setHistorial(auditoria);
      } else if (pestana === 'categorias') {
        setCategorias(await listarCategorias(token));
      } else {
        const [incidentes, usuariosStats] = await Promise.all([
          estadisticasIncidentes(aIsoInicio(desde), aIsoFin(hasta), token),
          estadisticasUsuarios(token),
        ]);
        setEstadisticas(incidentes);
        setUsuarios(usuariosStats);
      }
    } catch (error) {
      setMensaje(error instanceof Error ? error.message : 'No se pudo cargar el panel de administración.');
    } finally {
      setCargando(false);
    }
  }, [token, pestana, desde, hasta]);

  useEffect(() => {
    void cargar();
  }, [cargar]);

  const notificar = (texto: string) => {
    setMensaje(texto);
    window.setTimeout(() => setMensaje(null), 4000);
  };

  const guardarParametro = async (clave: string) => {
    if (!token) return;
    const valor = valoresEditados[clave];
    if (valor === undefined) return;
    try {
      await actualizarParametro(clave, valor, token);
      notificar(`Parámetro ${clave} actualizado. El cambio ya está activo.`);
      await cargar();
    } catch (error) {
      notificar(error instanceof Error ? error.message : 'No se pudo actualizar el parámetro.');
    }
  };

  const guardarCategoria = async (categoria: Categoria) => {
    if (!token) return;
    const datos: DatosCategoria = {
      codigo: categoria.codigo,
      nombre: categoria.nombre,
      icono: categoria.icono,
      vigenciaMinutos: categoria.vigenciaMinutos,
      activa: categoria.activa,
    };
    try {
      await actualizarCategoria(categoria.codigo, datos, token);
      notificar(`Categoría ${categoria.codigo} actualizada. Los reportes existentes se conservan.`);
      await cargar();
    } catch (error) {
      notificar(error instanceof Error ? error.message : 'No se pudo actualizar la categoría.');
    }
  };

  const crear = async (evento: React.FormEvent) => {
    evento.preventDefault();
    if (!token) return;
    try {
      await crearCategoria({ ...nuevaCategoria, activa: true }, token);
      setNuevaCategoria({ codigo: '', nombre: '', icono: '', vigenciaMinutos: 120 });
      notificar('Categoría creada.');
      await cargar();
    } catch (error) {
      notificar(error instanceof Error ? error.message : 'No se pudo crear la categoría.');
    }
  };

  return (
    <div className="w-full min-h-[calc(100vh-4rem)] bg-background p-4 sm:p-6 md:p-8 flex justify-center">
      <div className="max-w-5xl w-full space-y-4">
        <div className="flex items-center justify-between gap-2">
          <div>
            <h1 className="font-headline-sm text-xl font-bold text-on-surface">Panel de administración</h1>
            <p className="font-body-sm text-xs text-on-surface-variant">
              Parámetros comunitarios, categorías y estadísticas de BiciSafe
            </p>
          </div>
          <button
            type="button"
            onClick={onVolverAlMapa}
            className="px-3.5 py-1.5 rounded-full bg-surface-container text-on-surface text-xs font-semibold hover:bg-surface-container-high cursor-pointer"
          >
            Volver al mapa
          </button>
        </div>

        <nav className="flex gap-1 bg-surface-container-low rounded-full p-1" aria-label="Pestañas de administración">
          {(['parametros', 'categorias', 'estadisticas'] as Pestana[]).map((tab) => (
            <button
              key={tab}
              type="button"
              onClick={() => setPestana(tab)}
              aria-current={pestana === tab ? 'page' : undefined}
              className={`flex-1 px-3 py-2 rounded-full text-xs font-bold transition-colors cursor-pointer ${
                pestana === tab ? 'bg-primary text-on-primary' : 'text-on-surface-variant hover:text-on-surface'
              }`}
            >
              {tab === 'parametros' ? 'Parámetros' : tab === 'categorias' ? 'Categorías' : 'Estadísticas'}
            </button>
          ))}
        </nav>

        {mensaje && (
          <div role="status" className="rounded-xl bg-surface-container px-4 py-2 text-xs text-on-surface">
            {mensaje}
          </div>
        )}
        {cargando && <p className="text-xs text-on-surface-variant">Cargando…</p>}

        {pestana === 'parametros' && (
          <section className="space-y-4" aria-label="Parámetros">
            <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30">
              <h2 className="font-headline-sm text-sm font-bold text-on-surface mb-3">Umbrales vigentes</h2>
              <div className="overflow-x-auto">
                <table className="w-full text-xs">
                  <thead>
                    <tr className="text-left text-on-surface-variant border-b border-surface-container">
                      <th className="py-2">Clave</th><th className="py-2">Valor</th><th className="py-2">Descripción</th><th />
                    </tr>
                  </thead>
                  <tbody>
                    {parametros.map((parametro) => (
                      <tr key={parametro.clave} className="border-b border-surface-container/60">
                        <td className="py-2 font-semibold text-on-surface">{parametro.clave}</td>
                        <td className="py-2">
                          <input
                            aria-label={`Valor de ${parametro.clave}`}
                            type="number"
                            min="0"
                            value={valoresEditados[parametro.clave] ?? parametro.valor}
                            onChange={(e) => setValoresEditados(prev => ({ ...prev, [parametro.clave]: e.target.value }))}
                            className="w-24 rounded-lg border border-outline-variant bg-surface px-2 py-1 text-xs"
                          />
                        </td>
                        <td className="py-2 text-on-surface-variant">{parametro.descripcion}</td>
                        <td className="py-2 text-right">
                          <button
                            type="button"
                            onClick={() => void guardarParametro(parametro.clave)}
                            className="px-3 py-1 rounded-full bg-primary text-on-primary text-[11px] font-bold cursor-pointer"
                          >
                            Guardar
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
            <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30">
              <h2 className="text-sm font-bold text-on-surface mb-2">Historial de cambios</h2>
              {historial.length === 0 ? (
                <p className="text-xs text-on-surface-variant">Aún no hay cambios registrados.</p>
              ) : (
                <ul className="space-y-1 text-xs text-on-surface-variant">
                  {historial.map((cambio) => (
                    <li key={cambio.id}>
                      {cambio.clave}: {cambio.valorAnterior ?? '—'} → {cambio.valorNuevo} · {cambio.usuarioNombre}
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </section>
        )}

        {pestana === 'categorias' && (
          <section className="space-y-4" aria-label="Categorías">
            <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30">
              <h2 className="text-sm font-bold text-on-surface mb-3">Catálogo de categorías</h2>
              <div className="overflow-x-auto">
                <table className="w-full text-xs">
                  <thead>
                    <tr className="text-left text-on-surface-variant border-b border-surface-container">
                      <th className="py-2">Código</th><th className="py-2">Nombre</th><th className="py-2">Vigencia (min)</th>
                      <th className="py-2">Activa</th><th />
                    </tr>
                  </thead>
                  <tbody>
                    {categorias.map((categoria) => (
                      <tr key={categoria.codigo} className="border-b border-surface-container/60">
                        <td className="py-2 font-semibold text-on-surface">{categoria.codigo}</td>
                        <td className="py-2">
                          <input
                            aria-label={`Nombre de ${categoria.codigo}`}
                            value={categoria.nombre}
                            onChange={(e) => setCategorias(prev => prev.map(c =>
                              c.codigo === categoria.codigo ? { ...c, nombre: e.target.value } : c))}
                            className="w-full rounded-lg border border-outline-variant bg-surface px-2 py-1 text-xs"
                          />
                        </td>
                        <td className="py-2">
                          <input
                            aria-label={`Vigencia de ${categoria.codigo}`}
                            type="number"
                            min="1"
                            value={categoria.vigenciaMinutos}
                            onChange={(e) => setCategorias(prev => prev.map(c =>
                              c.codigo === categoria.codigo
                                ? { ...c, vigenciaMinutos: Number(e.target.value) }
                                : c))}
                            className="w-24 rounded-lg border border-outline-variant bg-surface px-2 py-1 text-xs"
                          />
                        </td>
                        <td className="py-2">
                          <input
                            aria-label={`Activa ${categoria.codigo}`}
                            type="checkbox"
                            checked={categoria.activa}
                            onChange={(e) => setCategorias(prev => prev.map(c =>
                              c.codigo === categoria.codigo ? { ...c, activa: e.target.checked } : c))}
                            className="cursor-pointer"
                          />
                        </td>
                        <td className="py-2 text-right">
                          <button
                            type="button"
                            onClick={() => void guardarCategoria(categoria)}
                            className="px-3 py-1 rounded-full bg-primary text-on-primary text-[11px] font-bold cursor-pointer"
                          >
                            Guardar
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
            <form onSubmit={crear} className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30 grid grid-cols-2 sm:grid-cols-4 gap-2 items-end">
              <label className="text-xs text-on-surface-variant">Código
                <input required value={nuevaCategoria.codigo} onChange={e => setNuevaCategoria({ ...nuevaCategoria, codigo: e.target.value.toUpperCase() })}
                  className="mt-1 w-full rounded-lg border border-outline-variant bg-surface px-2 py-1.5 text-xs" />
              </label>
              <label className="text-xs text-on-surface-variant">Nombre
                <input required value={nuevaCategoria.nombre} onChange={e => setNuevaCategoria({ ...nuevaCategoria, nombre: e.target.value })}
                  className="mt-1 w-full rounded-lg border border-outline-variant bg-surface px-2 py-1.5 text-xs" />
              </label>
              <label className="text-xs text-on-surface-variant">Icono
                <input value={nuevaCategoria.icono} onChange={e => setNuevaCategoria({ ...nuevaCategoria, icono: e.target.value })}
                  className="mt-1 w-full rounded-lg border border-outline-variant bg-surface px-2 py-1.5 text-xs" />
              </label>
              <button type="submit" className="h-9 rounded-full bg-primary text-on-primary text-xs font-bold cursor-pointer">
                Crear categoría
              </button>
            </form>
          </section>
        )}

        {pestana === 'estadisticas' && (
          <section className="space-y-4" aria-label="Estadísticas">
            <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30 flex flex-wrap items-end gap-3">
              <label className="text-xs text-on-surface-variant">Desde
                <input type="date" value={desde} onChange={e => setDesde(e.target.value)}
                  className="mt-1 block rounded-lg border border-outline-variant bg-surface px-2 py-1.5 text-xs" />
              </label>
              <label className="text-xs text-on-surface-variant">Hasta
                <input type="date" value={hasta} onChange={e => setHasta(e.target.value)}
                  className="mt-1 block rounded-lg border border-outline-variant bg-surface px-2 py-1.5 text-xs" />
              </label>
              <label className="text-xs text-on-surface-variant">Agrupar por
                <select value={agrupacion} onChange={e => setAgrupacion(e.target.value as Agrupacion)}
                  className="mt-1 block rounded-lg border border-outline-variant bg-surface px-2 py-1.5 text-xs">
                  <option value="porDistrito">Distrito</option>
                  <option value="porCategoria">Categoría</option>
                  <option value="porEstado">Estado</option>
                </select>
              </label>
              <span className="ml-auto text-xs font-bold text-on-surface">{estadisticas?.total ?? 0} incidentes</span>
            </div>

            <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30">
              <h2 className="text-sm font-bold text-on-surface mb-3">Distribución de incidentes</h2>
              <GraficoBarras datos={estadisticas?.[agrupacion] ?? {}} />
            </div>

            <div className="grid md:grid-cols-2 gap-4">
              <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30">
                <h2 className="text-sm font-bold text-on-surface mb-2">Usuarios ({usuarios?.total ?? 0})</h2>
                <table className="w-full text-xs">
                  <tbody>
                    {Object.entries(usuarios?.porRol ?? {}).map(([clave, valor]) => (
                      <tr key={clave} className="border-b border-surface-container/60">
                        <td className="py-1.5 text-on-surface">{clave}</td><td className="py-1.5 text-right">{valor}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <div className="bg-surface-container-lowest rounded-2xl p-5 shadow-sm border border-outline-variant/30">
                <h2 className="text-sm font-bold text-on-surface mb-2">Conteo detallado</h2>
                <div className="text-xs text-on-surface-variant space-y-2">
                  {(['porDistrito', 'porCategoria', 'porEstado'] as Agrupacion[]).map((grupo) => (
                    <div key={grupo}>
                      <p className="font-bold">{grupo.replace('por', '')}</p>
                      <p>{Object.entries(estadisticas?.[grupo] ?? {}).map(([k, v]) => `${k}: ${v}`).join(' · ') || '—'}</p>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </section>
        )}
      </div>
    </div>
  );
};

export default PanelAdmin;
