<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Préstamos"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Préstamos</h1><p class="subtitle">Administra la información de los préstamos de CrediManager.</p></div>
</div>

<div class="view-toolbar">
 <div class="view-description">Consulta de solicitudes y préstamos registrados.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/prestamos?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Nueva solicitud</a>
</div>
<div class="panel view-panel">
 <form class="filter-bar row g-2" method="get"><input type="hidden" name="accion" value="listar"><div class="col-md-4"><select class="form-select" name="estado"><option value="">Todos los estados</option><option>SOLICITADO</option><option>APROBADO</option><option>ACTIVO</option><option>EN_MORA</option><option>CANCELADO</option><option>RECHAZADO</option></select></div><div class="col-md-3"><button class="btn btn-outline-secondary w-100">Filtrar</button></div></form>
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>N.º préstamo</th><th>Cliente</th><th>Tipo</th><th>Monto</th><th>Fecha</th><th>Estado</th><th>Acciones</th></tr></thead>
 <tbody><tr><td colspan="7" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay registros para mostrar</strong><span>Cuando se registren datos, aparecerán en esta tabla.</span></td></tr></tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
