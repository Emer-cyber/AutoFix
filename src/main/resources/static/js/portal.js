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
    const pass = document.getElementById('portalLoginPassword').value;

    try {
        const res = await apiFetch(`${API_BASE}/autenticacion/login`, {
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

        guardarSesion(authToken, currentUser, document.getElementById('checkRecordar')?.checked === true);
        await cargarDatosTaller();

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
    document.getElementById("inputDocumentoCliente").value = "72458912";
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
                <span><i class="fa-solid fa-wrench text-danger me-1"></i> ${escapeHtml(s.descripcion)}</span>
                <strong class="text-primary">S/ ${escapeHtml((s.costo || 0).toFixed(2))}</strong>
            </li>`);
        });
    }
    if (ot.repuestosUsados && ot.repuestosUsados.length > 0) {
        ot.repuestosUsados.forEach(r => {
            items.push(`<li class="d-flex justify-content-between py-1 border-bottom">
                <span><i class="fa-solid fa-gear text-secondary me-1"></i> ${escapeHtml(r.cantidad)}x ${escapeHtml(r.nombreRepuesto)}</span>
                <strong class="text-success">S/ ${escapeHtml((r.subtotal || 0).toFixed(2))}</strong>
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
                badgeEstado.textContent = 'RECEPCIÓN';
                badgeEstado.className = 'badge bg-primary rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        case 'DIAGNOSTICO':
            if (s1) s1.classList.add('completed');
            if (s2) s2.classList.add('active');
            if (trackFill) trackFill.style.width = '35%';
            if (badgeEstado) {
                badgeEstado.textContent = 'DIAGNÓSTICO';
                badgeEstado.className = 'badge bg-warning text-dark rounded-pill px-3 py-1 fw-bold text-uppercase';
            }
            break;
        case 'EN_REPARACION':
            if (s1) s1.classList.add('completed');
            if (s2) s2.classList.add('completed');
            if (s3) s3.classList.add('active');
            if (trackFill) trackFill.style.width = '60%';
            if (badgeEstado) {
                badgeEstado.textContent = 'EN REPARACIÓN';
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
                badgeEstado.textContent = 'CONTROL DE CALIDAD';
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
                badgeEstado.textContent = 'LISTO Y ENTREGADO';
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
        const documento = document.getElementById('inputDocumentoCliente').value.trim();
        if (!documento) throw new Error('Ingrese el DNI o RUC del titular');
        const seguimiento = await consultarPortal(placa, documento);
        contextoCliente = { placa, documento };
        const vehiculo = seguimiento.vehiculo;
        const ots = seguimiento.ordenes;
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
        document.getElementById('fichaVehiculoKm').textContent = vehiculo.kilometraje != null ? `${vehiculo.kilometraje.toLocaleString()} km` : 'No registrado';
        document.getElementById('fichaVehiculoCombustible').textContent = vehiculo.combustible || 'No registrado';

        document.getElementById('fichaVehiculoPropietario').textContent = seguimiento.propietario;
        document.getElementById('fichaVehiculoTelefono').textContent = seguimiento.telefono || 'Sin teléfono';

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
                <i class="fa-solid fa-stopwatch me-1"></i> ${escapeHtml(calcularTiempoDemora(otActiva.fechaIngreso, null))} transcurridas
            `;
            document.getElementById('fichaActivoDiagnostico').textContent = otActiva.diagnosticoTecnico || otActiva.fallaReportada || 'Evaluación técnica inicial en proceso.';
            document.getElementById('fichaActivoTecnico').textContent = nombreTecnico(otActiva.nombreMecanico, 'Pendiente de asignación técnica');

            let itemsHtml = '';
            let conteoItems = 0;
            if (otActiva.servicios && otActiva.servicios.length > 0) {
                otActiva.servicios.forEach(s => {
                    conteoItems++;
                    itemsHtml += `
                        <li class="d-flex justify-content-between align-items-center py-1 border-bottom">
                            <span><i class="fa-solid fa-wrench text-danger me-1"></i> ${escapeHtml(s.descripcion)}</span>
                            <strong class="text-primary">S/ ${escapeHtml((s.costo || 0).toFixed(2))}</strong>
                        </li>
                    `;
                });
            }
            if (otActiva.repuestosUsados && otActiva.repuestosUsados.length > 0) {
                otActiva.repuestosUsados.forEach(r => {
                    conteoItems++;
                    itemsHtml += `
                        <li class="d-flex justify-content-between align-items-center py-1 border-bottom">
                            <span><i class="fa-solid fa-gear text-secondary me-1"></i> ${escapeHtml(r.cantidad)}x ${escapeHtml(r.nombreRepuesto)}</span>
                            <strong class="text-success">S/ ${escapeHtml((r.subtotal || 0).toFixed(2))}</strong>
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
        badgeConteo.textContent = `${lista.length} reparacion${lista.length === 1 ? "" : "es"} registrada${lista.length === 1 ? '' : 's'}`;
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
                            <span class="text-dark fw-bold">Ingreso:</span> <span class="font-monospace text-secondary">${escapeHtml(fechaIngresoTxt)}</span>
                            <span class="text-muted mx-1">|</span>
                            <span class="text-dark fw-bold">Salida:</span> <span class="font-monospace text-secondary">${escapeHtml(fechaSalidaTxt)}</span>
                        </div>
                    </div>

                    <!-- 2. Precio final -->
                    <div class="d-flex align-items-center gap-1">
                        <span class="text-muted small fw-bold">Precio Final:</span>
                        <strong class="text-success fs-5">S/ ${escapeHtml((ot.costoTotal || 0).toFixed(2))}</strong>
                    </div>

                    <!-- 3. Lo que se ha demorado -->
                    <div class="badge-demora-tiempo">
                        <i class="fa-solid fa-stopwatch"></i> Demora: ${escapeHtml(demoraTexto)}
                    </div>

                    <!-- 4. Botón desplegable para ver u ocultar la información completa -->
                    <div>
                        <button type="button" class="btn btn-sm btn-outline-danger rounded-pill px-3 fw-bold" onclick="toggleDetalleHistorial(${escapeHtml(idx)})" id="btnToggleHistorial-${escapeHtml(idx)}">
                            Ver Detalle <i class="fa-solid fa-chevron-down ms-1" id="iconoToggleHistorial-${escapeHtml(idx)}"></i>
                        </button>
                    </div>
                </div>

                <!-- DETALLE COMPLETO (Oculto por defecto, se despliega al presionar el botón) -->
                <div id="detalleHistorial-${escapeHtml(idx)}" class="d-none pt-3 mt-3 border-top">
                    <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3">
                        <div class="d-flex align-items-center gap-2">
                            <span class="badge bg-success text-white px-2 py-1 small fw-bold">
                                <i class="fa-solid fa-circle-check me-1"></i> CONCLUIDO Y ENTREGADO
                            </span>
                            <strong class="text-dark fs-6">${escapeHtml(ot.codigoOT)}</strong>
                        </div>
                        <div class="small text-muted">
                            <i class="fa-solid fa-user-gear me-1 text-primary"></i> <strong>Mecánico Certificado:</strong> <span class="text-primary fw-semibold">${escapeHtml(nombreTecnico(ot.nombreMecanico, 'Técnico pendiente de asignación'))}</span>
                            ${ot.kilometraje ? ` &bull; <strong>Kilometraje al ingreso:</strong> ${escapeHtml(ot.kilometraje.toLocaleString())} km` : ''}
                        </div>
                    </div>

                    <div class="row g-3">
                        <div class="col-lg-7">
                            <div class="p-3 bg-white rounded-3 border h-100">
                                <div class="mb-3">
                                    <span class="text-muted small d-block fw-bold mb-1">
                                        <i class="fa-solid fa-triangle-exclamation text-warning me-1"></i> Fallo / Síntoma Reportado:
                                    </span>
                                    <span class="text-dark fw-semibold small">${escapeHtml(ot.fallaReportada || 'Mantenimiento preventivo')}</span>
                                </div>
                                <div>
                                    <span class="text-muted small d-block fw-bold mb-1">
                                        <i class="fa-solid fa-circle-check text-success me-1"></i> Diagnóstico &amp; Solución Técnica Aplicada:
                                    </span>
                                    <span class="text-secondary small">${escapeHtml(ot.diagnosticoTecnico || 'Inspección, reemplazo de partes y prueba de operatividad completada con éxito.')}</span>
                                </div>
                            </div>
                        </div>
                        <div class="col-lg-5">
                            <div class="p-3 bg-white rounded-3 border h-100">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="fw-bold small text-dark"><i class="fa-solid fa-list-check text-primary me-1"></i> Repuestos &amp; Servicios:</span>
                                    <span class="badge bg-light text-secondary border small">${escapeHtml(totalItems)} ítems</span>
                                </div>
                                <ul class="list-unstyled mb-2 small text-secondary" style="font-size: 0.8rem;">
                                    ${generarResumenItemsHistorial(ot)}
                                </ul>
                                <div class="d-flex justify-content-between align-items-center pt-2 mt-2 border-top">
                                    <span class="small fw-bold text-dark">Total Liquidado:</span>
                                    <strong class="text-success fs-5">S/ ${escapeHtml((ot.costoTotal || 0).toFixed(2))}</strong>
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
