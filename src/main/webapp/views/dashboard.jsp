<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,java.math.BigDecimal,java.math.RoundingMode,modelo.ResumenCartera,modelo.Cuota,modelo.Usuario,modelo.enums.Rol,util.Formato,util.Sesion,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Dashboard");
    List<ResumenCartera> cartera = (List<ResumenCartera>) request.getAttribute("cartera");
    if (cartera == null) {
        cartera = new ArrayList<>();
    }
    int clientesActivos = request.getAttribute("clientesActivos") == null ? 0 : (Integer) request.getAttribute("clientesActivos");
    int totalPrestamos = request.getAttribute("totalPrestamos") == null ? 0 : (Integer) request.getAttribute("totalPrestamos");
    int prestamosVigentes = request.getAttribute("prestamosVigentes") == null ? 0 : (Integer) request.getAttribute("prestamosVigentes");
    int prestamosEnMora = request.getAttribute("prestamosEnMora") == null ? 0 : (Integer) request.getAttribute("prestamosEnMora");
    BigDecimal montoColocado = request.getAttribute("montoColocado") == null ? BigDecimal.ZERO : (BigDecimal) request.getAttribute("montoColocado");
    BigDecimal saldoPendiente = request.getAttribute("saldoPendiente") == null ? BigDecimal.ZERO : (BigDecimal) request.getAttribute("saldoPendiente");
    List<Cuota> cuotasVencidas = request.getAttribute("cuotasVencidas") == null ? Collections.emptyList() : (List<Cuota>) request.getAttribute("cuotasVencidas");
    Usuario usuarioTablero = Sesion.actual(request);
    boolean puedeCobrar = usuarioTablero != null && (usuarioTablero.getRol() == Rol.ADMIN || usuarioTablero.getRol() == Rol.CAJERO);
    BigDecimal totalVencido = BigDecimal.ZERO;
    for (Cuota cv : cuotasVencidas) { totalVencido = totalVencido.add(cv.getTotalAPagar() == null ? BigDecimal.ZERO : cv.getTotalAPagar()); }
    final int MAX_VENCIDAS = 10;
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="welcome-row">
    <div>
        <p class="eyebrow">RESUMEN EJECUTIVO</p>
        <h1>Panel de control</h1>
        <p class="subtitle">Indicadores en tiempo real de clientes, colocación crediticia, cobranza y mora.</p>
    </div>
    <div class="d-flex gap-2 flex-wrap">
        <a class="btn-refresh" href="<%=ctx%>/tablero">
            <i class="bi bi-arrow-clockwise"></i> Actualizar indicadores
        </a>
        <a class="btn btn-primary btn-sm px-3 d-inline-flex align-items-center gap-1" href="<%=ctx%>/reportes">
            <i class="bi bi-file-earmark-bar-graph"></i> Exportar reportes
        </a>
    </div>
</div>

<% if (request.getAttribute("errorDashboard") != null) { %>
    <div class="alert alert-warning d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-triangle-fill"></i>
        <span><%=Web.esc(request.getAttribute("errorDashboard"))%></span>
    </div>
<% } %>

<div class="stats-grid">
    <article class="stat-card">
        <div class="stat-top">
            <span class="stat-icon icon-blue"><i class="bi bi-people-fill"></i></span>
            <span class="stat-tag">CLIENTES</span>
        </div>
        <div class="stat-value"><%=clientesActivos%></div>
        <div class="stat-label">Clientes activos</div>
        <div class="stat-foot"><i class="bi bi-person-check text-primary"></i> Habilitados para crédito</div>
    </article>

    <article class="stat-card">
        <div class="stat-top">
            <span class="stat-icon icon-purple"><i class="bi bi-folder2-open"></i></span>
            <span class="stat-tag">OPERACIONES</span>
        </div>
        <div class="stat-value"><%=totalPrestamos%></div>
        <div class="stat-label">Total de préstamos</div>
        <div class="stat-foot"><i class="bi bi-layers text-secondary"></i> Histórico y en evaluación</div>
    </article>

    <article class="stat-card">
        <div class="stat-top">
            <span class="stat-icon icon-green"><i class="bi bi-cash-coin"></i></span>
            <span class="stat-tag">VIGENTES</span>
        </div>
        <div class="stat-value"><%=prestamosVigentes%></div>
        <div class="stat-label">Préstamos vigentes</div>
        <div class="stat-foot"><i class="bi bi-check-circle text-success"></i> Cartera activa en curso</div>
    </article>

    <article class="stat-card">
        <div class="stat-top">
            <span class="stat-icon <%=prestamosEnMora > 0 ? "icon-red" : "icon-orange"%>"><i class="bi bi-exclamation-triangle-fill"></i></span>
            <span class="stat-tag">RIESGO</span>
        </div>
        <div class="stat-value"><%=prestamosEnMora%></div>
        <div class="stat-label">Préstamos en mora</div>
        <div class="stat-foot"><i class="bi bi-clock-history text-danger"></i> Seguimiento prioritario</div>
    </article>
