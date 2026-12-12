/**
 * HTTP access to the ADMIN REST API (/api/v1/admin). Components never call fetch
 * directly: all requests go through the shared API wrapper, which injects the JWT.
 */

import { peticionApi } from './api';
import type {
  CambioParametro,
  Categoria,
  DatosCategoria,
  EstadisticasIncidentes,
  EstadisticasUsuarios,
  Parametro,
} from '../types/admin';

const BASE = '/api/v1/admin';

export function listarParametros(token: string): Promise<Parametro[]> {
  return peticionApi<Parametro[]>({ path: `${BASE}/parametros`, token });
}

export function actualizarParametro(clave: string, valor: string, token: string): Promise<Parametro> {
  return peticionApi<Parametro>({
    path: `${BASE}/parametros`,
    method: 'PUT',
    body: { clave, valor },
    token,
  });
}

export function historialParametros(token: string): Promise<CambioParametro[]> {
  return peticionApi<CambioParametro[]>({ path: `${BASE}/parametros/historial`, token });
}

export function listarCategorias(token: string): Promise<Categoria[]> {
  return peticionApi<Categoria[]>({ path: `${BASE}/categorias`, token });
}

export function crearCategoria(datos: DatosCategoria, token: string): Promise<Categoria> {
  return peticionApi<Categoria>({ path: `${BASE}/categorias`, method: 'POST', body: datos, token });
}

export function actualizarCategoria(
  codigo: string,
  datos: DatosCategoria,
  token: string,
): Promise<Categoria> {
  return peticionApi<Categoria>({
    path: `${BASE}/categorias/${encodeURIComponent(codigo)}`,
    method: 'PUT',
    body: datos,
    token,
  });
}

export function estadisticasIncidentes(
  desde: string,
  hasta: string,
  token: string,
): Promise<EstadisticasIncidentes> {
  const params = new URLSearchParams({ desde, hasta });
  return peticionApi<EstadisticasIncidentes>({
    path: `${BASE}/estadisticas/incidentes?${params.toString()}`,
    token,
  });
}

export function estadisticasUsuarios(token: string): Promise<EstadisticasUsuarios> {
  return peticionApi<EstadisticasUsuarios>({ path: `${BASE}/estadisticas/usuarios`, token });
}
