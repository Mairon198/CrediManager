<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.TipoPrestamo,util.Web"%>
<%
    TipoPrestamo t = (TipoPrestamo) request.getAttribute("tipo");
    boolean edicion = t != null && t.getId() > 0;
    String titulo = edicion ? "Editar tipo de préstamo" : "Registrar tipo de préstamo";
    request.setAttribute("tituloPagina", titulo);
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">PARÁMETROS FINANCIEROS</p>
        <h1><%=Web.esc(titulo)%></h1>
        <p class="subtitle">Los cambios futuros no alteran las tasas pactadas en préstamos ya otorgados.</p>
    </div>
    <a class="btn btn-outline-secondary btn-sm px-3" href="<%=ctx%>/tipos?accion=listar">
        <i class="bi bi-arrow-left me-1"></i> Volver al catálogo
    </a>
</div>

<% if (error != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(error)%></span>
    </div>
<% } %>

<div class="panel form-panel">
    <form action="<%=ctx%>/tipos" method="post" class="row g-3">
        <input type="hidden" name="accion" value="guardar">
        <% if (edicion) { %>
            <input type="hidden" name="tipo_prestamo_id" value="<%=t.getId()%>">
        <% } %>

        <div class="col-12"><div class="form-section-title">Identificación y tasas</div></div>

        <div class="col-md-6">
            <label class="form-label">Nombre del producto *</label>
            <input class="form-control" name="nombre" maxlength="60" required placeholder="Ej. Personal, Vehicular, Hipotecario"
                   value="<%=t == null ? "" : Web.esc(t.getNombre())%>">
        </div>
        <div class="col-md-3">
            <label class="form-label">Tasa anual (%) *</label>
            <div class="input-group">
                <input class="form-control" type="number" min="0" max="100" step="0.01" name="tasa_interes" required
                       value="<%=t == null ? "" : t.getTasaInteresAnual().toPlainString()%>">
                <span class="input-group-text">%</span>
            </div>
        </div>
        <div class="col-md-3">
            <label class="form-label">Mora mensual (%)</label>
            <div class="input-group">
                <input class="form-control" type="number" min="0" max="100" step="0.01" name="porcentaje_mora"
                       value="<%=t == null ? "5.00" : t.getPorcentajeMora().toPlainString()%>">
                <span class="input-group-text">%</span>
            </div>
        </div>

        <div class="col-12 mt-4"><div class="form-section-title">Límites de colocación y respaldo</div></div>

        <div class="col-md-6">
            <label class="form-label">Monto mínimo (L) *</label>
            <div class="input-group">
                <span class="input-group-text">L</span>
                <input class="form-control" type="number" min="0.01" step="0.01" name="monto_minimo" required
                       value="<%=t == null ? "" : t.getMontoMinimo().toPlainString()%>">
            </div>
        </div>
        <div class="col-md-6">
            <label class="form-label">Monto máximo (L) *</label>
            <div class="input-group">
                <span class="input-group-text">L</span>
                <input class="form-control" type="number" min="0.01" step="0.01" name="monto_maximo" required
                       value="<%=t == null ? "" : t.getMontoMaximo().toPlainString()%>">
            </div>
        </div>

        <div class="col-md-4">
            <label class="form-label">Plazo mínimo (meses) *</label>
            <input class="form-control" type="number" min="1" name="plazo_minimo" required
                   value="<%=t == null ? "" : t.getPlazoMinimoMeses()%>">
        </div>
        <div class="col-md-4">
            <label class="form-label">Plazo máximo (meses) *</label>
            <input class="form-control" type="number" min="1" name="plazo_maximo" required
                   value="<%=t == null ? "" : t.getPlazoMaximoMeses()%>">
        </div>
        <div class="col-md-4">
            <label class="form-label">¿Exige garantía o fiador?</label>
            <select class="form-select" name="requiere_garantia">
                <option value="false">No requerido</option>
                <option value="true" <%=t != null && t.isRequiereGarantia() ? "selected" : ""%>>Sí, obligatorio</option>
            </select>
        </div>

        <div class="col-md-8">
            <label class="form-label">Descripción comercial</label>
            <textarea class="form-control" name="descripcion" maxlength="200" rows="2"
                      placeholder="Breve resumen del destino y público objetivo..."><%=t == null || t.getDescripcion() == null ? "" : Web.esc(t.getDescripcion())%></textarea>
        </div>
        <div class="col-md-4">
            <label class="form-label">Estado en catálogo</label>
            <select class="form-select" name="activo">
                <option value="true">Activo</option>
                <option value="false" <%=t != null && !t.isActivo() ? "selected" : ""%>>Inactivo</option>
            </select>
        </div>

        <div class="form-actions">
            <a class="btn btn-outline-secondary" href="<%=ctx%>/tipos?accion=listar">Cancelar</a>
            <button class="btn btn-primary" type="submit">
                <i class="bi bi-check2-circle me-1"></i> <%=edicion ? "Guardar cambios" : "Guardar tipo"%>
            </button>
        </div>
    </form>
</div>
<jsp:include page="/includes/footer.jsp"/>
