<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Registrar pago"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Registrar pago</h1><p class="subtitle">Administra la información de un pago de CrediManager.</p></div>
</div>
<div class="panel form-panel"><form action="<%=request.getContextPath()%>/pagos" method="post" class="row g-3">
<input type="hidden" name="accion" value="registrar">
<div class="col-md-6"><label class="form-label">ID del préstamo *</label><input class="form-control" type="number" min="1" name="prestamo_id" required></div>
<div class="col-md-6"><label class="form-label">Cuota *</label><input class="form-control" type="number" min="1" name="cuota_id" required></div>
<div class="col-md-6"><label class="form-label">Monto recibido (L) *</label><input class="form-control" type="number" min="0.01" step="0.01" name="monto" required></div>
<div class="col-md-6"><label class="form-label">Método de pago *</label><select class="form-select" name="metodo" required><option value="">Seleccione</option><option>Efectivo</option><option>Transferencia</option><option>Depósito</option><option>Tarjeta</option></select></div>
<div class="col-12"><label class="form-label">Referencia / observación</label><input class="form-control" name="referencia"></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/pagos?accion=listar">Cancelar</a><button class="btn btn-primary">Registrar pago</button></div>
</form></div>
<jsp:include page="/includes/footer.jsp"/>
