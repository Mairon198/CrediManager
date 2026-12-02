<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Cliente"%>
<%
    request.setAttribute("tituloPagina", "Clientes");
    List<Cliente> clientes = (List<Cliente>) request.getAttribute("clientes");
    String filtro = (String) request.getAttribute("filtro");
    int paginaActual = request.getAttribute("paginaActual") == null ? 1 : (Integer)request.getAttribute("paginaActual");
    int totalPaginas = request.getAttribute("totalPaginas") == null ? 1 : (Integer)request.getAttribute("totalPaginas");
    String mensaje = (String) session.getAttribute("mensajeClientes");
    if (mensaje != null) session.removeAttribute("mensajeClientes");
    String errorClientes = (String) session.getAttribute("errorClientes");
    if (errorClientes != null) session.removeAttribute("errorClientes");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Clientes</h1>
        <p class="subtitle">Administra la información de los clientes de CrediManager.</p></div>
</div>

<% if (mensaje != null) { %>
<div class="alert alert-success"><%=mensaje%></div>
<% } %>
<% if (errorClientes != null) { %>
<div class="alert alert-danger"><%=util.Web.esc(errorClientes)%></div>
<% } %>

<div class="view-toolbar">
    <div class="view-description">Consulta, búsqueda y administración de clientes.</div>
    <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/clientes?accion=nuevo">
        <i class="bi bi-plus-lg me-1"></i>Nuevo cliente</a>
</div>

<div class="panel view-panel">
    <form class="filter-bar" method="get" action="<%=request.getContextPath()%>/clientes">
        <input type="hidden" name="accion" value="listar">
        <div class="input-group">
            <span class="input-group-text"><i class="bi bi-search"></i></span>
            <input class="form-control" name="filtro" value="<%=filtro == null ? "" : filtro%>"
                   placeholder="Buscar por DNI, nombre o teléfono...">
            <button class="btn btn-outline-secondary" type="submit">Buscar</button>
            <a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/clientes?accion=listar">Limpiar</a>
        </div>
    </form>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead><tr><th>DNI</th><th>Nombre completo</th><th>Teléfono</th><th>Correo</th><th>Ingreso mensual</th><th>Estado</th><th>Acciones</th></tr></thead>
            <tbody>
            <% if (clientes == null || clientes.isEmpty()) { %>
                <tr><td colspan="7" class="empty-state"><i class="bi bi-inbox"></i>
                    <strong>No hay registros para mostrar</strong>
                    <span>Registra un cliente o modifica tu búsqueda.</span></td></tr>
            <% } else { for (Cliente c : clientes) { %>
                <tr>
                    <td><%=c.getIdentidad()%></td>
                    <td><strong><%=c.getNombreCompleto()%></strong></td>
                    <td><%=c.getTelefono() == null ? "—" : c.getTelefono()%></td>
                    <td><%=c.getCorreo() == null ? "—" : c.getCorreo()%></td>
                    <td>L. <%=c.getIngresoMensual() == null ? "0.00" : c.getIngresoMensual().toPlainString()%></td>
                    <td><span class="badge <%=c.isActivo() ? "bg-success" : "bg-secondary"%>"><%=c.isActivo() ? "Activo" : "Inactivo"%></span></td>
                    <td class="text-nowrap">
                        <a class="btn btn-sm btn-outline-primary" title="Editar"
                           href="<%=request.getContextPath()%>/clientes?accion=editar&id=<%=c.getId()%>"><i class="bi bi-pencil"></i></a>
                        <% if (c.isActivo()) { %>
                        <form class="d-inline" method="post" action="<%=request.getContextPath()%>/clientes"
                              onsubmit="return confirm('¿Deseas desactivar este cliente?');">
                            <input type="hidden" name="accion" value="desactivar">
                            <input type="hidden" name="id" value="<%=c.getId()%>">
                            <button class="btn btn-sm btn-outline-danger" title="Desactivar" type="submit"><i class="bi bi-person-x"></i></button>
                        </form>
                        <% } %>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
    <% if (totalPaginas > 1) { %>
    <nav class="d-flex justify-content-between align-items-center p-3" aria-label="Paginación de clientes">
      <small class="text-secondary">Página <%=paginaActual%> de <%=totalPaginas%></small>
      <div class="btn-group btn-group-sm">
        <% if (paginaActual > 1) { %><a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/clientes?accion=listar&pagina=<%=paginaActual-1%>&filtro=<%=java.net.URLEncoder.encode(filtro==null?"":""+filtro, "UTF-8")%>">Anterior</a><% } %>
        <% if (paginaActual < totalPaginas) { %><a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/clientes?accion=listar&pagina=<%=paginaActual+1%>&filtro=<%=java.net.URLEncoder.encode(filtro==null?"":""+filtro, "UTF-8")%>">Siguiente</a><% } %>
      </div>
    </nav><% } %>
</div>
<jsp:include page="/includes/footer.jsp"/>