</div>

<div class="overview-grid">
    <section class="panel chart-panel">
        <div class="panel-heading">
            <div>
                <h2>Distribución de préstamos por estado</h2>
                <p>Composición actual de solicitudes, créditos vigentes y liquidados</p>
            </div>
            <span class="heading-icon"><i class="bi bi-pie-chart-fill"></i></span>
        </div>
        <div class="chart-wrap">
            <canvas id="loanChart" aria-label="Gráfico de préstamos por estado"></canvas>
            <% if (cartera.isEmpty()) { %>
                <div class="empty-chart">Todavía no hay datos de préstamos para graficar.</div>
            <% } %>
        </div>
        <div class="chart-legend">
            <%
                String[] paleta = {"#2563eb", "#7c3aed", "#059669", "#dc2626", "#64748b", "#e11d48"};
                for (int idx = 0; idx < cartera.size(); idx++) {
                    ResumenCartera fila = cartera.get(idx);
                    String colorDot = paleta[idx % paleta.length];
            %>
                <div class="legend-item">
                    <span class="legend-dot" style="background:<%=colorDot%>"></span>
                    <span><%=Web.esc(fila.getEstado().getDescripcion())%></span>
                    <strong><%=fila.getCantidad()%></strong>
                </div>
            <% } %>
        </div>
    </section>

    <section class="panel portfolio-panel">
        <div class="panel-heading">
            <div>
                <h2>Balance financiero de cartera</h2>
                <p>Volumen colocado, saldo por recuperar y recaudación</p>
            </div>
            <span class="heading-icon"><i class="bi bi-bank"></i></span>
        </div>

        <div class="amount-block">
            <span>Capital total colocado</span>
            <strong><%=Formato.moneda(montoColocado)%></strong>
            <small>Suma acumulada de préstamos registrados</small>
        </div>

        <div class="amount-block mt-2">
            <span>Saldo pendiente por recuperar</span>
            <strong class="pending-amount"><%=Formato.moneda(saldoPendiente)%></strong>
            <small>Cuotas pendientes de cobro en cartera</small>
        </div>

        <a class="panel-action" href="<%=ctx%>/reportes">
            <span>Descargar informes PDF de cartera y mora</span>
            <i class="bi bi-arrow-right"></i>
        </a>
    </section>
</div>

