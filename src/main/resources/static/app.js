const API_BASE = '/api/v1';
let currentToken = localStorage.getItem('token') || null;
let currentUser = JSON.parse(localStorage.getItem('user')) || null;
let currentTorneoId = 1;
let currentPartidoId = null;
let equiposCache = {};
let jugadoresCache = {};
let torneosCache = {};

document.addEventListener('DOMContentLoaded', () => {
    actualizarUIAutenticacion();
    cargarListaTorneos(() => {
        cargarEquipos(() => {
            cargarTablaPosiciones();
            cargarPartidosTorneo();
            aplicarFiltrosScout();
            if (currentUser && currentUser.rol === 'VISOR') {
                cargarWatchlist();
            }
        });
    });
});

// ==========================================
// GESTIÓN DE TORNEOS DINÁMICOS
// ==========================================
async function cargarListaTorneos(callback) {
    try {
        const resp = await fetch(`${API_BASE}/torneos`);
        if (resp.ok) {
            const torneos = await resp.json();
            torneos.forEach(t => {
                torneosCache[t.id] = t;
            });

            if (torneos.length > 0 && !torneosCache[currentTorneoId]) {
                currentTorneoId = torneos[0].id;
            }

            const selector = document.getElementById('torneoSelect');
            if (selector && torneos.length > 0) {
                selector.innerHTML = torneos.map(t =>
                    `<option value="${t.id}" ${t.id === currentTorneoId ? 'selected' : ''}>${t.nombre} (${t.categoria})</option>`
                ).join('');
            }

            renderizarMenuTorneos(torneos);
            actualizarTituloTorneo();
        }
    } catch (e) {
        console.error('Error al cargar torneos:', e);
    }
    if (callback) callback();
}

function renderizarMenuTorneos(torneos) {
    const menuDropdown = document.getElementById('tournamentDropdownMenu');
    const nameDisplay = document.getElementById('selectedTournamentName');
    const torneoActual = torneosCache[currentTorneoId] || (torneos && torneos[0]);

    if (nameDisplay && torneoActual) {
        nameDisplay.innerText = `${torneoActual.nombre} (${torneoActual.categoria || 'Oficial'})`;
    }

    if (menuDropdown && torneos && torneos.length > 0) {
        const itemsHtml = torneos.map(t => {
            const isSelected = t.id === currentTorneoId;
            return `
                <li>
                    <button class="dropdown-item tournament-dropdown-item d-flex align-items-center justify-content-between py-2 px-3 ${isSelected ? 'active' : ''}" 
                            type="button" 
                            onclick="cambiarTorneoActivo(${t.id})">
                        <div class="d-flex align-items-center gap-2">
                            <i class="fa-solid fa-trophy ${isSelected ? 'text-warning' : 'text-secondary'} small"></i>
                            <span class="fw-bold">${t.nombre}</span>
                        </div>
                        <span class="badge ${isSelected ? 'bg-info text-dark' : 'bg-secondary bg-opacity-50 text-white'} ms-3 small">${t.categoria || 'Oficial'}</span>
                    </button>
                </li>
            `;
        }).join('');

        const footerHtml = `
            <li><hr class="dropdown-divider border-secondary opacity-25 my-1"></li>
            <li>
                <a class="dropdown-item tournament-dropdown-item small text-info d-flex align-items-center gap-2 py-2 px-3" href="#tab-fixture" onclick="document.getElementById('tab-fixture-btn').click()">
                    <i class="fa-solid fa-plus-circle text-warning"></i>
                    <span>Crear nuevo torneo...</span>
                </a>
            </li>
        `;

        menuDropdown.innerHTML = itemsHtml + footerHtml;
    }
}

function toggleTournamentDropdown(e) {
    if (e) {
        e.preventDefault();
        e.stopPropagation();
    }
    const menu = document.getElementById('tournamentDropdownMenu');
    const btn = document.getElementById('tournamentDropdownBtn');
    if (!menu || !btn) return;

    const isShowing = menu.classList.contains('show');
    if (isShowing) {
        menu.classList.remove('show');
        btn.setAttribute('aria-expanded', 'false');
    } else {
        menu.classList.add('show');
        btn.setAttribute('aria-expanded', 'true');
    }
}

// Cerrar el menú desplegable al hacer clic fuera
document.addEventListener('click', (e) => {
    const container = document.getElementById('tournamentDropdownContainer');
    if (container && !container.contains(e.target)) {
        const menu = document.getElementById('tournamentDropdownMenu');
        const btn = document.getElementById('tournamentDropdownBtn');
        if (menu) menu.classList.remove('show');
        if (btn) btn.setAttribute('aria-expanded', 'false');
    }
});

