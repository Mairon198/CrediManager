<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Detalle del préstamo"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Detalle del préstamo</h1><p class="subtitle">Administra la información de el préstamo seleccionado de CrediManager.</p></div>
</div>
<div class="panel form-panel"><div class="empty-state"><i class="bi bi-file-earmark-text"></i><strong>Selecciona un préstamo</strong><span>El detalle mostrará datos del cliente, monto, plazo, tasa, cuota y estado cuando el Servlet envíe el préstamo seleccionado.</span></div><div class="form-actions"><a class="btn btn-outline-primary" href="<%=request.getContextPath()%>/prestamos?accion=plan-pagos">Ver plan de pagos</a><a class="btn btn-light" href="<%=request.getContextPath()%>/prestamos?accion=listar">Volver</a></div></div>
<jsp:include page="/includes/footer.jsp"/>
