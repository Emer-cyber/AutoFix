function showToast(mensaje, tipo = 'success') {
    const container = document.getElementById('toastContainer');
    const toastId = 'toast-' + Date.now();
    const bgClass = tipo === 'success' ? 'bg-success text-white' :
                    tipo === 'danger' ? 'bg-danger text-white' :
                    tipo === 'warning' ? 'bg-warning text-dark' : 'bg-primary text-white';

    const icon = tipo === 'success' ? 'fa-circle-check' :
                 tipo === 'danger' ? 'fa-triangle-exclamation' :
                 tipo === 'warning' ? 'fa-circle-exclamation' : 'fa-info-circle';

    const html = `
        <div id="${escapeHtml(toastId)}" class="toast align-items-center ${escapeHtml(bgClass)} border-0 shadow-lg mb-2" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body fw-semibold">
                    <i class="fa-solid ${escapeHtml(icon)} me-2"></i> ${escapeHtml(mensaje)}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>
    `;
    container.insertAdjacentHTML('beforeend', html);
    const toastEl = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastEl, { delay: 4000 });
    toast.show();
    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
}

// ========================================================
// KPIS & RESUMEN SUPERIOR
// ========================================================
function actualizarKPIs() {
    // 1. Vehículos en Taller (OTs activas no entregadas ni canceladas)
    const otsActivas = listaOTsGlobal.filter(ot => ot.estado !== 'ENTREGADO' && ot.estado !== 'CANCELADO');
    document.getElementById('kpiVehiculosTaller').textContent = otsActivas.length;
    document.getElementById('kpiOtsAbiertasSub').textContent = `${otsActivas.length} en flujo de taller`;

    // 2. En Reparación activa
    const enReparacion = listaOTsGlobal.filter(ot => ot.estado === 'EN_REPARACION');
    document.getElementById('kpiEnReparacion').textContent = enReparacion.length;

    // 3. Alertas de Stock Bajo
    const alertas = listaRepuestosGlobal.filter(r => r.stock <= r.stockMinimo);
    document.getElementById('kpiAlertasStock').textContent = alertas.length;
    const badgeAlertasNav = document.getElementById('badgeAlertasNav');
    if (alertas.length > 0) {
        badgeAlertasNav.textContent = alertas.length;
        badgeAlertasNav.classList.remove('d-none');
    } else {
        badgeAlertasNav.classList.add('d-none');
    }

    // 4. Facturación en Curso / Total
    const totalFacturable = otsActivas.reduce((acc, ot) => acc + (ot.costoTotal || 0), 0);
    document.getElementById('kpiFacturacionTotal').textContent = moneda(totalFacturable);
    document.getElementById('kpiLiquidadoSub').textContent = 'Entregado: ' + moneda(listaOTsGlobal.filter(o => o.estado === 'ENTREGADO').reduce((s,o) => s + o.costoTotal, 0));
}

