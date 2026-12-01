<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Tipos de préstamo"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Tipos de préstamo</h1><p class="subtitle">Administra la información de los tipos de préstamo de CrediManager.</p></div>
</div>

<div class="view-toolbar">
 <div class="view-description">Catálogo de productos crediticios disponibles.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/tipos?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Nuevo tipo</a>
</div>
<div class="panel view-panel">
 
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>Nombre</th><th>Tasa de interés</th><th>Monto mínimo</th><th>Monto máximo</th><th>Plazo mínimo</th><th>Plazo máximo</th><th>Estado</th><th>Acciones</th></tr></thead>
 <tbody><tr><td colspan="8" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay registros para mostrar</strong><span>Cuando se registren datos, aparecerán en esta tabla.</span></td></tr></tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
