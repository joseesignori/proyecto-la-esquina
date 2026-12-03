import { Routes } from '@angular/router';
import { propietarioGuarda, sesionGuarda } from './nucleo/guardas';

/** Rutas de la aplicación. */
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'ventas/nueva' },
  { path: 'login', loadComponent: () => import('./paginas/login/login').then((m) => m.Login) },
  { path: 'acceso-denegado', loadComponent: () => import('./paginas/acceso-denegado/acceso-denegado').then((m) => m.AccesoDenegado) },
  {
    path: '',
    canActivate: [sesionGuarda],
    children: [
      { path: 'ventas/nueva', loadComponent: () => import('./paginas/nueva-venta/nueva-venta').then((m) => m.NuevaVenta) },
      { path: 'ventas/:id', loadComponent: () => import('./paginas/venta-detalle/venta-detalle').then((m) => m.VentaDetalle) },
      { path: 'productos', loadComponent: () => import('./paginas/productos/productos').then((m) => m.Productos) },
      { path: 'alertas', loadComponent: () => import('./paginas/alertas/alertas').then((m) => m.Alertas) },
      { path: 'reportes/diario', loadComponent: () => import('./paginas/reporte/reporte').then((m) => m.ReporteDiario) },
      {
        path: '',
        canActivate: [propietarioGuarda],
        children: [
          { path: 'productos/nuevo', loadComponent: () => import('./paginas/producto-formulario/producto-formulario').then((m) => m.ProductoFormulario) },
          { path: 'productos/:id/editar', loadComponent: () => import('./paginas/producto-formulario/producto-formulario').then((m) => m.ProductoFormulario) },
          { path: 'entradas', loadComponent: () => import('./paginas/entradas/entradas').then((m) => m.Entradas) },
          { path: 'ajustes', loadComponent: () => import('./paginas/ajustes/ajustes').then((m) => m.Ajustes) },
          { path: 'movimientos', loadComponent: () => import('./paginas/movimientos/movimientos').then((m) => m.Movimientos) },
          { path: 'categorias', loadComponent: () => import('./paginas/categorias/categorias').then((m) => m.Categorias) },
          { path: 'proveedores', loadComponent: () => import('./paginas/proveedores/proveedores').then((m) => m.Proveedores) },
        ],
      },
    ],
  },
  { path: '**', redirectTo: 'ventas/nueva' },
];