// ========================================================
// MÓDULO 1: TABLERO KANBAN DE ÓRDENES DE TRABAJO (OT)
// ========================================================
async function cargarKanbanOTs() {
    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo`);
        if (!res.ok) throw new Error('Error al consultar órdenes de trabajo');
        listaOTsGlobal = await res.json();
        renderizarKanban(listaOTsGlobal);
        aplicarPermisosUI();
        actualizarKPIs();
    } catch (err) {
        console.error('Error cargando Kanban:', err);
    }
}

function renderizarKanban(ordenes) {
    const filtro = document.getElementById('kanbanFiltroEstado')?.value || '';
    document.getElementById('tableroOrdenes')?.classList.toggle('is-filtered', !!filtro);
    ordenes = filtrarOrdenesTablero(ordenes, document.getElementById('filtroPlacaKanban')?.value || '', filtro);
    for (const col of document.querySelectorAll('.kanban-col')) {
        const estado = {'RECEPCION':'recepcion','DIAGNOSTICO':'diagnostico','EN_REPARACION':'reparacion','FINALIZADO':'finalizado','ENTREGADO':'entregado'}[filtro];
        col.classList.toggle('oculta-por-filtro', !!estado && !col.classList.contains('kanban-col-' + estado));
    }
    const colRecepcion = document.getElementById('cardsRecepcion');
    const colDiagnostico = document.getElementById('cardsDiagnostico');
    const colReparacion = document.getElementById('cardsReparacion');
    const colFinalizado = document.getElementById('cardsFinalizado');
    const colEntregado = document.getElementById('cardsEntregado');

    colRecepcion.innerHTML = '';
    colDiagnostico.innerHTML = '';
    colReparacion.innerHTML = '';
    colFinalizado.innerHTML = '';
    colEntregado.innerHTML = '';

    let cRec = 0, cDiag = 0, cRep = 0, cFin = 0, cEnt = 0;

    ordenes.forEach(ot => {
        const cardHtml = crearCardOT(ot);
        switch (ot.estado) {
            case 'RECEPCION':
                colRecepcion.insertAdjacentHTML('beforeend', cardHtml);
                cRec++;
                break;
            case 'DIAGNOSTICO':
                colDiagnostico.insertAdjacentHTML('beforeend', cardHtml);
                cDiag++;
                break;
            case 'EN_REPARACION':
            case 'PRUEBA_RUTA':
                colReparacion.insertAdjacentHTML('beforeend', cardHtml);
                cRep++;
                break;
            case 'FINALIZADO':
                colFinalizado.insertAdjacentHTML('beforeend', cardHtml);
                cFin++;
                break;
            case 'ENTREGADO':
            case 'CANCELADO':
                colEntregado.insertAdjacentHTML('beforeend', cardHtml);
                cEnt++;
                break;
            default:
                colRecepcion.insertAdjacentHTML('beforeend', cardHtml);
                cRec++;
        }
    });

    document.getElementById('countColRecepcion').textContent = cRec;
    document.getElementById('countColDiagnostico').textContent = cDiag;
    document.getElementById('countColReparacion').textContent = cRep;
    document.getElementById('countColFinalizado').textContent = cFin;
    document.getElementById('countColEntregado').textContent = cEnt;
    const total = listaOTsGlobal.length;
    document.getElementById('totalOtsBadge').textContent = ordenes.length === total ? (total === 1 ? '1 orden' : `${total} órdenes`) : `${ordenes.length} de ${total} órdenes`;
}

function crearCardOT(ot) {
    const id = escapeHtml(ot.id);
    const mecanico = ot.nombreMecanico ? ot.nombreMecanico.split('(')[0].trim() : 'Técnico pendiente de asignación';
    const codigo = escapeHtml(ot.codigoOT || 'Orden de trabajo');
    let acciones = '';
    if (ot.estado === 'RECEPCION' && puede('tecnico')) {
        acciones = `<button type="button" class="btn ot-action-assign" onclick="abrirModalAsignarMecanico(${id})"><i class="fa-solid fa-user-plus" aria-hidden="true"></i> Asignar técnico</button>`;
    } else if (['DIAGNOSTICO','EN_REPARACION','PRUEBA_RUTA'].includes(ot.estado) && puede('tecnico')) {
        acciones = `<button type="button" class="btn ot-action-secondary" onclick="abrirModalAgregarServicio(${id})"><i class="fa-solid fa-wrench" aria-hidden="true"></i> Servicio</button><button type="button" class="btn ot-action-secondary" onclick="abrirModalAgregarRepuesto(${id})"><i class="fa-solid fa-boxes-stacked" aria-hidden="true"></i> Repuesto</button>`;
    } else if (ot.estado === 'FINALIZADO' && puede('recepcion')) {
        acciones = `<button type="button" class="btn ot-action-deliver" onclick="entregarOTDirecto(${id})"><i class="fa-solid fa-circle-check" aria-hidden="true"></i> Registrar entrega</button>`;
    }
    const estado = ot.estado === 'CANCELADO' ? '<span class="ot-state-note">Cancelada</span>' : ot.estado === 'PRUEBA_RUTA' ? '<span class="ot-state-note">Control de calidad</span>' : '';
    return `<article class="ot-card" id="card-ot-${id}" aria-label="Orden ${codigo}">
        <div class="ot-card-heading"><span class="badge-placa">${escapeHtml(ot.placaVehiculo || 'Sin placa')}</span>${estado}</div>
        <span class="ot-code">${codigo}</span>
        <h3 class="ot-customer">${escapeHtml(ot.nombreCliente || 'Cliente general')}</h3>
        <p class="ot-technician"><i class="fa-solid fa-user-gear" aria-hidden="true"></i> ${escapeHtml(mecanico)}</p>
        <p class="ot-description" title="${escapeHtml(ot.fallaReportada || '')}">${escapeHtml(ot.fallaReportada || 'Mantenimiento del vehículo')}</p>
        <div class="ot-total"><span>Total de la orden</span><strong>${escapeHtml(moneda(ot.costoTotal))}</strong></div>
        ${acciones ? `<div class="ot-quick-actions">${acciones}</div>` : ''}
        <footer class="ot-card-footer"><button type="button" class="btn ot-open" onclick="verDetalleOT(${id})">Ver orden <i class="fa-solid fa-arrow-right" aria-hidden="true"></i></button><button type="button" class="btn ot-print" onclick="imprimirOrden(${id})" aria-label="Imprimir orden ${codigo}" title="Imprimir orden"><i class="fa-solid fa-print" aria-hidden="true"></i></button></footer>
    </article>`;
}

function filtrarOrdenesTablero(ordenes, busqueda = '', etapa = '') {
    const normalizar = valor => String(valor || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('es');
    const consulta = normalizar(busqueda).trim();
    return ordenes.filter(orden => {
        const coincideEtapa = !etapa || orden.estado === etapa || etapa === 'EN_REPARACION' && orden.estado === 'PRUEBA_RUTA' || etapa === 'ENTREGADO' && orden.estado === 'CANCELADO';
        const texto = [orden.placaVehiculo, orden.codigoOT, orden.nombreCliente].map(normalizar).join(' ');
        return coincideEtapa && (!consulta || texto.includes(consulta));
    });
}

function filtrarKanban() { renderizarKanban(listaOTsGlobal); }

// ========================================================
// APERTURA DE NUEVA ORDEN DE TRABAJO
// ========================================================
function abrirModalNuevaOT() {
    const selectVehiculo = document.getElementById('otSelectVehiculo');
    selectVehiculo.innerHTML = '<option value="">Seleccione vehículo...</option>';

    listaVehiculosGlobal.forEach(v => {
        selectVehiculo.innerHTML += `
            <option value="${escapeHtml(v.id)}">Placa: ${escapeHtml(v.placa)} - ${escapeHtml(v.marca)} ${escapeHtml(v.modelo)} (${escapeHtml(v.kilometraje)} km)</option>
        `;
    });

    document.getElementById('formNuevaOT').reset();
    new bootstrap.Modal(document.getElementById('modalNuevaOT')).show();
}

async function guardarNuevaOT(event) {
    event.preventDefault();
    const vehiculoId = document.getElementById('otSelectVehiculo').value;
    const falla = document.getElementById('otFallaReportada').value;
    const fecha = document.getElementById('otFechaEstimada').value || null;
    const obs = document.getElementById('otObservaciones').value;

    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                vehiculoId: parseInt(vehiculoId),
                fallaReportada: falla,
                fechaEstimadaEntrega: fecha ? fecha + ':00' : null,
                observaciones: obs
            })
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al abrir la orden');
        }

        const nuevaOT = await res.json();
        showToast(`Orden ${nuevaOT.codigoOT} registrada con éxito`, 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalNuevaOT')).hide();
        await cargarKanbanOTs();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// ASIGNACIÓN DE MECÁNICO TÉCNICO
// ========================================================
function abrirModalAsignarMecanico(otId) {
    document.getElementById('asignarOtId').value = otId;
    const select = document.getElementById('selectMecanicoResponsable');
    select.innerHTML = '<option value="">Seleccione mecánico activo...</option>';

    listaMecanicosGlobal.filter(m => m.activo).forEach(m => {
        select.innerHTML += `
            <option value="${escapeHtml(m.id)}">${escapeHtml(m.nombre)} ${escapeHtml(m.apellido)} - Esp: ${escapeHtml(etiqueta(m.especialidad))}</option>
        `;
    });

    document.getElementById('formAsignarMecanico').reset();
    document.getElementById('asignarOtId').value = otId;
    new bootstrap.Modal(document.getElementById('modalAsignarMecanico')).show();
}

async function guardarAsignacionMecanico(event) {
    event.preventDefault();
    const otId = document.getElementById('asignarOtId').value;
    const mecanicoId = document.getElementById('selectMecanicoResponsable').value;
    const diag = document.getElementById('asignarDiagnosticoInicial').value;

    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/${otId}/asignar-mecanico`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                mecanicoId: parseInt(mecanicoId),
                diagnosticoInicial: diag
            })
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al asignar mecánico');
        }

        showToast('Mecánico asignado. La orden pasó a diagnóstico.', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalAsignarMecanico')).hide();
        await cargarKanbanOTs();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// CARGA DE MANO DE OBRA / SERVICIO
// ========================================================
function abrirModalAgregarServicio(otId) {
    document.getElementById('servicioOtId').value = otId;
    document.getElementById('formAgregarServicio').reset();
    document.getElementById('servicioOtId').value = otId;
    new bootstrap.Modal(document.getElementById('modalAgregarServicio')).show();
}

async function guardarServicioManoObra(event) {
    event.preventDefault();
    const otId = document.getElementById('servicioOtId').value;
    const desc = document.getElementById('servicioDescripcion').value;
    const costo = document.getElementById('servicioCosto').value;

    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/${otId}/servicios`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                descripcion: desc,
                costo: parseFloat(costo)
            })
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al agregar servicio');
        }

        showToast('Servicio cargado a la orden exitosamente', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalAgregarServicio')).hide();
        await cargarKanbanOTs();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// CONSUMO DE REPUESTO EN LA OT (Descuento automático)
// ========================================================
function abrirModalAgregarRepuesto(otId) {
    document.getElementById('repuestoOtId').value = otId;
    const select = document.getElementById('selectRepuestoCatalogo');
    select.innerHTML = '<option value="">Seleccione pieza del almacén...</option>';

    listaRepuestosGlobal.forEach(r => {
        select.innerHTML += `
            <option value="${escapeHtml(r.id)}" data-stock="${escapeHtml(r.stock)}" data-precio="${escapeHtml(r.precioVenta)}">
                ${escapeHtml(r.nombre)} (Stock: ${escapeHtml(r.stock)}) - S/ ${escapeHtml(r.precioVenta)}
            </option>
        `;
    });

    document.getElementById('formAgregarRepuesto').reset();
    document.getElementById('infoStockRepuesto').textContent = '';
    document.getElementById('repuestoOtId').value = otId;
    new bootstrap.Modal(document.getElementById('modalAgregarRepuesto')).show();
}

function actualizarInfoRepuestoSeleccionado() {
    const select = document.getElementById('selectRepuestoCatalogo');
    const opt = select.selectedOptions[0];
    if (opt && opt.value) {
        const stock = opt.getAttribute('data-stock');
        const precio = opt.getAttribute('data-precio');
        document.getElementById('infoStockRepuesto').textContent = `Disponibles en almacén: ${stock} unid. | Precio Unit: S/ ${precio}`;
    } else {
        document.getElementById('infoStockRepuesto').textContent = '';
    }
}

async function guardarRepuestoEnOT(event) {
    event.preventDefault();
    const otId = document.getElementById('repuestoOtId').value;
    const repuestoId = document.getElementById('selectRepuestoCatalogo').value;
    const cant = document.getElementById('repuestoCantidad').value;

    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/${otId}/repuestos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                repuestoId: parseInt(repuestoId),
                cantidad: parseInt(cant)
            })
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al cargar repuesto');
        }

        showToast('Repuesto asignado y stock descontado del inventario', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalAgregarRepuesto')).hide();
        await cargarKanbanOTs();
        await cargarRepuestos(); // actualizar stock en pestaña 2
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// FICHA DETALLADA / LIQUIDACIÓN DE ORDEN
// ========================================================
async function verDetalleOT(otId) {
    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/${otId}`);
        if (!res.ok) throw new Error('No se pudo cargar la orden');
        const ot = await res.json();

        document.getElementById('detCodigoOT').textContent = ot.codigoOT;
        document.getElementById('detEstadoBadge').textContent = etiqueta(ot.estado);
        document.getElementById('detPlaca').textContent = ot.placaVehiculo || 'S/P';
        document.getElementById('detCliente').textContent = ot.nombreCliente || '---';
        document.getElementById('detMecanico').textContent = nombreTecnico(ot.nombreMecanico);
        document.getElementById('detFechaIngreso').textContent = ot.fechaIngreso ? ot.fechaIngreso.replace('T', ' ').substring(0, 16) : '---';
        document.getElementById('detFalla').textContent = ot.fallaReportada || '---';
        document.getElementById('detDiagnostico').textContent = ot.diagnosticoTecnico || 'Pendiente de diagnóstico técnico.';

        // Renderizar tabla de servicios
        const tbodyServ = document.getElementById('detTbodyServicios');
        tbodyServ.innerHTML = '';
        if (ot.servicios && ot.servicios.length > 0) {
            ot.servicios.forEach(s => {
                tbodyServ.innerHTML += `
                    <tr>
                        <td>${escapeHtml(s.descripcion)}</td>
                        <td class="text-end fw-semibold">S/ ${escapeHtml(s.costo.toFixed(2))}</td>
                    </tr>
                `;
            });
        } else {
            tbodyServ.innerHTML = '<tr><td colspan="2" class="text-muted small">Sin servicios de mano de obra registrados</td></tr>';
        }
        document.getElementById('detSubtotalManoObra').textContent = `S/ ${(ot.costoManoObra || 0).toFixed(2)}`;

        // Renderizar tabla de repuestos
        const tbodyRep = document.getElementById('detTbodyRepuestos');
        tbodyRep.innerHTML = '';
        if (ot.repuestosUsados && ot.repuestosUsados.length > 0) {
            ot.repuestosUsados.forEach(r => {
                tbodyRep.innerHTML += `
                    <tr>
                        <td>${escapeHtml(r.nombreRepuesto)}</td>
                        <td class="text-center">${escapeHtml(r.cantidad)}</td>
                        <td class="text-end">S/ ${escapeHtml(r.precioUnitario.toFixed(2))}</td>
                        <td class="text-end fw-semibold">S/ ${escapeHtml(r.subtotal.toFixed(2))}</td>
                    </tr>
                `;
            });
        } else {
            tbodyRep.innerHTML = '<tr><td colspan="4" class="text-muted small">Sin repuestos consumidos</td></tr>';
        }
        document.getElementById('detSubtotalRepuestos').textContent = `S/ ${(ot.totalRepuestos || 0).toFixed(2)}`;
        document.getElementById('detCostoTotal').textContent = `S/ ${(ot.costoTotal || 0).toFixed(2)}`;

        // Botones de acción según estado
        const contenedorBotones = document.getElementById('detBotonesAccion');
        contenedorBotones.innerHTML = '';

        if (['DIAGNOSTICO','EN_REPARACION','PRUEBA_RUTA'].includes(ot.estado) && puede('tecnico')) {
            contenedorBotones.innerHTML = `
                <button class="btn btn-outline-primary btn-sm" onclick="bootstrap.Modal.getInstance(document.getElementById('modalDetalleOT')).hide(); abrirModalAgregarServicio(${escapeHtml(ot.id)});">
                    <i class="fa-solid fa-plus me-1"></i> Añadir Servicio
                </button>
                <button class="btn btn-outline-success btn-sm" onclick="bootstrap.Modal.getInstance(document.getElementById('modalDetalleOT')).hide(); abrirModalAgregarRepuesto(${escapeHtml(ot.id)});">
                    <i class="fa-solid fa-plus me-1"></i> Añadir Repuesto
                </button>
                <button class="btn btn-primary btn-sm fw-bold" onclick="liquidarOTModal(${escapeHtml(ot.id)})">
                    <i class="fa-solid fa-calculator me-1"></i> Liquidar y Finalizar
                </button>
            `;
        } else if (ot.estado === 'FINALIZADO' && puede('recepcion')) {
            contenedorBotones.innerHTML = `
                <span class="text-success fw-bold"><i class="fa-solid fa-check-circle me-1"></i> Orden Finalizada y Lista para Pago</span>
                <button class="btn btn-success btn-sm fw-bold" onclick="entregarOTModal(${escapeHtml(ot.id)})">
                    <i class="fa-solid fa-car-side me-1"></i> Registrar Salida / Entregar Vehículo
                </button>
            `;
        } else if (ot.estado === 'ENTREGADO') {
            contenedorBotones.innerHTML = `
                <span class="badge bg-secondary p-2"><i class="fa-solid fa-lock me-1"></i> Vehículo Entregado al Cliente (Orden Cerrada)</span>
            `;
        }

        new bootstrap.Modal(document.getElementById('modalDetalleOT')).show();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

async function liquidarOTDirecto(otId) {
    if (!confirm('¿Desea liquidar y finalizar la Orden de Trabajo? Se recalcularán los subtotales.')) return;
    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/${otId}/liquidar`, { method: 'POST' });
        if (!res.ok) throw new Error('Error al liquidar la orden');
        showToast('Orden de Trabajo liquidada y finalizada exitosamente', 'success');
        await cargarKanbanOTs();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

async function liquidarOTModal(otId) {
    await liquidarOTDirecto(otId);
    bootstrap.Modal.getInstance(document.getElementById('modalDetalleOT')).hide();
}

async function entregarOTDirecto(otId) {
    if (!confirm('¿Confirmar entrega del vehículo al cliente? Se fijará la fecha de salida.')) return;
    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/${otId}/entregar`, { method: 'POST' });
        if (!res.ok) throw new Error('Error al entregar el vehículo');
        showToast('Vehículo entregado al cliente satisfactoriamente', 'success');
        await cargarKanbanOTs();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

async function entregarOTModal(otId) {
    await entregarOTDirecto(otId);
    bootstrap.Modal.getInstance(document.getElementById('modalDetalleOT')).hide();
}

// ========================================================
// MÓDULO 2: ALMACÉN & CATÁLOGO DE REPUESTOS
// ========================================================
async function cargarRepuestos() {
    try {
        const res = await apiFetch(`${API_BASE}/repuestos`);
        if (!res.ok) throw new Error('Error al consultar repuestos');
        listaRepuestosGlobal = await res.json();
        renderizarTablaRepuestos(listaRepuestosGlobal);
        aplicarPermisosUI();
        aplicarPermisosUI();
        actualizarKPIs();
    } catch (err) {
        console.error('Error cargando repuestos:', err);
    }
}

function renderizarTablaRepuestos(repuestos) {
    const tbody = document.getElementById('tbodyRepuestos');
    tbody.innerHTML = '';

    if (repuestos.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" class="text-center py-4 text-muted">No se encontraron repuestos registrados</td></tr>';
        return;
    }

    repuestos.forEach(r => {
        let stockBadge = '<span class="badge badge-stock-ok px-2 py-1">Óptimo</span>';
        if (r.stock <= r.stockMinimo) {
            stockBadge = '<span class="badge badge-stock-critical px-2 py-1"><i class="fa-solid fa-triangle-exclamation"></i> Bajo Mínimo</span>';
        } else if (r.stock <= r.stockMinimo * 2) {
            stockBadge = '<span class="badge badge-stock-warning px-2 py-1">Moderado</span>';
        }

        tbody.innerHTML += `
            <tr>
                <td class="fw-bold font-monospace text-primary">${escapeHtml(r.codigoOEM || 'S/C')}</td>
                <td class="fw-semibold text-dark">${escapeHtml(r.nombre)}</td>
                <td><span class="badge bg-light text-secondary border">${escapeHtml(etiqueta(r.categoria))}</span></td>
                <td>${escapeHtml(r.marca || 'Genérica')}</td>
                <td class="text-center">
                    <span class="fs-6 fw-bold ${escapeHtml(r.stock <= r.stockMinimo ? 'text-danger' : 'text-dark')}">${escapeHtml(r.stock)}</span>
                    <div class="small">${stockBadge}</div>
                </td>
                <td class="text-center text-muted fw-semibold">${escapeHtml(r.stockMinimo)}</td>
                <td class="text-end fw-bold text-dark">S/ ${escapeHtml(r.precioVenta.toFixed(2))}</td>
                <td class="small text-muted"><i class="fa-solid fa-location-dot me-1"></i>${escapeHtml(r.ubicacionAlmacen || 'General')}</td>
                <td class="text-center">
                    <button class="btn btn-sm btn-outline-success" onclick="abrirModalReabastecer(${escapeHtml(r.id)})" title="Ingreso de Stock">
                        <i class="fa-solid fa-plus"></i> Reabastecer
                    </button>
                <button class="btn btn-sm btn-outline-secondary mt-1" onclick="verMovimientos(${escapeHtml(r.id)})"><i class="fa-solid fa-list me-1"></i> Movimientos</button></td>
            </tr>
        `;
    });
}

function filtrarTablaRepuestos() {
    const texto = document.getElementById('busquedaRepuesto').value.toLowerCase().trim();
    const categoria = document.getElementById('filtroCategoriaRepuesto').value;

    let resultado = listaRepuestosGlobal;

    if (categoria) {
        resultado = resultado.filter(r => r.categoria === categoria);
    }
    if (texto) {
        resultado = resultado.filter(r =>
            (r.nombre && r.nombre.toLowerCase().includes(texto)) ||
            (r.codigoOEM && r.codigoOEM.toLowerCase().includes(texto)) ||
            (r.marca && r.marca.toLowerCase().includes(texto))
        );
    }
    renderizarTablaRepuestos(resultado);
}

function filtrarRepuestosAlertas() {
    const alertas = listaRepuestosGlobal.filter(r => r.stock <= r.stockMinimo);
    renderizarTablaRepuestos(alertas);
    showToast(`Mostrando ${alertas.length} repuestos con stock crítico`, 'warning');
}

function abrirModalNuevoRepuesto() {
    document.getElementById('formNuevoRepuesto').reset();
    new bootstrap.Modal(document.getElementById('modalNuevoRepuesto')).show();
}

async function guardarNuevoRepuesto(event) {
    event.preventDefault();
    const payload = {
        codigoOEM: document.getElementById('repCodigo').value || null,
        categoria: document.getElementById('repCategoria').value,
        nombre: document.getElementById('repNombre').value,
        marca: document.getElementById('repMarca').value || null,
        ubicacion: document.getElementById('repUbicacion').value || null,
        stockInicial: parseInt(document.getElementById('repStock').value),
        stockMinimo: parseInt(document.getElementById('repStockMin').value),
        precioVenta: parseFloat(document.getElementById('repPrecio').value),
        costoCompra: parseFloat(document.getElementById('repCosto').value) || 0.00
    };

    try {
        const res = await apiFetch(`${API_BASE}/repuestos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al guardar repuesto');
        }
        showToast('Repuesto guardado en catálogo', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalNuevoRepuesto')).hide();
        await cargarRepuestos();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

function abrirModalReabastecer(id, nombre) {
    nombre = listaRepuestosGlobal.find(r => r.id === id)?.nombre || "Repuesto";
    document.getElementById('reabastecerRepuestoId').value = id;
    document.getElementById('reabastecerNombre').textContent = nombre;
    document.getElementById('reabastecerCantidad').value = 5;
    new bootstrap.Modal(document.getElementById('modalReabastecerStock')).show();
}

async function guardarReabastecimiento(event) {
    event.preventDefault();
    const id = document.getElementById('reabastecerRepuestoId').value;
    const cant = document.getElementById('reabastecerCantidad').value;

    try {
        const res = await apiFetch(`${API_BASE}/repuestos/${id}/ingreso-stock`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ cantidad: parseInt(cant) })
        });
        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al reabastecer');
        }
        showToast(`Stock reabastecido (+${cant} unidades)`, 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalReabastecerStock')).hide();
        await cargarRepuestos();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// MÓDULO 3: CLIENTES & VEHÍCULOS
// ========================================================
async function cargarVehiculosYClientes() {
    try {
        const [resVeh, resCli] = await Promise.all([
            apiFetch(`${API_BASE}/vehiculos`),
            apiFetch(`${API_BASE}/clientes`)
        ]);
        if (!resVeh.ok || !resCli.ok) throw new Error('Error al cargar vehículos o clientes');

        listaVehiculosGlobal = await resVeh.json();
        listaClientesGlobal = await resCli.json();

        // Mapear mapa de clientes para mostrar nombre en tabla vehículos
        const mapaClientes = {};
        listaClientesGlobal.forEach(c => {
            mapaClientes[c.id] = `${c.nombre} ${c.apellido || ''}`.trim();
        });

        // Renderizar tabla vehículos
        const tbodyVeh = document.getElementById('tbodyVehiculos');
        tbodyVeh.innerHTML = '';
        const esAdmin = currentUser && (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER');

        listaVehiculosGlobal.forEach(v => {
            let btnEditarHtml = '';
            if (esAdmin) {
                btnEditarHtml = `
                    <button class="btn btn-xs btn-outline-warning ms-1" onclick="abrirModalEditarVehiculo(${escapeHtml(v.id)})" title="Editar Ficha Técnica (Solo Administrador)">
                        <i class="fa-solid fa-pen-to-square"></i> Editar
                    </button>
                `;
            }

            tbodyVeh.innerHTML += `
                <tr>
                    <td><span class="badge-placa">${escapeHtml(v.placa)}</span></td>
                    <td class="fw-semibold text-dark">${escapeHtml(v.marca)} ${escapeHtml(v.modelo)}</td>
                    <td>${escapeHtml(v.anio || '---')}</td>
                    <td><i class="fa-solid fa-gauge me-1 text-muted"></i>${escapeHtml((v.kilometraje || 0).toLocaleString())} km</td>
                    <td class="small text-secondary">${escapeHtml(mapaClientes[v.clienteId] || 'ID: ' + v.clienteId)}</td>
                    <td class="text-center">
                        <button class="btn btn-xs btn-outline-info" onclick="consultarHistorialPorVehiculo(${escapeHtml(v.id)})" title="Ver Historial Clínico">
                            <i class="fa-solid fa-clock-rotate-left"></i> Historial
                        </button>
                        ${btnEditarHtml}
                    </td>
                </tr>
            `;
        });

        // Renderizar tabla clientes
        const tbodyCli = document.getElementById('tbodyClientes');
        tbodyCli.innerHTML = '';
        listaClientesGlobal.forEach(c => {
            tbodyCli.innerHTML += `
                <tr>
                    <td class="font-monospace fw-bold text-dark">${escapeHtml(c.dniRuc)}</td>
                    <td class="fw-semibold text-primary">${escapeHtml(c.nombre)} ${escapeHtml(c.apellido || '')}</td>
                    <td class="small text-muted">${escapeHtml(c.telefono || '---')}</td>
                </tr>
            `;
        });
    } catch (err) {
        console.error('Error cargando vehículos y clientes:', err);
    }
}

function abrirModalNuevoVehiculo() {
    const select = document.getElementById('vehSelectCliente');
    select.innerHTML = '<option value="">Seleccione cliente propietario...</option>';
    listaClientesGlobal.forEach(c => {
        select.innerHTML += `<option value="${escapeHtml(c.id)}">${escapeHtml(c.dniRuc)} - ${escapeHtml(c.nombre)} ${escapeHtml(c.apellido || '')}</option>`;
    });

    document.getElementById('formNuevoVehiculo').reset();
    new bootstrap.Modal(document.getElementById('modalNuevoVehiculo')).show();
}

async function guardarNuevoVehiculo(event) {
    event.preventDefault();
    const payload = {
        placa: document.getElementById('vehPlaca').value,
        marca: document.getElementById('vehMarca').value,
        modelo: document.getElementById('vehModelo').value,
        anio: parseInt(document.getElementById('vehAnio').value) || null,
        color: document.getElementById('vehColor').value || null,
        kilometraje: parseInt(document.getElementById('vehKm').value) || 0,
        numeroVin: document.getElementById('vehVin').value || null,
        clienteId: parseInt(document.getElementById('vehSelectCliente').value)
    };

    try {
        const res = await apiFetch(`${API_BASE}/vehiculos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ ...payload, combustible: document.getElementById('vehiculoCombustible').value })
        });
        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al registrar vehículo');
        }
        showToast('Vehículo registrado exitosamente', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalNuevoVehiculo')).hide();
        await cargarVehiculosYClientes();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

function abrirModalEditarVehiculo(vehiculoId) {
    const esAdmin = currentUser && (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER');
    if (!esAdmin) {
        showToast('Acceso denegado: Solo el Administrador / Jefe de Taller puede modificar la ficha vehicular', 'danger');
        return;
    }

    const veh = listaVehiculosGlobal.find(v => v.id === vehiculoId);
    if (!veh) {
        showToast('Vehículo no encontrado', 'warning');
        return;
    }

    document.getElementById('editVehId').value = veh.id;
    document.getElementById('editVehPlaca').value = veh.placa;
    document.getElementById('editVehMarca').value = veh.marca || '';
    document.getElementById('editVehModelo').value = veh.modelo || '';
    document.getElementById('editVehAnio').value = veh.anio || '';
    document.getElementById('editVehColor').value = veh.color || '';
    document.getElementById('editVehKm').value = veh.kilometraje || 0;
    document.getElementById('editVehVin').value = veh.numeroVin || '';
    document.getElementById('editVehCombustible').value = veh.combustible || '';
    document.getElementById('editVehKm').min = veh.kilometraje || 0;

    new bootstrap.Modal(document.getElementById('modalEditarVehiculo')).show();
}

async function guardarEdicionVehiculo(event) {
    event.preventDefault();
    const esAdmin = currentUser && (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER');
    if (!esAdmin) {
        showToast('Acceso denegado: Solo el Administrador / Jefe de Taller puede modificar la ficha vehicular', 'danger');
        return;
    }

    const vehId = document.getElementById('editVehId').value;
    const payload = {
        marca: document.getElementById('editVehMarca').value.trim(),
        modelo: document.getElementById('editVehModelo').value.trim(),
        anio: parseInt(document.getElementById('editVehAnio').value),
        color: document.getElementById('editVehColor').value.trim() || null,
        kilometraje: parseInt(document.getElementById('editVehKm').value),
        numeroVin: document.getElementById('editVehVin').value.trim() || null,
        combustible: document.getElementById('editVehCombustible').value || null
    };

    try {
        const res = await apiFetch(`${API_BASE}/vehiculos/${vehId}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al actualizar datos del vehículo');
        }

        showToast('Ficha técnica del vehículo actualizada exitosamente', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalEditarVehiculo')).hide();
        await cargarVehiculosYClientes();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

function abrirModalNuevoCliente() {
    document.getElementById('formNuevoCliente').reset();
    new bootstrap.Modal(document.getElementById('modalNuevoCliente')).show();
}

async function guardarNuevoCliente(event) {
    event.preventDefault();
    const payload = {
        dniRuc: document.getElementById('cliDni').value,
        nombre: document.getElementById('cliNombre').value,
        apellido: document.getElementById('cliApellido').value,
        telefono: document.getElementById('cliTelefono').value,
        email: document.getElementById('cliEmail').value,
        direccion: document.getElementById('cliDireccion').value
    };

    try {
        const res = await apiFetch(`${API_BASE}/clientes`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al registrar cliente');
        }
        showToast('Cliente registrado exitosamente', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalNuevoCliente')).hide();
        await cargarVehiculosYClientes();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// MÓDULO 4: PERSONAL TÉCNICO / MECÁNICOS
// ========================================================
async function cargarMecanicos() {
    try {
        const res = await apiFetch(`${API_BASE}/mecanicos`);
        if (!res.ok) throw new Error('Error al cargar mecánicos');
        listaMecanicosGlobal = await res.json();
        renderizarRosterMecanicos(listaMecanicosGlobal);
        aplicarPermisosUI();
    } catch (err) {
        console.error('Error cargando mecánicos:', err);
    }
}

function renderizarRosterMecanicos(mecanicos) {
    const roster = document.getElementById('rosterMecanicos');
    roster.innerHTML = '';

    mecanicos.forEach(m => {
        const estadoBadge = m.activo ?
            '<span class="badge bg-success-subtle text-success border border-success-subtle"><i class="fa-solid fa-circle-check me-1"></i> Disponible</span>' :
            '<span class="badge bg-danger-subtle text-danger border border-danger-subtle"><i class="fa-solid fa-circle-xmark me-1"></i> Inactivo</span>';

        roster.innerHTML += `
            <div class="col-12 col-sm-6 col-xl-3">
                <div class="card p-3 border shadow-sm rounded-3 bg-white h-100">
                    <div class="d-flex align-items-center justify-content-between mb-2">
                        <div class="d-flex align-items-center gap-2">
                            <div class="bg-primary-subtle text-primary p-2 rounded-circle">
                                <i class="fa-solid fa-user-gear"></i>
                            </div>
                            <div>
                                <h6 class="fw-bold mb-0 text-dark">${escapeHtml(m.nombre)} ${escapeHtml(m.apellido)}</h6>
                                <span class="badge bg-light text-secondary border small">${escapeHtml(etiqueta(m.especialidad))}</span>
                            </div>
                        </div>
                    </div>
                    <div class="small text-muted mb-2">
                        <div><i class="fa-solid fa-phone me-1"></i> ${escapeHtml(m.telefono || 'Sin teléfono')}</div>
                        <div class="text-truncate"><i class="fa-solid fa-envelope me-1"></i> ${escapeHtml(m.email || 'Sin correo')}</div>
                    </div>
                    <div class="d-flex align-items-center justify-content-between mt-auto pt-2 border-top">
                        ${estadoBadge}
                        <button class="btn btn-xs ${escapeHtml(m.activo ? 'btn-outline-danger' : 'btn-outline-success')}" onclick="toggleEstadoMecanico(${escapeHtml(m.id)}, ${escapeHtml(m.activo)})">
                            ${escapeHtml(m.activo ? 'Desactivar' : 'Activar')}
                        </button>
                    </div>
                </div>
            </div>
        `;
    });
}

function abrirModalNuevoMecanico() {
    document.getElementById('formNuevoMecanico').reset();
    new bootstrap.Modal(document.getElementById('modalNuevoMecanico')).show();
}

async function guardarNuevoMecanico(event) {
    event.preventDefault();
    const payload = {
        usuarioId: null,
        nombre: document.getElementById('mecNombre').value,
        apellido: document.getElementById('mecApellido').value,
        especialidad: document.getElementById('mecEspecialidad').value,
        telefono: document.getElementById('mecTelefono').value,
        email: document.getElementById('mecEmail').value
    };

    try {
        const res = await apiFetch(`${API_BASE}/mecanicos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Error al registrar mecánico');
        }
        showToast('Mecánico registrado exitosamente', 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalNuevoMecanico')).hide();
        await cargarMecanicos();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

async function toggleEstadoMecanico(id, estadoActual) {
    try {
        const res = await apiFetch(`${API_BASE}/mecanicos/${id}/estado`, {
            method: 'PATCH',
            headers: getAuthHeaders(),
            body: JSON.stringify({ activo: !estadoActual })
        });
        if (!res.ok) throw new Error('Error al cambiar estado del mecánico');
        showToast(`Mecánico marcado como ${!estadoActual ? 'Disponible' : 'Inactivo'}`, 'info');
        await cargarMecanicos();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// MÓDULO 5: HISTORIAL CLÍNICO VEHICULAR
// ========================================================
function consultarHistorialDirecto(placa) {
    document.getElementById('inputHistorialPlaca').value = placa;
    document.getElementById('tab-historial-btn').click();
    consultarHistorialVehicular();
}

async function consultarHistorialVehicular() {
    const placa = document.getElementById('inputHistorialPlaca').value.toUpperCase().trim();
    if (!placa) {
        showToast('Ingrese una placa para consultar', 'warning');
        return;
    }

    try {
        const res = await apiFetch(`${API_BASE}/ordenes-trabajo/historial/placa/${placa}`);
        if (!res.ok) throw new Error('No se pudo consultar el historial');
        const ots = await res.json();

        const container = document.getElementById('resultadoHistorialContainer');
        container.classList.remove('d-none');
        document.getElementById('historialPlacaBadge').textContent = placa;
        document.getElementById('historialTotalOts').textContent = `${ots.length} Órdenes de Trabajo`;

        const timeline = document.getElementById('historialTimeline');
        timeline.innerHTML = '';

        if (ots.length === 0) {
            timeline.innerHTML = '<div class="alert alert-warning">No se registran órdenes previas para esta placa.</div>';
            return;
        }

        ots.forEach(ot => {
            const fechaStr = ot.fechaIngreso ? ot.fechaIngreso.replace('T', ' ').substring(0, 16) : '---';
            const repuestosStr = (ot.repuestosUsados && ot.repuestosUsados.length > 0) ?
                ot.repuestosUsados.map(r => `${r.cantidad}x ${r.nombreRepuesto}`).join(', ') : 'Ninguno';

            timeline.innerHTML += `
                <div class="card mb-3 border shadow-sm p-3 bg-white">
                    <div class="d-flex align-items-center justify-content-between mb-2">
                        <span class="ot-code fs-6"><i class="fa-solid fa-file-invoice me-1"></i> ${escapeHtml(ot.codigoOT)}</span>
                        <span class="badge bg-dark">${escapeHtml(etiqueta(ot.estado))}</span>
                    </div>
                    <div class="small text-muted mb-1"><i class="fa-solid fa-calendar me-1"></i> Fecha de Ingreso: ${escapeHtml(fechaStr)}</div>
                    <div class="fw-semibold text-dark mb-1"><i class="fa-solid fa-triangle-exclamation text-warning me-1"></i> Motivo: ${escapeHtml(ot.fallaReportada)}</div>
                    <div class="small text-secondary mb-2"><i class="fa-solid fa-stethoscope text-info me-1"></i> Diagnóstico: ${escapeHtml(ot.diagnosticoTecnico || 'Sin diagnóstico registrado')}</div>
                    <div class="small text-muted mb-2"><i class="fa-solid fa-boxes-stacked me-1"></i> Repuestos aplicados: ${escapeHtml(repuestosStr)}</div>
                    <div class="d-flex align-items-center justify-content-between pt-2 border-top">
                        <span class="small text-muted">Técnico: ${escapeHtml(nombreTecnico(ot.nombreMecanico))}</span>
                        <span class="fw-bold text-success fs-6">Total: S/ ${escapeHtml((ot.costoTotal || 0).toFixed(2))}</span>
                    </div>
                </div>
            `;
        });
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// ========================================================
// MÓDULO DE CITAS Y NOTIFICACIONES DE TALLER & CLIENTE
// ========================================================
