/**
 * AutoFix Pro - Lógica Frontend JavaScript
 * Sistema de Gestión de Taller Mecánico & Órdenes de Trabajo
 * Tecsup Arequipa - Semestre 4
 */

function cargarEstadoAuth() {
    const storedUser = leerUsuarioGuardado();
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

function actualizarNavbarAuth() {
    const userBadge = document.getElementById('userBadge');
    const userName = document.getElementById('userName');
    const btnLogin = document.getElementById('btnLogin');
    const btnLogout = document.getElementById('btnLogout');

    if (!userBadge || !userName) return;

    if (currentUser && authToken) {
        let badgeColor = 'bg-primary';
        let rolEtiqueta = currentUser.rol || 'USUARIO';
        if (currentUser.rol === 'ADMIN' || currentUser.rol === 'JEFE_TALLER') {
            badgeColor = 'bg-danger';
            rolEtiqueta = 'Jefe Taller';
        } else if (currentUser.rol === 'MECANICO') {
            badgeColor = 'bg-info text-dark';
            rolEtiqueta = 'Mecánico';
        } else if (currentUser.rol === 'CAJERO') {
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
    const pass = document.getElementById('loginPassword').value;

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
        showToast(`Bienvenido, ${currentUser.nombreCompleto} (${currentUser.rol})`, 'success');
        bootstrap.Modal.getInstance(document.getElementById('modalLogin')).hide();
    } catch (err) {
        showToast(err.message, 'danger');
    }
}

function cerrarSesion() {
    authToken = null;
    currentUser = null;
    limpiarSesion();
    listaOTsGlobal = []; listaRepuestosGlobal = []; listaVehiculosGlobal = []; listaClientesGlobal = []; listaMecanicosGlobal = []; agendaCitas = [];
    detenerActualizaciones();
    document.getElementById("portalLoginPassword").value = "";
    actualizarNavbarAuth();

    // Expulsar al usuario y enviarlo directamente al Login (pestaña Personal Taller)
    volverAlPortal();
    cambiarTabPortal('trabajador');
    window.scrollTo({ top: 0, behavior: 'smooth' });

    showToast('Sesión cerrada correctamente.', 'info');
}

// ========================================================
// TOAST NOTIFICATIONS (Alertas elegantes)
// ========================================================