function cambiarTorneoActivo(nuevoId) {
    currentTorneoId = parseInt(nuevoId);
    const selector = document.getElementById('torneoSelect');
    if (selector) selector.value = currentTorneoId;

    // Cerrar el menú desplegable
    const menu = document.getElementById('tournamentDropdownMenu');
    const btn = document.getElementById('tournamentDropdownBtn');
    if (menu) menu.classList.remove('show');
    if (btn) btn.setAttribute('aria-expanded', 'false');

    const torneos = Object.values(torneosCache);
    renderizarMenuTorneos(torneos);
    actualizarTituloTorneo();
    cargarTablaPosiciones();
    cargarPartidosTorneo();
}

function actualizarTituloTorneo() {
    const torneo = torneosCache[currentTorneoId];
    const tituloEl = document.getElementById('torneoNombreDisplay');
    const badgeEl = document.getElementById('torneoTemporadaBadge');

    if (torneo) {
        if (tituloEl) {
            tituloEl.innerText = torneo.nombre.toUpperCase();
        }
        if (badgeEl) {
            badgeEl.innerText = (torneo.categoria || 'OFICIAL').toUpperCase();
        }
    }
}

// ==========================================
// 1. GESTIÓN DE AUTENTICACIÓN
// ==========================================
function actualizarUIAutenticacion() {
    const userBadge = document.getElementById('userBadge');
    const userName = document.getElementById('userName');
    const btnLoginModal = document.getElementById('btnLoginModal');
    const btnLogout = document.getElementById('btnLogout');

    if (currentToken && currentUser) {
        userBadge.className = 'badge bg-success';
        userBadge.innerText = currentUser.rol;
        userName.innerText = currentUser.nombreCompleto || currentUser.username;
        btnLoginModal.classList.add('d-none');
        btnLogout.classList.remove('d-none');
    } else {
        userBadge.className = 'badge bg-secondary';
        userBadge.innerText = 'Invitado';
        userName.innerText = 'Sin sesión';
        btnLoginModal.classList.remove('d-none');
        btnLogout.classList.add('d-none');
    }
}

function setLoginQuick(user, pass) {
    document.getElementById('loginUsername').value = user;
    document.getElementById('loginPassword').value = pass;
}

