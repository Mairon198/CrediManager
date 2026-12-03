<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.util.Map,java.util.Collections,modelo.Cliente,util.Formato,util.Web"%>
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
    Map<Integer, Integer> prestamosPorCliente = request.getAttribute("prestamosPorCliente") == null
            ? Collections.emptyMap() : (Map<Integer, Integer>) request.getAttribute("prestamosPorCliente");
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

<div class="split-view">
<div class="panel view-panel">
    <form class="filter-bar row g-2 align-items-center" method="get" action="<%=ctx%>/clientes">
        <input type="hidden" name="accion" value="listar">
        <div class="col-lg-8">
            <div class="input-group">
                <span class="input-group-text"><i class="bi bi-search"></i></span>
                <input class="form-control" name="filtro" value="<%=Web.esc(filtro)%>"
                       placeholder="Buscar por DNI (0801-1990-12345), nombre o teléfono...">
            </div>
        </div>
        <div class="col-lg-4 d-flex gap-2">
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
                    <th>Teléfono</th>
                    <th class="text-end">Ingreso mensual</th>
                    <th>Estado</th>
                </tr>
            </thead>
            <tbody>
            <% if (clientes == null || clientes.isEmpty()) { %>
                <tr>
                    <td colspan="5" class="empty-state">
                        <i class="bi bi-people"></i>
                        <strong>No se encontraron clientes</strong>
                        <span>Registra un nuevo cliente o ajusta el término de búsqueda.</span>
                    </td>
                </tr>
            <% } else {
                for (Cliente c : clientes) {
                    String ini = ((c.getNombre() != null && !c.getNombre().isEmpty() ? "" + c.getNombre().charAt(0) : "C")
                            + (c.getApellido() != null && !c.getApellido().isEmpty() ? "" + c.getApellido().charAt(0) : "")).toUpperCase();
                    int numPrestamos = prestamosPorCliente.getOrDefault(c.getId(), 0);
            %>
                <tr data-detalle="cliente-<%=c.getId()%>" tabindex="0">
                    <td>
                        <div class="entity-cell">
                            <div class="entity-avatar"><%=Web.esc(ini)%></div>
                            <div class="entity-meta">
                                <strong><%=Web.esc(c.getNombreCompleto())%></strong>
                                <small><%=c.getOcupacion() == null ? "Sin ocupación registrada" : Web.esc(c.getOcupacion())%></small>
                            </div>
                        </div>
                    </td>
                    <td><span class="code-chip"><%=Web.esc(c.getIdentidad())%></span></td>
                    <td><%=c.getTelefono() == null ? "—" : Web.esc(c.getTelefono())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(c.getIngresoMensual())%></td>
                    <td>
                        <span class="status-pill <%=c.isActivo() ? "status-activo" : "status-inactivo"%>">
                            <%=c.isActivo() ? "Activo" : "Inactivo"%>
                        </span>
                    </td>
                    <template id="cliente-<%=c.getId()%>">
                        <div class="detail-head">
                            <div class="entity-avatar"><%=Web.esc(ini)%></div>
                            <div>
                                <h3><%=Web.esc(c.getNombreCompleto())%></h3>
                                <span class="status-pill <%=c.isActivo() ? "status-activo" : "status-inactivo"%>"><%=c.isActivo() ? "Activo" : "Inactivo"%></span>
                            </div>
                        </div>
                        <div class="detail-figure">
                            <span>Ingreso mensual</span>
                            <strong><%=Formato.moneda(c.getIngresoMensual())%></strong>
                        </div>
                        <div class="detail-section">Datos personales</div>
                        <dl class="detail-list">
                            <div><dt>Identidad</dt><dd><%=Web.esc(c.getIdentidad())%></dd></div>
                            <div><dt>Ocupación</dt><dd><%=c.getOcupacion() == null ? "—" : Web.esc(c.getOcupacion())%></dd></div>
                            <div><dt>Préstamos registrados</dt><dd><%=numPrestamos%></dd></div>
                            <div><dt>Cliente desde</dt><dd><%=c.getFechaCreacion() == null ? "—" : Formato.fechaHora(c.getFechaCreacion())%></dd></div>
                        </dl>
                        <div class="detail-section">Contacto</div>
                        <dl class="detail-list">
                            <div><dt>Teléfono</dt><dd><%=c.getTelefono() == null ? "—" : Web.esc(c.getTelefono())%></dd></div>
                            <div><dt>Correo</dt><dd><%=c.getCorreo() == null ? "—" : Web.esc(c.getCorreo())%></dd></div>
                            <div><dt>Dirección</dt><dd><%=c.getDireccion() == null ? "—" : Web.esc(c.getDireccion())%></dd></div>
                        </dl>
                        <div class="detail-actions">
                            <% if (!c.isActivo()) { %>
                            <form method="post" action="<%=ctx%>/clientes">
                                <input type="hidden" name="accion" value="activar">
                                <input type="hidden" name="id" value="<%=c.getId()%>">
                                <button class="btn btn-primary" type="submit">
                                    <i class="bi bi-person-check"></i> Activar cliente
                                </button>
                            </form>
                            <% } else { %>
                            <a class="btn btn-primary" href="<%=ctx%>/prestamos?accion=nuevo&clienteId=<%=c.getId()%>">
                                <i class="bi bi-cash-stack"></i> Nueva solicitud de préstamo
                            </a>
                            <% } %>
                            <% if (numPrestamos > 0) { %>
                            <a class="btn btn-outline-secondary" href="<%=ctx%>/prestamos?accion=listar&filtro=<%=java.net.URLEncoder.encode(c.getIdentidad() == null ? "" : c.getIdentidad(), "UTF-8")%>">
                                <i class="bi bi-list-ul"></i> Ver sus préstamos (<%=numPrestamos%>)
                            </a>
                            <% } %>
                            <a class="btn btn-outline-primary" href="<%=ctx%>/clientes?accion=editar&id=<%=c.getId()%>">
                                <i class="bi bi-pencil"></i> Editar datos
                            </a>
                            <% if (c.isActivo()) { %>
                            <form method="post" action="<%=ctx%>/clientes"
                                  onsubmit="return confirm('¿Deseas desactivar a este cliente?');">
                                <input type="hidden" name="accion" value="desactivar">
                                <input type="hidden" name="id" value="<%=c.getId()%>">
                                <button class="btn btn-outline-danger" type="submit">
                                    <i class="bi bi-person-x"></i> Desactivar cliente
                                </button>
                            </form>
                            <% } %>
                            <% if (numPrestamos == 0) { %>
                            <form method="post" action="<%=ctx%>/clientes"
                                  onsubmit="return confirm('¿Eliminar definitivamente a este cliente? Esta acción no se puede deshacer.');">
                                <input type="hidden" name="accion" value="eliminar">
                                <input type="hidden" name="id" value="<%=c.getId()%>">
                                <button class="btn btn-danger" type="submit">
                                    <i class="bi bi-trash3"></i> Eliminar cliente
                                </button>
                            </form>
                            <% } else { %>
                            <small class="text-muted text-center">No se puede eliminar porque tiene préstamos registrados; puede desactivarlo.</small>
                            <% } %>
                        </div>
                    </template>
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
<%@ include file="/includes/panel-detalle.jsp" %>
</div>
<jsp:include page="/includes/footer.jsp"/>
