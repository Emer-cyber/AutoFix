/**
 * AutoFix Pro - Lógica Frontend JavaScript
 * Sistema de Gestión de Taller Mecánico & Órdenes de Trabajo
 * Tecsup Arequipa - Semestre 4
 */

const API_BASE = '/api/v1';

// Variables de autenticación JWT
let currentUser = null;
let authToken = localStorage.getItem('autofix_jwt') || null;

function getAuthHeaders() {
    const headers = { 'Content-Type': 'application/json' };
    if (authToken) {
        headers['Authorization'] = `Bearer ${authToken}`;
    }
    return headers;
}

function cargarEstadoAuth() {
    const storedUser = localStorage.getItem('autofix_user');
    if (storedUser && authToken) {
        try {
            currentUser = JSON.parse(storedUser);
            actualizarNavbarAuth();
            mostrarDashboardTaller();
        } catch (e) {
            cerrarSesion();
        }
    } else {
        actualizarNavbarAuth();
        volverAlPortal();
    }
}

function cambiarTabPortal(tab) {
    const btnCliente = document.getElementById('tabBtnCliente') || document.getElementById('tabBtnClientes');
    const btnTrabajador = document.getElementById('tabBtnTrabajador') || document.getElementById('tabBtnTrabajadores');
    const tabCliente = document.getElementById('portalTabCliente') || document.getElementById('portalTabClientes');
    const tabTrabajador = document.getElementById('portalTabTrabajador') || document.getElementById('portalTabTrabajadores');
    const cardTitle = document.getElementById('portalCardTitle');
    const cardSubtitle = document.getElementById('portalCardSubtitle');
    const card = document.getElementById('mainLoginCard');

    if (tab === 'trabajador' || tab === 'trabajadores') {
        if (btnTrabajador) btnTrabajador.classList.add('active');
        if (btnCliente) btnCliente.classList.remove('active');
        if (tabTrabajador) tabTrabajador.classList.remove('d-none');
        if (tabCliente) tabCliente.classList.add('d-none');
        if (cardTitle) cardTitle.innerHTML = 'Acceso <span class="text-red">Taller</span>';
        if (cardSubtitle) cardSubtitle.textContent = 'Inicia sesión para gestionar órdenes de trabajo y repuestos';
        if (card) card.classList.remove('expanded');
    } else {
        if (btnCliente) btnCliente.classList.add('active');
        if (btnTrabajador) btnTrabajador.classList.remove('active');
        if (tabCliente) tabCliente.classList.remove('d-none');
        if (tabTrabajador) tabTrabajador.classList.add('d-none');
        if (cardTitle) cardTitle.innerHTML = 'Bienvenido <span class="text-red">AutoFix</span>';
        if (cardSubtitle) cardSubtitle.textContent = 'Consulta el avance de tu vehículo o accede al sistema del taller';
    }
}

function ejecutarConsultaPlaca(event) {
    if (event) event.preventDefault();
    consultarSeguimientoCliente();
}

function seleccionarCredencialPortal(user, pass) {
    const u = document.getElementById('portalLoginUsername');
    const p = document.getElementById('portalLoginPassword');
    if (u) u.value = user;
    if (p) p.value = pass;
}

function togglePasswordVisibility() {
    const input = document.getElementById('portalLoginPassword');
    const icon = document.getElementById('iconTogglePassword');
    if (!input || !icon) return;

    if (input.type === 'password') {
        input.type = 'text';
        icon.classList.remove('fa-eye-slash');
        icon.classList.add('fa-eye');
        icon.classList.remove('text-secondary');
        icon.classList.add('text-danger');
    } else {
        input.type = 'password';
        icon.classList.remove('fa-eye');
        icon.classList.add('fa-eye-slash');
        icon.classList.remove('text-danger');
        icon.classList.add('text-secondary');
    }
}

function mostrarDashboardTaller() {
    const viewPortal = document.getElementById('viewPortalAcceso');
    const viewDashboard = document.getElementById('viewDashboardTaller');
    const viewFicha = document.getElementById('viewConsultaCliente');
    if (viewPortal) viewPortal.classList.add('d-none');
    if (viewFicha) viewFicha.classList.add('d-none');
    if (viewDashboard) viewDashboard.classList.remove('d-none');
}

function volverAlPortal() {
    const viewPortal = document.getElementById('viewPortalAcceso');
    const viewDashboard = document.getElementById('viewDashboardTaller');
    const viewFicha = document.getElementById('viewConsultaCliente');
    if (viewPortal) viewPortal.classList.remove('d-none');
    if (viewDashboard) viewDashboard.classList.add('d-none');
    if (viewFicha) viewFicha.classList.add('d-none');
}

