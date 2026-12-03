<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Usuario,modelo.enums.EstadoPrestamo,modelo.enums.Rol,util.Formato,util.Sesion,util.Web"%>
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
    Usuario usuarioActual = Sesion.actual(request);
    boolean puedeCobrar = usuarioActual != null && (usuarioActual.getRol() == Rol.ADMIN || usuarioActual.getRol() == Rol.CAJERO);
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

<div class="split-view">
<div class="panel view-panel">
    <form class="filter-bar row g-2 align-items-center" method="get" action="<%=ctx%>/prestamos">
        <input type="hidden" name="accion" value="listar">
        <div class="col-lg-6">
            <div class="input-group">
                <span class="input-group-text"><i class="bi bi-search"></i></span>
                <input class="form-control" name="filtro" value="<%=Web.esc(filtro)%>"
                       placeholder="Buscar por N.º PRE-000001, DNI o cliente...">
            </div>
        </div>
        <div class="col-lg-3 col-sm-7">
            <select class="form-select" name="estado">
                <option value="">Todos los estados</option>
                <% for (EstadoPrestamo e : EstadoPrestamo.values()) { %>
                    <option value="<%=e.name()%>" <%=e.name().equals(estadoSel) ? "selected" : ""%>><%=e.getDescripcion()%></option>
                <% } %>
            </select>
        </div>
        <div class="col-lg-3 col-sm-5 d-flex gap-2">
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
                    <th class="text-end">Monto</th>
                    <th class="text-end">Saldo</th>
                    <th>Estado</th>
                </tr>
            </thead>
            <tbody>
            <% if (prestamos == null || prestamos.isEmpty()) { %>
                <tr>
                    <td colspan="5" class="empty-state">
                        <i class="bi bi-cash-stack"></i>
                        <strong>No hay préstamos para mostrar</strong>
                        <span>Registra una nueva solicitud o cambia los criterios de búsqueda.</span>
                    </td>
                </tr>
            <% } else { for (Prestamo p : prestamos) {
                    int totalCuotas = p.getCuotasPagadas() + p.getCuotasPendientes();
                    int avance = totalCuotas == 0 ? 0 : Math.round(p.getCuotasPagadas() * 100f / totalCuotas);
                    boolean cobrable = p.getEstado() == EstadoPrestamo.ACTIVO || p.getEstado() == EstadoPrestamo.EN_MORA;
            %>
                <tr data-detalle="prestamo-<%=p.getId()%>" tabindex="0">
                    <td>
                        <div class="entity-meta">
                            <strong><span class="code-chip"><%=Web.esc(p.getNumeroPrestamo())%></span></strong>
                            <small><%=Formato.fecha(p.getFechaSolicitud())%></small>
                        </div>
                    </td>
                    <td>
                        <div class="entity-meta">
                            <strong><%=Web.esc(p.getCliente().getNombreCompleto())%></strong>
                            <small><%=Web.esc(p.getTipoPrestamo().getNombre())%> · <%=p.getPlazoMeses()%> meses</small>
                        </div>
                    </td>
                    <td class="text-end fw-semibold text-dark"><%=Formato.moneda(p.getMonto())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(p.getSaldoPendiente())%></td>
                    <td>
                        <span class="status-pill status-<%=p.getEstado().name().toLowerCase()%>">
                            <%=p.getEstado().getDescripcion()%>
                        </span>
                    </td>
                    <template id="prestamo-<%=p.getId()%>">
                        <div class="detail-head">
                            <div class="detail-icon"><i class="bi bi-cash-stack"></i></div>
                            <div>
                                <h3><%=Web.esc(p.getNumeroPrestamo())%></h3>
                                <span class="status-pill status-<%=p.getEstado().name().toLowerCase()%>"><%=p.getEstado().getDescripcion()%></span>
                            </div>
                        </div>
                        <div class="detail-figure">
                            <span>Saldo pendiente</span>
                            <strong><%=Formato.moneda(p.getSaldoPendiente())%></strong>
                            <% if (totalCuotas > 0) { %>
                            <div class="detail-progress" title="<%=avance%>% pagado"><div style="width:<%=avance%>%"></div></div>
                            <small class="text-muted"><%=p.getCuotasPagadas()%> de <%=totalCuotas%> cuotas pagadas</small>
                            <% } %>
                        </div>
                        <div class="detail-section">Cliente</div>
                        <dl class="detail-list">
                            <div><dt>Nombre</dt><dd><%=Web.esc(p.getCliente().getNombreCompleto())%></dd></div>
                            <div><dt>Identidad</dt><dd><%=Web.esc(p.getCliente().getIdentidad())%></dd></div>
                        </dl>
                        <div class="detail-section">Condiciones</div>
                        <dl class="detail-list">
                            <div><dt>Producto</dt><dd><%=Web.esc(p.getTipoPrestamo().getNombre())%></dd></div>
                            <div><dt>Monto</dt><dd><%=Formato.moneda(p.getMonto())%></dd></div>
                            <div><dt>Plazo</dt><dd><%=p.getPlazoMeses()%> meses</dd></div>
                            <div><dt>Tasa anual</dt><dd><%=Formato.porcentaje(p.getTasaInteresAnual())%></dd></div>
                            <div><dt>Cuota mensual</dt><dd><%=p.getCuotaMensual() == null ? "—" : Formato.moneda(p.getCuotaMensual())%></dd></div>
                            <div><dt>Total a pagar</dt><dd><%=Formato.moneda(p.getTotalAPagar())%></dd></div>
                            <div><dt>Pagado</dt><dd><%=Formato.moneda(p.getTotalPagado())%></dd></div>
                        </dl>
                        <div class="detail-section">Fechas</div>
                        <dl class="detail-list">
                            <div><dt>Solicitud</dt><dd><%=Formato.fecha(p.getFechaSolicitud())%></dd></div>
                            <div><dt>Desembolso</dt><dd><%=p.getFechaDesembolso() == null ? "—" : Formato.fecha(p.getFechaDesembolso())%></dd></div>
                            <div><dt>Próximo vencimiento</dt><dd><%=p.getProximoVencimiento() == null ? "—" : Formato.fecha(p.getProximoVencimiento())%></dd></div>
                            <% if (p.getCuotasVencidas() > 0) { %>
                            <div><dt>Cuotas vencidas</dt><dd class="text-danger"><%=p.getCuotasVencidas()%></dd></div>
                            <% } %>
                        </dl>
                        <div class="detail-actions">
                            <a class="btn btn-primary" href="<%=ctx%>/prestamos?accion=detalle&id=<%=p.getId()%>">
                                <i class="bi bi-folder2-open"></i> Abrir expediente
                            </a>
                            <% if (cobrable && puedeCobrar) { %>
                            <a class="btn btn-success" href="<%=ctx%>/pagos?accion=registrar&prestamoId=<%=p.getId()%>">
                                <i class="bi bi-cash-coin"></i> Cobrar cuota
                            </a>
                            <% } %>
                            <% if (p.getFechaDesembolso() != null) { %>
                            <a class="btn btn-outline-secondary" href="<%=ctx%>/prestamos?accion=plan-pagos&prestamoId=<%=p.getId()%>">
                                <i class="bi bi-calendar2-week"></i> Plan de pagos
                            </a>
                            <% } %>
                            <% if (p.getEstado() == EstadoPrestamo.SOLICITADO) { %>
                            <a class="btn btn-outline-primary" href="<%=ctx%>/prestamos?accion=editar&id=<%=p.getId()%>">
                                <i class="bi bi-pencil"></i> Editar solicitud
                            </a>
                            <form method="post" action="<%=ctx%>/prestamos"
                                  onsubmit="return confirm('¿Eliminar definitivamente la solicitud <%=Web.esc(p.getNumeroPrestamo())%>? También se borran sus garantías y fiadores. Esta acción no se puede deshacer.');">
                                <input type="hidden" name="accion" value="eliminar">
                                <input type="hidden" name="id" value="<%=p.getId()%>">
                                <button class="btn btn-outline-danger" type="submit">
                                    <i class="bi bi-trash3"></i> Eliminar solicitud
                                </button>
                            </form>
                            <% } %>
                        </div>
                    </template>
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
<%@ include file="/includes/panel-detalle.jsp" %>
</div>
<jsp:include page="/includes/footer.jsp"/>
