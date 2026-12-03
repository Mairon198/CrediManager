<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Cuota,modelo.Pago,modelo.Usuario,modelo.enums.EstadoPrestamo,modelo.enums.Rol,util.Formato,util.Sesion,util.Web"%>
<%
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Pago> pagos = (List<Pago>) request.getAttribute("pagos");
    request.setAttribute("tituloPagina", "Préstamo " + p.getNumeroPrestamo());
    String mensaje = (String) session.getAttribute("mensajePrestamos");
    String error = (String) session.getAttribute("errorPrestamos");
    session.removeAttribute("mensajePrestamos");
    session.removeAttribute("errorPrestamos");
    EstadoPrestamo estado = p.getEstado();
    Usuario uActual = Sesion.actual(request);
    Rol rolActual = uActual == null ? null : uActual.getRol();
    boolean puedeGestionarCredito = (rolActual == Rol.ADMIN || rolActual == Rol.ASESOR);
    boolean puedeCobrar = (rolActual == Rol.ADMIN || rolActual == Rol.CAJERO);
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">EXPEDIENTE DE CRÉDITO</p>
        <div class="d-flex align-items-center gap-3 flex-wrap">
            <h1 class="mb-0"><%=Web.esc(p.getNumeroPrestamo())%></h1>
            <span class="status-pill status-<%=estado.name().toLowerCase()%>"><%=estado.getDescripcion()%></span>
        </div>
        <p class="subtitle">Titular: <strong><%=Web.esc(p.getCliente().getNombreCompleto())%></strong> (<%=Web.esc(p.getCliente().getIdentidad())%>)</p>
    </div>
    <div class="d-flex gap-2 flex-wrap">
        <a class="btn btn-outline-primary btn-sm px-3" href="<%=ctx%>/prestamos?accion=plan-pagos&prestamoId=<%=p.getId()%>">
            <i class="bi bi-calendar2-week me-1"></i> Plan de pagos
        </a>
        <% if (puedeGestionarCredito) { %>
        <a class="btn btn-outline-primary btn-sm px-3" href="<%=ctx%>/garantias?prestamoId=<%=p.getId()%>">
            <i class="bi bi-shield-check me-1"></i> Garantías y fiadores
        </a>
        <% } %>
        <a class="btn btn-light border btn-sm px-3" href="<%=ctx%>/prestamos?accion=listar">
            <i class="bi bi-arrow-left me-1"></i> Volver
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

<div class="kpi-strip">
    <div class="kpi-tile">
        <span class="kpi-label">Monto solicitado / otorgado</span>
        <div class="kpi-value"><%=Formato.moneda(p.getMonto())%></div>
    </div>
    <div class="kpi-tile kpi-highlight">
        <span class="kpi-label">Cuota mensual fija</span>
        <div class="kpi-value"><%=p.getCuotaMensual() == null ? "Por aprobar" : Formato.moneda(p.getCuotaMensual())%></div>
    </div>
    <div class="kpi-tile">
        <span class="kpi-label">Total recuperado</span>
        <div class="kpi-value text-success"><%=Formato.moneda(p.getTotalPagado())%></div>
    </div>
    <div class="kpi-tile">
        <span class="kpi-label">Saldo pendiente</span>
        <div class="kpi-value"><%=Formato.moneda(p.getSaldoPendiente())%></div>
    </div>
</div>

