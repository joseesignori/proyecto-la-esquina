

export type RolUsuario = 'PROPIETARIO' | 'VENDEDOR';

export interface Sesion {
  usuario: string;
  nombreCompleto: string;
  rol: RolUsuario;
  etiquetaRol: string;
}

export interface Categoria {
  idCategoria: number;
  nombre: string;
}

export interface Proveedor {
  idProveedor: number;
  nombre: string;
  telefono: string | null;
}

export interface Producto {
  idProducto: number;
  codigo: string;
  nombre: string;
  idCategoria: number;
  categoria: string;
  unidadMedida: string;
  precioVenta: number;
  stockActual: number;
  stockMinimo: number;
  activo: boolean;
  stockBajo: boolean;
}

export interface ProductoSolicitud {
  codigo: string;
  nombre: string;
  idCategoria: number | null;
  unidadMedida: string;
  precioVenta: number | null;
  stockMinimo: number | null;
}

export interface LineaVenta {
  producto: Producto;
  cantidad: number;
}

export interface DetalleVenta {
  codigo: string;
  producto: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Venta {
  idVenta: number;
  fecha: string;
  atendio: string;
  total: number;
  detalles: DetalleVenta[];
}

export interface ResultadoVenta {
  venta: Venta;
  productosEnAlerta: Producto[];
}

export interface Movimiento {
  idMovimiento: number;
  fecha: string;
  tipo: 'ENTRADA' | 'SALIDA' | 'AJUSTE';
  producto: string;
  cantidad: number;
  referencia: string;
  responsable: string;
}

export interface MovimientoRegistrado {
  mensaje: string;
  producto: string;
  cantidad: number;
  stockActual: number;
}

export interface ProductoVendido {
  codigo: string;
  nombre: string;
  cantidad: number;
  importe: number;
}

export interface VentaResumen {
  idVenta: number;
  hora: string;
  atendio: string;
  total: number;
}

export interface Reporte {
  fecha: string;
  cantidadVentas: number;
  ingresos: number;
  unidadesVendidas: number;
  productosVendidos: ProductoVendido[];
  ventas: VentaResumen[];
  productosEnAlerta: Producto[];
}
