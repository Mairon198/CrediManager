<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Plan de pagos"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Plan de pagos</h1><p class="subtitle">Administra la información de el calendario de pagos de CrediManager.</p></div>
</div>

<div class="view-toolbar"><form class="d-flex gap-2" method="get" action="<%=request.getContextPath()%>/prestamos"><input type="hidden" name="accion" value="plan-pagos"><input class="form-control form-control-sm" name="prestamoId" type="number" min="1" placeholder="ID del préstamo"><button class="btn btn-outline-secondary btn-sm">Consultar</button></form>
 <div class="view-description">Calendario de cuotas y saldos del préstamo seleccionado.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/prestamos?accion=listar"><i class="bi bi-plus-lg me-1"></i></a>
</div>
<div class="panel view-panel">
 
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>N.º cuota</th><th>Vencimiento</th><th>Capital</th><th>Interés</th><th>Mora</th><th>Total cuota</th><th>Saldo</th><th>Estado</th></tr></thead>
 <tbody><tr><td colspan="8" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay registros para mostrar</strong><span>Cuando se registren datos, aparecerán en esta tabla.</span></td></tr></tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