<div class="panel mb-4">
    <div class="panel-heading mb-3">
        <div>
            <h2>Condiciones pactadas y fechas clave</h2>
            <p>Resumen contractual del financiamiento</p>
        </div>
        <span class="heading-icon"><i class="bi bi-file-earmark-text"></i></span>
    </div>

    <div class="detail-grid">
        <div class="detail-item">
            <span>Tipo de préstamo</span>
            <strong><%=Web.esc(p.getTipoPrestamo().getNombre())%></strong>
        </div>
        <div class="detail-item">
            <span>Plazo pactado</span>
            <strong><%=p.getPlazoMeses()%> meses</strong>
        </div>
        <div class="detail-item">
            <span>Tasa anual / Mora mensual</span>
            <strong><%=Formato.porcentaje(p.getTasaInteresAnual())%> · Mora <%=Formato.porcentaje(p.getPorcentajeMora())%></strong>
        </div>
        <div class="detail-item">
            <span>Fecha de solicitud</span>
            <strong><%=Formato.fecha(p.getFechaSolicitud())%></strong>
        </div>
        <div class="detail-item">
            <span>Fecha de aprobación</span>
            <strong><%=p.getFechaAprobacion() == null ? "Pendiente" : Formato.fecha(p.getFechaAprobacion())%></strong>
        </div>
        <div class="detail-item">
            <span>Fecha de desembolso</span>
            <strong><%=p.getFechaDesembolso() == null ? "Pendiente" : Formato.fecha(p.getFechaDesembolso())%></strong>
        </div>
    </div>

    <div class="row g-3 mt-1">
        <div class="col-md-6">
            <div class="detail-item h-100">
                <span>Destino del crédito</span>
                <strong><%=p.getDestino() == null || p.getDestino().isBlank() ? "No especificado" : Web.esc(p.getDestino())%></strong>
            </div>
        </div>
        <div class="col-md-6">
            <div class="detail-item h-100">
                <span>Observaciones / Resolución</span>
                <strong><%=p.getObservaciones() == null || p.getObservaciones().isBlank() ? "Sin observaciones" : Web.esc(p.getObservaciones())%></strong>
            </div>
        </div>
    </div>

    <% if ((puedeGestionarCredito && (estado == EstadoPrestamo.SOLICITADO || estado == EstadoPrestamo.APROBADO))
            || (puedeCobrar && estado.estaVigente())) { %>
    <hr class="my-4">
    <div class="d-flex flex-wrap gap-3 align-items-end">
        <% if (puedeGestionarCredito && estado == EstadoPrestamo.SOLICITADO) { %>
            <a class="btn btn-outline-secondary" href="<%=ctx%>/prestamos?accion=editar&id=<%=p.getId()%>">
                <i class="bi bi-pencil me-1"></i> Editar solicitud
            </a>
            <form method="post" action="<%=ctx%>/prestamos"
                  onsubmit="return confirm('¿Eliminar definitivamente la solicitud <%=Web.esc(p.getNumeroPrestamo())%>? También se borran sus garantías y fiadores. Esta acción no se puede deshacer.');">
                <input type="hidden" name="accion" value="eliminar">
                <input type="hidden" name="id" value="<%=p.getId()%>">
                <button class="btn btn-outline-danger" type="submit">
                    <i class="bi bi-trash3 me-1"></i> Eliminar solicitud
                </button>
            </form>
            <form method="post" action="<%=ctx%>/prestamos" onsubmit="return confirm('¿Confirmas aprobar esta solicitud de préstamo?');">
                <input type="hidden" name="accion" value="aprobar">
                <input type="hidden" name="id" value="<%=p.getId()%>">
                <button class="btn btn-success px-3" type="submit">
                    <i class="bi bi-check2-circle me-1"></i> Aprobar préstamo
                </button>
            </form>
        <% } %>

        <% if (puedeGestionarCredito && estado == EstadoPrestamo.APROBADO) { %>
            <form method="post" action="<%=ctx%>/prestamos" class="d-flex gap-2 align-items-end flex-wrap"
                  onsubmit="return confirm('¿Desembolsar el préstamo ahora? Se generarán todas las cuotas del plan de pagos.');">
                <input type="hidden" name="accion" value="desembolsar">
                <input type="hidden" name="id" value="<%=p.getId()%>">
                <div>
                    <label class="form-label mb-1 small">Fecha de desembolso</label>
                    <input class="form-control form-control-sm" type="date" name="fecha"
                           min="<%=p.getFechaSolicitud() == null ? "" : p.getFechaSolicitud()%>"
                           data-error="No puede ser anterior a la fecha de solicitud (<%=Formato.fecha(p.getFechaSolicitud())%>).">
                    <small class="text-muted d-block mt-1">Desde el <%=Formato.fecha(p.getFechaSolicitud())%>. Vacía = hoy.</small>
                </div>
                <button class="btn btn-primary px-3" type="submit">
                    <i class="bi bi-cash-coin me-1"></i> Desembolsar y generar cuotas
                </button>
            </form>
        <% } %>

        <% if (puedeGestionarCredito && (estado == EstadoPrestamo.SOLICITADO || estado == EstadoPrestamo.APROBADO)) { %>
            <form method="post" action="<%=ctx%>/prestamos" class="d-flex gap-2 align-items-end flex-wrap ms-md-auto">
                <input type="hidden" name="accion" value="rechazar">
                <input type="hidden" name="id" value="<%=p.getId()%>">
                <div>
                    <label class="form-label mb-1 small text-danger">Motivo del rechazo *</label>
                    <input class="form-control form-control-sm" name="observaciones" maxlength="300"
                           placeholder="Indica la razón..." required>
                </div>
                <button class="btn btn-outline-danger" type="submit">
                    <i class="bi bi-x-circle me-1"></i> Rechazar
                </button>
            </form>
        <% } %>

        <% if (puedeCobrar && estado.estaVigente()) { %>
            <a class="btn btn-primary px-4" href="<%=ctx%>/pagos?accion=nuevo&prestamoId=<%=p.getId()%>">
                <i class="bi bi-receipt-cutoff me-1"></i> Cobrar siguiente cuota
            </a>
        <% } %>
    </div>
    <% } %>
