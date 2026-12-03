<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Cliente,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Clientes");
    List<Cliente> clientes = (List<Cliente>) request.getAttribute("clientes");
    String filtro = (String) request.getAttribute("filtro");
    int paginaActual = request.getAttribute("paginaActual") == null ? 1 : (Integer) request.getAttribute("paginaActual");
    int totalPaginas = request.getAttribute("totalPaginas") == null ? 1 : (Integer) request.getAttribute("totalPaginas");
    String mensaje = (String) session.getAttribute("mensajeClientes");
    if (mensaje != null) session.removeAttribute("mensajeClientes");
    String errorClientes = (String) session.getAttribute("errorClientes");
    if (errorClientes != null) session.removeAttribute("errorClientes");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">DIRECTORIO DE ACREDITADOS</p>
        <h1>Clientes</h1>
        <p class="subtitle">Consulta, registra y administra el expediente financiero de cada cliente.</p>
    </div>
    <a class="btn btn-primary px-3" href="<%=ctx%>/clientes?accion=nuevo">
        <i class="bi bi-person-plus-fill me-1"></i> Nuevo cliente
    </a>
</div>

<% if (mensaje != null) { %>
    <div class="alert alert-success d-flex align-items-center gap-2">
        <i class="bi bi-check-circle-fill"></i><span><%=Web.esc(mensaje)%></span>
    </div>
<% } %>
<% if (errorClientes != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(errorClientes)%></span>
    </div>
<% } %>

<div class="panel view-panel">
    <form class="filter-bar row g-2 align-items-center" method="get" action="<%=ctx%>/clientes">
        <input type="hidden" name="accion" value="listar">
        <div class="col-md-7 col-lg-6">
            <div class="input-group">
                <span class="input-group-text"><i class="bi bi-search"></i></span>
                <input class="form-control" name="filtro" value="<%=Web.esc(filtro)%>"
                       placeholder="Buscar por DNI (0801-1990-12345), nombre o teléfono...">
            </div>
        </div>
        <div class="col-md-5 col-lg-4 d-flex gap-2">
            <button class="btn btn-primary px-3" type="submit">Buscar</button>
            <% if (filtro != null && !filtro.isBlank()) { %>
                <a class="btn btn-outline-secondary" href="<%=ctx%>/clientes?accion=listar">Limpiar</a>
            <% } %>
        </div>
    </form>

    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Cliente</th>
                    <th>Identidad / DNI</th>
                    <th>Contacto</th>
                    <th>Ocupación</th>
                    <th class="text-end">Ingreso mensual</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
            <% if (clientes == null || clientes.isEmpty()) { %>
                <tr>
                    <td colspan="7" class="empty-state">
                        <i class="bi bi-people"></i>
                        <strong>No se encontraron clientes</strong>
                        <span>Registra un nuevo cliente o ajusta el término de búsqueda.</span>
                    </td>
                </tr>
            <% } else {
                for (Cliente c : clientes) {
                    String ini = ((c.getNombre() != null && !c.getNombre().isEmpty() ? "" + c.getNombre().charAt(0) : "C")
                            + (c.getApellido() != null && !c.getApellido().isEmpty() ? "" + c.getApellido().charAt(0) : "")).toUpperCase();
            %>
                <tr>
                    <td>
                        <div class="entity-cell">
                            <div class="entity-avatar"><%=Web.esc(ini)%></div>
                            <div class="entity-meta">
                                <strong><%=Web.esc(c.getNombreCompleto())%></strong>
                                <small><%=c.getCorreo() == null ? "Sin correo registrado" : Web.esc(c.getCorreo())%></small>
                            </div>
                        </div>
                    </td>
                    <td><span class="code-chip"><%=Web.esc(c.getIdentidad())%></span></td>
                    <td><%=c.getTelefono() == null ? "—" : Web.esc(c.getTelefono())%></td>
                    <td><%=c.getOcupacion() == null ? "—" : Web.esc(c.getOcupacion())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(c.getIngresoMensual())%></td>
                    <td>
                        <span class="status-pill <%=c.isActivo() ? "status-activo" : "status-inactivo"%>">
                            <%=c.isActivo() ? "Activo" : "Inactivo"%>
                        </span>
                    </td>
                    <td class="text-end text-nowrap">
                        <div class="action-group">
                            <a class="btn btn-sm btn-outline-primary btn-icon" title="Editar cliente"
                               href="<%=ctx%>/clientes?accion=editar&id=<%=c.getId()%>">
                                <i class="bi bi-pencil"></i>
                            </a>
                            <a class="btn btn-sm btn-outline-secondary btn-icon" title="Nueva solicitud de préstamo"
                               href="<%=ctx%>/prestamos?accion=nuevo&clienteId=<%=c.getId()%>">
                                <i class="bi bi-cash-stack"></i>
                            </a>
                            <% if (c.isActivo()) { %>
                            <form class="d-inline" method="post" action="<%=ctx%>/clientes"
                                  onsubmit="return confirm('¿Deseas desactivar a este cliente?');">
                                <input type="hidden" name="accion" value="desactivar">
                                <input type="hidden" name="id" value="<%=c.getId()%>">
                                <button class="btn btn-sm btn-outline-danger btn-icon" title="Desactivar" type="submit">
                                    <i class="bi bi-person-x"></i>
                                </button>
                            </form>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>

    <% if (totalPaginas > 1) { %>
    <nav class="pagination-bar" aria-label="Paginación de clientes">
        <small class="text-secondary fw-semibold">Página <%=paginaActual%> de <%=totalPaginas%></small>
        <div class="btn-group btn-group-sm">
            <% if (paginaActual > 1) { %>
                <a class="btn btn-outline-secondary"
                   href="<%=ctx%>/clientes?accion=listar&pagina=<%=paginaActual - 1%>&filtro=<%=java.net.URLEncoder.encode(filtro == null ? "" : filtro, "UTF-8")%>">
                    <i class="bi bi-chevron-left"></i> Anterior
                </a>
            <% } %>
            <% if (paginaActual < totalPaginas) { %>
                <a class="btn btn-outline-secondary"
                   href="<%=ctx%>/clientes?accion=listar&pagina=<%=paginaActual + 1%>&filtro=<%=java.net.URLEncoder.encode(filtro == null ? "" : filtro, "UTF-8")%>">
                    Siguiente <i class="bi bi-chevron-right"></i>
                </a>
            <% } %>
        </div>
    </nav>
    <% } %>
</div>
<jsp:include page="/includes/footer.jsp"/>
