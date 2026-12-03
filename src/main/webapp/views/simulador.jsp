<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,java.math.BigDecimal,modelo.TipoPrestamo,servicio.AmortizacionService,util.Web,util.Formato"%>
<%
    request.setAttribute("tituloPagina", "Simulador de préstamo");
    List<TipoPrestamo> tipos = (List<TipoPrestamo>) request.getAttribute("tipos");
    TipoPrestamo tipo = (TipoPrestamo) request.getAttribute("tipoSeleccionado");
    BigDecimal monto = (BigDecimal) request.getAttribute("montoSimulado");
    BigDecimal cuota = (BigDecimal) request.getAttribute("cuotaSimulada");
    Integer plazo = (Integer) request.getAttribute("plazoSimulado");
    List<AmortizacionService.Fila> plan = (List<AmortizacionService.Fila>) request.getAttribute("planSimulado");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">HERRAMIENTA DEL ASESOR</p>
        <h1>Simulador financiero</h1>
        <p class="subtitle">Proyecta al instante la cuota fija mensual y el cuadro de amortización sin afectar la base de datos.</p>
    </div>
</div>

<% if (request.getAttribute("error") != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(request.getAttribute("error"))%></span>
    </div>
<% } %>

<div class="panel p-4 mb-4">
    <form method="post" action="<%=ctx%>/simulador" class="row g-3 align-items-end" id="formSimulador">
        <div class="col-lg-5">
            <label class="form-label">Producto crediticio *</label>
            <select class="form-select" name="tipoPrestamoId" id="tipoPrestamo" required>
                <option value="">Seleccione un tipo de préstamo</option>
                <% if (tipos != null) for (TipoPrestamo t : tipos) { %>
                    <option value="<%=t.getId()%>"
                            data-min="<%=t.getMontoMinimo()%>"
                            data-max="<%=t.getMontoMaximo()%>"
                            data-plazomin="<%=t.getPlazoMinimoMeses()%>"
                            data-plazomax="<%=t.getPlazoMaximoMeses()%>"
                            data-rango="Rango permitido: <%=Formato.moneda(t.getMontoMinimo())%> a <%=Formato.moneda(t.getMontoMaximo())%> · Plazo de <%=t.getPlazoMinimoMeses()%> a <%=t.getPlazoMaximoMeses()%> meses"
                            <%=tipo != null && tipo.getId() == t.getId() ? "selected" : ""%>>
                        <%=Web.esc(t.getNombre())%> — <%=Formato.porcentaje(t.getTasaInteresAnual())%> anual
                    </option>
                <% } %>
            </select>
        </div>
        <div class="col-md-6 col-lg-3">
            <label class="form-label">Monto a financiar (L) *</label>
            <div class="input-group">
                <span class="input-group-text">L</span>
                <input class="form-control" type="number" name="monto" min="0.01" step="0.01" required
                       placeholder="Ej. 50000" value="<%=monto == null ? "" : monto%>">
            </div>
        </div>
        <div class="col-md-6 col-lg-2">
            <label class="form-label">Plazo (meses) *</label>
            <input class="form-control" type="number" name="plazoMeses" min="1" max="600" required
                   placeholder="Ej. 24" value="<%=plazo == null ? "" : plazo%>">
        </div>
        <div class="col-lg-2">
            <button class="btn btn-primary w-100 py-2" type="submit">
                <i class="bi bi-calculator me-1"></i> Simular
            </button>
        </div>
        <div class="col-12" id="simHintWrap" style="display:none">
            <div class="info-callout py-2">
                <i class="bi bi-sliders me-1"></i> <span id="simHint"></span>
            </div>
        </div>
    </form>
</div>

<% if (plan != null) { %>
    <div class="kpi-strip">
        <div class="kpi-tile">
            <span class="kpi-label">Capital simulado</span>
            <div class="kpi-value"><%=Formato.moneda(monto)%></div>
        </div>
        <div class="kpi-tile kpi-highlight">
            <span class="kpi-label">Cuota mensual estimada</span>
            <div class="kpi-value"><%=Formato.moneda(cuota)%></div>
        </div>
        <div class="kpi-tile">
            <span class="kpi-label">Condiciones del cálculo</span>
            <div class="kpi-value" style="font-size:19px"><%=plazo%> meses · <%=Formato.porcentaje(tipo.getTasaInteresAnual())%></div>
        </div>
    </div>

    <div class="panel view-panel">
        <div class="view-panel-header d-flex justify-content-between align-items-center flex-wrap gap-2">
            <div>
                <h5 class="fw-bold mb-0" style="font-size:15px">Tabla de amortización proyectada</h5>
                <small class="text-secondary">Sistema francés de cuota nivelada · Proyección informativa</small>
            </div>
            <a class="btn btn-primary btn-sm px-3"
               href="<%=ctx%>/prestamos?accion=nuevo&tipoId=<%=tipo.getId()%>&monto=<%=monto%>&plazo=<%=plazo%>">
                <i class="bi bi-plus-lg me-1"></i> Crear solicitud con estos datos
            </a>
        </div>
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead>
                    <tr>
                        <th>N.º Cuota</th>
                        <th>Vencimiento estimado</th>
                        <th class="text-end">Abono a capital</th>
                        <th class="text-end">Interés</th>
                        <th class="text-end">Cuota total</th>
                        <th class="text-end">Saldo restante</th>
                    </tr>
                </thead>
                <tbody>
                <% for (AmortizacionService.Fila fila : plan) { %>
                    <tr>
                        <td><strong>#<%=fila.getNumero()%></strong></td>
                        <td><%=Formato.fecha(fila.getVencimiento())%></td>
                        <td class="text-end"><%=Formato.moneda(fila.getCapital())%></td>
                        <td class="text-end"><%=Formato.moneda(fila.getInteres())%></td>
                        <td class="text-end fw-bold text-dark"><%=Formato.moneda(fila.getCuota())%></td>
                        <td class="text-end"><%=Formato.moneda(fila.getSaldo())%></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>
<% } %>

<script>
    (function () {
        const s = document.getElementById('tipoPrestamo');
        const hint = document.getElementById('simHint');
        const wrap = document.getElementById('simHintWrap');
        function actualizarRango() {
            const o = s.options[s.selectedIndex];
            const txt = o ? (o.dataset.rango || '') : '';
            hint.textContent = txt;
            wrap.style.display = txt ? 'block' : 'none';
        }
        s.addEventListener('change', actualizarRango);
        actualizarRango();

        document.getElementById('formSimulador').addEventListener('submit', function (e) {
            const o = s.options[s.selectedIndex];
            if (!o || !o.value) return;
            const montoVal = Number(e.target.monto.value);
            const plazoVal = Number(e.target.plazoMeses.value);
            if (montoVal < Number(o.dataset.min) || montoVal > Number(o.dataset.max)) {
                e.preventDefault();
                alert('El monto ingresado está fuera del rango permitido para este tipo de préstamo.');
            } else if (plazoVal < Number(o.dataset.plazomin) || plazoVal > Number(o.dataset.plazomax)) {
                e.preventDefault();
                alert('El plazo ingresado está fuera del rango permitido para este tipo de préstamo.');
            }
        });
    })();
</script>
<jsp:include page="/includes/footer.jsp"/>