function volverAlPortalDesdeFicha() {
    const viewPortal = document.getElementById('viewPortalAcceso');
    const viewFicha = document.getElementById('viewConsultaCliente');
    if (viewFicha) viewFicha.classList.add('d-none');
    if (viewPortal) viewPortal.classList.remove('d-none');
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

async function ejecutarLoginPortal(event) {
    event.preventDefault();
    const user = document.getElementById('portalLoginUsername').value.trim();
    const pass = document.getElementById('portalLoginPassword').value.trim();

    try {
        const res = await fetch(`${API_BASE}/autenticacion/login`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ username: user, password: pass })
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Credenciales incorrectas');
        }

        const data = await res.json();
        authToken = data.token;
        currentUser = {
            username: data.username,
            nombreCompleto: data.nombreCompleto,
            rol: data.rol
        };

        localStorage.setItem('autofix_jwt', authToken);
        localStorage.setItem('autofix_user', JSON.stringify(currentUser));

        actualizarNavbarAuth();
        mostrarDashboardTaller();
        showToast(`Bienvenido al Taller, ${currentUser.nombreCompleto} (${currentUser.rol})`, 'success');
        await cargarKanbanOTs();
        actualizarKPIs();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

function onPlacaSerieInput(e) {
    const val = e.target.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
    e.target.value = val;
    if (val.length >= 3) {
        const inNumero = document.getElementById('inputPlacaNumero');
        if (inNumero) inNumero.focus();
    }
}

function onPlacaNumeroInput(e) {
    const val = e.target.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
    e.target.value = val;
}

function onPlacaNumeroKeyDown(e) {
    if (e.key === 'Backspace' && !e.target.value) {
        const inSerie = document.getElementById('inputPlacaSerie');
        if (inSerie) inSerie.focus();
    }
}

function onPlacaPaste(e) {
    e.preventDefault();
    const pasted = (e.clipboardData || window.clipboardData).getData('text').toUpperCase().replace(/[^A-Z0-9]/g, '');
    if (pasted.length >= 3) {
        const serie = pasted.substring(0, 3);
        const numero = pasted.substring(3, 7);
        const inSerie = document.getElementById('inputPlacaSerie');
        const inNumero = document.getElementById('inputPlacaNumero');
        if (inSerie) inSerie.value = serie;
        if (inNumero) {
            inNumero.value = numero;
            inNumero.focus();
        }
    }
}

function probarPlacaDemo(placa) {
    const partes = placa.split('-');
    const inSerie = document.getElementById('inputPlacaSerie');
    const inNumero = document.getElementById('inputPlacaNumero');
    if (inSerie && inNumero && partes.length === 2) {
        inSerie.value = partes[0].toUpperCase();
        inNumero.value = partes[1].toUpperCase();
    } else {
        const input = document.getElementById('inputPlacaCliente');
        if (input) input.value = placa;
    }
    consultarSeguimientoCliente();
}

function calcularTiempoDemora(fechaIngreso, fechaSalida) {
    if (!fechaIngreso) return 'No especificado';
    try {
        const inicio = new Date(fechaIngreso);
        const fin = fechaSalida ? new Date(fechaSalida) : new Date();
        const diffMs = Math.max(0, fin.getTime() - inicio.getTime());
        const diffHoras = Math.floor(diffMs / (1000 * 60 * 60));
        const diffDias = Math.floor(diffHoras / 24);
        const horasRestantes = diffHoras % 24;

        if (diffDias > 0) {
            return horasRestantes > 0
                ? `${diffDias} día${diffDias > 1 ? 's' : ''} y ${horasRestantes} hr${horasRestantes > 1 ? 's' : ''}`
                : `${diffDias} día${diffDias > 1 ? 's' : ''}`;
        }
        if (diffHoras > 0) {
            return `${diffHoras} hora${diffHoras > 1 ? 's' : ''}`;
        }
        const diffMinutos = Math.max(1, Math.floor(diffMs / (1000 * 60)));
        return `${diffMinutos} minuto${diffMinutos > 1 ? 's' : ''}`;
    } catch (e) {
        return 'No disponible';
    }
}

function formatearFechaLegible(fechaStr) {
    if (!fechaStr) return '---';
    try {
        const d = new Date(fechaStr);
        if (isNaN(d.getTime())) return fechaStr.replace('T', ' ').substring(0, 16);
        const dia = String(d.getDate()).padStart(2, '0');
        const mes = String(d.getMonth() + 1).padStart(2, '0');
        const anio = d.getFullYear();
        const hora = String(d.getHours()).padStart(2, '0');
        const min = String(d.getMinutes()).padStart(2, '0');
        return `${dia}/${mes}/${anio} ${hora}:${min}`;
    } catch (e) {
        return fechaStr.replace('T', ' ').substring(0, 16);
    }
}

function generarResumenItemsHistorial(ot) {
    let items = [];
    if (ot.servicios && ot.servicios.length > 0) {
        ot.servicios.forEach(s => {
            items.push(`<li class="d-flex justify-content-between py-1 border-bottom">
                <span><i class="fa-solid fa-wrench text-danger me-1"></i> ${s.descripcion}</span>
                <strong class="text-primary">S/ ${(s.costo || 0).toFixed(2)}</strong>
            </li>`);
        });
    }
    if (ot.repuestosUsados && ot.repuestosUsados.length > 0) {
        ot.repuestosUsados.forEach(r => {
            items.push(`<li class="d-flex justify-content-between py-1 border-bottom">
                <span><i class="fa-solid fa-gear text-secondary me-1"></i> ${r.cantidad}x ${r.nombreRepuesto}</span>
                <strong class="text-success">S/ ${(r.subtotal || 0).toFixed(2)}</strong>
            </li>`);
        });
    }
    if (items.length === 0) {
        return '<li class="text-muted fst-italic">Mantenimiento preventivo e inspección general</li>';
    }
    return items.join('');
}

function configurarStepperFichaCliente(estado) {
    const s1 = document.getElementById('fichaStep1');
    const s2 = document.getElementById('fichaStep2');
    const s3 = document.getElementById('fichaStep3');
    const s4 = document.getElementById('fichaStep4');
    const s5 = document.getElementById('fichaStep5');
    const trackFill = document.getElementById('fichaStepperTrackFill');
    const badgeEstado = document.getElementById('fichaActivoBadgeEstado');

    [s1, s2, s3, s4, s5].forEach(s => {
        if (s) s.className = 'step-node';
    });

    switch (estado) {
        case 'RECEPCION':
            if (s1) s1.classList.add('active');
            if (trackFill) trackFill.style.width = '10%';
            if (badgeEstado) {
                badgeEstado.textContent = 'RECEPCIÓN - 20%';
                badgeEstado.className = 'badge bg-primary rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        case 'DIAGNOSTICO':
            if (s1) s1.classList.add('completed');
            if (s2) s2.classList.add('active');
            if (trackFill) trackFill.style.width = '35%';
            if (badgeEstado) {
                badgeEstado.textContent = 'DIAGNÓSTICO - 40%';
                badgeEstado.className = 'badge bg-warning text-dark rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        case 'EN_REPARACION':
            if (s1) s1.classList.add('completed');
            if (s2) s2.classList.add('completed');
            if (s3) s3.classList.add('active');
            if (trackFill) trackFill.style.width = '60%';
            if (badgeEstado) {
                badgeEstado.textContent = 'EN REPARACIÓN - 65%';
                badgeEstado.className = 'badge bg-danger rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        case 'PRUEBA_RUTA':
        case 'FINALIZADO':
            if (s1) s1.classList.add('completed');
            if (s2) s2.classList.add('completed');
            if (s3) s3.classList.add('completed');
            if (s4) s4.classList.add('active');
            if (trackFill) trackFill.style.width = '85%';
            if (badgeEstado) {
                badgeEstado.textContent = 'CONTROL DE CALIDAD - 85%';
                badgeEstado.className = 'badge bg-info text-dark rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        case 'ENTREGADO':
            if (s1) s1.classList.add('completed');
            if (s2) s2.classList.add('completed');
            if (s3) s3.classList.add('completed');
            if (s4) s4.classList.add('completed');
            if (s5) s5.classList.add('completed');
            if (trackFill) trackFill.style.width = '100%';
            if (badgeEstado) {
                badgeEstado.textContent = 'LISTO Y ENTREGADO - 100%';
                badgeEstado.className = 'badge bg-success rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        default:
            if (trackFill) trackFill.style.width = '10%';
            if (badgeEstado) {
                badgeEstado.textContent = (estado || 'EN EVALUACIÓN').replace('_', ' ');
                badgeEstado.className = 'badge bg-secondary rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
    }
}

async function consultarSeguimientoCliente() {
    let placa = '';
    const inSerie = document.getElementById('inputPlacaSerie');
    const inNumero = document.getElementById('inputPlacaNumero');
    const inputPlaca = document.getElementById('inputPlacaCliente');

    if (inSerie && inNumero && (inSerie.value || inNumero.value)) {
        const s = inSerie.value.toUpperCase().trim();
        const n = inNumero.value.toUpperCase().trim();
        if (!s || !n) {
            showToast('Por favor ingrese la serie y número de placa (ej: V7A y 456)', 'warning');
            return;
        }
        placa = `${s}-${n}`;
    } else if (inputPlaca && inputPlaca.value) {
        placa = inputPlaca.value.toUpperCase().trim();
    }

    if (!placa) {
        showToast('Por favor ingrese la placa del vehículo', 'warning');
        return;
    }

    try {
        const [resVeh, resOTs] = await Promise.all([
            fetch(`${API_BASE}/vehiculos/placa/${encodeURIComponent(placa)}`),
            fetch(`${API_BASE}/ordenes-trabajo/historial/placa/${encodeURIComponent(placa)}`)
        ]);

        if (!resVeh.ok) {
            // Placa no registrada en el sistema: invitar a registrarla y agendar cita
            abrirModalPlacaNueva(placa);
            return;
        }

        const vehiculo = await resVeh.json();
        const ots = resOTs.ok ? await resOTs.json() : [];

        // Transición fluida a la Vista Dedicada del Cliente (Opción B)
        const viewPortal = document.getElementById('viewPortalAcceso');
        const viewDashboard = document.getElementById('viewDashboardTaller');
        const viewFicha = document.getElementById('viewConsultaCliente');

        if (viewPortal) viewPortal.classList.add('d-none');
        if (viewDashboard) viewDashboard.classList.add('d-none');
        if (viewFicha) viewFicha.classList.remove('d-none');
        window.scrollTo({ top: 0, behavior: 'smooth' });

        // 1. Rellenar Ficha Técnica del Vehículo
        document.getElementById('fichaPlacaNum').textContent = vehiculo.placa;
        document.getElementById('fichaVehiculoModelo').textContent = `${vehiculo.marca} ${vehiculo.modelo}`;
        document.getElementById('fichaVehiculoTipo').textContent = (vehiculo.tipo || 'VEHÍCULO').toUpperCase();
        document.getElementById('fichaVehiculoAnio').textContent = vehiculo.anio || '---';
        document.getElementById('fichaVehiculoKm').textContent = vehiculo.kilometraje ? `${vehiculo.kilometraje.toLocaleString()} km` : 'No registrado';
        document.getElementById('fichaVehiculoCombustible').textContent = vehiculo.combustible || 'Gasolina / Diesel';

        // Propietario del Vehículo
        if (vehiculo.clienteId) {
            try {
                const resCli = await fetch(`${API_BASE}/clientes/${vehiculo.clienteId}`);
                if (resCli.ok) {
                    const cli = await resCli.json();
                    document.getElementById('fichaVehiculoPropietario').textContent = `${cli.nombre} ${cli.apellido || ''}`.trim();
                    document.getElementById('fichaVehiculoTelefono').textContent = cli.telefono || 'Sin teléfono';
                } else {
                    document.getElementById('fichaVehiculoPropietario').textContent = 'Cliente registrado';
                    document.getElementById('fichaVehiculoTelefono').textContent = '---';
                }
            } catch (e) {
                document.getElementById('fichaVehiculoPropietario').textContent = 'Cliente registrado';
                document.getElementById('fichaVehiculoTelefono').textContent = '---';
            }
        }

        // 2. Separar Orden Activa (en curso) de Reparaciones Históricas (entregadas)
        const otActiva = ots.find(o => o.estado !== 'ENTREGADO' && o.estado !== 'CANCELADO');
        const otsHistorial = ots.filter(o => o.estado === 'ENTREGADO').sort((a, b) => new Date(b.fechaIngreso) - new Date(a.fechaIngreso));
        window.vehiculoTieneOrdenActiva = !!otActiva;

        // Rellenar BLOQUE 1: Mantenimiento Activo
        const bloqueActivo = document.getElementById('fichaBloqueActivo');
        const bloqueActivoVacio = document.getElementById('fichaBloqueActivoVacio');

        if (otActiva) {
            if (bloqueActivo) bloqueActivo.classList.remove('d-none');
            if (bloqueActivoVacio) bloqueActivoVacio.classList.add('d-none');

            document.getElementById('fichaActivoCodigoOT').textContent = otActiva.codigoOT;
            document.getElementById('fichaActivoTiempoTranscurrido').innerHTML = `
                <i class="fa-solid fa-stopwatch me-1"></i> ${calcularTiempoDemora(otActiva.fechaIngreso, null)} transcurridas
            `;
            document.getElementById('fichaActivoDiagnostico').textContent = otActiva.diagnosticoTecnico || otActiva.fallaReportada || 'Evaluación técnica inicial en proceso.';
            document.getElementById('fichaActivoTecnico').textContent = otActiva.nombreMecanico || 'Pendiente de asignación técnica';

            let itemsHtml = '';
            let conteoItems = 0;
            if (otActiva.servicios && otActiva.servicios.length > 0) {
                otActiva.servicios.forEach(s => {
                    conteoItems++;
                    itemsHtml += `
                        <li class="d-flex justify-content-between align-items-center py-1 border-bottom">
                            <span><i class="fa-solid fa-wrench text-danger me-1"></i> ${s.descripcion}</span>
                            <strong class="text-primary">S/ ${(s.costo || 0).toFixed(2)}</strong>
                        </li>
                    `;
                });
            }
            if (otActiva.repuestosUsados && otActiva.repuestosUsados.length > 0) {
                otActiva.repuestosUsados.forEach(r => {
                    conteoItems++;
                    itemsHtml += `
                        <li class="d-flex justify-content-between align-items-center py-1 border-bottom">
                            <span><i class="fa-solid fa-gear text-secondary me-1"></i> ${r.cantidad}x ${r.nombreRepuesto}</span>
                            <strong class="text-success">S/ ${(r.subtotal || 0).toFixed(2)}</strong>
                        </li>
                    `;
                });
            }
            if (!itemsHtml) {
                itemsHtml = '<li class="text-muted fst-italic">El técnico aún está cargando los repuestos y mano de obra requeridos.</li>';
            }

            document.getElementById('fichaActivoListaItems').innerHTML = itemsHtml;
            document.getElementById('fichaActivoItemsConteo').textContent = `${conteoItems} ítem${conteoItems === 1 ? '' : 's'}`;
            document.getElementById('fichaActivoTotal').textContent = `S/ ${(otActiva.costoTotal || 0).toFixed(2)}`;

            configurarStepperFichaCliente(otActiva.estado);
        } else {
            // Si no hay orden activa, mostrar bloque vacío
            if (bloqueActivo) bloqueActivo.classList.add('d-none');
            if (bloqueActivoVacio) bloqueActivoVacio.classList.remove('d-none');
        }

        // Regla de visibilidad del Botón "Agendar Cita":
        // Se oculta si hay una reparación en curso; se muestra si NO hay orden activa
        const btnAgendarFicha = document.getElementById('btnAgendarCitaFicha');
        if (btnAgendarFicha) {
            if (otActiva) {
                btnAgendarFicha.classList.add('d-none');
                btnAgendarFicha.classList.remove('d-inline-flex');
            } else {
                btnAgendarFicha.classList.remove('d-none');
                btnAgendarFicha.classList.add('d-inline-flex');
            }
        }

        // Rellenar BLOQUE 2: Historial Clínico de Reparaciones Pasadas
        otsHistorialClienteGlobal = otsHistorial;

        const inDesde = document.getElementById('filtroHistorialDesde');
        const inHasta = document.getElementById('filtroHistorialHasta');
        if (inDesde) inDesde.value = '';
        if (inHasta) inHasta.value = '';

        renderizarHistorialClienteFiltrado(otsHistorialClienteGlobal);

        // Si el vehículo tiene orden activa, abrir en la pestaña de reparación; de lo contrario, en el historial
        if (otActiva) {
            cambiarSubTabCliente('activo');
        } else {
            cambiarSubTabCliente('historial');
        }

        // Actualizar campanita de notificaciones de citas para este vehículo
        actualizarCampanaCliente(vehiculo.placa);

        showToast(`Vehículo ${placa}: Ficha de seguimiento e historial cargados`, 'success');

    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// Variable global para almacenar el historial de órdenes del cliente consultado
let otsHistorialClienteGlobal = [];

function renderizarHistorialClienteFiltrado(lista) {
    const contenedorHistorial = document.getElementById('fichaContenedorHistorial');
    const badgeConteo = document.getElementById('fichaHistorialBadgeConteo');

    if (badgeConteo) {
        badgeConteo.textContent = `${lista.length} reparación${lista.length === 1 ? '' : 'es'} registrada${lista.length === 1 ? '' : 's'}`;
    }

    if (!lista || lista.length === 0) {
        contenedorHistorial.innerHTML = `
            <div class="p-4 text-center text-muted bg-light rounded-4 border">
                <i class="fa-solid fa-calendar-xmark fs-2 text-secondary mb-2 d-block"></i>
                <h6 class="fw-bold text-dark mb-1">No se encontraron reparaciones registradas</h6>
                <p class="small mb-0">No hay atenciones mecánicas que coincidan con el periodo de fechas seleccionado. Presione "Todos" para restablecer la vista.</p>
            </div>
        `;
        return;
    }

    contenedorHistorial.innerHTML = lista.map((ot, idx) => {
        const demoraTexto = calcularTiempoDemora(ot.fechaIngreso, ot.fechaSalida);
        const fechaIngresoTxt = formatearFechaLegible(ot.fechaIngreso);
        const fechaSalidaTxt = formatearFechaLegible(ot.fechaSalida);
        const totalItems = (ot.servicios?.length || 0) + (ot.repuestosUsados?.length || 0);

        return `
            <div class="timeline-history-item">
                <!-- FILA RESUMEN PRINCIPAL (Siempre visible, en el orden exacto: fechas, precio, demora, botón) -->
                <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">
                    <!-- 1. Fecha de ingreso y salida -->
                    <div class="d-flex align-items-center gap-2">
                        <div class="p-2 bg-primary-subtle text-primary rounded-3">
                            <i class="fa-regular fa-calendar-days fs-6"></i>
                        </div>
                        <div class="small">
                            <span class="text-dark fw-bold">Ingreso:</span> <span class="font-monospace text-secondary">${fechaIngresoTxt}</span>
                            <span class="text-muted mx-1">|</span>
                            <span class="text-dark fw-bold">Salida:</span> <span class="font-monospace text-secondary">${fechaSalidaTxt}</span>
                        </div>
                    </div>

                    <!-- 2. Precio final -->
                    <div class="d-flex align-items-center gap-1">
                        <span class="text-muted small fw-bold">Precio Final:</span>
                        <strong class="text-success fs-5">S/ ${(ot.costoTotal || 0).toFixed(2)}</strong>
                    </div>

                    <!-- 3. Lo que se ha demorado -->
                    <div class="badge-demora-tiempo">
                        <i class="fa-solid fa-stopwatch"></i> Demora: ${demoraTexto}
                    </div>

                    <!-- 4. Botón desplegable para ver u ocultar la información completa -->
                    <div>
                        <button type="button" class="btn btn-sm btn-outline-danger rounded-pill px-3 fw-bold" onclick="toggleDetalleHistorial(${idx})" id="btnToggleHistorial-${idx}">
                            Ver Detalle <i class="fa-solid fa-chevron-down ms-1" id="iconoToggleHistorial-${idx}"></i>
                        </button>
                    </div>
                </div>

                <!-- DETALLE COMPLETO (Oculto por defecto, se despliega al presionar el botón) -->
                <div id="detalleHistorial-${idx}" class="d-none pt-3 mt-3 border-top">
                    <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
                        <div class="d-flex align-items-center gap-2">
                            <span class="badge bg-success text-white px-2 py-1 small fw-bold">
                                <i class="fa-solid fa-circle-check me-1"></i> CONCLUIDO Y ENTREGADO
                            </span>
                            <strong class="text-dark fs-6">${ot.codigoOT}</strong>
                        </div>
                        <div class="small text-muted">
                            <i class="fa-solid fa-user-gear me-1 text-primary"></i> <strong>Mecánico Certificado:</strong> <span class="text-primary fw-semibold">${ot.nombreMecanico || 'Técnico Especialista'}</span>
                            ${ot.kilometraje ? ` &bull; <strong>Kilometraje al ingreso:</strong> ${ot.kilometraje.toLocaleString()} km` : ''}
                        </div>
                    </div>

                    <div class="row g-3">
                        <div class="col-lg-7">
                            <div class="p-3 bg-white rounded-3 border h-100">
                                <div class="mb-3">
                                    <span class="text-muted small d-block fw-bold mb-1">
                                        <i class="fa-solid fa-triangle-exclamation text-warning me-1"></i> Fallo / Síntoma Reportado:
                                    </span>
                                    <span class="text-dark fw-semibold small">${ot.fallaReportada || 'Mantenimiento preventivo'}</span>
                                </div>
                                <div>
                                    <span class="text-muted small d-block fw-bold mb-1">
                                        <i class="fa-solid fa-circle-check text-success me-1"></i> Diagnóstico &amp; Solución Técnica Aplicada:
                                    </span>
                                    <span class="text-secondary small">${ot.diagnosticoTecnico || 'Inspección, reemplazo de partes y prueba de operatividad completada con éxito.'}</span>
                                </div>
                            </div>
                        </div>
                        <div class="col-lg-5">
                            <div class="p-3 bg-white rounded-3 border h-100">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="fw-bold small text-dark"><i class="fa-solid fa-list-check text-primary me-1"></i> Repuestos &amp; Servicios:</span>
                                    <span class="badge bg-light text-secondary border small">${totalItems} ítems</span>
                                </div>
                                <ul class="list-unstyled mb-2 small text-secondary" style="font-size: 0.8rem;">
                                    ${generarResumenItemsHistorial(ot)}
                                </ul>
                                <div class="d-flex justify-content-between align-items-center pt-2 mt-2 border-top">
                                    <span class="small fw-bold text-dark">Total Liquidado:</span>
                                    <strong class="text-success fs-5">S/ ${(ot.costoTotal || 0).toFixed(2)}</strong>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

function toggleDetalleHistorial(idx) {
    const detalle = document.getElementById(`detalleHistorial-${idx}`);
    const btn = document.getElementById(`btnToggleHistorial-${idx}`);
    if (!detalle || !btn) return;

    const estaOculto = detalle.classList.contains('d-none');
    if (estaOculto) {
        detalle.classList.remove('d-none');
        btn.innerHTML = 'Ocultar <i class="fa-solid fa-chevron-up ms-1"></i>';
        btn.classList.remove('btn-outline-danger');
        btn.classList.add('btn-danger');
    } else {
        detalle.classList.add('d-none');
        btn.innerHTML = 'Ver Detalle <i class="fa-solid fa-chevron-down ms-1"></i>';
        btn.classList.remove('btn-danger');
        btn.classList.add('btn-outline-danger');
    }
}

function filtrarHistorialCliente() {
    const inDesde = document.getElementById('filtroHistorialDesde');
    const inHasta = document.getElementById('filtroHistorialHasta');
    const desdeVal = inDesde ? inDesde.value : '';
    const hastaVal = inHasta ? inHasta.value : '';

    let filtradas = [...otsHistorialClienteGlobal];

    if (desdeVal) {
        const fechaDesde = new Date(desdeVal + 'T00:00:00');
        filtradas = filtradas.filter(ot => {
            const f = new Date(ot.fechaIngreso || ot.fechaSalida);
            return f >= fechaDesde;
        });
    }

    if (hastaVal) {
        const fechaHasta = new Date(hastaVal + 'T23:59:59');
        filtradas = filtradas.filter(ot => {
            const f = new Date(ot.fechaSalida || ot.fechaIngreso);
            return f <= fechaHasta;
        });
    }

    renderizarHistorialClienteFiltrado(filtradas);
}

function limpiarFiltroHistorialCliente() {
    const inDesde = document.getElementById('filtroHistorialDesde');
    const inHasta = document.getElementById('filtroHistorialHasta');
    if (inDesde) inDesde.value = '';
    if (inHasta) inHasta.value = '';
    renderizarHistorialClienteFiltrado(otsHistorialClienteGlobal);
}

function cambiarSubTabCliente(tab) {
    const btnActivo = document.getElementById('tabClienteBtnActivo');
    const btnHistorial = document.getElementById('tabClienteBtnHistorial');
    const bloqueActivo = document.getElementById('fichaBloqueActivo');
    const bloqueActivoVacio = document.getElementById('fichaBloqueActivoVacio');
    const bloqueHistorial = document.getElementById('fichaBloqueHistorial');
    const toolbarFiltros = document.getElementById('toolbarFiltrosFechas');

    if (tab === 'historial') {
        if (btnHistorial) btnHistorial.classList.add('active');
        if (btnActivo) btnActivo.classList.remove('active');
        if (bloqueHistorial) bloqueHistorial.classList.remove('d-none');
        if (bloqueActivo) bloqueActivo.classList.add('d-none');
        if (bloqueActivoVacio) bloqueActivoVacio.classList.add('d-none');
        if (toolbarFiltros) toolbarFiltros.classList.remove('d-none');
    } else {
        if (btnActivo) btnActivo.classList.add('active');
        if (btnHistorial) btnHistorial.classList.remove('active');
        if (bloqueHistorial) bloqueHistorial.classList.add('d-none');
        if (toolbarFiltros) toolbarFiltros.classList.add('d-none');

        if (window.vehiculoTieneOrdenActiva) {
            if (bloqueActivo) bloqueActivo.classList.remove('d-none');
            if (bloqueActivoVacio) bloqueActivoVacio.classList.add('d-none');
        } else {
            if (bloqueActivo) bloqueActivo.classList.add('d-none');
            if (bloqueActivoVacio) bloqueActivoVacio.classList.remove('d-none');
        }
    }
}

function configurarStepperSegunEstado(estado) {
    configurarStepperFichaCliente(estado);
}

function actualizarNavbarAuth() {
    const userBadge = document.getElementById('userBadge');
    const userName = document.getElementById('userName');
    const btnLogin = document.getElementById('btnLogin');
    const btnLogout = document.getElementById('btnLogout');

    if (!userBadge || !userName) return;

    if (currentUser && authToken) {
        let badgeColor = 'bg-primary';
        let rolEtiqueta = currentUser.rol || 'USUARIO';
        if (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER' || currentUser.rol === 'ORGANIZADOR') {
            badgeColor = 'bg-danger';
            rolEtiqueta = 'Jefe Taller';
        } else if (currentUser.rol === 'MECANICO' || currentUser.rol === 'ARBITRO') {
            badgeColor = 'bg-info text-dark';
            rolEtiqueta = 'Mecánico';
        } else if (currentUser.rol === 'CAJERO' || currentUser.rol === 'VISOR') {
            badgeColor = 'bg-success';
            rolEtiqueta = 'Cajero / Recepción';
        }

        userBadge.className = `badge ${badgeColor}`;
        userBadge.textContent = rolEtiqueta;
        userName.textContent = currentUser.nombreCompleto || currentUser.username;
        if (btnLogin) btnLogin.classList.add('d-none');
        if (btnLogout) btnLogout.classList.remove('d-none');
    } else {
        userBadge.className = 'badge bg-secondary';
        userBadge.textContent = 'Invitado';
        userName.textContent = 'Sin sesión';
        if (btnLogin) btnLogin.classList.remove('d-none');
        if (btnLogout) btnLogout.classList.add('d-none');
    }

    if (listaVehiculosGlobal && listaVehiculosGlobal.length > 0) {
        cargarVehiculosYClientes();
    }
}

function abrirModalLogin() {
    volverAlPortal();
    cambiarTabPortal('trabajador');
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function seleccionarCredencialDemo(user, pass) {
    document.getElementById('loginUsername').value = user;
    document.getElementById('loginPassword').value = pass;
}

async function ejecutarLogin(event) {
    event.preventDefault();
    const user = document.getElementById('loginUsername').value.trim();
    const pass = document.getElementById('loginPassword').value.trim();

    try {
        const res = await fetch(`${API_BASE}/autenticacion/login`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ username: user, password: pass })
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'Credenciales incorrectas');
        }

        const data = await res.json();
        authToken = data.token;
        currentUser = {
            username: data.username,
            nombreCompleto: data.nombreCompleto,
            rol: data.rol
        };

        localStorage.setItem('autofix_jwt', authToken);
        localStorage.setItem('autofix_user', JSON.stringify(currentUser));

        actualizarNavbarAuth();
        showToast(`Bienvenido, ${currentUser.nombreCompleto} (${currentUser.rol})`, 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalLogin')).hide();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

function cerrarSesion() {
    authToken = null;
    currentUser = null;
    localStorage.removeItem('autofix_jwt');
    localStorage.removeItem('autofix_user');
    actualizarNavbarAuth();

    // Expulsar al usuario y enviarlo directamente al Login (pestaña Personal Taller)
    volverAlPortal();
    cambiarTabPortal('trabajador');
    window.scrollTo({ top: 0, behavior: 'smooth' });

    showToast('Sesión cerrada correctamente.', 'info');
}

// Variables de estado local en memoria
let listaOTsGlobal = [];
let listaRepuestosGlobal = [];
let listaVehiculosGlobal = [];
let listaClientesGlobal = [];
let listaMecanicosGlobal = [];

// Inicialización al cargar la página
document.addEventListener('DOMContentLoaded', () => {
    inicializarApp();
});

async function inicializarApp() {
    cargarEstadoAuth();
    await Promise.all([
        cargarKanbanOTs(),
        cargarVehiculosYClientes(),
        cargarMecanicos(),
        cargarRepuestos(),
        actualizarCampanaTrabajador()
    ]);
    actualizarKPIs();
    setInterval(actualizarCampanaTrabajador, 20000);
}

// ========================================================
// TOAST NOTIFICATIONS (Alertas elegantes)
// ========================================================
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
        <div id="${toastId}" class="toast align-items-center ${bgClass} border-0 shadow-lg mb-2" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body fw-semibold">
                    <i class="fa-solid ${icon} me-2"></i> ${mensaje}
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
    const totalFacturable = listaOTsGlobal.reduce((acc, ot) => acc + (ot.costoTotal || 0), 0);
    document.getElementById('kpiFacturacionTotal').textContent = `S/ ${totalFacturable.toFixed(2)}`;
}

// ========================================================
// MÓDULO 1: TABLERO KANBAN DE ÓRDENES DE TRABAJO (OT)
// ========================================================
async function cargarKanbanOTs() {
    try {
        const res = await fetch(`${API_BASE}/ordenes-trabajo`);
        if (!res.ok) throw new Error('Error al consultar órdenes de trabajo');
        listaOTsGlobal = await res.json();
        renderizarKanban(listaOTsGlobal);
        actualizarKPIs();
    } catch (err) {
        console.error('Error cargando Kanban:', err);
    }
}

function renderizarKanban(ordenes) {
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
    document.getElementById('totalOtsBadge').textContent = `${ordenes.length} órdenes registradas`;
}

function crearCardOT(ot) {
    const formatSoles = (ot.costoTotal || 0).toFixed(2);
    const mecanicoTexto = ot.nombreMecanico ? ot.nombreMecanico.split('(')[0].trim() : 'Sin técnico asignado';

    let botonesAccion = '';

    if (ot.estado === 'RECEPCION') {
        botonesAccion = `
            <button class="btn btn-xs btn-outline-warning w-100 mb-1 fw-bold" onclick="abrirModalAsignarMecanico(${ot.id})">
                <i class="fa-solid fa-user-plus me-1"></i> Asignar Mecánico
            </button>
        `;
    } else if (ot.estado === 'DIAGNOSTICO' || ot.estado === 'EN_REPARACION') {
        botonesAccion = `
            <div class="btn-group w-100 mb-1">
                <button class="btn btn-xs btn-outline-primary" onclick="abrirModalAgregarServicio(${ot.id})" title="Cargar Mano de Obra">
                    <i class="fa-solid fa-wrench"></i> Servicio
                </button>
                <button class="btn btn-xs btn-outline-success" onclick="abrirModalAgregarRepuesto(${ot.id})" title="Consumir Repuesto">
                    <i class="fa-solid fa-boxes-packing"></i> Repuesto
                </button>
            </div>
            <button class="btn btn-xs btn-primary w-100 mb-1 fw-bold" onclick="liquidarOTDirecto(${ot.id})">
                <i class="fa-solid fa-calculator me-1"></i> Liquidar y Finalizar
            </button>
        `;
    } else if (ot.estado === 'FINALIZADO') {
        botonesAccion = `
            <button class="btn btn-xs btn-success w-100 mb-1 fw-bold" onclick="entregarOTDirecto(${ot.id})">
                <i class="fa-solid fa-car-side me-1"></i> Registrar Entrega
            </button>
        `;
    }

    return `
        <div class="ot-card" id="card-ot-${ot.id}">
            <div class="d-flex align-items-center justify-content-between mb-2">
                <span class="ot-code"><i class="fa-solid fa-hashtag"></i> ${ot.codigoOT}</span>
                <span class="badge-placa">${ot.placaVehiculo || 'S/P'}</span>
            </div>
            <div class="mb-2">
                <div class="small fw-bold text-dark text-truncate" title="${ot.nombreCliente || ''}">
                    <i class="fa-solid fa-user me-1 text-secondary"></i> ${ot.nombreCliente || 'Cliente General'}
                </div>
                <div class="small text-muted text-truncate" style="font-size: 0.8rem;">
                    <i class="fa-solid fa-wrench me-1 text-info"></i> ${mecanicoTexto}
                </div>
            </div>
            <p class="small text-secondary mb-2 fst-italic text-truncate" style="font-size: 0.8rem;" title="${ot.fallaReportada || ''}">
                "${ot.fallaReportada || 'Mantenimiento'}"
            </p>
            <div class="d-flex align-items-center justify-content-between py-1 px-2 bg-light rounded mb-2">
                <span class="small text-muted">Total:</span>
                <span class="fw-bold text-dark">S/ ${formatSoles}</span>
            </div>
            ${botonesAccion}
            <button class="btn btn-xs btn-light border w-100 text-muted" onclick="verDetalleOT(${ot.id})">
                <i class="fa-solid fa-eye me-1"></i> Ver Ficha / Detalle
            </button>
        </div>
    `;
}

function filtrarKanban() {
    const query = document.getElementById('filtroPlacaKanban').value.toLowerCase().trim();
    if (!query) {
        renderizarKanban(listaOTsGlobal);
        return;
    }
    const filtradas = listaOTsGlobal.filter(ot => 
        (ot.placaVehiculo && ot.placaVehiculo.toLowerCase().includes(query)) ||
        (ot.codigoOT && ot.codigoOT.toLowerCase().includes(query)) ||
        (ot.nombreCliente && ot.nombreCliente.toLowerCase().includes(query))
    );
    renderizarKanban(filtradas);
}

// ========================================================
// APERTURA DE NUEVA ORDEN DE TRABAJO
// ========================================================
function abrirModalNuevaOT() {
    const selectVehiculo = document.getElementById('otSelectVehiculo');
    selectVehiculo.innerHTML = '<option value="">Seleccione vehículo...</option>';
    
    listaVehiculosGlobal.forEach(v => {
        selectVehiculo.innerHTML += `
            <option value="${v.id}">Placa: ${v.placa} - ${v.marca} ${v.modelo} (${v.kilometraje} km)</option>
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo`, {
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
            <option value="${m.id}">${m.nombre} ${m.apellido} - Esp: ${m.especialidad}</option>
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/${otId}/asignar-mecanico`, {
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

        showToast('Mecánico asignado. La orden pasó a estado DIAGNÓSTICO', 'success');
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/${otId}/servicios`, {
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
            <option value="${r.id}" data-stock="${r.stock}" data-precio="${r.precioVenta}">
                ${r.nombre} (Stock: ${r.stock}) - S/ ${r.precioVenta}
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/${otId}/repuestos`, {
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/${otId}`);
        if (!res.ok) throw new Error('No se pudo cargar la orden');
        const ot = await res.json();

        document.getElementById('detCodigoOT').textContent = ot.codigoOT;
        document.getElementById('detEstadoBadge').textContent = ot.estado;
        document.getElementById('detPlaca').textContent = ot.placaVehiculo || 'S/P';
        document.getElementById('detCliente').textContent = ot.nombreCliente || '---';
        document.getElementById('detMecanico').textContent = ot.nombreMecanico || 'Sin técnico asignado';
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
                        <td>${s.descripcion}</td>
                        <td class="text-end fw-semibold">S/ ${s.costo.toFixed(2)}</td>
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
                        <td>${r.nombreRepuesto}</td>
                        <td class="text-center">${r.cantidad}</td>
                        <td class="text-end">S/ ${r.precioUnitario.toFixed(2)}</td>
                        <td class="text-end fw-semibold">S/ ${r.subtotal.toFixed(2)}</td>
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

        if (ot.estado === 'DIAGNOSTICO' || ot.estado === 'EN_REPARACION') {
            contenedorBotones.innerHTML = `
                <button class="btn btn-outline-primary btn-sm" onclick="bootstrap.Modal.getInstance(document.getElementById('modalDetalleOT')).hide(); abrirModalAgregarServicio(${ot.id});">
                    <i class="fa-solid fa-plus me-1"></i> Añadir Servicio
                </button>
                <button class="btn btn-outline-success btn-sm" onclick="bootstrap.Modal.getInstance(document.getElementById('modalDetalleOT')).hide(); abrirModalAgregarRepuesto(${ot.id});">
                    <i class="fa-solid fa-plus me-1"></i> Añadir Repuesto
                </button>
                <button class="btn btn-primary btn-sm fw-bold" onclick="liquidarOTModal(${ot.id})">
                    <i class="fa-solid fa-calculator me-1"></i> Liquidar y Finalizar
                </button>
            `;
        } else if (ot.estado === 'FINALIZADO') {
            contenedorBotones.innerHTML = `
                <span class="text-success fw-bold"><i class="fa-solid fa-check-circle me-1"></i> Orden Finalizada y Lista para Pago</span>
                <button class="btn btn-success btn-sm fw-bold" onclick="entregarOTModal(${ot.id})">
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/${otId}/liquidar`, { method: 'POST' });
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/${otId}/entregar`, { method: 'POST' });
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
        const res = await fetch(`${API_BASE}/repuestos`);
        if (!res.ok) throw new Error('Error al consultar repuestos');
        listaRepuestosGlobal = await res.json();
        renderizarTablaRepuestos(listaRepuestosGlobal);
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
                <td class="fw-bold font-monospace text-primary">${r.codigoOEM || 'S/C'}</td>
                <td class="fw-semibold text-dark">${r.nombre}</td>
                <td><span class="badge bg-light text-secondary border">${r.categoria}</span></td>
                <td>${r.marca || 'Genérica'}</td>
                <td class="text-center">
                    <span class="fs-6 fw-bold ${r.stock <= r.stockMinimo ? 'text-danger' : 'text-dark'}">${r.stock}</span>
                    <div class="small">${stockBadge}</div>
                </td>
                <td class="text-center text-muted fw-semibold">${r.stockMinimo}</td>
                <td class="text-end fw-bold text-dark">S/ ${r.precioVenta.toFixed(2)}</td>
                <td class="small text-muted"><i class="fa-solid fa-location-dot me-1"></i>${r.ubicacionAlmacen || 'General'}</td>
                <td class="text-center">
                    <button class="btn btn-sm btn-outline-success" onclick="abrirModalReabastecer(${r.id}, '${r.nombre.replace(/'/g, "\\'")}')" title="Ingreso de Stock">
                        <i class="fa-solid fa-plus"></i> Reabastecer
                    </button>
                </td>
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
        const res = await fetch(`${API_BASE}/repuestos`, {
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
        const res = await fetch(`${API_BASE}/repuestos/${id}/ingreso-stock`, {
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
            fetch(`${API_BASE}/vehiculos`),
            fetch(`${API_BASE}/clientes`)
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
        const esAdmin = currentUser && (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER' || currentUser.rol === 'ORGANIZADOR');

        listaVehiculosGlobal.forEach(v => {
            let btnEditarHtml = '';
            if (esAdmin) {
                btnEditarHtml = `
                    <button class="btn btn-xs btn-outline-warning ms-1" onclick="abrirModalEditarVehiculo(${v.id})" title="Editar Ficha Técnica (Solo Administrador)">
                        <i class="fa-solid fa-pen-to-square"></i> Editar
                    </button>
                `;
            }

            tbodyVeh.innerHTML += `
                <tr>
                    <td><span class="badge-placa">${v.placa}</span></td>
                    <td class="fw-semibold text-dark">${v.marca} ${v.modelo}</td>
                    <td>${v.anio || '---'}</td>
                    <td><i class="fa-solid fa-gauge me-1 text-muted"></i>${(v.kilometraje || 0).toLocaleString()} km</td>
                    <td class="small text-secondary">${mapaClientes[v.clienteId] || 'ID: ' + v.clienteId}</td>
                    <td class="text-center">
                        <button class="btn btn-xs btn-outline-info" onclick="consultarHistorialDirecto('${v.placa}')" title="Ver Historial Clínico">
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
                    <td class="font-monospace fw-bold text-dark">${c.dniRuc}</td>
                    <td class="fw-semibold text-primary">${c.nombre} ${c.apellido || ''}</td>
                    <td class="small text-muted">${c.telefono || '---'}</td>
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
        select.innerHTML += `<option value="${c.id}">${c.dniRuc} - ${c.nombre} ${c.apellido || ''}</option>`;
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
        const res = await fetch(`${API_BASE}/vehiculos`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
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
    const esAdmin = currentUser && (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER' || currentUser.rol === 'ORGANIZADOR');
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

    new bootstrap.Modal(document.getElementById('modalEditarVehiculo')).show();
}

async function guardarEdicionVehiculo(event) {
    event.preventDefault();
    const esAdmin = currentUser && (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER' || currentUser.rol === 'ORGANIZADOR');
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
        numeroVin: document.getElementById('editVehVin').value.trim() || null
    };

    try {
        const res = await fetch(`${API_BASE}/vehiculos/${vehId}`, {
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
        const res = await fetch(`${API_BASE}/clientes`, {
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
        const res = await fetch(`${API_BASE}/mecanicos`);
        if (!res.ok) throw new Error('Error al cargar mecánicos');
        listaMecanicosGlobal = await res.json();
        renderizarRosterMecanicos(listaMecanicosGlobal);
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
                                <h6 class="fw-bold mb-0 text-dark">${m.nombre} ${m.apellido}</h6>
                                <span class="badge bg-light text-secondary border small">${m.especialidad}</span>
                            </div>
                        </div>
                    </div>
                    <div class="small text-muted mb-2">
                        <div><i class="fa-solid fa-phone me-1"></i> ${m.telefono || 'Sin teléfono'}</div>
                        <div class="text-truncate"><i class="fa-solid fa-envelope me-1"></i> ${m.email || 'Sin correo'}</div>
                    </div>
                    <div class="d-flex align-items-center justify-content-between mt-auto pt-2 border-top">
                        ${estadoBadge}
                        <button class="btn btn-xs ${m.activo ? 'btn-outline-danger' : 'btn-outline-success'}" onclick="toggleEstadoMecanico(${m.id}, ${m.activo})">
                            ${m.activo ? 'Desactivar' : 'Activar'}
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
        const res = await fetch(`${API_BASE}/mecanicos`, {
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
        const res = await fetch(`${API_BASE}/mecanicos/${id}/estado`, {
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
        const res = await fetch(`${API_BASE}/ordenes-trabajo/historial/placa/${placa}`);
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
                        <span class="ot-code fs-6"><i class="fa-solid fa-file-invoice me-1"></i> ${ot.codigoOT}</span>
                        <span class="badge bg-dark">${ot.estado}</span>
                    </div>
                    <div class="small text-muted mb-1"><i class="fa-solid fa-calendar me-1"></i> Fecha de Ingreso: ${fechaStr}</div>
                    <div class="fw-semibold text-dark mb-1"><i class="fa-solid fa-triangle-exclamation text-warning me-1"></i> Motivo: ${ot.fallaReportada}</div>
                    <div class="small text-secondary mb-2"><i class="fa-solid fa-stethoscope text-info me-1"></i> Diagnóstico: ${ot.diagnosticoTecnico || 'Sin diagnóstico registrado'}</div>
                    <div class="small text-muted mb-2"><i class="fa-solid fa-boxes-stacked me-1"></i> Repuestos aplicados: ${repuestosStr}</div>
                    <div class="d-flex align-items-center justify-content-between pt-2 border-top">
                        <span class="small text-muted">Técnico: ${ot.nombreMecanico || 'No especificado'}</span>
                        <span class="fw-bold text-success fs-6">Total: S/ ${(ot.costoTotal || 0).toFixed(2)}</span>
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

function abrirModalAgendarCitaDesdePortal() {
    let placa = '';
    const inSerie = document.getElementById('inputPlacaSerie');
    const inNumero = document.getElementById('inputPlacaNumero');
    if (inSerie && inNumero && inSerie.value && inNumero.value) {
        placa = `${inSerie.value.trim().toUpperCase()}-${inNumero.value.trim().toUpperCase()}`;
    }
    
    prepararModalAgendarCita(placa);
}

function abrirModalAgendarCitaDesdeFicha() {
    const placaEl = document.getElementById('fichaPlacaNum');
    const placa = placaEl ? placaEl.textContent.trim().toUpperCase() : '';
    prepararModalAgendarCita(placa);
}

function abrirModalPlacaNueva(placa) {
    showToast(`La placa "${placa}" no está registrada. Completa tus datos para agendar tu cita`, 'info');
    prepararModalAgendarCita(placa, true);
}

function prepararModalAgendarCita(placa, forzarNuevo = false) {
    const inputPlaca = document.getElementById('citaInputPlaca');
    const inputFecha = document.getElementById('citaInputFecha');
    const inputTurno = document.getElementById('citaInputTurno');
    const inputMotivo = document.getElementById('citaInputMotivo');
    const alertaTexto = document.getElementById('alertaPlacaCitaTexto');
    const btnEnviar = document.getElementById('btnEnviarCita');

    if (btnEnviar) btnEnviar.disabled = false;
    if (inputMotivo) inputMotivo.value = '';
    if (inputTurno) inputTurno.value = 'MAÑANA';

    // Fecha mínima: mañana
    const manana = new Date(Date.now() + 86400000);
    const mananaStr = manana.toISOString().split('T')[0];
    if (inputFecha) {
        inputFecha.min = mananaStr;
        inputFecha.value = mananaStr;
    }

    if (alertaTexto) {
        alertaTexto.textContent = 'Reserva tu cupo con anticipación y evita esperas en taller. Nuestro equipo técnico evaluará tu solicitud y confirmará la hora exacta.';
    }

    if (inputPlaca) {
        inputPlaca.value = placa || '';
    }

    if (placa) {
        verificarPlacaParaCita(placa, forzarNuevo);
    } else {
        const info = document.getElementById('citaVehiculoInfo');
        if (info) info.value = 'Ingrese una placa para verificar';
        const seccionNuevo = document.getElementById('seccionCitaVehiculoNuevo');
        if (seccionNuevo) seccionNuevo.classList.add('d-none');
    }

    const modalEl = document.getElementById('modalAgendarCita');
    if (modalEl) {
        bootstrap.Modal.getOrCreateInstance(modalEl).show();
    }
}

let debounceCitaPlaca = null;
function onCitaPlacaInput(val) {
    clearTimeout(debounceCitaPlaca);
    debounceCitaPlaca = setTimeout(() => {
        verificarPlacaParaCita(val);
    }, 400);
}

async function verificarPlacaParaCita(placa, forzarNuevo = false) {
    if (!placa || placa.trim().length < 4) return;
    const placaLimpia = placa.trim().toUpperCase();
    const info = document.getElementById('citaVehiculoInfo');
    const feedback = document.getElementById('citaPlacaFeedback');
    const seccionNuevo = document.getElementById('seccionCitaVehiculoNuevo');
    const alertaTexto = document.getElementById('alertaPlacaCitaTexto');
    const btnEnviar = document.getElementById('btnEnviarCita');

    if (forzarNuevo) {
        if (info) info.value = 'Vehículo nuevo - Registro Rápido';
        if (feedback) feedback.innerHTML = '<span class="text-primary fw-semibold"><i class="fa-solid fa-sparkles me-1"></i> Completa los campos abajo para registrar tu auto.</span>';
        if (seccionNuevo) seccionNuevo.classList.remove('d-none');
        if (btnEnviar) btnEnviar.disabled = false;
        return;
    }

    if (info) info.value = 'Consultando sistema...';

    try {
        const [resVeh, resOTs] = await Promise.all([
            fetch(`${API_BASE}/vehiculos/placa/${encodeURIComponent(placaLimpia)}`),
            fetch(`${API_BASE}/ordenes-trabajo/historial/placa/${encodeURIComponent(placaLimpia)}`)
        ]);

        if (resVeh.ok) {
            const veh = await resVeh.json();
            const ots = resOTs.ok ? await resOTs.json() : [];
            const otActiva = ots.find(o => o.estado !== 'ENTREGADO' && o.estado !== 'CANCELADO');

            if (otActiva) {
                // Regla de bloqueo: si tiene reparación en curso, no puede agendar
                if (info) info.value = `${veh.marca} ${veh.modelo} (REPARACIÓN EN CURSO)`;
                if (feedback) feedback.innerHTML = '<span class="text-danger fw-bold"><i class="fa-solid fa-triangle-exclamation me-1"></i> Este vehículo ya tiene un trabajo en curso en taller.</span>';
                if (alertaTexto) {
                    alertaTexto.innerHTML = `<strong class="text-danger">Vehículo con orden activa (${otActiva.codigoOT}).</strong> No es necesario agendar otra cita hasta que su mantenimiento actual sea concluido y entregado.`;
                }
                if (seccionNuevo) seccionNuevo.classList.add('d-none');
                if (btnEnviar) btnEnviar.disabled = true;
                return;
            }

            // Vehículo registrado y libre de reparaciones activas
            if (info) info.value = `${veh.marca} ${veh.modelo} (${veh.anio || 2021})`;
            if (feedback) feedback.innerHTML = '<span class="text-success fw-semibold"><i class="fa-solid fa-circle-check me-1"></i> Vehículo registrado en taller. Listo para agendar.</span>';
            if (alertaTexto) {
                alertaTexto.textContent = 'Vehículo detectado correctamente. Elige tu fecha y turno preferido.';
            }
            if (seccionNuevo) seccionNuevo.classList.add('d-none');
            if (btnEnviar) btnEnviar.disabled = false;

        } else {
            // Placa no registrada: Solicitar datos de vehículo nuevo
            if (info) info.value = 'Placa nueva - Ingrese datos abajo';
            if (feedback) feedback.innerHTML = '<span class="text-warning-emphasis fw-semibold"><i class="fa-solid fa-circle-info me-1"></i> Placa nueva. Ingrese propietario y modelo abajo.</span>';
            if (alertaTexto) {
                alertaTexto.textContent = 'Es la primera vez que ingresas esta placa. Completa tus datos para crear tu ficha vehicular.';
            }
            if (seccionNuevo) seccionNuevo.classList.remove('d-none');
            if (btnEnviar) btnEnviar.disabled = false;
        }
    } catch (e) {
        console.error('Error verificando placa para cita:', e);
    }
}

async function enviarSolicitudCita(event) {
    if (event) event.preventDefault();

    const placa = document.getElementById('citaInputPlaca')?.value.trim().toUpperCase();
    const motivo = document.getElementById('citaInputMotivo')?.value.trim();
    const fecha = document.getElementById('citaInputFecha')?.value;
    const turno = document.getElementById('citaInputTurno')?.value || 'MAÑANA';

    if (!placa || !motivo) {
        showToast('Complete la placa y el motivo de la cita', 'warning');
        return;
    }

    const seccionNuevo = document.getElementById('seccionCitaVehiculoNuevo');
    const esNuevo = seccionNuevo && !seccionNuevo.classList.contains('d-none');

    let nombre = null;
    let telefono = null;
    let marca = null;
    let modelo = null;
    let anio = null;
    let km = null;
    let combustible = null;

    if (esNuevo) {
        nombre = document.getElementById('citaNuevoClienteNombre')?.value.trim();
        telefono = document.getElementById('citaNuevoClienteTelefono')?.value.trim();
        marca = document.getElementById('citaNuevoVehiculoMarca')?.value.trim();
        modelo = document.getElementById('citaNuevoVehiculoModelo')?.value.trim();
        const aVal = document.getElementById('citaNuevoVehiculoAnio')?.value;
        const kmVal = document.getElementById('citaNuevoVehiculoKm')?.value;
        anio = aVal ? parseInt(aVal) : null;
        km = kmVal ? parseInt(kmVal) : null;
        combustible = document.getElementById('citaNuevoVehiculoCombustible')?.value || 'Gasolina';

        if (!nombre || !telefono || !marca || !modelo) {
            showToast('Por favor ingrese nombre, teléfono, marca y modelo del vehículo', 'warning');
            return;
        }
    }

    const payload = {
        placa: placa,
        motivoFalla: motivo,
        fechaDeseada: fecha,
        turnoDeseado: turno,
        nombreCliente: nombre,
        telefono: telefono,
        marca: marca,
        modelo: modelo,
        anio: anio,
        kilometraje: km,
        combustible: combustible
    };

    const btnEnviar = document.getElementById('btnEnviarCita');
    if (btnEnviar) {
        btnEnviar.disabled = true;
        btnEnviar.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-1"></i> Enviando...';
    }

    try {
        const res = await fetch(`${API_BASE}/citas`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'No se pudo procesar la solicitud de cita');
        }

        const citaGuardada = await res.json();

        // Cerrar modal
        const modalEl = document.getElementById('modalAgendarCita');
        if (modalEl) {
            const inst = bootstrap.Modal.getInstance(modalEl);
            if (inst) inst.hide();
        }

        showToast(`¡Cita ${citaGuardada.codigoTicket} enviada con éxito! Revisa la campanita para ver la confirmación`, 'success');

        // Actualizar campanitas
        actualizarCampanaTrabajador();
        actualizarCampanaCliente(placa);

        // Si estamos en la ficha de cliente, refrescar
        const viewFicha = document.getElementById('viewConsultaCliente');
        if (viewFicha && !viewFicha.classList.contains('d-none')) {
            const placaActual = document.getElementById('fichaPlacaNum')?.textContent?.trim();
            if (placaActual === placa) {
                actualizarCampanaCliente(placa);
            }
        } else {
            // Si estaba en el portal, cargar la ficha de este vehículo
            const inSerie = document.getElementById('inputPlacaSerie');
            const inNumero = document.getElementById('inputPlacaNumero');
            const partes = placa.split('-');
            if (partes.length === 2 && inSerie && inNumero) {
                inSerie.value = partes[0];
                inNumero.value = partes[1];
                consultarSeguimientoCliente();
            }
        }

    } catch (err) {
        showToast(err.message, 'danger');
    } finally {
        if (btnEnviar) {
            btnEnviar.disabled = false;
            btnEnviar.innerHTML = '<i class="fa-regular fa-paper-plane me-1"></i> Enviar Solicitud de Cita';
        }
    }
}

// --------------------------------------------------------
// CAMPANITAS DE NOTIFICACIONES (DESPLEGABLES FLOTANTES)
// --------------------------------------------------------

function toggleCampanaTrabajador(event) {
    if (event) event.stopPropagation();
    const menu = document.getElementById('menuNotifTrabajador');
    if (!menu) return;
    const isHidden = menu.classList.contains('d-none');
    
    // Cerrar el otro menú si estuviera abierto
    const menuCli = document.getElementById('menuNotifCliente');
    if (menuCli) menuCli.classList.add('d-none');

    if (isHidden) {
        menu.classList.remove('d-none');
        actualizarCampanaTrabajador();
    } else {
        menu.classList.add('d-none');
    }
}

function toggleCampanaCliente(event) {
    if (event) event.stopPropagation();
    const menu = document.getElementById('menuNotifCliente');
    if (!menu) return;
    const isHidden = menu.classList.contains('d-none');
    
    // Cerrar el menú del taller si estuviera abierto
    const menuTrab = document.getElementById('menuNotifTrabajador');
    if (menuTrab) menuTrab.classList.add('d-none');

    if (isHidden) {
        menu.classList.remove('d-none');
        const placa = document.getElementById('fichaPlacaNum')?.textContent?.trim();
        if (placa) {
            actualizarCampanaCliente(placa);
            // Marcar badge de campanita como visto
            document.getElementById('badgeCampanaCliente')?.classList.add('d-none');
        }
    } else {
        menu.classList.add('d-none');
    }
}

async function actualizarCampanaTrabajador() {
    try {
        const res = await fetch(`${API_BASE}/citas/pendientes`);
        if (!res.ok) return;
        const citas = await res.json();

        const badge = document.getElementById('badgeCampanaTrabajador');
        const conteo = document.getElementById('conteoNotifTrabajador');
        const lista = document.getElementById('listaNotifTrabajador');

        if (badge) {
            if (citas.length > 0) {
                badge.textContent = citas.length;
                badge.classList.remove('d-none');
            } else {
                badge.classList.add('d-none');
            }
        }
        if (conteo) conteo.textContent = `${citas.length} pendiente${citas.length === 1 ? '' : 's'}`;

        if (lista) {
            if (citas.length === 0) {
                lista.innerHTML = `
                    <div class="p-4 text-center text-muted">
                        <i class="fa-regular fa-calendar-check fs-2 text-secondary mb-2 d-block"></i>
                        <p class="small mb-0">No hay solicitudes de citas pendientes en este momento.</p>
                    </div>
                `;
            } else {
                lista.innerHTML = citas.map(c => `
                    <div class="notif-item-card">
                        <div class="d-flex align-items-center justify-content-between mb-1">
                            <span class="badge bg-dark font-monospace">${c.placa}</span>
                            <span class="badge bg-danger-subtle text-danger small">${c.codigoTicket}</span>
                        </div>
                        <div class="fw-bold text-dark small mb-1">${c.vehiculoDescripcion || 'Vehículo'}</div>
                        <div class="small text-secondary mb-1">
                            <i class="fa-solid fa-user text-muted me-1"></i> ${c.nombreCliente} &bull; 
                            <i class="fa-solid fa-phone text-muted me-1"></i> ${c.telefonoContacto}
                        </div>
                        <div class="small text-muted mb-2">
                            <i class="fa-solid fa-calendar-day text-primary me-1"></i> Solicitada para: <strong>${c.fechaDeseada}</strong> (${c.turnoDeseado})
                        </div>
                        <div class="small text-dark p-2 bg-white rounded border mb-2 fst-italic">
                            "${c.motivoFalla}"
                        </div>
                        <div class="d-flex align-items-center justify-content-end gap-2 pt-1 border-top">
                            <button type="button" class="btn btn-sm btn-outline-danger px-2 py-1 small fw-semibold" onclick="rechazarCitaTrabajador(${c.id}, '${c.placa}')">
                                <i class="fa-solid fa-xmark me-1"></i> Rechazar
                            </button>
                            <button type="button" class="btn btn-sm btn-success px-3 py-1 small fw-bold" onclick="aceptarCitaTrabajador(${c.id}, '${c.placa}')">
                                <i class="fa-solid fa-check me-1"></i> Aceptar
                            </button>
                        </div>
                    </div>
                `).join('');
            }
        }
    } catch (e) {
        console.error('Error actualizando campanita de trabajadores:', e);
    }
}

async function actualizarCampanaCliente(placa) {
    if (!placa) return;
    try {
        const res = await fetch(`${API_BASE}/citas/placa/${encodeURIComponent(placa)}`);
        if (!res.ok) return;
        const citas = await res.json();

        const badge = document.getElementById('badgeCampanaCliente');
        const conteo = document.getElementById('conteoNotifCliente');
        const lista = document.getElementById('listaNotifCliente');

        const noLeidas = citas.filter(c => !c.leidaPorCliente);
        if (badge) {
            if (noLeidas.length > 0) {
                badge.classList.remove('d-none');
            } else {
                badge.classList.add('d-none');
            }
        }
        if (conteo) conteo.textContent = `${citas.length}`;

        if (lista) {
            if (citas.length === 0) {
                lista.innerHTML = `
                    <div class="p-4 text-center text-muted">
                        <i class="fa-regular fa-bell-slash fs-2 text-secondary mb-2 d-block"></i>
                        <p class="small mb-0">No registras solicitudes de citas previas.</p>
                    </div>
                `;
            } else {
                lista.innerHTML = citas.map(c => {
                    let badgeEstado = '';
                    let borderClass = '';
                    if (c.estado === 'CONFIRMADA') {
                        badgeEstado = '<span class="badge bg-success"><i class="fa-solid fa-circle-check me-1"></i> ¡Cita Confirmada!</span>';
                        borderClass = 'border-success bg-success-subtle';
                    } else if (c.estado === 'PENDIENTE') {
                        badgeEstado = '<span class="badge bg-warning text-dark"><i class="fa-solid fa-clock me-1"></i> En Evaluación</span>';
                        borderClass = 'border-warning bg-warning-subtle';
                    } else if (c.estado === 'RECHAZADA') {
                        badgeEstado = '<span class="badge bg-danger"><i class="fa-solid fa-circle-xmark me-1"></i> Solicitud Rechazada</span>';
                        borderClass = 'border-danger bg-danger-subtle';
                    } else {
                        badgeEstado = '<span class="badge bg-secondary">Atendida</span>';
                        borderClass = 'border-secondary';
                    }

                    return `
                        <div class="notif-item-card ${borderClass} mb-2">
                            <div class="d-flex align-items-center justify-content-between mb-1">
                                ${badgeEstado}
                                <span class="small text-muted font-monospace">${c.codigoTicket}</span>
                            </div>
                            <div class="small fw-semibold text-dark mb-1">${c.mensajeRespuesta || 'Tu cita está siendo evaluada por el taller.'}</div>
                            <div class="small text-muted" style="font-size: 0.75rem;">
                                <i class="fa-regular fa-calendar me-1"></i> <strong>Fecha:</strong> ${c.fechaDeseada} ${c.horaConfirmada ? `&bull; <strong>Hora:</strong> ${c.horaConfirmada}` : `(${c.turnoDeseado})`}
                            </div>
                        </div>
                    `;
                }).join('');
            }
        }
    } catch (e) {
        console.error('Error actualizando campanita de cliente:', e);
    }
}

async function aceptarCitaTrabajador(id, placa) {
    try {
        const hora = prompt(`Confirmar hora de atención para la placa ${placa}:`, '10:00 AM');
        if (hora === null) return; // cancelado por usuario

        const res = await fetch(`${API_BASE}/citas/${id}/confirmar`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ horaConfirmada: hora.trim() || '10:00 AM' })
        });

        if (!res.ok) throw new Error('No se pudo confirmar la cita');
        showToast(`Cita para placa ${placa} confirmada a las ${hora.trim() || '10:00 AM'}`, 'success');
        actualizarCampanaTrabajador();
        actualizarCampanaCliente(placa);
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

async function rechazarCitaTrabajador(id, placa) {
    try {
        const motivo = prompt(`Motivo del rechazo para la placa ${placa} (opcional):`, 'Sin disponibilidad en el turno solicitado');
        if (motivo === null) return; // cancelado por usuario

        const res = await fetch(`${API_BASE}/citas/${id}/rechazar`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ motivoRechazo: motivo.trim() })
        });

        if (!res.ok) throw new Error('No se pudo rechazar la cita');
        showToast(`Solicitud para placa ${placa} rechazada`, 'info');
        actualizarCampanaTrabajador();
        actualizarCampanaCliente(placa);
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

// Cerrar ventanas flotantes al hacer clic en cualquier otra parte del documento
document.addEventListener('click', (e) => {
    const menuTrabajador = document.getElementById('menuNotifTrabajador');
    const btnTrabajador = document.getElementById('btnCampanaTrabajador');
    if (menuTrabajador && !menuTrabajador.classList.contains('d-none')) {
        if (!menuTrabajador.contains(e.target) && !btnTrabajador.contains(e.target)) {
            menuTrabajador.classList.add('d-none');
        }
    }

    const menuCliente = document.getElementById('menuNotifCliente');
    const btnCliente = document.getElementById('btnCampanaCliente');
    if (menuCliente && !menuCliente.classList.contains('d-none')) {
        if (!menuCliente.contains(e.target) && !btnCliente.contains(e.target)) {
            menuCliente.classList.add('d-none');
        }
    }
});
