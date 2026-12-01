<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Registrar tipo de préstamo"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Registrar tipo de préstamo</h1><p class="subtitle">Administra la información de un tipo de préstamo de CrediManager.</p></div>
</div>
<div class="panel form-panel"><form action="<%=request.getContextPath()%>/tipos" method="post" class="row g-3">
<input type="hidden" name="accion" value="guardar">
<div class="col-md-6"><label class="form-label">Nombre del tipo *</label><input class="form-control" name="nombre" required></div>
<div class="col-md-6"><label class="form-label">Tasa de interés (%) *</label><input class="form-control" type="number" min="0" step="0.01" name="tasa_interes" required></div>
<div class="col-md-6"><label class="form-label">Monto mínimo (L)</label><input class="form-control" type="number" min="0" step="0.01" name="monto_minimo"></div>
<div class="col-md-6"><label class="form-label">Monto máximo (L)</label><input class="form-control" type="number" min="0" step="0.01" name="monto_maximo"></div>
<div class="col-md-6"><label class="form-label">Plazo mínimo (meses)</label><input class="form-control" type="number" min="1" name="plazo_minimo"></div>
<div class="col-md-6"><label class="form-label">Plazo máximo (meses)</label><input class="form-control" type="number" min="1" name="plazo_maximo"></div>
<div class="col-12"><label class="form-label">Descripción</label><textarea class="form-control" name="descripcion" rows="3"></textarea></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/tipos?accion=listar">Cancelar</a><button class="btn btn-primary">Guardar tipo</button></div>
</form></div>
<jsp:include page="/includes/footer.jsp"/>
