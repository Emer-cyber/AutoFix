'use strict';
const API_BASE = '/api/v1';
let currentUser = null;
let authToken = sessionStorage.getItem('autofix_jwt') || localStorage.getItem('autofix_jwt');
let contextoCliente = {};
let listaOTsGlobal = [], listaRepuestosGlobal = [], listaVehiculosGlobal = [], listaClientesGlobal = [], listaMecanicosGlobal = [];
let agendaCitas = [];
let actualizadorTaller = null;
let peticionesActivas = 0;
const formulariosEnEnvio = new Set();

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
}
function moneda(value) { return new Intl.NumberFormat('es-PE', {style:'currency', currency:'PEN'}).format(value || 0); }
function getAuthHeaders() {
    return {'Content-Type':'application/json', ...(authToken ? {Authorization:`Bearer ${authToken}`} : {})};
}
function leerUsuarioGuardado() { return sessionStorage.getItem('autofix_user') || localStorage.getItem('autofix_user'); }
function limpiarSesion() {
    for (const storage of [localStorage, sessionStorage]) {
        storage.removeItem('autofix_jwt'); storage.removeItem('autofix_user');
    }
    authToken = null; currentUser = null;
}
function guardarSesion(token, usuario, recordar) {
    limpiarSesion(); authToken = token; currentUser = usuario;
    const storage = recordar ? localStorage : sessionStorage;
    storage.setItem('autofix_jwt', token); storage.setItem('autofix_user', JSON.stringify(usuario));
}
async function apiFetch(url, options = {}) {
    peticionesActivas++;
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 15000);
    try {
        const response = await fetch(url, {...options, headers:{...getAuthHeaders(), ...options.headers}, signal:controller.signal});
        if (response.status === 401 && !url.endsWith('/autenticacion/login') && authToken) {
            limpiarSesion(); detenerActualizaciones(); actualizarNavbarAuth(); volverAlPortal();
            showToast('La sesión expiró. Inicie sesión nuevamente.', 'warning');
        }
        return response;
    } catch (error) {
        throw new Error(error.name === 'AbortError' ? 'El servidor tardó demasiado. Inténtelo nuevamente.' : 'No se pudo conectar con el taller. Revise la conexión.');
    } finally { clearTimeout(timeout); peticionesActivas--; liberarFormularios(); }
}
async function apiJson(path, options) {
    const response = await apiFetch(API_BASE + path, options);
    const body = response.status === 204 ? null : await response.json();
    if (!response.ok) throw new Error(body?.mensaje || Object.values(body?.detalles || {}).join('. ') || 'No se pudo completar la operación');
    return body;
}
function consultarPortal(placa, documento) {
    return apiJson('/portal/seguimiento', {method:'POST', body:JSON.stringify({placa, documento})});
}
function puede(accion) {
    const roles = {gestionar:['ADMIN','JEFE_TALLER'], tecnico:['ADMIN','JEFE_TALLER','MECANICO'],
        recepcion:['ADMIN','JEFE_TALLER','CAJERO'], leer:['ADMIN','JEFE_TALLER','MECANICO','CAJERO']};
    return !!currentUser && (roles[accion] || []).includes(currentUser.rol);
}
function aplicarPermisosUI() {
    const reglas = {
        gestionar:['abrirModalNuevoRepuesto','abrirModalReabastecer','abrirModalNuevoMecanico','toggleEstadoMecanico','abrirModalEditarVehiculo'],
        recepcion:['abrirModalNuevaOT','abrirModalNuevoVehiculo','abrirModalNuevoCliente','aceptarCitaTrabajador','rechazarCitaTrabajador','atenderCita']
    };
    for (const [accion, handlers] of Object.entries(reglas)) {
        for (const handler of handlers) document.querySelectorAll(`[onclick*="${handler}("]`).forEach(button => button.classList.toggle('d-none', !puede(accion)));
    }
}
function detenerActualizaciones() { clearInterval(actualizadorTaller); actualizadorTaller = null; }
async function cargarDatosTaller() {
    if (!puede('leer')) throw new Error('Las cuentas de cliente consultan con placa y documento en el portal.');
    await Promise.all([cargarKanbanOTs(), cargarVehiculosYClientes(), cargarMecanicos(), cargarRepuestos(), actualizarCampanaTrabajador()]);
    actualizarKPIs(); aplicarPermisosUI(); detenerActualizaciones();
    actualizadorTaller = setInterval(() => {
        if (currentUser && !document.hidden) actualizarCampanaTrabajador();
    }, 20000);
}
async function inicializarApp() {
    try {
        if (authToken) {
            const perfil = await apiJson('/autenticacion/perfil');
            if (!['ADMIN','JEFE_TALLER','MECANICO','CAJERO'].includes(perfil.rol)) limpiarSesion();
        }
        cargarEstadoAuth();
        if (authToken) await cargarDatosTaller();
    } catch (error) { limpiarSesion(); actualizarNavbarAuth(); volverAlPortal(); showToast(error.message, 'danger'); }
    document.querySelectorAll('input[type="date"][data-fecha-futura]').forEach(input => input.min = fechaHoy());
}
function fechaHoy() {
    const fecha = new Date();
    return `${fecha.getFullYear()}-${String(fecha.getMonth()+1).padStart(2,'0')}-${String(fecha.getDate()).padStart(2,'0')}`;
}
function consultarHistorialPorVehiculo(id) {
    const vehiculo = listaVehiculosGlobal.find(v => v.id === id);
    if (vehiculo) consultarHistorialDirecto(vehiculo.placa);
}
function imprimirOrden(id) { const pagina = window.open(`/orden.html?id=${encodeURIComponent(id)}`, '_blank'); if (pagina) pagina.opener = null; }

function liberarFormularios() {
    if (peticionesActivas > 0) return;
    for (const form of formulariosEnEnvio) {
        delete form.dataset.enviando; form.removeAttribute('aria-busy');
        form.querySelectorAll('button[type="submit"]').forEach(button => button.disabled = false);
    }
    formulariosEnEnvio.clear();
}
document.addEventListener('submit', event => {
    const form = event.target;
    if (!(form instanceof HTMLFormElement)) return;
    if (form.dataset.enviando === 'true') { event.preventDefault(); event.stopImmediatePropagation(); return; }
    form.dataset.enviando = 'true'; form.setAttribute('aria-busy','true'); formulariosEnEnvio.add(form);
    queueMicrotask(() => {
        if (peticionesActivas === 0) liberarFormularios();
        else form.querySelectorAll('button[type="submit"]').forEach(button => button.disabled = true);
    });
}, true);
