import { app }  from "/js/core/app.js";
import { api }  from "/js/core/api.js";
import { auth } from "/js/auth/auth.js";
import { e }    from "/js/core/utils.js";
import { bind } from "/js/core/events.js";

app.run(async () => {
    const user = await auth.meOptional();
    renderNav(user);

    // Leer filtros de la URL (vienen del buscador del index)
    const params = new URLSearchParams(window.location.search);
    const filtro = {};
    if (params.get("idTipo"))      filtro.id_tipo       = parseInt(params.get("idTipo"));
    if (params.get("idOperacion")) filtro.id_operacion  = parseInt(params.get("idOperacion"));
    if (params.get("idMunicipio")) filtro.id_municipio  = parseInt(params.get("idMunicipio"));
    if (params.get("precioMax"))   filtro.precio_max    = parseFloat(params.get("precioMax"));
    if (params.get("precioMin"))   filtro.precio_min    = parseFloat(params.get("precioMin"));
    if (params.get("texto"))       filtro.texto         = params.get("texto");

    // Prerellenar inputs con los valores de la URL
    if (filtro.id_operacion) document.getElementById("sel-operacion").value = filtro.id_operacion;
    if (filtro.id_tipo)      document.getElementById("sel-tipo").value      = filtro.id_tipo;
    if (filtro.precio_max)   document.getElementById("precio-max").value   = filtro.precio_max;
    if (filtro.precio_min)   document.getElementById("precio-min").value   = filtro.precio_min;
    if (filtro.texto)        document.getElementById("texto").value         = filtro.texto;

    await cargar(filtro);

    const form = document.getElementById("form-filtros");
    bind(form, "submit", async (e) => {
        e.preventDefault();
        await cargar(leerFiltros());
    });

    const btnLimpiar = document.getElementById("btn-limpiar");
    bind(btnLimpiar, "click", async () => {
        form.reset();
        await cargar({});
    });
});

async function cargar(filtro) {
    const lista = document.getElementById("lista-inmuebles");
    lista.innerHTML = "<p class='text-muted'>Cargando...</p>";

    const inmuebles = await api.post("/api/inmuebles/buscar", filtro);

    document.getElementById("contador").textContent =
        inmuebles.length + " resultado" + (inmuebles.length !== 1 ? "s" : "");

    if (inmuebles.length === 0) {
        lista.innerHTML = "<p class='text-muted'>No se encontraron inmuebles con esos filtros.</p>";
        return;
    }

    lista.innerHTML = inmuebles.map(i => `
        <div class="card mb-3">
            <div class="row g-0">
                <div class="col-md-4">
                    <img src="${e(i.imagen_principal || 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=400&q=80')}"
                         class="img-fluid rounded-start" style="height:200px;object-fit:cover;width:100%"
                         onerror="this.src='https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=400&q=80'"
                         alt="${e(i.titulo)}">
                </div>
                <div class="col-md-8">
                    <div class="card-body">
                        <span class="badge ${i.operacion === 'Venta' ? 'bg-primary' : 'bg-success'} mb-1">
                            ${e(i.operacion)}
                        </span>
                        <h5 class="card-title">${e(i.titulo)}</h5>
                        <p class="card-text text-muted mb-1">
                            📍 ${e(i.municipio)}, ${e(i.provincia)}
                        </p>
                        <p class="card-text mb-1">
                            ${i.habitaciones > 0 ? `🛏 ${i.habitaciones} hab. &nbsp;` : ''}
                            ${i.banos > 0 ? `🚿 ${i.banos} baños &nbsp;` : ''}
                            📐 ${i.superficie_m2} m²
                        </p>
                        <p class="card-text">
                            <strong class="text-primary fs-5">
                                ${formatPrecio(i.precio, i.operacion)}
                            </strong>
                        </p>
                        <a href="/inmuebles/show.html?id=${i.id}" class="btn btn-outline-primary btn-sm">
                            Ver detalles
                        </a>
                    </div>
                </div>
            </div>
        </div>
    `).join("");
}

function leerFiltros() {
    const f = {};
    const tipo      = document.getElementById("sel-tipo").value;
    const operacion = document.getElementById("sel-operacion").value;
    const municipio = document.getElementById("sel-municipio").value;
    const precioMin = document.getElementById("precio-min").value;
    const precioMax = document.getElementById("precio-max").value;
    const hab       = document.getElementById("habitaciones").value;
    const texto     = document.getElementById("texto").value.trim();

    if (tipo)      f.id_tipo       = parseInt(tipo);
    if (operacion) f.id_operacion  = parseInt(operacion);
    if (municipio) f.id_municipio  = parseInt(municipio);
    if (precioMin) f.precio_min    = parseFloat(precioMin);
    if (precioMax) f.precio_max    = parseFloat(precioMax);
    if (hab)       f.habitaciones  = parseInt(hab);
    if (document.getElementById("chk-garaje").checked)   f.garaje   = true;
    if (document.getElementById("chk-piscina").checked)  f.piscina  = true;
    if (document.getElementById("chk-ascensor").checked) f.ascensor = true;
    if (texto)     f.texto         = texto;
    return f;
}

function renderNav(user) {
    const nav = document.getElementById("nav-user");
    if (!nav) return;
    if (user) {
        nav.innerHTML = `
            <span class="navbar-text me-3">Hola, ${e(user.nombre)}</span>
            <a href="/usuario/perfil.html" class="btn btn-outline-secondary btn-sm me-2">Mi cuenta</a>
            <button id="btn-logout" class="btn btn-outline-danger btn-sm">Salir</button>
        `;
        document.getElementById("btn-logout")
            .addEventListener("click", async () => {
                await api.post("/api/logout");
                window.location.href = "/login.html";
            });
    } else {
        nav.innerHTML = `
            <a href="/login.html" class="btn btn-outline-primary btn-sm me-2">Entrar</a>
            <a href="/register.html" class="btn btn-primary btn-sm">Registrarse</a>
        `;
    }
}

function formatPrecio(precio, operacion) {
    const n = parseFloat(precio).toLocaleString("es-ES");
    return operacion === "Alquiler" ? n + " €/mes" : n + " €";
}
