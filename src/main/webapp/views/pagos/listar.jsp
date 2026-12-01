<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Pagos"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Pagos</h1><p class="subtitle">Administra la información de los pagos de CrediManager.</p></div>
</div>

<div class="view-toolbar">
 <div class="view-description">Historial de pagos recibidos y registrados.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/pagos?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Registrar pago</a>
</div>
<div class="panel view-panel">
 <form class="filter-bar row g-2" method="get"><input type="hidden" name="accion" value="listar"><div class="col-md-4"><input class="form-control" type="date" name="desde"></div><div class="col-md-4"><input class="form-control" type="date" name="hasta"></div><div class="col-md-3"><button class="btn btn-outline-secondary w-100">Filtrar fechas</button></div></form>
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>Recibo</th><th>Préstamo</th><th>Cliente</th><th>Fecha</th><th>Monto</th><th>Método</th><th>Acciones</th></tr></thead>
 <tbody><tr><td colspan="7" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay registros para mostrar</strong><span>Cuando se registren datos, aparecerán en esta tabla.</span></td></tr></tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
