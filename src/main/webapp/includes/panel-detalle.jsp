<%@page pageEncoding="UTF-8"%>
<%-- Panel lateral de detalle. Se llena con la <template> de la fila elegida (ver footer.jsp). --%>
<aside class="detail-panel" id="detailPanel" aria-label="Detalle del registro">
    <button class="detail-close" type="button" data-cerrar-panel aria-label="Cerrar detalle">
        <i class="bi bi-x-lg"></i>
    </button>
    <div id="detailBody">
        <div class="detail-empty">
            <i class="bi bi-cursor"></i>
            <strong>Selecciona un registro</strong>
            <span>Haz clic en una fila de la lista para ver su detalle y sus acciones.</span>
        </div>
    </div>
</aside>
