import { describe, it, expect, vi, beforeEach } from 'vitest';
import * as api from './api';
import {
  actualizarCategoria,
  actualizarParametro,
  crearCategoria,
  estadisticasIncidentes,
  estadisticasUsuarios,
  historialParametros,
  listarCategorias,
  listarParametros,
} from './admin';

vi.mock('./api', () => ({
  peticionApi: vi.fn(),
  ApiError: class ApiError extends Error {},
}));

describe('servicios admin (Sprint 4)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('consulta parámetros, historial y categorías con el token', async () => {
    vi.mocked(api.peticionApi).mockResolvedValue({} as never);

    await listarParametros('jwt');
    await historialParametros('jwt');
    await listarCategorias('jwt');

    expect(api.peticionApi).toHaveBeenCalledWith({ path: '/api/v1/admin/parametros', token: 'jwt' });
    expect(api.peticionApi).toHaveBeenCalledWith({ path: '/api/v1/admin/parametros/historial', token: 'jwt' });
    expect(api.peticionApi).toHaveBeenCalledWith({ path: '/api/v1/admin/categorias', token: 'jwt' });
  });

  it('actualiza un parámetro enviando clave y valor', async () => {
    vi.mocked(api.peticionApi).mockResolvedValue({} as never);
    await actualizarParametro('votos_requeridos', '4', 'jwt');
    expect(api.peticionApi).toHaveBeenCalledWith({
      path: '/api/v1/admin/parametros',
      method: 'PUT',
      body: { clave: 'votos_requeridos', valor: '4' },
      token: 'jwt',
    });
  });

  it('crea y actualiza categorías', async () => {
    vi.mocked(api.peticionApi).mockResolvedValue({} as never);
    const datos = { codigo: 'BACHE', nombre: 'Bache', icono: 'pothole', vigenciaMinutos: 120, activa: true };

    await crearCategoria(datos, 'jwt');
    await actualizarCategoria('BACHE', { ...datos, activa: false }, 'jwt');

    expect(api.peticionApi).toHaveBeenCalledWith({
      path: '/api/v1/admin/categorias', method: 'POST', body: datos, token: 'jwt',
    });
    expect(api.peticionApi).toHaveBeenCalledWith({
      path: '/api/v1/admin/categorias/BACHE',
      method: 'PUT',
      body: { ...datos, activa: false },
      token: 'jwt',
    });
  });

  it('envía el filtro de fechas codificado y consulta estadísticas de usuarios', async () => {
    vi.mocked(api.peticionApi).mockResolvedValue({} as never);
    await estadisticasIncidentes('2026-01-01T00:00:00.000Z', '2026-01-31T23:59:59.999Z', 'jwt');
    await estadisticasUsuarios('jwt');

    expect(api.peticionApi).toHaveBeenCalledWith({
      path: '/api/v1/admin/estadisticas/incidentes?desde=2026-01-01T00%3A00%3A00.000Z&hasta=2026-01-31T23%3A59%3A59.999Z',
      token: 'jwt',
    });
    expect(api.peticionApi).toHaveBeenCalledWith({
      path: '/api/v1/admin/estadisticas/usuarios', token: 'jwt',
    });
  });
});
