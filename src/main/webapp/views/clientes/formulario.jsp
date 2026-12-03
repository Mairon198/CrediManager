<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelo.Cliente,util.Web"%>
<%
    Cliente cliente = (Cliente) request.getAttribute("cliente");
    boolean edicion = Boolean.TRUE.equals(request.getAttribute("modoEdicion"));
    String titulo = edicion ? "Editar cliente" : "Registrar cliente";
    request.setAttribute("tituloPagina", titulo);
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">EXPEDIENTE DEL CLIENTE</p>
        <h1><%=Web.esc(titulo)%></h1>
        <p class="subtitle">Ingresa los datos personales, contacto y capacidad económica mensual.</p>
    </div>
    <a class="btn btn-outline-secondary btn-sm px-3" href="<%=ctx%>/clientes?accion=listar">
        <i class="bi bi-arrow-left me-1"></i> Volver al listado
    </a>
</div>

<% if (error != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(error)%></span>
    </div>
<% } %>

<div class="panel form-panel">
    <form action="<%=ctx%>/clientes" method="post" class="row g-3">
        <input type="hidden" name="accion" value="<%=edicion ? "actualizar" : "guardar"%>">
        <% if (edicion && cliente != null) { %>
            <input type="hidden" name="cliente_id" value="<%=cliente.getId()%>">
        <% } %>

        <div class="col-12"><div class="form-section-title">Identificación y nombre</div></div>

        <div class="col-md-6">
            <label class="form-label">Identidad / DNI *</label>
            <input class="form-control" name="identificacion" required maxlength="15"
                   placeholder="0801-1990-12345" value="<%=cliente == null ? "" : Web.esc(cliente.getIdentidad())%>">
            <div class="form-text">13 dígitos con o sin guiones (se normaliza automáticamente).</div>
        </div>
        <div class="col-md-6">
            <label class="form-label">Teléfono de contacto</label>
            <input class="form-control" name="telefono" maxlength="20" placeholder="9999-9999"
                   value="<%=cliente == null || cliente.getTelefono() == null ? "" : Web.esc(cliente.getTelefono())%>">
        </div>

        <div class="col-md-6">
            <label class="form-label">Nombres *</label>
            <input class="form-control" name="nombre" required maxlength="60" placeholder="Ej. Carlos Alberto"
                   value="<%=cliente == null ? "" : Web.esc(cliente.getNombre())%>">
        </div>
        <div class="col-md-6">
            <label class="form-label">Apellidos *</label>
            <input class="form-control" name="apellido" required maxlength="60" placeholder="Ej. Mejía Flores"
                   value="<%=cliente == null ? "" : Web.esc(cliente.getApellido())%>">
        </div>

        <div class="col-12 mt-4"><div class="form-section-title">Perfil laboral y domicilio</div></div>

        <div class="col-md-6">
            <label class="form-label">Correo electrónico</label>
            <input class="form-control" type="email" name="correo" maxlength="120" placeholder="cliente@correo.hn"
                   value="<%=cliente == null || cliente.getCorreo() == null ? "" : Web.esc(cliente.getCorreo())%>">
        </div>
        <div class="col-md-6">
            <label class="form-label">Ocupación o actividad económica</label>
            <input class="form-control" name="ocupacion" maxlength="100" placeholder="Ej. Comerciante, Ingeniero, Docente"
                   value="<%=cliente == null || cliente.getOcupacion() == null ? "" : Web.esc(cliente.getOcupacion())%>">
        </div>

        <div class="col-md-6">
            <label class="form-label">Ingreso mensual comprobable (L) *</label>
            <div class="input-group">
                <span class="input-group-text">L</span>
                <input class="form-control" type="number" step="0.01" min="0" name="ingreso_mensual" required
                       value="<%=cliente == null || cliente.getIngresoMensual() == null ? "0.00" : cliente.getIngresoMensual().toPlainString()%>">
            </div>
            <div class="form-text">La cuota máxima aprobable será hasta el 40 % de este ingreso.</div>
        </div>

        <div class="col-12">
            <label class="form-label">Dirección de domicilio</label>
            <textarea class="form-control" name="direccion" rows="2" maxlength="200"
                      placeholder="Colonia, bloque, calle o referencia domiciliaria..."><%=cliente == null || cliente.getDireccion() == null ? "" : Web.esc(cliente.getDireccion())%></textarea>
        </div>

        <div class="form-actions">
            <a class="btn btn-outline-secondary" href="<%=ctx%>/clientes?accion=listar">Cancelar</a>
            <button class="btn btn-primary" type="submit">
                <i class="bi bi-check2-circle me-1"></i> <%=edicion ? "Guardar cambios" : "Registrar cliente"%>
            </button>
        </div>
    </form>
</div>
<jsp:include page="/includes/footer.jsp"/>