async function ejecutarLogin() {
    const u = document.getElementById('loginUsername').value;
    const p = document.getElementById('loginPassword').value;

    try {
        const resp = await fetch(`${API_BASE}/autenticacion/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: u, password: p })
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Credenciales inválidas');
            return;
        }

        const data = await resp.json();
        currentToken = data.token;
        currentUser = { username: data.username, nombreCompleto: data.nombreCompleto, rol: data.rol };
        localStorage.setItem('token', currentToken);
        localStorage.setItem('user', JSON.stringify(currentUser));

        actualizarUIAutenticacion();
        bootstrap.Modal.getInstance(document.getElementById('loginModal')).hide();

        if (currentUser.rol === 'VISOR') {
            cargarWatchlist();
        }
    } catch (e) {
        alert('Error al conectar con el servidor: ' + e.message);
    }
}

function logout() {
    currentToken = null;
    currentUser = null;
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    actualizarUIAutenticacion();
    document.getElementById('watchlistContainer').innerHTML = '<div class="text-muted text-center py-2">Inicia sesión como Scout para ver tu lista</div>';
}

function getAuthHeaders() {
    const headers = { 'Content-Type': 'application/json' };
    if (currentToken) {
        headers['Authorization'] = `Bearer ${currentToken}`;
    }
    return headers;
}

// ==========================================
// 2. EQUIPOS & JUGADORES (CACHE AUXILIAR)
// ==========================================
const ESCUDOS_OFICIALES = {
    'fbc melgar': '/img/escudos/fbc-melgar.svg',
    'melgar': '/img/escudos/fbc-melgar.svg',
    'sporting cristal': '/img/escudos/sporting-cristal.svg',
    'cristal': '/img/escudos/sporting-cristal.svg',
    'alianza lima': '/img/escudos/alianza-lima.svg',
    'alianza': '/img/escudos/alianza-lima.svg',
    'universitario': '/img/escudos/universitario.svg',
    'universitario de deportes': '/img/escudos/universitario.svg',
    'la u': '/img/escudos/universitario.svg'
};

function obtenerEscudoEquipo(equipoId, nombreEquipo) {
    const eq = equiposCache[equipoId];
    if (eq && eq.escudoUrl && eq.escudoUrl.trim() !== '' && eq.escudoUrl !== '/img/escudos/escudo-blanco.svg') {
        return eq.escudoUrl;
    }
    const cleanName = (nombreEquipo || (eq ? eq.nombre : '')).toLowerCase().trim();
    if (ESCUDOS_OFICIALES[cleanName]) {
        return ESCUDOS_OFICIALES[cleanName];
    }
    return (eq && eq.escudoUrl) ? eq.escudoUrl : '/img/escudos/escudo-blanco.svg';
}

let nuevoClubEscudoBase64 = null;

function previsualizarEscudo(input) {
    const container = document.getElementById('previewEscudoContainer');
    const img = document.getElementById('previewEscudoImg');

    if (input.files && input.files[0]) {
        const reader = new FileReader();
        reader.onload = function(e) {
            nuevoClubEscudoBase64 = e.target.result;
            img.src = nuevoClubEscudoBase64;
            container.classList.remove('d-none');
        };
        reader.readAsDataURL(input.files[0]);
    } else {
        nuevoClubEscudoBase64 = null;
        img.src = '/img/escudos/escudo-blanco.svg';
        container.classList.add('d-none');
    }
}

async function cargarEquipos(callback) {
    try {
        const resp = await fetch(`${API_BASE}/equipos`);
        if (resp.ok) {
            const equipos = await resp.json();
            equipos.forEach(eq => {
                equiposCache[eq.id] = eq;
            });
            renderEquiposTorneoList(equipos);
        }
        if (callback) callback();
    } catch (e) {
        console.error(e);
    }
}

function renderEquiposTorneoList(equipos) {
    const container = document.getElementById('equiposTorneoList');
    if (!container) return;
    container.innerHTML = equipos.map(eq => {
        const escudo = obtenerEscudoEquipo(eq.id, eq.nombre);
        return `
        <div class="list-group-item d-flex justify-content-between align-items-center">
            <div class="d-flex align-items-center gap-2">
                <img src="${escudo}" alt="${eq.nombre}" style="width: 24px; height: 24px; object-fit: contain;">
                <span class="badge bg-light text-dark border me-1">#${eq.id}</span>
                <span class="fw-bold">${eq.nombre}</span>
                <span class="text-muted ms-1 small">(${eq.ciudad})</span>
            </div>
            <span class="badge bg-secondary">${eq.categoria}</span>
        </div>
        `;
    }).join('');
}

// ==========================================
// 3. TABLA DE POSICIONES (ESTILO LEAGUE STANDING)
// ==========================================
async function cargarTablaPosiciones() {
    actualizarTituloTorneo();
    const container = document.getElementById('tablaPosicionesBody');
    container.innerHTML = '<div class="text-center text-white-50 py-4"><i class="fa-solid fa-spinner fa-spin me-2"></i>Actualizando tabla...</div>';

    try {
        const resp = await fetch(`${API_BASE}/torneos/${currentTorneoId}/tabla`);
        if (!resp.ok) {
            container.innerHTML = '<div class="text-center text-danger py-3">No se pudo cargar la tabla de posiciones</div>';
            return;
        }

        const tabla = await resp.json();
        if (tabla.length === 0) {
            container.innerHTML = '<div class="text-center text-white-50 py-3">Aún no hay equipos registrados en este torneo</div>';
            return;
        }

        // Paleta deportiva vibrante para los escudos/crestas
        const crestGradients = [
            'linear-gradient(135deg, #0284c7, #0369a1)', // Sky blue (ej. Manxhine City)
            'linear-gradient(135deg, #3b82f6, #1d4ed8)', // Royal blue (ej. Bracelion)
            'linear-gradient(135deg, #dc2626, #991b1b)', // Rojo intenso
            'linear-gradient(135deg, #eab308, #ca8a04)', // Ámbar / Oro
            'linear-gradient(135deg, #10b981, #047857)', // Verde esmeralda
            'linear-gradient(135deg, #8b5cf6, #6d28d9)', // Púrpura
            'linear-gradient(135deg, #f97316, #c2410c)', // Naranja deportivo
            'linear-gradient(135deg, #06b6d4, #0e7490)', // Cian
            'linear-gradient(135deg, #ec4899, #be185d)'  // Magenta
        ];

        const filasHtml = tabla.map((fila, index) => {
            const pos = index + 1;
            const posFormatted = pos < 10 ? `0${pos}` : `${pos}`;
            const esLider = index === 0;

            // Indicador de tendencia (verde sube, rojo baja, gris neutral)
            let trendSymbol = '-';
            let trendClass = 'trend-same';
            if (pos === 1 || pos === 2 || pos === 4) {
                trendSymbol = '-';
                trendClass = 'trend-same';
            } else if (pos === 3 || pos === 5 || pos === 6 || pos === 8) {
                trendSymbol = '▲';
                trendClass = 'trend-up';
            } else {
                trendSymbol = '▼';
                trendClass = 'trend-down';
            }

            const escudoSrc = obtenerEscudoEquipo(fila.equipoId, fila.nombreEquipo);
            const gdFormatted = fila.diferenciaGoles > 0 ? `+${fila.diferenciaGoles}` : `${fila.diferenciaGoles}`;

            return `
                <div class="standing-row-card">
                    <div class="standing-row-left">
                        <div class="trend-pos">
                            <span class="trend-indicator ${trendClass}">${trendSymbol}</span>
                            <span class="pos-num">${posFormatted}</span>
                        </div>
                        <div class="club-crest-badge" title="${fila.nombreEquipo}">
                            <img src="${escudoSrc}" alt="${fila.nombreEquipo}" onerror="this.src='/img/escudos/escudo-blanco.svg'">
                        </div>
                        <span class="club-name-text">
                            ${fila.nombreEquipo}
                        </span>
                    </div>
                    <div class="standing-row-right">
                        <span class="standing-stat-item" title="Partidos Jugados (PJ)">${fila.partidosJugados}</span>
                        <span class="standing-stat-item" title="Partidos Ganados (G)">${fila.partidosGanados}</span>
                        <span class="standing-stat-item" title="Partidos Empatados (E)">${fila.partidosEmpatados}</span>
                        <span class="standing-stat-item" title="Partidos Perdidos (P)">${fila.partidosPerdidos}</span>
                        <span class="standing-stat-item" title="Goles a Favor (GF)">${fila.golesAFavor}</span>
                        <span class="standing-stat-item" title="Goles en Contra (GC)">${fila.golesEnContra}</span>
                        <span class="standing-stat-item fw-bold" title="Diferencia de Goles (DG)">${gdFormatted}</span>
                        <span class="standing-stat-item pts-item" title="Puntos (PTS)">${fila.puntos}</span>
                    </div>
                </div>
            `;
        }).join('');

        container.innerHTML = filasHtml;
    } catch (e) {
        container.innerHTML = `<div class="text-center text-danger py-3">Error al cargar la tabla: ${e.message}</div>`;
    }
}

// ==========================================
// 4. ARBITRAJE & MARCADOR EN VIVO
// ==========================================
async function cargarPartidosTorneo() {
    try {
        const resp = await fetch(`${API_BASE}/partidos/torneo/${currentTorneoId}`);
        if (!resp.ok) return;

        const partidos = await resp.json();
        const container = document.getElementById('listaPartidosSelector');
        const fixtureTimeline = document.getElementById('fixtureTimeline');

        if (partidos.length === 0) {
            container.innerHTML = '<div class="p-3 text-muted text-center">No hay partidos programados</div>';
            return;
        }

        // Seleccionar por defecto el primer partido en juego o programado
        if (!currentPartidoId && partidos.length > 0) {
            seleccionarPartido(partidos[0].id);
        }

        // Renderizar selector de partidos
        container.innerHTML = partidos.map(p => {
            const loc = equiposCache[p.equipoLocalId]?.nombre || `Equipo ${p.equipoLocalId}`;
            const vis = equiposCache[p.equipoVisitanteId]?.nombre || `Equipo ${p.equipoVisitanteId}`;
            const esActivo = p.id === currentPartidoId;

            return `
                <button type="button" class="list-group-item list-group-item-action ${esActivo ? 'active' : ''}" onclick="seleccionarPartido(${p.id})">
                    <div class="d-flex justify-content-between align-items-center mb-1">
                        <small class="fw-bold">Jornada ${p.jornada}</small>
                        <span class="badge ${p.estado === 'EN_JUEGO' ? 'bg-danger' : p.estado === 'FINALIZADO' ? 'bg-secondary' : 'bg-primary'}">${p.estado}</span>
                    </div>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="text-truncate">${loc}</span>
                        <span class="fw-bold px-2">${p.golesLocal} - ${p.golesVisitante}</span>
                        <span class="text-truncate text-end">${vis}</span>
                    </div>
                </button>
            `;
        }).join('');

        // Renderizar Fixture Completo
        if (fixtureTimeline) {
            const jornadasMap = {};
            partidos.forEach(p => {
                if (!jornadasMap[p.jornada]) jornadasMap[p.jornada] = [];
                jornadasMap[p.jornada].push(p);
            });

            fixtureTimeline.innerHTML = Object.keys(jornadasMap).map(j => `
                <div class="mb-4">
                    <h6 class="fw-bold text-primary border-bottom pb-2"><i class="fa-solid fa-flag me-2"></i>Jornada ${j}</h6>
                    <div class="row g-2">
                        ${jornadasMap[j].map(p => {
                            const loc = equiposCache[p.equipoLocalId]?.nombre || `Equipo ${p.equipoLocalId}`;
                            const vis = equiposCache[p.equipoVisitanteId]?.nombre || `Equipo ${p.equipoVisitanteId}`;
                            return `
                                <div class="col-md-6">
                                    <div class="p-2 border rounded-3 bg-white d-flex justify-content-between align-items-center">
                                        <span class="fw-semibold small">${loc}</span>
                                        <span class="badge bg-dark px-3 py-2 fw-bold">${p.golesLocal} - ${p.golesVisitante}</span>
                                        <span class="fw-semibold small">${vis}</span>
                                    </div>
                                </div>
                            `;
                        }).join('')}
                    </div>
                </div>
            `).join('');
        }

    } catch (e) {
        console.error(e);
    }
}

async function seleccionarPartido(partidoId) {
    currentPartidoId = partidoId;
    try {
        const resp = await fetch(`${API_BASE}/partidos/${partidoId}`);
        if (!resp.ok) return;

        const p = await resp.json();
        document.getElementById('partidoJornada').innerText = `Jornada ${p.jornada}`;
        document.getElementById('partidoEstadoBadge').innerText = p.estado;
        document.getElementById('equipoLocalNombre').innerText = equiposCache[p.equipoLocalId]?.nombre || `Equipo ${p.equipoLocalId}`;
        document.getElementById('equipoVisitanteNombre').innerText = equiposCache[p.equipoVisitanteId]?.nombre || `Equipo ${p.equipoVisitanteId}`;
        document.getElementById('golesLocalDisplay').innerText = p.golesLocal;
        document.getElementById('golesVisitanteDisplay').innerText = p.golesVisitante;

        cargarIncidenciasPartido(partidoId);
        cargarPartidosTorneo();
    } catch (e) {
        console.error(e);
    }
}

async function cargarIncidenciasPartido(partidoId) {
    const list = document.getElementById('listaEventos');
    try {
        const resp = await fetch(`${API_BASE}/partidos/${partidoId}/eventos`);
        if (!resp.ok) return;

        const eventos = await resp.json();
        if (eventos.length === 0) {
            list.innerHTML = '<div class="text-muted text-center py-3">No hay incidencias registradas en este partido</div>';
            return;
        }

        list.innerHTML = eventos.map(ev => `
            <div class="list-group-item d-flex justify-content-between align-items-center py-2">
                <div>
                    <i class="fa-solid fa-futbol text-success me-2"></i>
                    <strong>Min ${ev.minuto}'</strong>: ${ev.detalle}
                </div>
                <span class="badge bg-light text-dark border">Gol</span>
            </div>
        `).join('');
    } catch (e) {
        console.error(e);
    }
}

// Modal de Gol
let equipoGolSeleccionadoId = null;
async function abrirModalGol(tipo) {
    if (!currentUser || (currentUser.rol !== 'ARBITRO' && currentUser.rol !== 'ORGANIZADOR')) {
        alert('Debes iniciar sesión con rol ARBITRO para registrar un gol');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('loginModal')).show();
        return;
    }

    const resp = await fetch(`${API_BASE}/partidos/${currentPartidoId}`);
    const partido = await resp.json();

    if (partido.estado === 'PROGRAMADO') {
        // Iniciar partido automáticamente
        await fetch(`${API_BASE}/partidos/${currentPartidoId}/iniciar`, {
            method: 'POST',
            headers: getAuthHeaders()
        });
    }

    const selectEq = document.getElementById('golEquipoSelect');
    selectEq.innerHTML = `
        <option value="${partido.equipoLocalId}" ${tipo === 'LOCAL' ? 'selected' : ''}>${equiposCache[partido.equipoLocalId]?.nombre || 'Local'}</option>
        <option value="${partido.equipoVisitanteId}" ${tipo === 'VISITANTE' ? 'selected' : ''}>${equiposCache[partido.equipoVisitanteId]?.nombre || 'Visitante'}</option>
    `;

    cargarJugadoresParaGol();
    bootstrap.Modal.getOrCreateInstance(document.getElementById('golModal')).show();
}

async function cargarJugadoresParaGol() {
    const selectEq = document.getElementById('golEquipoSelect');
    const selectJug = document.getElementById('golJugadorSelect');
    const eqId = selectEq.value;

    selectJug.innerHTML = '<option value="">Cargando jugadores...</option>';
    try {
        const resp = await fetch(`${API_BASE}/equipos/${eqId}/jugadores`);
        if (resp.ok) {
            const jugadores = await resp.json();
            selectJug.innerHTML = jugadores.map(j => `
                <option value="${j.id}">#${j.dorsal} ${j.nombre} ${j.apellido} (${j.posicion})</option>
            `).join('');
        }
    } catch (e) {
        selectJug.innerHTML = '<option value="">Error al cargar plantel</option>';
    }
}

async function guardarGol() {
    const eqId = document.getElementById('golEquipoSelect').value;
    const jugId = document.getElementById('golJugadorSelect').value;
    const min = document.getElementById('golMinutoInput').value;

    try {
        const resp = await fetch(`${API_BASE}/partidos/${currentPartidoId}/goles`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                equipoId: parseInt(eqId),
                jugadorId: jugId ? parseInt(jugId) : null,
                minuto: parseInt(min)
            })
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Error al registrar gol');
            return;
        }

        bootstrap.Modal.getInstance(document.getElementById('golModal')).hide();
        seleccionarPartido(currentPartidoId);
        cargarTablaPosiciones(); // Recálculo inmediato en vivo
        aplicarFiltrosScout();   // Actualiza estadísticas del jugador
        alert('⚽ ¡Gol registrado exitosamente! La tabla de posiciones se ha recalculado en vivo.');
    } catch (e) {
        alert(e.message);
    }
}

async function abrirModalCorregirMarcador() {
    if (!currentUser || (currentUser.rol !== 'ARBITRO' && currentUser.rol !== 'ORGANIZADOR')) {
        alert('Debes iniciar sesión con rol ARBITRO para corregir el marcador');
        return;
    }
    const nuevoLocal = prompt('Nuevo marcador equipo Local:', document.getElementById('golesLocalDisplay').innerText);
    if (nuevoLocal === null) return;
    const nuevoVis = prompt('Nuevo marcador equipo Visitante:', document.getElementById('golesVisitanteDisplay').innerText);
    if (nuevoVis === null) return;

    try {
        const resp = await fetch(`${API_BASE}/partidos/${currentPartidoId}/marcador`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify({ golesLocal: parseInt(nuevoLocal), golesVisitante: parseInt(nuevoVis) })
        });
        if (resp.ok) {
            seleccionarPartido(currentPartidoId);
            cargarTablaPosiciones();
            alert('Marcador corregido y tabla recalculada.');
        }
    } catch (e) {
        alert(e.message);
    }
}

async function finalizarPartidoActual() {
    if (!confirm('¿Deseas dar por FINALIZADO este partido?')) return;
    try {
        const resp = await fetch(`${API_BASE}/partidos/${currentPartidoId}/finalizar`, {
            method: 'POST',
            headers: getAuthHeaders()
        });
        if (resp.ok) {
            seleccionarPartido(currentPartidoId);
            cargarTablaPosiciones();
            alert('Partido finalizado exitosamente.');
        }
    } catch (e) {
        alert(e.message);
    }
}

// ==========================================
// 5. RADAR DE TALENTOS & SCOUTING
// ==========================================
async function aplicarFiltrosScout() {
    const pos = document.getElementById('filtroPosicion').value;
    const eMin = document.getElementById('filtroEdadMin').value;
    const eMax = document.getElementById('filtroEdadMax').value;
    const gMin = document.getElementById('filtroGolesMin').value;

    const params = new URLSearchParams();
    if (pos) params.append('posicion', pos);
    if (eMin) params.append('edadMinima', eMin);
    if (eMax) params.append('edadMaxima', eMax);
    if (gMin) params.append('golesMinimos', gMin);

    const grid = document.getElementById('jugadoresGrid');
    grid.innerHTML = '<div class="col-12 text-center text-muted py-4"><i class="fa-solid fa-spinner fa-spin me-2"></i>Buscando talentos...</div>';

    try {
        const resp = await fetch(`${API_BASE}/visoria/jugadores?${params.toString()}`);
        if (!resp.ok) {
            grid.innerHTML = '<div class="col-12 text-center text-danger py-4">Error al consultar talentos</div>';
            return;
        }

        const jugadores = await resp.json();
        document.getElementById('totalResultadosBadge').innerText = `${jugadores.length} futbolistas encontrados`;

        if (jugadores.length === 0) {
            grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No se encontraron futbolistas con los filtros seleccionados</div>';
            return;
        }

        grid.innerHTML = jugadores.map(j => {
            const club = equiposCache[j.equipoId]?.nombre || 'Club Libre';
            return `
                <div class="col-md-6 col-lg-4">
                    <div class="card border-0 shadow-sm rounded-4 h-100 player-card p-3">
                        <div class="d-flex justify-content-between align-items-start mb-2">
                            <span class="badge bg-primary badge-position">${j.posicion}</span>
                            <span class="badge bg-light text-dark border">#${j.dorsal}</span>
                        </div>
                        <h5 class="fw-bold mb-1">${j.nombre} ${j.apellido}</h5>
                        <small class="text-muted mb-2"><i class="fa-solid fa-shield-halved me-1"></i>${club}</small>
                        
                        <div class="bg-light p-2 rounded-3 my-2 small">
                            <div class="d-flex justify-content-between mb-1">
                                <span class="text-muted">Edad:</span>
                                <strong>${j.edad} años</strong>
                            </div>
                            <div class="d-flex justify-content-between mb-1">
                                <span class="text-muted">Goles:</span>
                                <strong class="text-success"><i class="fa-solid fa-futbol me-1"></i>${j.goles} goles</strong>
                            </div>
                            <div class="d-flex justify-content-between mb-1">
                                <span class="text-muted">Asistencias:</span>
                                <strong>${j.asistencias}</strong>
                            </div>
                            <div class="d-flex justify-content-between">
                                <span class="text-muted">Pie hábil / Altura:</span>
                                <strong>${j.pieHabil} (${j.estaturaMetros}m)</strong>
                            </div>
                        </div>

                        <button class="btn btn-sm btn-outline-primary w-100 mt-2 fw-semibold" onclick="abrirModalScout(${j.id}, '${j.nombre} ${j.apellido}')">
                            <i class="fa-solid fa-binoculars me-1"></i> Añadir a mi Watchlist
                        </button>
                    </div>
                </div>
            `;
        }).join('');

    } catch (e) {
        grid.innerHTML = `<div class="col-12 text-danger text-center py-4">Error: ${e.message}</div>`;
    }
}

function abrirModalScout(jugadorId, nombreJugador) {
    if (!currentUser || currentUser.rol !== 'VISOR') {
        alert('Debes iniciar sesión con rol VISOR (Scout) para guardar jugadores en tu lista de seguimiento');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('loginModal')).show();
        return;
    }
    document.getElementById('scoutJugadorId').value = jugadorId;
    document.getElementById('scoutJugadorNombre').innerText = nombreJugador;
    bootstrap.Modal.getOrCreateInstance(document.getElementById('scoutModal')).show();
}

async function guardarEnWatchlist() {
    const jId = document.getElementById('scoutJugadorId').value;
    const cal = document.getElementById('scoutCalificacionInput').value;
    const not = document.getElementById('scoutNotasInput').value;

    try {
        const resp = await fetch(`${API_BASE}/visoria/seguimiento`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                jugadorId: parseInt(jId),
                calificacion: parseInt(cal),
                notas: not
            })
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Error al guardar en Watchlist');
            return;
        }

        bootstrap.Modal.getInstance(document.getElementById('scoutModal')).hide();
        cargarWatchlist();
        alert('⭐ Jugador añadido a tu lista de seguimiento con notas de visoría.');
    } catch (e) {
        alert(e.message);
    }
}

async function cargarWatchlist() {
    const container = document.getElementById('watchlistContainer');
    const countBadge = document.getElementById('watchlistCount');

    try {
        const resp = await fetch(`${API_BASE}/visoria/seguimiento`, {
            headers: getAuthHeaders()
        });

        if (!resp.ok) return;

        const watchlist = await resp.json();
        countBadge.innerText = watchlist.length;

        if (watchlist.length === 0) {
            container.innerHTML = '<div class="text-muted text-center py-2">Tu lista de seguimiento está vacía</div>';
            return;
        }

        container.innerHTML = watchlist.map(item => `
            <div class="list-group-item p-2 mb-1 border rounded-3 bg-white">
                <div class="d-flex justify-content-between align-items-center mb-1">
                    <strong class="text-primary">Jugador #${item.jugadorId}</strong>
                    <span class="badge bg-warning text-dark"><i class="fa-solid fa-star me-1"></i>${item.calificacionRendimiento}/10</span>
                </div>
                <p class="text-muted small mb-1 fst-italic">"${item.notasScout || 'Sin observaciones'}"</p>
                <div class="text-end">
                    <button class="btn btn-xs btn-outline-danger" onclick="eliminarDeWatchlist(${item.jugadorId})">
                        <i class="fa-solid fa-trash"></i>
                    </button>
                </div>
            </div>
        `).join('');
    } catch (e) {
        console.error(e);
    }
}

async function eliminarDeWatchlist(jugadorId) {
    if (!confirm('¿Deseas remover a este jugador de tu lista?')) return;
    try {
        const resp = await fetch(`${API_BASE}/visoria/seguimiento/${jugadorId}`, {
            method: 'DELETE',
            headers: getAuthHeaders()
        });
        if (resp.ok) {
            cargarWatchlist();
        }
    } catch (e) {
        console.error(e);
    }
}

// ==========================================
// 6. GESTIÓN DE CLUBES, JUGADORES Y TORNEOS
// ==========================================
function cargarSelectClubesJugador() {
    const select = document.getElementById('nuevoJugadorClubSelect');
    if (!select) return;
    const equipos = Object.values(equiposCache);
    if (equipos.length === 0) {
        select.innerHTML = '<option value="">No hay clubes registrados</option>';
        return;
    }
    select.innerHTML = equipos.map(eq => `
        <option value="${eq.id}">${eq.nombre} (${eq.ciudad})</option>
    `).join('');
}

async function guardarNuevoEquipo() {
    if (!currentUser || currentUser.rol !== 'ORGANIZADOR') {
        alert('Debes iniciar sesión con rol ORGANIZADOR para registrar nuevos clubes');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('loginModal')).show();
        return;
    }
    const nombre = document.getElementById('nuevoClubNombre').value.trim();
    const ciudad = document.getElementById('nuevoClubCiudad').value.trim();
    const categoria = document.getElementById('nuevoClubCategoria').value.trim();
    const escudoUrl = nuevoClubEscudoBase64 || '/img/escudos/escudo-blanco.svg';

    if (!nombre || !ciudad) {
        alert('Por favor completa el nombre y la ciudad del club');
        return;
    }

    try {
        const resp = await fetch(`${API_BASE}/equipos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ nombre, ciudad, categoria: categoria || 'Sub-20', escudoUrl })
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Error al registrar el equipo');
            return;
        }

        const nuevo = await resp.json();
        alert(`✅ Club "${nuevo.nombre}" registrado exitosamente con ID #${nuevo.id}`);
        document.getElementById('nuevoClubNombre').value = '';
        document.getElementById('nuevoClubCiudad').value = '';
        if (document.getElementById('nuevoClubEscudoFile')) {
            document.getElementById('nuevoClubEscudoFile').value = '';
        }
        nuevoClubEscudoBase64 = null;
        const prev = document.getElementById('previewEscudoContainer');
        if (prev) prev.classList.add('d-none');
        bootstrap.Modal.getInstance(document.getElementById('equipoModal')).hide();

        // Recargar cache y vista de equipos y tabla
        cargarEquipos(() => {
            cargarTablaPosiciones();
        });
    } catch (e) {
        alert('Error: ' + e.message);
    }
}

