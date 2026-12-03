<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.math.BigDecimal,java.time.LocalDate,modelo.Prestamo,modelo.Cuota,modelo.enums.MetodoPago,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Registrar pago");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    Cuota cuota = (Cuota) request.getAttribute("cuota");
    BigDecimal mora = (BigDecimal) request.getAttribute("mora");
    if (mora == null) mora = BigDecimal.ZERO;
    String error = (String) request.getAttribute("error");
    int sel = p == null ? 0 : p.getId();
    LocalDate fechaPago = request.getAttribute("fechaPago") == null ? LocalDate.now() : (LocalDate) request.getAttribute("fechaPago");
    boolean esHoy = fechaPago.equals(LocalDate.now());
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">VENTANILLA DE COBRO</p>
        <h1>Registrar pago de cuota</h1>
        <p class="subtitle">Liquida en orden cronológico la cuota pendiente más antigua junto con su mora a la fecha del pago.</p>
    </div>
    <a class="btn btn-outline-secondary btn-sm px-3" href="<%=ctx%>/pagos?accion=listar">
        <i class="bi bi-arrow-left me-1"></i> Historial de pagos
    </a>
</div>

<% if (error != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(error)%></span>
    </div>
<% } %>
<% if (prestamos == null || prestamos.isEmpty()) { %>
    <div class="alert alert-warning d-flex align-items-center gap-2">
        <i class="bi bi-info-circle-fill"></i>
        <span>No existen préstamos activos o en mora con cuotas por cobrar en este momento.</span>
    </div>
<% } %>

<div class="panel form-panel">
    <div class="form-section-title mb-3">1. Seleccionar préstamo vigente</div>
    <form method="get" action="<%=ctx%>/pagos" class="row g-3 align-items-end">
        <input type="hidden" name="accion" value="nuevo">
        <div class="col-md-8">
            <label class="form-label">Préstamo activo o en mora *</label>
            <select class="form-select" name="prestamoId" required onchange="this.form.submit()">
                <option value="">Seleccione un préstamo para calcular su cuota...</option>
                <% if (prestamos != null) for (Prestamo x : prestamos) { %>
                    <option value="<%=x.getId()%>" <%=x.getId() == sel ? "selected" : ""%>>
                        <%=Web.esc(x.getNumeroPrestamo())%> — <%=Web.esc(x.getCliente().getNombreCompleto())%> (<%=x.getEstado().getDescripcion()%>)
                    </option>
                <% } %>
            </select>
        </div>
        <div class="col-md-4">
            <label class="form-label">Fecha del pago</label>
            <input class="form-control" type="date" name="fecha" value="<%=fechaPago%>"
                   onchange="if (this.form.prestamoId.value) this.form.submit()">
        </div>
        <div class="col-12">
            <small class="text-muted">El desglose y la mora se calculan solos al elegir el préstamo o cambiar la fecha.</small>
        </div>
    </form>

    <% if (p != null) { %>
        <hr class="my-4">
        <% if (cuota == null) { %>
            <div class="alert alert-info mb-0">
                El préstamo <strong><%=Web.esc(p.getNumeroPrestamo())%></strong> ya no tiene cuotas pendientes por cobrar.
            </div>
        <% } else { %>
            <div class="form-section-title mb-3">2. Desglose de la cuota #<%=cuota.getNumeroCuota()%> y registro en caja</div>

            <div class="kpi-strip mb-4">
                <div class="kpi-tile">
                    <span class="kpi-label">Cuota / Vencimiento</span>
                    <div class="fw-bold text-dark" style="font-size:16px">
                        #<%=cuota.getNumeroCuota()%> · <%=Formato.fecha(cuota.getFechaVencimiento())%>
                    </div>
                </div>
                <div class="kpi-tile">
                    <span class="kpi-label">Valor de la cuota</span>
                    <div class="kpi-value"><%=Formato.moneda(cuota.getMontoCuota())%></div>
                </div>
                <div class="kpi-tile">
                    <span class="kpi-label">Recargo por mora</span>
                    <div class="kpi-value <%=mora.signum() > 0 ? "text-danger" : "text-muted"%>"><%=Formato.moneda(mora)%></div>
                    <small class="text-muted">
                        <%=cuota.getDiasAtraso() > 0 ? cuota.getDiasAtraso() + " día(s) de atraso" : "Sin atraso"%>
                        al <%=Formato.fecha(fechaPago)%><%=esHoy ? " (hoy)" : ""%>
                    </small>
                </div>
                <div class="kpi-tile kpi-highlight">
                    <span class="kpi-label">Total exacto a cobrar</span>
                    <div class="kpi-value"><%=Formato.moneda(cuota.getMontoCuota().add(mora))%></div>
                </div>
            </div>

            <form action="<%=ctx%>/pagos" method="post" class="row g-3" id="formCobro"
                  onsubmit="return confirm('¿Confirmas registrar el pago de la cuota #<%=cuota.getNumeroCuota()%> por <%=Formato.moneda(cuota.getMontoCuota().add(mora))%> con fecha <%=Formato.fecha(fechaPago)%>?');">
                <input type="hidden" name="prestamo_id" value="<%=p.getId()%>">
                <input type="hidden" name="fecha_pago" value="<%=fechaPago%>">
                <div class="col-md-6">
                    <label class="form-label">Método de pago *</label>
                    <select class="form-select" name="metodo" id="metodoPago" required>
                        <option value="">Seleccione medio de pago</option>
                        <% for (MetodoPago m : MetodoPago.values()) { %>
                            <option value="<%=m.name()%>"><%=m.getDescripcion()%></option>
                        <% } %>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label" id="lblReferencia">Comprobante o referencia bancaria</label>
                    <input class="form-control" name="referencia" id="inpReferencia" maxlength="60"
                           placeholder="Obligatorio en tarjeta o transferencia">
                </div>
                <div class="form-actions">
                    <a class="btn btn-outline-secondary" href="<%=ctx%>/pagos?accion=listar">Cancelar</a>
                    <button class="btn btn-primary px-4" type="submit">
                        <i class="bi bi-check2-circle me-1"></i> Confirmar cobro y emitir recibo
                    </button>
                </div>
            </form>
            <script>
                (function () {
                    const selMetodo = document.getElementById('metodoPago');
                    const inpRef = document.getElementById('inpReferencia');
                    const lblRef = document.getElementById('lblReferencia');
                    if (selMetodo && inpRef) {
                        selMetodo.addEventListener('change', function () {
                            const exige = selMetodo.value && selMetodo.value !== 'EFECTIVO';
                            inpRef.required = exige;
                            lblRef.textContent = exige
                                ? 'Comprobante o referencia bancaria *'
                                : 'Comprobante o referencia bancaria (opcional)';
                        });
                    }
                })();
            </script>
        <% } %>
    <% } %>
</div>
<jsp:include page="/includes/footer.jsp"/>
