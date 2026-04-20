import { app }  from "/js/core/app.js";
import { api }  from "/js/core/api.js";
import { auth } from "/js/auth/auth.js";
import { bind } from "/js/core/events.js";
import { e }    from "/js/core/utils.js";

app.run(async () => {
    const id = new URLSearchParams(window.location.search).get("id");
    if (!id) { location.href = "/inmuebles/index.html"; return; }

    const [user, inmueble] = await Promise.all([
        auth.meOptional(),
        api.get(`/api/inmuebles/${id}`)
    ]);

    render(inmueble);
    renderFavorito(user, inmueble);
    renderFormMensaje(user, inmueble);
});

function render(i) {
    document.title = i.titulo + " — Hogar";

    // Galería
    const principal = document.getElementById("img-principal");
    if (i.imagenes && i.imagenes.length > 0) {
        principal.src = i.imagenes[0];
        const miniaturas = document.getElementById("miniaturas");
        if (miniaturas) {
            miniaturas.innerHTML = i.imagenes.map((url, idx) => `
                <img src="${e(url)}" class="img-thumbnail" style="width:80px;height:60px;object-fit:cover;cursor:pointer;"
                     onclick="document.getElementById('img-principal').src='${e(url)}'" alt="">
            `).join("");
        }
    }

    // Badges
    document.getElementById("badge-operacion").textContent = i.operacion;
    document.getElementById("badge-operacion").className =
        "badge " + (i.operacion === "Venta" ? "bg-primary" : "bg-success") + " me-1";
    document.getElementById("badge-estado").textContent = i.estado;

    // Datos principales
    document.getElementById("titulo").textContent = i.titulo;
    document.getElementById("ubicacion").textContent = `📍 ${i.municipio}, ${i.provincia}`;
    document.getElementById("precio").textContent =
        parseFloat(i.precio).toLocaleString("es-ES") + (i.operacion === "Alquiler" ? " €/mes" : " €");
    document.getElementById("precio-m2").textContent =
        i.superficie_m2 > 0
            ? Math.round(i.precio / i.superficie_m2).toLocaleString("es-ES") + " €/m²"
            : "";

    // Specs
    document.getElementById("superficie").textContent = i.superficie_m2 + " m²";
    document.getElementById("habitaciones").textContent = i.habitaciones;
    document.getElementById("banos").textContent = i.banos;
    document.getElementById("tipo").textContent = i.tipo;
    document.getElementById("operacion").textContent = i.operacion;
    document.getElementById("estado-spec").textContent = i.estado;

    // Extras
    const extras = document.getElementById("extras");
    extras.innerHTML = [
        i.garaje   ? "🚗 Garaje"   : '<span class="text-muted text-decoration-line-through">🚗 Garaje</span>',
        i.piscina  ? "🏊 Piscina"  : '<span class="text-muted text-decoration-line-through">🏊 Piscina</span>',
        i.ascensor ? "🛗 Ascensor" : '<span class="text-muted text-decoration-line-through">🛗 Ascensor</span>',
    ].map(t => `<span class="me-3">${t}</span>`).join("");

    // Descripción
    document.getElementById("descripcion").textContent = i.descripcion || "";

    // Anunciante
    document.getElementById("anunciante-nombre").textContent = i.anunciante || "—";
    const telLink = document.getElementById("anunciante-tel");
    if (i.telefono_anunciante) {
        telLink.textContent = "📞 " + i.telefono_anunciante;
        telLink.href = "tel:" + i.telefono_anunciante.replace(/\s/g, "");
    }
}

function renderFavorito(user, inmueble) {
    const btn = document.getElementById("btn-favorito");
    if (!btn) return;

    if (!user) {
        btn.textContent = "♡ Inicia sesión para guardar";
        btn.disabled = true;
        return;
    }

    bind(btn, "click", async () => {
        const res = await api.post(`/api/inmuebles/${inmueble.id}/favorito`);
        btn.textContent = res.favorito ? "♥ Guardado" : "♡ Guardar en favoritos";
        btn.classList.toggle("btn-danger", res.favorito);
        btn.classList.toggle("btn-outline-secondary", !res.favorito);
    });
}

function renderFormMensaje(user, inmueble) {
    const section = document.getElementById("seccion-mensaje");
    if (!section) return;

    if (!user) {
        section.innerHTML = `
            <p class="text-muted">
                <a href="/login.html">Inicia sesión</a> para contactar con el anunciante.
            </p>`;
        return;
    }

    section.innerHTML = `
        <form id="form-mensaje">
            <div class="mb-3">
                <label class="form-label">Tu mensaje</label>
                <textarea id="contenido" class="form-control" rows="4"
                    placeholder="Hola, me interesa este inmueble. ¿Podría concertar una visita?" required></textarea>
            </div>
            <button class="btn btn-primary">Enviar mensaje</button>
            <div id="msg-ok" class="text-success mt-2" style="display:none">
                ✅ Mensaje enviado correctamente
            </div>
        </form>`;

    const form = document.getElementById("form-mensaje");
    bind(form, "submit", async (e) => {
        e.preventDefault();
        const contenido = document.getElementById("contenido").value;
        await api.post(`/api/inmuebles/${inmueble.id}/mensaje`, { contenido, id_inmueble: inmueble.id });
        form.style.display = "none";
        document.getElementById("msg-ok").style.display = "block";
    });
}