</div>

<div class="panel view-panel">
    <div class="view-panel-header d-flex justify-content-between align-items-center">
        <div>
            <h5 class="fw-bold mb-0" style="font-size:15px">Historial de pagos aplicados</h5>
            <small class="text-secondary">Recibos emitidos sobre las cuotas de este préstamo</small>
        </div>
        <span class="table-count"><%=pagos == null ? 0 : pagos.size()%> recibo(s)</span>
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead>
                <tr>
                    <th>Recibo</th>
                    <th>Cuota</th>
                    <th>Fecha y hora</th>
                    <th class="text-end">Monto cuota</th>
                    <th class="text-end">Mora</th>
                    <th class="text-end">Total pagado</th>
                    <th>Método</th>
                    <th class="text-end">PDF</th>
                </tr>
            </thead>
            <tbody>
            <% if (pagos == null || pagos.isEmpty()) { %>
                <tr>
                    <td colspan="8" class="empty-state">
                        <i class="bi bi-receipt"></i>
                        <strong>Sin pagos registrados todavía</strong>
                        <span>Los recibos aparecerán aquí conforme el cliente abone sus cuotas.</span>
                    </td>
                </tr>
            <% } else { for (Pago g : pagos) { %>
                <tr>
                    <td><span class="code-chip"><%=Web.esc(g.getNumeroRecibo())%></span></td>
                    <td><strong>#<%=g.getNumeroCuota()%></strong></td>
                    <td><%=Formato.fechaHora(g.getFecha())%></td>
                    <td class="text-end"><%=Formato.moneda(g.getMontoCuota())%></td>
                    <td class="text-end"><%=Formato.moneda(g.getMora())%></td>
                    <td class="text-end fw-bold text-dark"><%=Formato.moneda(g.getTotal())%></td>
                    <td><%=g.getMetodo().getDescripcion()%></td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-success btn-icon" target="_blank" title="Recibo PDF"
                           href="<%=ctx%>/reportes?accion=recibo&id=<%=g.getId()%>">
                            <i class="bi bi-file-earmark-pdf"></i>
                        </a>
                    </td>
                </tr>
            <% } } %>
            </tbody>
        </table>
    </div>
</div>
<jsp:include page="/includes/footer.jsp"/>
