<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Nueva solicitud de préstamo"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Nueva solicitud de préstamo</h1><p class="subtitle">Administra la información de una solicitud de CrediManager.</p></div>
</div>
<div class="panel form-panel"><form action="<%=request.getContextPath()%>/prestamos" method="post" class="row g-3">
<input type="hidden" name="accion" value="guardar">
<div class="col-md-6"><label class="form-label">Cliente *</label><select class="form-select" name="cliente_id" required><option value="">Seleccione un cliente</option></select><div class="form-text">La lista se cargará al conectar el Servlet.</div></div>
<div class="col-md-6"><label class="form-label">Tipo de préstamo *</label><select class="form-select" name="tipo_prestamo_id" required><option value="">Seleccione un tipo</option></select></div>
<div class="col-md-6"><label class="form-label">Monto solicitado (L) *</label><input class="form-control" type="number" min="1" step="0.01" name="monto" required></div>
<div class="col-md-6"><label class="form-label">Plazo (meses) *</label><input class="form-control" type="number" min="1" name="plazo_meses" required></div>
<div class="col-12"><label class="form-label">Destino del préstamo</label><textarea class="form-control" name="destino" rows="3"></textarea></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/prestamos?accion=listar">Cancelar</a><button class="btn btn-primary">Guardar solicitud</button></div>
</form></div>
<jsp:include page="/includes/footer.jsp"/>
