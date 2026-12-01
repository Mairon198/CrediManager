<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.TipoPrestamo,util.Web"%>
<%
    TipoPrestamo t = (TipoPrestamo) request.getAttribute("tipo");
    boolean edicion = t != null && t.getId() > 0;
    String titulo = edicion ? "Editar tipo de préstamo" : "Registrar tipo de préstamo";
    request.setAttribute("tituloPagina", titulo);
    String error = (String) request.getAttribute("error");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1><%=titulo%></h1><p class="subtitle">Condiciones del producto crediticio.</p></div>
</div>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>
<div class="panel form-panel"><form action="<%=request.getContextPath()%>/tipos" method="post" class="row g-3">
<input type="hidden" name="accion" value="guardar">
<% if (edicion) { %><input type="hidden" name="tipo_prestamo_id" value="<%=t.getId()%>"><% } %>
<div class="col-md-6"><label class="form-label">Nombre del tipo *</label><input class="form-control" name="nombre" maxlength="60" required value="<%=t == null ? "" : Web.esc(t.getNombre())%>"></div>
<div class="col-md-6"><label class="form-label">Tasa de interés anual (%) *</label><input class="form-control" type="number" min="0" max="100" step="0.01" name="tasa_interes" required value="<%=t == null ? "" : t.getTasaInteresAnual().toPlainString()%>"></div>
<div class="col-md-6"><label class="form-label">Monto mínimo (L) *</label><input class="form-control" type="number" min="0.01" step="0.01" name="monto_minimo" required value="<%=t == null ? "" : t.getMontoMinimo().toPlainString()%>"></div>
<div class="col-md-6"><label class="form-label">Monto máximo (L) *</label><input class="form-control" type="number" min="0.01" step="0.01" name="monto_maximo" required value="<%=t == null ? "" : t.getMontoMaximo().toPlainString()%>"></div>
<div class="col-md-6"><label class="form-label">Plazo mínimo (meses) *</label><input class="form-control" type="number" min="1" name="plazo_minimo" required value="<%=t == null ? "" : t.getPlazoMinimoMeses()%>"></div>
<div class="col-md-6"><label class="form-label">Plazo máximo (meses) *</label><input class="form-control" type="number" min="1" name="plazo_maximo" required value="<%=t == null ? "" : t.getPlazoMaximoMeses()%>"></div>
<div class="col-md-4"><label class="form-label">Mora mensual (%)</label><input class="form-control" type="number" min="0" max="100" step="0.01" name="porcentaje_mora" value="<%=t == null ? "5.00" : t.getPorcentajeMora().toPlainString()%>"></div>
<div class="col-md-4"><label class="form-label">¿Requiere garantía o fiador?</label><select class="form-select" name="requiere_garantia"><option value="false">No</option><option value="true" <%=t != null && t.isRequiereGarantia() ? "selected" : ""%>>Sí</option></select></div>
<div class="col-md-4"><label class="form-label">Estado</label><select class="form-select" name="activo"><option value="true">Activo</option><option value="false" <%=t != null && !t.isActivo() ? "selected" : ""%>>Inactivo</option></select></div>
<div class="col-12"><label class="form-label">Descripción</label><textarea class="form-control" name="descripcion" maxlength="200" rows="3"><%=t == null || t.getDescripcion() == null ? "" : Web.esc(t.getDescripcion())%></textarea></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/tipos?accion=listar">Cancelar</a><button class="btn btn-primary" type="submit"><%=edicion ? "Guardar cambios" : "Guardar tipo"%></button></div>
</form></div>
<jsp:include page="/includes/footer.jsp"/>
