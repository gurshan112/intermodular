import { guard } from "/js/auth/guard.js";
import { app }   from "/js/core/app.js";
import { api }   from "/js/core/api.js";
import { bind }  from "/js/core/events.js";

app.run(async () => {
    await guard.requireRole("ADMIN");

    const id = new URLSearchParams(window.location.search).get("id");
    if (!id) { location.href = "/admin/inmuebles/index.html"; return; }

    const inmueble = await api.get(`/api/admin/inmuebles/${id}`);
    rellenar(inmueble);

    const form = document.getElementById("form-inmueble");
    bind(form, "submit", (e) => handleSubmit(e, id));
});

function rellenar(i) {
    document.getElementById("titulo").value        = i.titulo        || "";
    document.getElementById("descripcion").value   = i.descripcion   || "";
    document.getElementById("precio").value        = i.precio        || "";
    document.getElementById("superficie_m2").value = i.superficie_m2 || "";
    document.getElementById("habitaciones").value  = i.habitaciones  || 0;
    document.getElementById("banos").value         = i.banos         || 0;
    document.getElementById("garaje").checked      = !!i.garaje;
    document.getElementById("piscina").checked     = !!i.piscina;
    document.getElementById("ascensor").checked    = !!i.ascensor;
    document.getElementById("estado").value        = i.estado        || "disponible";
    document.getElementById("id_municipio").value  = i.id_municipio  || "";
    document.getElementById("id_tipo").value       = i.id_tipo       || "";
    document.getElementById("id_operacion").value  = i.id_operacion  || "";
}

async function handleSubmit(e, id) {
    e.preventDefault();

    const data = {
        titulo:        document.getElementById("titulo").value,
        descripcion:   document.getElementById("descripcion").value,
        precio:        parseFloat(document.getElementById("precio").value),
        superficie_m2: parseInt(document.getElementById("superficie_m2").value),
        habitaciones:  parseInt(document.getElementById("habitaciones").value) || 0,
        banos:         parseInt(document.getElementById("banos").value) || 0,
        garaje:        document.getElementById("garaje").checked,
        piscina:       document.getElementById("piscina").checked,
        ascensor:      document.getElementById("ascensor").checked,
        estado:        document.getElementById("estado").value,
        id_municipio:  parseInt(document.getElementById("id_municipio").value),
        id_tipo:       parseInt(document.getElementById("id_tipo").value),
        id_operacion:  parseInt(document.getElementById("id_operacion").value),
    };

    await api.put(`/api/admin/inmuebles/${id}`, data);
    window.location.href = "/admin/inmuebles/index.html";
}
