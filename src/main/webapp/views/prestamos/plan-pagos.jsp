<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Cuota,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Plan de pagos");
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Cuota> cuotas = (List<Cuota>) request.getAttribute("cuotas");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    String error = (String) request.getAttribute("error");
    int sel = p == null ? 0 : p.getId();
    String ctx = request.getContextPath();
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
    </div>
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
                    <th>Fecha de pago</th>
                </tr>
            </thead>
            <tbody>
            <% if (cuotas == null || cuotas.isEmpty()) { %>
                <tr>
                    <td colspan="8" class="empty-state">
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
                    <td><%=c.getFechaPago() == null ? "—" : Formato.fecha(c.getFechaPago())%></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>
<jsp:include page="/includes/footer.jsp"/>
