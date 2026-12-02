'use strict';
let citaEnGestion = null;
let accionCita = null;

async function cargarAgenda() {
    const tbody = document.getElementById('agendaCuerpo');
    tbody.innerHTML = '<tr><td colspan="6" class="text-center py-4">Cargando agenda…</td></tr>';
    try {
        agendaCitas = await apiJson('/citas');
        renderizarAgenda();
    } catch (error) { tbody.innerHTML = `<tr><td colspan="6" class="text-danger">${escapeHtml(error.message)}</td></tr>`; }
}
function renderizarAgenda() {
    const fecha = document.getElementById('agendaFecha').value;
    const estado = document.getElementById('agendaEstado').value;
    const citas = agendaCitas.filter(c => (!fecha || c.fechaDeseada === fecha) && (!estado || c.estado === estado));
    document.getElementById('agendaCantidad').textContent = `${citas.length} cita${citas.length === 1 ? "" : "s"}`;
    document.getElementById('agendaCuerpo').innerHTML = citas.map(c => {
        let acciones = '';
        if (puede('recepcion') && c.estado === 'PENDIENTE') acciones += `<button class="btn btn-sm btn-primary" onclick="aceptarCitaTrabajador(${c.id})">Confirmar</button>`;
        if (puede('recepcion') && ['PENDIENTE','CONFIRMADA'].includes(c.estado)) acciones += `<button class="btn btn-sm btn-outline-danger" onclick="rechazarCitaTrabajador(${c.id})">Rechazar</button>`;
        if (puede('recepcion') && c.estado === 'CONFIRMADA') acciones += `<button class="btn btn-sm btn-primary" onclick="atenderCita(${c.id})">Recibir y abrir orden</button>`;
        if (c.ordenTrabajoId) acciones += `<button class="btn btn-sm btn-outline-secondary" onclick="imprimirOrden(${c.ordenTrabajoId})">Ver orden</button>`;
        return `<tr><td><strong>${escapeHtml(c.codigoTicket)}</strong><small class="d-block text-muted">${escapeHtml(c.fechaDeseada)} · ${escapeHtml(c.horaConfirmada || c.turnoDeseado)}</small></td>
            <td>${escapeHtml(c.placa)}<small class="d-block text-muted">${escapeHtml(c.vehiculoDescripcion)}</small></td>
            <td>${escapeHtml(c.nombreCliente)}</td><td>${escapeHtml(c.motivoFalla)}</td><td><span class="badge bg-light text-dark border">${escapeHtml(etiqueta(c.estado))}</span></td>
            <td><div class="d-flex flex-wrap gap-2">${acciones || '<span class="text-muted">Sin acciones pendientes</span>'}</div></td></tr>`;
    }).join('') || '<tr><td colspan="6" class="text-center py-4 text-muted">No hay citas para los filtros seleccionados.</td></tr>';
}
function abrirGestionCita(id, accion) {
    citaEnGestion = id; accionCita = accion;
    document.getElementById('gestionCitaTitulo').textContent = accion === 'confirmar' ? 'Confirmar cita de atención' : 'Rechazar solicitud';
    const fecha = document.getElementById('gestionCitaFecha');
    fecha.min = fechaHoy(); fecha.value = agendaCitas.find(c => c.id === id)?.fechaDeseada || fechaHoy();
    if (fecha.value < fechaHoy()) fecha.value = fechaHoy();
    document.getElementById('gestionCitaFechaGrupo').classList.toggle('d-none', accion !== 'confirmar');
    fecha.required = accion === 'confirmar';
    document.getElementById('gestionCitaHoraGrupo').classList.toggle('d-none', accion !== 'confirmar');
    document.getElementById('gestionCitaHora').required = accion === 'confirmar';
    document.getElementById('gestionCitaMensaje').value = '';
    document.getElementById('gestionCitaError').textContent = '';
    bootstrap.Modal.getOrCreateInstance(document.getElementById('modalGestionCita')).show();
}
async function guardarGestionCita(event) {
    event.preventDefault();
    const button = event.submitter; button.disabled = true;
    const mensaje = document.getElementById('gestionCitaMensaje').value.trim();
    const payload = accionCita === 'confirmar' ? {fecha:document.getElementById('gestionCitaFecha').value, horaConfirmada:document.getElementById('gestionCitaHora').value, mensajeRespuesta:mensaje} : {motivoRechazo:mensaje};
    try {
        await apiJson(`/citas/${citaEnGestion}/${accionCita}`, {method:'POST', body:JSON.stringify(payload)});
        bootstrap.Modal.getInstance(document.getElementById('modalGestionCita')).hide();
        await Promise.all([cargarAgenda(), actualizarCampanaTrabajador()]);
        showToast('La solicitud se actualizó correctamente.');
    } catch (error) { document.getElementById('gestionCitaError').textContent = error.message; }
    finally { button.disabled = false; }
}
async function atenderCita(id) {
    const botones = [...document.querySelectorAll(`[onclick="atenderCita(${id})"]`)];
    botones.forEach(b => b.disabled = true);
    try {
        const orden = await apiJson(`/citas/${id}/atender`, {method:'POST'});
        document.getElementById('kanbanFiltroEstado').value = 'RECEPCION';
        document.getElementById('filtroPlacaKanban').value = '';
        await Promise.all([cargarAgenda(), cargarKanbanOTs(), actualizarCampanaTrabajador()]);
        showToast(`Vehículo recibido. Orden ${orden.codigoOT}`);
        bootstrap.Tab.getOrCreateInstance(document.getElementById('tab-kanban-btn')).show();
    } catch (error) { showToast(error.message, 'danger'); }
    finally { botones.forEach(b => b.disabled = false); }
}
async function verMovimientos(id) {
    document.getElementById('movimientosTitulo').textContent = listaRepuestosGlobal.find(r => r.id === id)?.nombre || 'Movimientos de inventario';
    const body = document.getElementById('movimientosCuerpo');
    body.innerHTML = '<tr><td colspan="6">Cargando movimientos…</td></tr>';
    bootstrap.Modal.getOrCreateInstance(document.getElementById('modalMovimientos')).show();
    try {
        const movimientos = await apiJson(`/repuestos/${id}/movimientos`);
        body.innerHTML = movimientos.map(m => `<tr><td>${escapeHtml(new Date(m.fecha).toLocaleString('es-PE'))}</td><td>${escapeHtml(etiqueta(m.tipo))}</td><td>${m.cantidad > 0 ? '+' : ''}${escapeHtml(m.cantidad)}</td><td>${escapeHtml(m.stockAnterior)} → ${escapeHtml(m.stockPosterior)}</td><td>${escapeHtml(m.usuario)}</td><td>${m.ordenTrabajoId ? `<button class="btn btn-sm btn-link" onclick="imprimirOrden(${m.ordenTrabajoId})">Ver orden</button>` : escapeHtml(m.motivo)}</td></tr>`).join('') || '<tr><td colspan="6" class="text-center text-muted">Aún no hay movimientos registrados. Los saldos anteriores se conservan y los nuevos movimientos quedan auditados.</td></tr>';
    } catch (error) { body.innerHTML = `<tr><td colspan="6" class="text-danger">${escapeHtml(error.message)}</td></tr>`; }
}