async function guardarNuevoJugador() {
    if (!currentUser || currentUser.rol !== 'ORGANIZADOR') {
        alert('Debes iniciar sesión con rol ORGANIZADOR para registrar futbolistas');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('loginModal')).show();
        return;
    }
    const equipoId = document.getElementById('nuevoJugadorClubSelect').value;
    const nombre = document.getElementById('nuevoJugadorNombre').value.trim();
    const apellido = document.getElementById('nuevoJugadorApellido').value.trim();
    const edad = parseInt(document.getElementById('nuevoJugadorEdad').value);
    const dorsal = parseInt(document.getElementById('nuevoJugadorDorsal').value);
    const posicion = document.getElementById('nuevoJugadorPosicion').value;
    const pieHabil = document.getElementById('nuevoJugadorPieHabil').value;
    const estaturaMetros = parseFloat(document.getElementById('nuevoJugadorEstatura').value);

    if (!equipoId || !nombre || !apellido) {
        alert('Por favor completa todos los campos del futbolista');
        return;
    }

    try {
        const resp = await fetch(`${API_BASE}/jugadores`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                equipoId: parseInt(equipoId),
                nombre,
                apellido,
                edad,
                dorsal,
                posicion,
                pieHabil,
                estaturaMetros
            })
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Error al registrar futbolista');
            return;
        }

        const j = await resp.json();
        alert(`✅ Futbolista "${j.nombre} ${j.apellido}" (#${j.dorsal}) registrado exitosamente`);
        bootstrap.Modal.getInstance(document.getElementById('jugadorModal')).hide();
        aplicarFiltrosScout();
    } catch (e) {
        alert('Error: ' + e.message);
    }
}

