<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.math.BigDecimal,modelo.Prestamo,modelo.Cuota,modelo.Usuario,modelo.enums.EstadoCuota,modelo.enums.Rol,util.Formato,util.Sesion,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Plan de pagos");
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Cuota> cuotas = (List<Cuota>) request.getAttribute("cuotas");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    String error = (String) request.getAttribute("error");
    int sel = p == null ? 0 : p.getId();
    String ctx = request.getContextPath();
    String mensaje = (String) session.getAttribute("mensajePrestamos");
    String errorSesion = (String) session.getAttribute("errorPrestamos");
    session.removeAttribute("mensajePrestamos");
    session.removeAttribute("errorPrestamos");
    if (error == null) error = errorSesion;
    Usuario usuarioPlan = Sesion.actual(request);
    // Simular atraso: solo administrador y solo en préstamos activos o en mora (demostraciones)
    boolean puedeSimular = usuarioPlan != null && usuarioPlan.getRol() == Rol.ADMIN && p != null && p.getEstado().estaVigente();
    BigDecimal moraTotal = BigDecimal.ZERO;
    if (cuotas != null) for (Cuota c : cuotas) if (c.getMoraAlDia() != null) moraTotal = moraTotal.add(c.getMoraAlDia());
    int columnas = puedeSimular ? 10 : 9;
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">CALENDARIO DE AMORTIZACIÓN</p>
        <h1>Plan de pagos</h1>
        <p class="subtitle">Cronograma detallado de capital, intereses, vencimientos y saldos insolutos.</p>
    </div>
    <% if (p != null) { %>
        <a class="btn btn-outline-primary btn-sm px-3" href="<%=ctx%>/prestamos?accion=detalle&id=<%=p.getId()%>">
            <i class="bi bi-eye me-1"></i> Ver expediente <%=Web.esc(p.getNumeroPrestamo())%>
        </a>
    <% } %>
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

<div class="panel p-3 mb-3">
    <form class="row g-2 align-items-end" method="get" action="<%=ctx%>/prestamos">
        <input type="hidden" name="accion" value="plan-pagos">
        <div class="col-md-9">
            <label class="form-label">Seleccionar préstamo a consultar</label>
            <select class="form-select" name="prestamoId" required>
                <option value="">Seleccione un préstamo registrado...</option>
                <% if (prestamos != null) for (Prestamo x : prestamos) { %>
                    <option value="<%=x.getId()%>" <%=x.getId() == sel ? "selected" : ""%>>
                        <%=Web.esc(x.getNumeroPrestamo())%> — <%=Web.esc(x.getCliente().getNombreCompleto())%> (<%=x.getEstado().getDescripcion()%>)
                    </option>
                <% } %>
            </select>
        </div>
        <div class="col-md-3">
            <button class="btn btn-primary w-100" type="submit">
                <i class="bi bi-search me-1"></i> Consultar plan
            </button>
        </div>
    </form>
</div>

<% if (p != null) { %>
<div class="kpi-strip">
    <div class="kpi-tile">
        <span class="kpi-label">Préstamo / Cliente</span>
        <div class="fw-bold text-dark" style="font-size:15px"><%=Web.esc(p.getNumeroPrestamo())%> · <%=Web.esc(p.getCliente().getNombreCompleto())%></div>
    </div>
    <div class="kpi-tile">
        <span class="kpi-label">Capital otorgado</span>
        <div class="kpi-value"><%=Formato.moneda(p.getMonto())%></div>
    </div>
    <div class="kpi-tile kpi-highlight">
        <span class="kpi-label">Cuota mensual</span>
        <div class="kpi-value"><%=p.getCuotaMensual() == null ? "—" : Formato.moneda(p.getCuotaMensual())%></div>
    </div>
    <div class="kpi-tile">
        <span class="kpi-label">Saldo pendiente</span>
        <div class="kpi-value"><%=Formato.moneda(p.getSaldoPendiente())%></div>
        <% if (moraTotal.signum() > 0) { %>
        <small class="text-danger fw-semibold">+ <%=Formato.moneda(moraTotal)%> de mora al día</small>
        <% } %>
    </div>
</div>
<% } %>

