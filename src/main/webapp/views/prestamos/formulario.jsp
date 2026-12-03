<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Cliente,modelo.TipoPrestamo,util.Formato,util.Web"%>
<%
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Cliente> clientes = (List<Cliente>) request.getAttribute("clientes");
    List<TipoPrestamo> tipos = (List<TipoPrestamo>) request.getAttribute("tipos");
    String error = (String) request.getAttribute("error");
    boolean edicion = p != null && p.getId() > 0;
    int clienteSel = p == null || p.getCliente() == null ? Formato.aEntero(request.getParameter("clienteId")) : p.getCliente().getId();
    int tipoSel = p == null || p.getTipoPrestamo() == null ? Formato.aEntero(request.getParameter("tipoId")) : p.getTipoPrestamo().getId();
    String montoVal = p != null && p.getMonto() != null && p.getMonto().signum() > 0
            ? p.getMonto().toPlainString()
            : Web.param(request, "monto");
    String plazoVal = p != null && p.getPlazoMeses() > 0
            ? String.valueOf(p.getPlazoMeses())
            : Web.param(request, "plazo");
    String titulo = edicion ? "Editar solicitud " + p.getNumeroPrestamo() : "Nueva solicitud de préstamo";
    request.setAttribute("tituloPagina", titulo);
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">ORIGINACIÓN DE CRÉDITO</p>
        <h1><%=Web.esc(titulo)%></h1>
        <p class="subtitle">La tasa de interés anual y la mora se pactan según el tipo de préstamo seleccionado.</p>
    </div>
    <a class="btn btn-outline-secondary btn-sm px-3" href="<%=ctx%>/prestamos?accion=listar">
        <i class="bi bi-arrow-left me-1"></i> Volver a préstamos
    </a>
</div>

<% if (error != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(error)%></span>
    </div>
<% } %>
<% if (clientes == null || clientes.isEmpty()) { %>
    <div class="alert alert-warning">No hay clientes activos. <a class="fw-bold" href="<%=ctx%>/clientes?accion=nuevo">Registra un cliente</a> primero.</div>
<% } %>
<% if (tipos == null || tipos.isEmpty()) { %>
    <div class="alert alert-warning">No hay tipos de préstamo activos. <a class="fw-bold" href="<%=ctx%>/tipos?accion=nuevo">Registra un tipo de préstamo</a> primero.</div>
<% } %>

<div class="panel form-panel">
    <form action="<%=ctx%>/prestamos" method="post" class="row g-3">
        <input type="hidden" name="accion" value="guardar">
        <% if (edicion) { %>
            <input type="hidden" name="prestamo_id" value="<%=p.getId()%>">
        <% } %>

        <div class="col-12"><div class="form-section-title">Titular y producto financiero</div></div>

        <div class="col-md-6">
            <label class="form-label">Cliente solicitante *</label>
            <select class="form-select" name="cliente_id" required>
                <option value="">Seleccione un cliente activo</option>
                <% if (clientes != null) for (Cliente c : clientes) { %>
                    <option value="<%=c.getId()%>" <%=c.getId() == clienteSel ? "selected" : ""%>>
                        <%=Web.esc(c.getNombreCompleto())%> — <%=Web.esc(c.getIdentidad())%> (Ingreso: <%=Formato.moneda(c.getIngresoMensual())%>)
                    </option>
                <% } %>
            </select>
        </div>

        <div class="col-md-6">
            <label class="form-label">Tipo de préstamo *</label>
            <select class="form-select" name="tipo_prestamo_id" id="tipo" required>
                <option value="">Seleccione un producto crediticio</option>
                <% if (tipos != null) for (TipoPrestamo t : tipos) { %>
                    <option value="<%=t.getId()%>" <%=t.getId() == tipoSel ? "selected" : ""%>
                            data-info="Tasa <%=Formato.porcentaje(t.getTasaInteresAnual())%> anual · Monto permitido: <%=Formato.moneda(t.getMontoMinimo())%> a <%=Formato.moneda(t.getMontoMaximo())%> · Plazo: <%=t.getPlazoMinimoMeses()%> a <%=t.getPlazoMaximoMeses()%> meses<%=t.isRequiereGarantia() ? " · Exige garantía o fiador para aprobarse" : ""%>">
                        <%=Web.esc(t.getNombre())%> (<%=Formato.porcentaje(t.getTasaInteresAnual())%>)
                    </option>
                <% } %>
            </select>
        </div>

        <div class="col-12" id="tipoInfoWrap" style="display:none">
            <div class="info-callout">
                <i class="bi bi-info-circle-fill me-1"></i>
                <span id="tipoInfo"></span>
            </div>
        </div>

        <div class="col-12 mt-4"><div class="form-section-title">Condiciones solicitadas</div></div>

        <div class="col-md-6">
            <label class="form-label">Monto solicitado (L) *</label>
            <div class="input-group">
                <span class="input-group-text">L</span>
                <input class="form-control" type="number" min="1" step="0.01" name="monto" required
                       placeholder="Ej. 60000.00" value="<%=Web.esc(montoVal)%>">
            </div>
        </div>

        <div class="col-md-6">
            <label class="form-label">Plazo de amortización (meses) *</label>
            <div class="input-group">
                <input class="form-control" type="number" min="1" name="plazo_meses" required
                       placeholder="Ej. 12" value="<%=Web.esc(plazoVal)%>">
                <span class="input-group-text">meses</span>
            </div>
        </div>

        <div class="col-12">
            <label class="form-label">Destino o propósito del crédito</label>
            <textarea class="form-control" name="destino" maxlength="200" rows="3"
                      placeholder="Describe brevemente para qué se utilizará el financiamiento..."><%=p == null || p.getDestino() == null ? "" : Web.esc(p.getDestino())%></textarea>
        </div>

        <div class="form-actions">
            <a class="btn btn-outline-secondary" href="<%=ctx%>/prestamos?accion=listar">Cancelar</a>
            <button class="btn btn-primary" type="submit">
                <i class="bi bi-send-check me-1"></i> <%=edicion ? "Guardar cambios" : "Registrar solicitud"%>
            </button>
        </div>
    </form>
</div>

<script>
    (function () {
        const sel = document.getElementById('tipo');
        const info = document.getElementById('tipoInfo');
        const wrap = document.getElementById('tipoInfoWrap');
        function mostrar() {
            const o = sel.options[sel.selectedIndex];
            const texto = o ? (o.getAttribute('data-info') || '') : '';
            info.textContent = texto;
            wrap.style.display = texto ? 'block' : 'none';
        }
        sel.addEventListener('change', mostrar);
        mostrar();
    })();
</script>
<jsp:include page="/includes/footer.jsp"/>