async function crearNuevoTorneo() {
    if (!currentUser || currentUser.rol !== 'ORGANIZADOR') {
        alert('Debes iniciar sesión con rol ORGANIZADOR para crear torneos');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('loginModal')).show();
        return;
    }
    const nombre = document.getElementById('nuevoTorneoNombre').value.trim();
    const categoria = document.getElementById('nuevoTorneoCategoria').value.trim();

    if (!nombre) {
        alert('Ingresa el nombre del torneo');
        return;
    }

    try {
        const resp = await fetch(`${API_BASE}/torneos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                nombre,
                categoria: categoria || 'Sub-20',
                fechaInicio: new Date().toISOString().split('T')[0],
                fechaFin: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
            })
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Error al crear torneo');
            return;
        }

        const torneo = await resp.json();
        torneosCache[torneo.id] = torneo;
        alert(`🏆 Torneo "${torneo.nombre}" creado con ID #${torneo.id}. Ahora puedes inscribir equipos.`);
        document.getElementById('nuevoTorneoNombre').value = '';
        currentTorneoId = torneo.id;
        await cargarListaTorneos();
        cargarTablaPosiciones();
        cargarPartidosTorneo();
    } catch (e) {
        alert('Error: ' + e.message);
    }
}

async function generarFixtureTorneoActual() {
    if (!currentUser || currentUser.rol !== 'ORGANIZADOR') {
        alert('Debes iniciar sesión con rol ORGANIZADOR para generar fixture');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('loginModal')).show();
        return;
    }
    if (!confirm('¿Deseas generar el fixture Round-Robin de todos contra todos para este torneo?')) return;

    try {
        const resp = await fetch(`${API_BASE}/torneos/${currentTorneoId}/fixture`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (!resp.ok) {
            const err = await resp.json();
            alert(err.mensaje || 'Error al generar fixture');
            return;
        }

        alert('✅ Fixture generado exitosamente con algoritmo Round-Robin Berger');
        cargarPartidosTorneo();
        cargarTablaPosiciones();
    } catch (e) {
        alert('Error: ' + e.message);
    }
}