<% if (puedeSimular) { %>
<div class="alert alert-warning d-flex align-items-start gap-2 small">
    <i class="bi bi-info-circle-fill mt-1"></i>
    <span><strong>Modo demostración (solo administrador):</strong> "Poner en mora" mueve el vencimiento de la cuota
        al pasado según los días de atraso indicados, para mostrar la mora y los saldos pendientes.
        "Quitar atraso" la devuelve a su fecha original.</span>
</div>
<% } %>
<div class="panel view-panel">
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Cuota</th>
                    <th>Fecha vencimiento</th>
                    <th class="text-end">Capital</th>
                    <th class="text-end">Interés</th>
                    <th class="text-end">Total cuota</th>
                    <th class="text-end">Saldo restante</th>
                    <th>Estado</th>
                    <th class="text-end">Mora al día</th>
                    <th>Fecha de pago</th>
                    <% if (puedeSimular) { %><th class="text-end">Demostración</th><% } %>
                </tr>
            </thead>
            <tbody>
            <% if (cuotas == null || cuotas.isEmpty()) { %>
                <tr>
                    <td colspan="<%=columnas%>" class="empty-state">
                        <i class="bi bi-calendar2-week"></i>
                        <strong>No hay cuotas generadas para mostrar</strong>
                        <span><%=p == null ? "Elige un préstamo en el selector superior para ver su calendario." : "El plan de pagos oficial se genera automáticamente al desembolsar el préstamo."%></span>
                    </td>
                </tr>
            <% } else { for (Cuota c : cuotas) { %>
                <tr>
                    <td><strong>#<%=c.getNumeroCuota()%></strong></td>
                    <td><%=Formato.fecha(c.getFechaVencimiento())%></td>
                    <td class="text-end"><%=Formato.moneda(c.getCapital())%></td>
                    <td class="text-end"><%=Formato.moneda(c.getInteres())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(c.getMontoCuota())%></td>
                    <td class="text-end"><%=Formato.moneda(c.getSaldoRestante())%></td>
                    <td>
                        <span class="status-pill status-<%=c.getEstado().name().toLowerCase()%>">
                            <%=c.getEstado().getDescripcion()%>
                        </span>
                    </td>
                    <td class="text-end">
                        <% if (c.getMoraAlDia() != null && c.getMoraAlDia().signum() > 0) { %>
                            <span class="text-danger fw-bold"><%=Formato.moneda(c.getMoraAlDia())%></span>
                            <br><small class="text-muted"><%=c.getDiasAtraso()%> día(s)</small>
                        <% } else { %>—<% } %>
                    </td>
                    <td><%=c.getFechaPago() == null ? "—" : Formato.fecha(c.getFechaPago())%></td>
                    <% if (puedeSimular) { %>
                    <td class="text-end text-nowrap">
                        <% if (c.getEstado() == EstadoCuota.PAGADA) { %>
                            <span class="text-muted">—</span>
                        <% } else if (c.getEstado() == EstadoCuota.VENCIDA) { %>
                            <form method="post" action="<%=ctx%>/prestamos" class="d-inline">
                                <input type="hidden" name="accion" value="quitar-atraso">
                                <input type="hidden" name="id" value="<%=p.getId()%>">
                                <input type="hidden" name="cuotaId" value="<%=c.getId()%>">
                                <button class="btn btn-sm btn-outline-secondary" type="submit" title="Devolver la cuota a su vencimiento original">
                                    <i class="bi bi-arrow-counterclockwise"></i> Quitar atraso
                                </button>
                            </form>
                        <% } else { %>
                            <form method="post" action="<%=ctx%>/prestamos" class="d-inline-flex gap-1 align-items-center"
                                  onsubmit="return confirm('Demostración: la cuota #<%=c.getNumeroCuota()%> quedará vencida con los días de atraso indicados y el préstamo pasará a En mora. ¿Continuar?');">
                                <input type="hidden" name="accion" value="simular-atraso">
                                <input type="hidden" name="id" value="<%=p.getId()%>">
                                <input type="hidden" name="cuotaId" value="<%=c.getId()%>">
                                <input class="form-control form-control-sm text-end" type="number" name="dias" value="30" min="1" max="365"
                                       style="width:72px" title="Días de atraso" aria-label="Días de atraso">
                                <button class="btn btn-sm btn-outline-danger" type="submit" title="Poner esta cuota en mora">
                                    <i class="bi bi-exclamation-triangle"></i> Poner en mora
                                </button>
                            </form>
                        <% } %>
                    </td>
                    <% } %>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>
<jsp:include page="/includes/footer.jsp"/>
