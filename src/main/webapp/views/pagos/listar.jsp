<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.math.BigDecimal,java.time.LocalDate,modelo.Pago,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Pagos y cobros");
    List<Pago> pagos = (List<Pago>) request.getAttribute("pagos");
    int paginaActual = request.getAttribute("paginaActual") == null ? 1 : (Integer) request.getAttribute("paginaActual");
    int totalPaginas = request.getAttribute("totalPaginas") == null ? 1 : (Integer) request.getAttribute("totalPaginas");
    BigDecimal total = (BigDecimal) request.getAttribute("total");
    LocalDate desde = (LocalDate) request.getAttribute("desde");
    LocalDate hasta = (LocalDate) request.getAttribute("hasta");
    String mensaje = (String) session.getAttribute("mensajePagos");
    if (mensaje != null) session.removeAttribute("mensajePagos");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">CAJA Y RECAUDACIÓN</p>
        <h1>Historial de pagos</h1>
        <p class="subtitle">Control de abonos a cuotas, recargos por mora y emisión de comprobantes.</p>
    </div>
    <a class="btn btn-primary px-3" href="<%=ctx%>/pagos?accion=nuevo">
        <i class="bi bi-cash-coin me-1"></i> Registrar cobro
    </a>
</div>

<% if (mensaje != null) { %>
    <div class="alert alert-success d-flex align-items-center gap-2">
        <i class="bi bi-check-circle-fill"></i><span><%=Web.esc(mensaje)%></span>
    </div>
<% } %>

<div class="kpi-strip">
    <div class="kpi-tile kpi-highlight">
        <span class="kpi-label">Total recaudado en el período</span>
        <div class="kpi-value"><%=Formato.moneda(total)%></div>
    </div>
    <div class="kpi-tile">
        <span class="kpi-label">Rango consultado</span>
        <div class="fw-bold text-dark mt-1" style="font-size:15px">
            <i class="bi bi-calendar-range text-primary me-1"></i> <%=Formato.fecha(desde)%> al <%=Formato.fecha(hasta)%>
        </div>
    </div>
</div>

<div class="panel view-panel">
    <form class="filter-bar row g-2 align-items-end" method="get" action="<%=ctx%>/pagos">
        <input type="hidden" name="accion" value="listar">
        <div class="col-md-4">
            <label class="form-label mb-1 small">Desde</label>
            <input class="form-control" type="date" name="desde" value="<%=desde%>">
        </div>
        <div class="col-md-4">
            <label class="form-label mb-1 small">Hasta</label>
            <input class="form-control" type="date" name="hasta" value="<%=hasta%>">
        </div>
        <div class="col-md-4 d-flex gap-2">
            <button class="btn btn-primary flex-grow-1" type="submit">
                <i class="bi bi-funnel me-1"></i> Filtrar fechas
            </button>
            <a class="btn btn-outline-secondary" href="<%=ctx%>/pagos?accion=listar" title="Restablecer"><i class="bi bi-arrow-counterclockwise"></i></a>
        </div>
    </form>

    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Recibo</th>
                    <th>Préstamo</th>
                    <th>Cliente</th>
                    <th>Cuota</th>
                    <th>Fecha y hora</th>
                    <th class="text-end">Monto cuota</th>
                    <th class="text-end">Mora</th>
                    <th class="text-end">Total pagado</th>
                    <th>Método</th>
                    <th class="text-end">Acciones</th>
                </tr>
            </thead>
            <tbody>
            <% if (pagos == null || pagos.isEmpty()) { %>
                <tr>
                    <td colspan="10" class="empty-state">
                        <i class="bi bi-receipt"></i>
                        <strong>No se registraron pagos en este período</strong>
                        <span>Registra un nuevo cobro o amplía el rango de fechas.</span>
                    </td>
                </tr>
            <% } else { for (Pago g : pagos) { %>
                <tr>
                    <td><span class="code-chip"><%=Web.esc(g.getNumeroRecibo())%></span></td>
                    <td><span class="fw-semibold text-dark"><%=Web.esc(g.getNumeroPrestamo())%></span></td>
                    <td>
                        <div class="entity-meta">
                            <strong><%=Web.esc(g.getCliente())%></strong>
                            <small><%=Web.esc(g.getIdentidadCliente())%></small>
                        </div>
                    </td>
                    <td><strong>#<%=g.getNumeroCuota()%></strong></td>
                    <td><%=Formato.fechaHora(g.getFecha())%></td>
                    <td class="text-end"><%=Formato.moneda(g.getMontoCuota())%></td>
                    <td class="text-end">
                        <%=Formato.moneda(g.getMora())%>
                        <% if (g.getDiasAtraso() > 0) { %>
                            <br><small class="text-danger fw-semibold"><%=g.getDiasAtraso()%> día(s) mora</small>
                        <% } %>
                    </td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(g.getTotal())%></td>
                    <td>
                        <span class="fw-semibold"><%=g.getMetodo().getDescripcion()%></span>
                        <% if (g.getReferencia() != null && !g.getReferencia().isBlank()) { %>
                            <br><small class="text-muted">Ref: <%=Web.esc(g.getReferencia())%></small>
                        <% } %>
                    </td>
                    <td class="text-end text-nowrap">
                        <div class="action-group">
                            <a class="btn btn-sm btn-outline-primary btn-icon" title="Ver préstamo"
                               href="<%=ctx%>/prestamos?accion=detalle&id=<%=g.getPrestamoId()%>">
                                <i class="bi bi-eye"></i>
                            </a>
                            <a class="btn btn-sm btn-outline-success btn-icon" title="Descargar recibo PDF" target="_blank"
                               href="<%=ctx%>/reportes?accion=recibo&id=<%=g.getId()%>">
                                <i class="bi bi-file-earmark-pdf"></i>
                            </a>
                        </div>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>

    <% if (totalPaginas > 1) { %>
    <nav class="pagination-bar" aria-label="Paginación de pagos">
        <small class="text-secondary fw-semibold">Página <%=paginaActual%> de <%=totalPaginas%></small>
        <div class="btn-group btn-group-sm">
            <% if (paginaActual > 1) { %>
                <a class="btn btn-outline-secondary"
                   href="<%=ctx%>/pagos?accion=listar&pagina=<%=paginaActual - 1%>&desde=<%=desde%>&hasta=<%=hasta%>">
                    <i class="bi bi-chevron-left"></i> Anterior
                </a>
            <% } %>
            <% if (paginaActual < totalPaginas) { %>
                <a class="btn btn-outline-secondary"
                   href="<%=ctx%>/pagos?accion=listar&pagina=<%=paginaActual + 1%>&desde=<%=desde%>&hasta=<%=hasta%>">
                    Siguiente <i class="bi bi-chevron-right"></i>
                </a>
            <% } %>
        </div>
    </nav>
    <% } %>
</div>
<jsp:include page="/includes/footer.jsp"/>
