import { guard } from "/js/auth/guard.js";
import { app }   from "/js/core/app.js";
import { api }   from "/js/core/api.js";
import { bind }  from "/js/core/events.js";

app.run(async () => {
    await guard.requireRole("ADMIN");

    const form = document.getElementById("form-inmueble");
    bind(form, "submit", handleSubmit);
});

async function handleSubmit(e) {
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

    await api.post("/api/admin/inmuebles", data);
    window.location.href = "/admin/inmuebles/index.html";
}
