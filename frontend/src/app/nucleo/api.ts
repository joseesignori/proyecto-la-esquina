import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Categoria, Movimiento, MovimientoRegistrado, Producto, ProductoSolicitud,
  Proveedor, Reporte, ResultadoVenta, Venta,
} from './modelos';


export function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.error && typeof error.error.mensaje === 'string') {
      return error.error.mensaje;
    }
    if (error.status === 0) {
      return 'No hay conexión con el servidor. Verifique que la aplicación esté en ejecución.';
    }
  }
  return 'Ocurrió un error inesperado. Intente nuevamente.';
}


@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  // Productos
  productos(texto = ''): Observable<Producto[]> {
    let params = new HttpParams();
    if (texto.trim()) {
      params = params.set('q', texto.trim());
    }
    return this.http.get<Producto[]>('/api/productos', { params });
  }
  productosDisponibles(): Observable<Producto[]> {
    return this.http.get<Producto[]>('/api/productos/disponibles');
  }
  producto(id: number): Observable<Producto> {
    return this.http.get<Producto>(`/api/productos/${id}`);
  }
  crearProducto(datos: ProductoSolicitud): Observable<Producto> {
    return this.http.post<Producto>('/api/productos', datos);
  }
  actualizarProducto(id: number, datos: ProductoSolicitud): Observable<Producto> {
    return this.http.put<Producto>(`/api/productos/${id}`, datos);
  }
  cambiarEstado(id: number): Observable<Producto> {
    return this.http.post<Producto>(`/api/productos/${id}/estado`, {});
  }

  // Ventas
  validarLinea(idProducto: number | null, cantidadEnCarrito: number, cantidad: number | null): Observable<Producto> {
    return this.http.post<Producto>('/api/ventas/validar-linea', { idProducto, cantidadEnCarrito, cantidad });
  }
  confirmarVenta(lineas: { idProducto: number; cantidad: number }[]): Observable<ResultadoVenta> {
    return this.http.post<ResultadoVenta>('/api/ventas', { lineas });
  }
  venta(id: number): Observable<Venta> {
    return this.http.get<Venta>(`/api/ventas/${id}`);
  }

  // Inventario
  registrarEntrada(idProducto: number | null, idProveedor: number | null, cantidad: number | null): Observable<MovimientoRegistrado> {
    return this.http.post<MovimientoRegistrado>('/api/entradas', { idProducto, idProveedor, cantidad });
  }
  registrarAjuste(idProducto: number | null, cantidad: number | null, motivo: string): Observable<MovimientoRegistrado> {
    return this.http.post<MovimientoRegistrado>('/api/ajustes', { idProducto, cantidad, motivo });
  }
  alertas(): Observable<Producto[]> {
    return this.http.get<Producto[]>('/api/alertas');
  }
  movimientos(): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>('/api/movimientos');
  }

  // Catálogos
  categorias(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>('/api/categorias');
  }
  crearCategoria(nombre: string): Observable<Categoria> {
    return this.http.post<Categoria>('/api/categorias', { nombre });
  }
  proveedores(): Observable<Proveedor[]> {
    return this.http.get<Proveedor[]>('/api/proveedores');
  }
  crearProveedor(nombre: string, telefono: string): Observable<Proveedor> {
    return this.http.post<Proveedor>('/api/proveedores', { nombre, telefono });
  }
  eliminarProveedor(idProveedor: number): Observable<void> {
    return this.http.delete<void>(`/api/proveedores/${idProveedor}`);
  }

  // Reporte
  reporteDiario(fecha = ''): Observable<Reporte> {
    let params = new HttpParams();
    if (fecha) {
      params = params.set('fecha', fecha);
    }
    return this.http.get<Reporte>('/api/reportes/diario', { params });
  }
}