<section class="panel table-panel">
    <div class="panel-heading">
        <div>
            <h2>Desglose contable por estado</h2>
            <p>Resumen de operaciones, montos otorgados y saldos pendientes por etapa</p>
        </div>
        <span class="table-count"><%=cartera.size()%> estados</span>
    </div>
    <div class="table-responsive mt-3">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th>Estado del préstamo</th>
                    <th class="text-end">Operaciones</th>
                    <th class="text-end">Monto prestado</th>
                    <th class="text-end">Saldo pendiente</th>
                </tr>
            </thead>
            <tbody>
            <% if (cartera.isEmpty()) { %>
                <tr><td colspan="4" class="text-center empty-row">No hay información disponible.</td></tr>
            <% } else { for (ResumenCartera fila : cartera) { %>
                <tr>
                    <td>
                        <span class="status-pill status-<%=fila.getEstado().name().toLowerCase()%>">
                            <%=Web.esc(fila.getEstado().getDescripcion())%>
                        </span>
                    </td>
                    <td class="text-end fw-bold text-dark"><%=fila.getCantidad()%></td>
                    <td class="text-end"><%=Formato.moneda(fila.getMontoPrestado())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(fila.getSaldoPendiente())%></td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</section>

<section class="panel table-panel mt-4">
    <div class="panel-heading">
        <div>
            <h2>Cuotas vencidas</h2>
            <p>Clientes con pagos atrasados, días de atraso y mora calculada al día de hoy</p>
        </div>
        <span class="table-count <%=cuotasVencidas.isEmpty() ? "" : "table-count-danger"%>">
            <%=cuotasVencidas.size()%> cuota(s) · <%=Formato.moneda(totalVencido)%>
        </span>
    </div>
    <div class="table-responsive mt-3">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th>Préstamo</th>
                    <th>Cliente</th>
                    <th class="text-center">Cuota</th>
                    <th>Vencimiento</th>
                    <th class="text-center">Atraso</th>
                    <th class="text-end">Monto</th>
                    <th class="text-end">Mora</th>
                    <th class="text-end">Total a pagar</th>
                    <th class="text-end">Acción</th>
                </tr>
            </thead>
            <tbody>
            <% if (cuotasVencidas.isEmpty()) { %>
                <tr><td colspan="9" class="text-center empty-row">
                    <i class="bi bi-check-circle text-success"></i> No hay cuotas vencidas. Toda la cartera está al día.
                </td></tr>
            <% } else { int mostradas = 0; for (Cuota cv : cuotasVencidas) { if (mostradas++ >= MAX_VENCIDAS) break; %>
                <tr>
                    <td><span class="code-chip"><%=Web.esc(cv.getNumeroPrestamo())%></span></td>
                    <td>
                        <div class="fw-semibold text-dark"><%=Web.esc(cv.getCliente())%></div>
                        <small class="text-muted"><i class="bi bi-telephone"></i> <%=Web.esc(cv.getTelefonoCliente() == null ? "Sin teléfono" : cv.getTelefonoCliente())%></small>
                    </td>
                    <td class="text-center">#<%=cv.getNumeroCuota()%></td>
                    <td><%=Formato.fecha(cv.getFechaVencimiento())%></td>
                    <td class="text-center">
                        <span class="status-pill <%=cv.getDiasAtraso() > 30 ? "status-rechazado" : "status-en_mora"%>"><%=cv.getDiasAtraso()%> días</span>
                    </td>
                    <td class="text-end"><%=Formato.moneda(cv.getMontoCuota())%></td>
                    <td class="text-end text-danger"><%=Formato.moneda(cv.getMoraAlDia())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(cv.getTotalAPagar())%></td>
                    <td class="text-end">
                        <% if (puedeCobrar) { %>
                        <a class="btn btn-sm btn-primary" href="<%=request.getContextPath()%>/pagos?accion=registrar&amp;prestamoId=<%=cv.getPrestamoId()%>">
                            <i class="bi bi-cash-coin"></i> Cobrar
                        </a>
                        <% } else { %>
                        <a class="btn btn-sm btn-outline-secondary" href="<%=request.getContextPath()%>/prestamos?accion=detalle&amp;id=<%=cv.getPrestamoId()%>">
                            Ver préstamo
                        </a>
                        <% } %>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
    <% if (cuotasVencidas.size() > MAX_VENCIDAS) { %>
    <a class="panel-action" href="<%=request.getContextPath()%>/reportes">
        <span>Se muestran las <%=MAX_VENCIDAS%> más atrasadas de <%=cuotasVencidas.size()%>. Ver todas en el reporte PDF de mora</span>
        <i class="bi bi-arrow-right"></i>
    </a>
    <% } %>
</section>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.7/dist/chart.umd.min.js"></script>
<script>
    (function () {
        const labels = [<% for (int i = 0; i < cartera.size(); i++) { if (i > 0) out.print(","); out.print("\"" + cartera.get(i).getEstado().getDescripcion() + "\""); } %>];
        const values = [<% for (int i = 0; i < cartera.size(); i++) { if (i > 0) out.print(","); out.print(cartera.get(i).getCantidad()); } %>];
        const canvas = document.getElementById('loanChart');
        if (canvas && values.length) {
            new Chart(canvas, {
                type: 'doughnut',
                data: {
                    labels: labels,
                    datasets: [{
                        data: values,
                        backgroundColor: ['#2563eb', '#7c3aed', '#059669', '#dc2626', '#64748b', '#e11d48'],
                        borderWidth: 2,
                        borderColor: '#ffffff',
                        hoverOffset: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '72%',
                    plugins: {
                        legend: { display: false },
                        tooltip: {
                            backgroundColor: '#0f172a',
                            padding: 12,
                            cornerRadius: 10,
                            callbacks: {
                                label: function (ctx) {
                                    return ' ' + ctx.label + ': ' + ctx.raw + ' préstamo(s)';
                                }
                            }
                        }
                    }
                }
            });
        }
    })();
</script>
<jsp:include page="/includes/footer.jsp"/>
