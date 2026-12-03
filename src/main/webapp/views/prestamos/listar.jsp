<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.enums.EstadoPrestamo,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Préstamos");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    String estadoSel = (String) request.getAttribute("estado");
    String filtro = (String) request.getAttribute("filtro");
    int paginaActual = request.getAttribute("paginaActual") == null ? 1 : (Integer) request.getAttribute("paginaActual");
    int totalPaginas = request.getAttribute("totalPaginas") == null ? 1 : (Integer) request.getAttribute("totalPaginas");
    String mensaje = (String) session.getAttribute("mensajePrestamos");
    String error = (String) session.getAttribute("errorPrestamos");
    session.removeAttribute("mensajePrestamos");
    session.removeAttribute("errorPrestamos");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">GESTIÓN DE CARTERA</p>
        <h1>Préstamos y solicitudes</h1>
        <p class="subtitle">Control completo desde la solicitud hasta el desembolso y liquidación.</p>
    </div>
    <div class="d-flex gap-2">
        <a class="btn btn-outline-primary px-3" href="<%=ctx%>/simulador">
            <i class="bi bi-calculator me-1"></i> Simular cuota
        </a>
        <a class="btn btn-primary px-3" href="<%=ctx%>/prestamos?accion=nuevo">
            <i class="bi bi-plus-lg me-1"></i> Nueva solicitud
        </a>
    </div>
</div>

<% if (mensaje != null) { %>
    <div class="alert alert-success d-flex align-items-center gap-2">
        <i class="bi bi-check-circle-fill"></i><span><%=Web.esc(mensaje)%></span>
    </div>
<% } %>
<% if (error != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(error)%></span>
    </div>
<% } %>

<div class="panel view-panel">
    <form class="filter-bar row g-2 align-items-center" method="get" action="<%=ctx%>/prestamos">
        <input type="hidden" name="accion" value="listar">
        <div class="col-md-5">
            <div class="input-group">
                <span class="input-group-text"><i class="bi bi-search"></i></span>
                <input class="form-control" name="filtro" value="<%=Web.esc(filtro)%>"
                       placeholder="Buscar por N.º PRE-000001, DNI o cliente...">
            </div>
        </div>
        <div class="col-md-4">
            <select class="form-select" name="estado">
                <option value="">Todos los estados</option>
                <% for (EstadoPrestamo e : EstadoPrestamo.values()) { %>
                    <option value="<%=e.name()%>" <%=e.name().equals(estadoSel) ? "selected" : ""%>><%=e.getDescripcion()%></option>
                <% } %>
            </select>
        </div>
        <div class="col-md-3 d-flex gap-2">
            <button class="btn btn-primary flex-grow-1" type="submit">Filtrar</button>
            <% if ((filtro != null && !filtro.isBlank()) || (estadoSel != null && !estadoSel.isBlank())) { %>
                <a class="btn btn-outline-secondary" href="<%=ctx%>/prestamos?accion=listar" title="Limpiar filtros"><i class="bi bi-x-lg"></i></a>
            <% } %>
        </div>
    </form>

    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>N.º Préstamo</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th class="text-end">Monto</th>
                    <th>Plazo</th>
                    <th class="text-end">Cuota</th>
                    <th class="text-end">Saldo</th>
                    <th>Fecha</th>
                    <th>Estado</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
            <% if (prestamos == null || prestamos.isEmpty()) { %>
                <tr>
                    <td colspan="10" class="empty-state">
                        <i class="bi bi-cash-stack"></i>
                        <strong>No hay préstamos para mostrar</strong>
                        <span>Registra una nueva solicitud o cambia los criterios de búsqueda.</span>
                    </td>
                </tr>
            <% } else { for (Prestamo p : prestamos) { %>
                <tr>
                    <td><span class="code-chip"><%=Web.esc(p.getNumeroPrestamo())%></span></td>
                    <td>
                        <div class="entity-meta">
                            <strong><%=Web.esc(p.getCliente().getNombreCompleto())%></strong>
                            <small><%=Web.esc(p.getCliente().getIdentidad())%></small>
                        </div>
                    </td>
                    <td><span class="fw-semibold text-dark"><%=Web.esc(p.getTipoPrestamo().getNombre())%></span></td>
                    <td class="text-end fw-semibold text-dark"><%=Formato.moneda(p.getMonto())%></td>
                    <td><%=p.getPlazoMeses()%> meses</td>
                    <td class="text-end"><%=p.getCuotaMensual() == null ? "—" : Formato.moneda(p.getCuotaMensual())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(p.getSaldoPendiente())%></td>
                    <td><%=Formato.fecha(p.getFechaSolicitud())%></td>
                    <td>
                        <span class="status-pill status-<%=p.getEstado().name().toLowerCase()%>">
                            <%=p.getEstado().getDescripcion()%>
                        </span>
                    </td>
                    <td class="text-end text-nowrap">
                        <div class="action-group">
                            <a class="btn btn-sm btn-outline-primary btn-icon" title="Ver expediente y acciones"
                               href="<%=ctx%>/prestamos?accion=detalle&id=<%=p.getId()%>">
                                <i class="bi bi-eye"></i>
                            </a>
                            <% if (p.getEstado() == EstadoPrestamo.SOLICITADO) { %>
                            <a class="btn btn-sm btn-outline-secondary btn-icon" title="Editar solicitud"
                               href="<%=ctx%>/prestamos?accion=editar&id=<%=p.getId()%>">
                                <i class="bi bi-pencil"></i>
                            </a>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>

    <% if (totalPaginas > 1) { %>
    <nav class="pagination-bar" aria-label="Paginación de préstamos">
        <small class="text-secondary fw-semibold">Página <%=paginaActual%> de <%=totalPaginas%></small>
        <div class="btn-group btn-group-sm">
            <% if (paginaActual > 1) { %>
                <a class="btn btn-outline-secondary"
                   href="<%=ctx%>/prestamos?accion=listar&pagina=<%=paginaActual - 1%>&estado=<%=estadoSel == null ? "" : estadoSel%>&filtro=<%=java.net.URLEncoder.encode(filtro == null ? "" : filtro, "UTF-8")%>">
                    <i class="bi bi-chevron-left"></i> Anterior
                </a>
            <% } %>
            <% if (paginaActual < totalPaginas) { %>
                <a class="btn btn-outline-secondary"
                   href="<%=ctx%>/prestamos?accion=listar&pagina=<%=paginaActual + 1%>&estado=<%=estadoSel == null ? "" : estadoSel%>&filtro=<%=java.net.URLEncoder.encode(filtro == null ? "" : filtro, "UTF-8")%>">
                    Siguiente <i class="bi bi-chevron-right"></i>
                </a>
            <% } %>
        </div>
    </nav>
    <% } %>
</div>
<jsp:include page="/includes/footer.jsp"/>
