<%@page contentType="text/html" pageEncoding="UTF-8"%>
<% request.setAttribute("tituloPagina", "Registrar usuario"); %>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Registrar usuario</h1><p class="subtitle">Administra la información de una cuenta de usuario de CrediManager.</p></div>
</div>
<div class="panel form-panel"><form action="<%=request.getContextPath()%>/usuarios" method="post" class="row g-3">
<input type="hidden" name="accion" value="guardar">
<div class="col-md-6"><label class="form-label">Nombre de usuario *</label><input class="form-control" name="username" required></div>
<div class="col-md-6"><label class="form-label">Nombre completo *</label><input class="form-control" name="nombre" required></div>
<div class="col-md-6"><label class="form-label">Correo</label><input class="form-control" type="email" name="correo"></div>
<div class="col-md-6"><label class="form-label">Rol *</label><select class="form-select" name="rol" required><option value="">Seleccione</option><option>ADMIN</option><option>ASESOR</option><option>CAJERO</option></select></div>
<div class="col-md-6"><label class="form-label">Contraseña inicial *</label><input class="form-control" type="password" name="password" minlength="8" required></div>
<div class="col-md-6"><label class="form-label">Estado</label><select class="form-select" name="activo"><option value="true">Activo</option><option value="false">Inactivo</option></select></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/usuarios?accion=listar">Cancelar</a><button class="btn btn-primary">Guardar usuario</button></div>
</form></div>
<jsp:include page="/includes/footer.jsp"/>
