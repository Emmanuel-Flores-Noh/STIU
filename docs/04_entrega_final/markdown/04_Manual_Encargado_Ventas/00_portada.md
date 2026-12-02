<style>
/* Tablas: ancho de página y filas sin partir */
table { width: 100%; margin-left: 0; table-layout: auto; font-size: 9.5pt; line-height: 1.4; }
th, td { padding: 5pt 7pt; }
td code { font-size: 8.5pt; overflow-wrap: anywhere; }
tr { page-break-inside: avoid; }
/* Capturas: tamaño moderado y siempre junto a su pie de figura */
img { max-height: 3.3in; max-width: 88%; margin: 1em auto 0.4em; box-shadow: 0 0 0 1px #e2e8f0; border-radius: 4px; }
p:has(> img) { page-break-after: avoid; break-after: avoid; margin-bottom: 0; }
p:has(> img) + p { text-align: center; font-size: 9pt; color: #64748b; margin-bottom: 1.4em; }
h2, h3 { page-break-after: avoid; break-after: avoid; }
h3 { margin-top: 1.2em; }
p, li { orphans: 3; widows: 3; }
</style>

# Manual del encargado de ventas

**Sistema de Trazabilidad e Inventarios UADY (STIU) · Sistema 2: Registro de Ventas del Proveedor**

Guía de uso para el personal que registra las ventas de mercancía a las tiendas de la Universidad Autónoma de Yucatán.

## Ficha del documento

| Concepto | Detalle |
| --- | --- |
| Documento | Manual del encargado de ventas |
| Sistema documentado | Sistema 2: aplicación de escritorio del proveedor (`sistema-cliente`) |
| Dirigido a | Encargados de ventas (usuarios con rol Proveedor) |
| Versión del software | v1.0.1 |
| Versión del manual | 1.0 |
| Fecha | 1 de diciembre de 2026 |
| Elaborado por | Andre |
| Revisado por | Adrian |

## Control de versiones

| Versión | Fecha | Cambios | Responsable |
| --- | --- | --- | --- |
| 0.1 | 30 de noviembre de 2026 | Boceto inicial con la estructura y los mensajes de error. | Andre |
| 0.2 | 1 de diciembre de 2026 | Rediseño detallado y estructuración de vistas de pantalla. | Andre |
| 1.0 | 1 de diciembre de 2026 | Versión final integrada con capturas de pantalla y validación funcional. | Andre / Revisó: Adrian |

<div style="page-break-before: always;"></div>

## Contenido

1. Introducción
2. Antes de empezar
3. Abrir la aplicación
4. Conozca la ventana principal
5. Consultar y filtrar el inventario
6. Registrar una venta
7. Consultar y guardar el código QR
8. Consultar el historial de precios
9. Actualizar las listas
10. Mensajes del sistema
11. Solución de problemas
12. Glosario

