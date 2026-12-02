const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

function escenario() {
    const nodos = new Map();
    function almacenamiento() {
        const datos = new Map();
        return {getItem:key=>datos.get(key)||null, setItem:(key,value)=>datos.set(key,String(value)), removeItem:key=>datos.delete(key)};
    }
    const localStorage=almacenamiento(), sessionStorage=almacenamiento();
    const document={hidden:false, addEventListener(){}, querySelectorAll(){return[];}, getElementById(id){
        if(!nodos.has(id))nodos.set(id,{textContent:'',classList:{add(){},remove(){}}});
        return nodos.get(id);
    }};
    const context=vm.createContext({localStorage,sessionStorage,document,console,setTimeout,clearTimeout,setInterval,clearInterval,queueMicrotask});
    const root=path.resolve(__dirname,'../../main/resources/static/js');
    vm.runInContext(fs.readFileSync(path.join(root,'etiquetas.js'),'utf8'),context);
    vm.runInContext(fs.readFileSync(path.join(root,'api.js'),'utf8'),context);
    vm.runInContext(fs.readFileSync(path.join(root,'gestion.js'),'utf8'),context);
    return {context,nodos,localStorage,sessionStorage};
}

test('Los textos del cliente se muestran como texto, sin crear etiquetas HTML',()=>{
    const {context}=escenario();
    const html=vm.runInContext(`currentUser={rol:'ADMIN'}; crearCardOT({id:1,estado:'RECEPCION',codigoOT:'OT-1',placaVehiculo:'ABC-123',nombreCliente:'Cliente <b>Prueba</b>',fallaReportada:'</p><script>alert(1)</script>',costoTotal:0})`,context);
    assert.ok(html.includes('Cliente &lt;b&gt;Prueba&lt;/b&gt;'));
    assert.ok(!html.includes('<script>'));
    assert.ok(html.includes('&lt;script&gt;'));
});

test('Sin Recordar sesión, el token solo se conserva en la pestaña',()=>{
    const {context,localStorage,sessionStorage}=escenario();
    vm.runInContext(`guardarSesion('token-prueba',{username:'demo',rol:'ADMIN'},false)`,context);
    assert.equal(localStorage.getItem('autofix_jwt'),null);
    assert.equal(sessionStorage.getItem('autofix_jwt'),'token-prueba');
});

test('Recordar sesión cambia el almacenamiento y cerrar sesión lo limpia',()=>{
    const {context,localStorage,sessionStorage}=escenario();
    vm.runInContext(`guardarSesion('temporal',{rol:'ADMIN'},false);guardarSesion('recordado',{rol:'ADMIN'},true)`,context);
    assert.equal(sessionStorage.getItem('autofix_jwt'),null);
    assert.equal(localStorage.getItem('autofix_jwt'),'recordado');
    vm.runInContext('limpiarSesion()',context);
    assert.equal(localStorage.getItem('autofix_jwt'),null);
    assert.equal(sessionStorage.getItem('autofix_jwt'),null);
});

test('Trabajos en curso excluye entregados y cancelados',()=>{
    const {context,nodos}=escenario();
    vm.runInContext(`listaOTsGlobal=[{estado:'EN_REPARACION',costoTotal:420},{estado:'ENTREGADO',costoTotal:810},{estado:'CANCELADO',costoTotal:50}];listaRepuestosGlobal=[];actualizarKPIs()`,context);
    assert.match(nodos.get('kpiFacturacionTotal').textContent,/420/);
    assert.match(nodos.get('kpiLiquidadoSub').textContent,/810/);
    assert.equal(nodos.get('kpiVehiculosTaller').textContent,1);
});

test('La tarjeta respeta las acciones de mecánico y recepción',()=>{
    const {context}=escenario();
    let html=vm.runInContext(`currentUser={rol:'CAJERO'};crearCardOT({id:1,estado:'EN_REPARACION',costoTotal:0})`,context);
    assert.ok(!html.includes('liquidarOTDirecto'));
    html=vm.runInContext(`currentUser={rol:'MECANICO'};crearCardOT({id:1,estado:'FINALIZADO',costoTotal:0})`,context);
    assert.ok(!html.includes('entregarOTDirecto'));
});

test('La búsqueda conserva el filtro por etapa e ignora tildes',()=>{
    const {context}=escenario();
    const ids=vm.runInContext(`filtrarOrdenesTablero([
        {id:1,estado:'EN_REPARACION',nombreCliente:'José Pérez',placaVehiculo:'ABC-123'},
        {id:2,estado:'ENTREGADO',nombreCliente:'José Pérez',placaVehiculo:'ABC-123'},
        {id:3,estado:'EN_REPARACION',nombreCliente:'Ana',placaVehiculo:'DEF-456'}
    ],'jose','EN_REPARACION').map(orden=>orden.id)`,context);
    assert.deepEqual(Array.from(ids),[1]);
});

test('El filtro de reparación incluye las órdenes en control de calidad',()=>{
    const {context}=escenario();
    const ids=vm.runInContext(`filtrarOrdenesTablero([
        {id:1,estado:'PRUEBA_RUTA',codigoOT:'OT-001'},
        {id:2,estado:'FINALIZADO',codigoOT:'OT-002'}
    ],'ot-00','EN_REPARACION').map(orden=>orden.id)`,context);
    assert.deepEqual(Array.from(ids),[1]);
});

test('La ficha y el historial muestran etiquetas legibles y escapan los nombres del técnico',async()=>{
    const {context,nodos}=escenario();
    const orden={id:1,codigoOT:'OT-001',estado:'EN_REPARACION',nombreMecanico:'Carlos <b>Quispe</b> (MOTOR_GASOLINA)',servicios:[],repuestosUsados:[],costoTotal:0};
    context.apiFetch=async url=>({ok:true,json:async()=>url.includes('/historial/')?[orden]:orden});
    context.bootstrap={Modal:function(){this.show=()=>{};}};
    context.showToast=mensaje=>assert.fail(mensaje);
    await vm.runInContext('verDetalleOT(1)',context);
    assert.equal(nodos.get('detEstadoBadge').textContent,'En reparación');
    assert.equal(nodos.get('detMecanico').textContent,'Carlos <b>Quispe</b> (Motor a gasolina)');
    vm.runInContext("document.getElementById('inputHistorialPlaca').value='ABC-123'",context);
    await vm.runInContext('consultarHistorialVehicular()',context);
    const historial=nodos.get('historialTimeline').innerHTML;
    assert.ok(historial.includes('En reparación'));
    assert.ok(historial.includes('Carlos &lt;b&gt;Quispe&lt;/b&gt; (Motor a gasolina)'));
    assert.ok(!historial.includes('EN_REPARACION'));
    assert.ok(!historial.includes('MOTOR_GASOLINA'));
});
