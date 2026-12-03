<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("tituloPagina", "Reportes PDF");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">INTELIGENCIA Y AUDITORÍA</p>
        <h1>Centro de reportes PDF</h1>
        <p class="subtitle">Genera documentos oficiales listos para impresión o respaldo contable.</p>
    </div>
</div>

<div class="row g-4">
    <div class="col-md-6 col-xl-3">
        <div class="panel report-card">
            <div class="report-icon icon-blue"><i class="bi bi-pie-chart-fill"></i></div>
            <h5 class="fw-bold mb-2">Reporte general de cartera</h5>
            <p class="text-secondary mb-4" style="font-size:13.5px">
                Consolidado de cantidad de préstamos, capital colocado y saldos pendientes clasificados por estado.
            </p>
            <div class="mt-auto">
                <a class="btn btn-primary w-100" target="_blank" href="<%=ctx%>/reportes?accion=cartera">
                    <i class="bi bi-file-earmark-pdf me-1"></i> Descargar cartera PDF
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-6 col-xl-3">
        <div class="panel report-card">
            <div class="report-icon icon-red"><i class="bi bi-exclamation-triangle-fill"></i></div>
            <h5 class="fw-bold mb-2">Reporte de cartera en mora</h5>
            <p class="text-secondary mb-4" style="font-size:13.5px">
                Listado detallado de cuotas vencidas, clientes con atraso, días transcurridos y recargo de mora al día.
            </p>
            <div class="mt-auto">
                <a class="btn btn-primary w-100" target="_blank" href="<%=ctx%>/reportes?accion=mora">
                    <i class="bi bi-file-earmark-pdf me-1"></i> Descargar mora PDF
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-6 col-xl-3">
        <div class="panel report-card">
            <div class="report-icon icon-green"><i class="bi bi-people-fill"></i></div>
            <h5 class="fw-bold mb-2">Clientes con préstamo</h5>
            <p class="text-secondary mb-4" style="font-size:13.5px">
                Cada cliente con préstamo vigente: monto prestado, cuánto ha abonado, mora pendiente (si aplica)
                y cuánto le resta por pagar, con totales.
            </p>
            <div class="mt-auto">
                <a class="btn btn-primary w-100" target="_blank" href="<%=ctx%>/reportes?accion=clientes">
                    <i class="bi bi-file-earmark-pdf me-1"></i> Descargar clientes PDF
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-6 col-xl-3">
        <div class="panel report-card">
            <div class="report-icon icon-green"><i class="bi bi-receipt-cutoff"></i></div>
            <h5 class="fw-bold mb-2">Reimpresión de recibo de pago</h5>
            <p class="text-secondary mb-3" style="font-size:13.5px">
                Emite una copia oficial en PDF de cualquier pago ingresando su número identificador.
            </p>
            <form method="get" action="<%=ctx%>/reportes" target="_blank" class="mt-auto">
                <input type="hidden" name="accion" value="recibo">
                <label class="form-label">ID numérico del pago *</label>
                <div class="input-group">
                    <span class="input-group-text">#</span>
                    <input type="number" min="1" class="form-control" name="id" placeholder="Ej. 1" required>
                    <button class="btn btn-primary px-3" type="submit">
                        <i class="bi bi-printer me-1"></i> Emitir
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
<jsp:include page="/includes/footer.jsp"/>
