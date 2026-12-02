'use strict';
const texto = (id,value) => document.getElementById(id).textContent = value ?? 'No registrado';
const soles = value => new Intl.NumberFormat('es-PE',{style:'currency',currency:'PEN'}).format(value || 0);
async function cargarOrdenImprimible() {
    const token = sessionStorage.getItem('autofix_jwt') || localStorage.getItem('autofix_jwt');
    const id = new URLSearchParams(location.search).get('id');
    if (!token || !/^\d+$/.test(id || '')) throw new Error('Abra esta orden desde una sesión del taller.');
    async function obtener(path) {
        const res = await fetch('/api/v1/'+path,{headers:{Authorization:'Bearer '+token}});
        if (!res.ok) throw new Error('No se pudo cargar la orden. Verifique su sesión y sus permisos.');
        return res.json();
    }
    const orden = await obtener('ordenes-trabajo/'+id);
    const [vehiculo,cliente] = await Promise.all([obtener('vehiculos/'+orden.vehiculoId),obtener('clientes/'+orden.clienteId)]);
    texto('codigo',orden.codigoOT); texto('estadoOrden',etiqueta(orden.estado));
    texto('cliente',cliente.nombre+' '+(cliente.apellido || '')); texto('contacto','Documento: '+cliente.dniRuc+' · Teléfono: '+(cliente.telefono || 'No registrado'));
    texto('vehiculo',vehiculo.placa+' · '+vehiculo.marca+' '+vehiculo.modelo); texto('kilometraje',(vehiculo.kilometraje || 0).toLocaleString('es-PE')+' km · '+(vehiculo.combustible || 'Combustible no registrado'));
    texto('fechas','Ingreso: '+new Date(orden.fechaIngreso).toLocaleString('es-PE')+(orden.fechaSalida ? '\nEntrega: '+new Date(orden.fechaSalida).toLocaleString('es-PE') : ''));
    texto('tecnico','Técnico: '+nombreTecnico(orden.nombreMecanico, 'Pendiente de asignación')); texto('motivo',orden.fallaReportada); texto('diagnostico',orden.diagnosticoTecnico || 'Diagnóstico pendiente');
    const filas = [...(orden.servicios || []).map(s => [s.descripcion,1,s.costo]),...(orden.repuestosUsados || []).map(r => [r.nombreRepuesto,r.cantidad,r.subtotal])];
    const body=document.getElementById('detalle');
    for (const valores of filas) { const row=document.createElement('tr'); valores.forEach((valor,index)=>{const cell=document.createElement('td');cell.textContent=index===2?soles(valor):String(valor);if(index>0)cell.className='text-end';row.appendChild(cell);});body.appendChild(row); }
    texto('manoObra',soles(orden.costoManoObra)); texto('repuestos',soles(orden.totalRepuestos)); texto('total',soles(orden.costoTotal));
    document.getElementById('documentoOrden').hidden=false; texto('estado',''); document.title=orden.codigoOT+' · AutoFix Pro';
    const button=document.getElementById('imprimir');button.disabled=false;button.addEventListener('click',()=>window.print());
}
document.addEventListener('DOMContentLoaded',()=>cargarOrdenImprimible().catch(error=>texto('estado',error.message)));
