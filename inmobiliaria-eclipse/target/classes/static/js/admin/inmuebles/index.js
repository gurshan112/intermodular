import { guard } from "/js/auth/guard.js";
import { app }   from "/js/core/app.js";
import { api }   from "/js/core/api.js";
import { bind }  from "/js/core/events.js";
import { e }     from "/js/core/utils.js";

app.run(async () => {
    await guard.requireRole("ADMIN");

    const inmuebles = await api.get("/api/admin/inmuebles");
    render(inmuebles);
    bindEvents();
});

function render(inmuebles) {
    const tabla = document.getElementById("tabla-inmuebles");

    if (inmuebles.length === 0) {
        tabla.innerHTML = `<tr><td colspan="7" class="text-muted text-center">No hay inmuebles</td></tr>`;
        return;
    }

    tabla.innerHTML = inmuebles.map(i => `
        <tr>
            <td>${e(i.id)}</td>
            <td>${e(i.titulo)}</td>
            <td>${e(i.precio.toLocaleString("es-ES"))} €</td>
            <td>${e(i.estado)}</td>
            <td>
                <a href="/inmuebles/show.html?id=${i.id}" class="btn btn-sm btn-info">Ver</a>
                <a href="/admin/inmuebles/edit.html?id=${i.id}" class="btn btn-sm btn-warning">Editar</a>
                <button class="btn btn-sm btn-danger"
                        data-action="eliminar" data-id="${i.id}">
                    Eliminar
                </button>
            </td>
        </tr>
    `).join("");
}

function bindEvents() {
    const tabla = document.getElementById("tabla-inmuebles");
    bind(tabla, "click", async (e) => {
        const el = e.target.closest("[data-action]");
        if (!el) return;
        if (el.dataset.action === "eliminar") {
            if (!confirm("¿Eliminar este inmueble?")) return;
            await api.delete(`/api/admin/inmuebles/${el.dataset.id}`);
            el.closest("tr").remove();
        }
    });
}
