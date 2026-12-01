<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Cliente"%>
<%
    Cliente cliente = (Cliente) request.getAttribute("cliente");
    boolean edicion = Boolean.TRUE.equals(request.getAttribute("modoEdicion"));
    String titulo = edicion ? "Editar cliente" : "Registrar cliente";
    request.setAttribute("tituloPagina", titulo);
    String error = (String) request.getAttribute("error");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div><p class="eyebrow">GESTIÓN DE CARTERA</p>
        <h1><%=titulo%></h1>
        <p class="subtitle">Completa la información del cliente.</p></div>
</div>
<% if (error != null) { %><div class="alert alert-danger"><%=error%></div><% } %>

<div class="panel form-panel">
    <form action="<%=request.getContextPath()%>/clientes" method="post" class="row g-3">
        <input type="hidden" name="accion" value="<%=edicion ? "actualizar" : "guardar"%>">
        <% if (edicion && cliente != null) { %>
            <input type="hidden" name="cliente_id" value="<%=cliente.getId()%>">
        <% } %>
        <div class="col-md-6"><label class="form-label">Identidad / DNI *</label>
            <input class="form-control" name="identificacion" required maxlength="15"
                   placeholder="0801-1990-12345" value="<%=cliente == null ? "" : cliente.getIdentidad()%>"></div>
        <div class="col-md-6"><label class="form-label">Teléfono</label>
            <input class="form-control" name="telefono" maxlength="20" value="<%=cliente == null || cliente.getTelefono() == null ? "" : cliente.getTelefono()%>"></div>
        <div class="col-md-6"><label class="form-label">Nombre *</label>
            <input class="form-control" name="nombre" required maxlength="60" value="<%=cliente == null ? "" : cliente.getNombre()%>"></div>
        <div class="col-md-6"><label class="form-label">Apellido *</label>
            <input class="form-control" name="apellido" required maxlength="60" value="<%=cliente == null ? "" : cliente.getApellido()%>"></div>
        <div class="col-md-6"><label class="form-label">Correo</label>
            <input class="form-control" type="email" name="correo" maxlength="120" value="<%=cliente == null || cliente.getCorreo() == null ? "" : cliente.getCorreo()%>"></div>
        <div class="col-md-6"><label class="form-label">Ocupación</label>
            <input class="form-control" name="ocupacion" maxlength="100" value="<%=cliente == null || cliente.getOcupacion() == null ? "" : cliente.getOcupacion()%>"></div>
        <div class="col-md-12"><label class="form-label">Dirección</label>
            <textarea class="form-control" name="direccion" rows="2" maxlength="200"><%=cliente == null || cliente.getDireccion() == null ? "" : cliente.getDireccion()%></textarea></div>
        <div class="col-md-6"><label class="form-label">Ingreso mensual (L)</label>
            <input class="form-control" type="number" step="0.01" min="0" name="ingreso_mensual"
                   value="<%=cliente == null || cliente.getIngresoMensual() == null ? "0.00" : cliente.getIngresoMensual().toPlainString()%>"></div>
        <div class="form-actions">
            <a class="btn btn-light" href="<%=request.getContextPath()%>/clientes?accion=listar">Cancelar</a>
            <button class="btn btn-primary" type="submit"><%=edicion ? "Guardar cambios" : "Guardar cliente"%></button>
        </div>
    </form>
</div>
<jsp:include page="/includes/footer.jsp"/>
