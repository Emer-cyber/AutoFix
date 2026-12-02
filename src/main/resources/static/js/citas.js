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
    document.getElementById('citaDocumento').value = contextoCliente.documento || document.getElementById('inputDocumentoCliente').value || '';
    if (inputTurno) inputTurno.value = 'MAÑANA';

    // Fecha mínima: mañana
    const manana = new Date(); manana.setDate(manana.getDate() + 1);
    const mananaStr = `${manana.getFullYear()}-${String(manana.getMonth()+1).padStart(2,"0")}-${String(manana.getDate()).padStart(2,"0")}`;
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

async function verificarPlacaParaCita(placa) {
    if (!placa || placa.trim().length < 4) return;
    const info = document.getElementById('citaVehiculoInfo');
    const nuevo = document.getElementById('seccionCitaVehiculoNuevo');
    const boton = document.getElementById('btnEnviarCita');
    try {
        const res = await apiFetch(`${API_BASE}/portal/disponibilidad/${encodeURIComponent(placa.trim())}`);
        const estado = await res.json();
        info.value = estado.ordenActiva ? 'Vehículo con reparación en curso' : estado.registrado ? 'Vehículo registrado' : 'Primera visita al taller';
        nuevo.classList.toggle('d-none', estado.registrado);
        boton.disabled = estado.ordenActiva;
        document.getElementById('citaPlacaFeedback').textContent = estado.ordenActiva ? 'Debe concluir la reparación actual antes de solicitar otra cita.' : 'Complete el documento del titular y la fecha de atención.';
    } catch (error) { showToast(error.message, 'danger'); }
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
        documento: document.getElementById('citaDocumento').value.trim(),
        combustible: combustible
    };

    const btnEnviar = document.getElementById('btnEnviarCita');
    if (btnEnviar) {
        btnEnviar.disabled = true;
        btnEnviar.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-1"></i> Enviando...';
    }

    try {
        const res = await apiFetch(`${API_BASE}/citas`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const err = await res.json();
            throw new Error(err.mensaje || 'No se pudo procesar la solicitud de cita');
        }

        const citaGuardada = await res.json();
        document.getElementById('inputDocumentoCliente').value = payload.documento;
        contextoCliente = {placa, documento:payload.documento};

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
        const res = await apiFetch(`${API_BASE}/citas/pendientes`);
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
                            <span class="badge bg-dark font-monospace">${escapeHtml(c.placa)}</span>
                            <span class="badge bg-danger-subtle text-danger small">${escapeHtml(c.codigoTicket)}</span>
                        </div>
                        <div class="fw-bold text-dark small mb-1">${escapeHtml(c.vehiculoDescripcion || 'Vehículo')}</div>
                        <div class="small text-secondary mb-1">
                            <i class="fa-solid fa-user text-muted me-1"></i> ${escapeHtml(c.nombreCliente)} &bull;
                            <i class="fa-solid fa-phone text-muted me-1"></i> ${escapeHtml(c.telefonoContacto)}
                        </div>
                        <div class="small text-muted mb-2">
                            <i class="fa-solid fa-calendar-day text-primary me-1"></i> Solicitada para: <strong>${escapeHtml(c.fechaDeseada)}</strong> (${escapeHtml(c.turnoDeseado)})
                        </div>
                        <div class="small text-dark p-2 bg-white rounded border mb-2 fst-italic">
                            "${escapeHtml(c.motivoFalla)}"
                        </div>
                        <div class="d-flex align-items-center justify-content-end gap-2 pt-1 border-top">
                            <button type="button" class="btn btn-sm btn-outline-danger px-2 py-1 small fw-semibold" onclick="rechazarCitaTrabajador(${escapeHtml(c.id)})">
                                <i class="fa-solid fa-xmark me-1"></i> Rechazar
                            </button>
                            <button type="button" class="btn btn-sm btn-success px-3 py-1 small fw-bold" onclick="aceptarCitaTrabajador(${escapeHtml(c.id)})">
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
        if (!contextoCliente.documento) return;
        const seguimiento = await consultarPortal(placa, contextoCliente.documento);
        const citas = seguimiento.citas;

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
                        <div class="notif-item-card ${escapeHtml(borderClass)} mb-2">
                            <div class="d-flex align-items-center justify-content-between mb-1">
                                ${badgeEstado}
                                <span class="small text-muted font-monospace">${escapeHtml(c.codigoTicket)}</span>
                            </div>
                            <div class="small fw-semibold text-dark mb-1">${escapeHtml(c.mensajeRespuesta || 'Tu cita está siendo evaluada por el taller.')}</div>
                            <div class="small text-muted" style="font-size: 0.75rem;">
                                <i class="fa-regular fa-calendar me-1"></i> <strong>Fecha:</strong> ${escapeHtml(c.fechaDeseada)} ${c.horaConfirmada ? `&bull; <strong>Hora:</strong> ${escapeHtml(c.horaConfirmada)}` : `(${c.turnoDeseado})`}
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

function aceptarCitaTrabajador(id) { abrirGestionCita(id, 'confirmar'); }
function rechazarCitaTrabajador(id) { abrirGestionCita(id, 'rechazar'); }
