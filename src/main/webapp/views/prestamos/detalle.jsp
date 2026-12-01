<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Cuota,modelo.Pago,modelo.enums.EstadoPrestamo,util.Formato,util.Web"%>
<%
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Cuota> cuotas = (List<Cuota>) request.getAttribute("cuotas");
    List<Pago> pagos = (List<Pago>) request.getAttribute("pagos");
    request.setAttribute("tituloPagina", "Préstamo " + p.getNumeroPrestamo());
    String mensaje = (String) session.getAttribute("mensajePrestamos");
    String error = (String) session.getAttribute("errorPrestamos");
    session.removeAttribute("mensajePrestamos");
    session.removeAttribute("errorPrestamos");
    EstadoPrestamo estado = p.getEstado();
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Préstamo <%=Web.esc(p.getNumeroPrestamo())%></h1>
  <p class="subtitle">Estado actual: <strong><%=estado.getDescripcion()%></strong></p></div>
</div>
<% if (mensaje != null) { %><div class="alert alert-success"><%=Web.esc(mensaje)%></div><% } %>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>

<div class="panel form-panel">
 <div class="row g-3">
  <div class="col-md-6"><strong>Cliente:</strong> <%=Web.esc(p.getCliente().getNombreCompleto())%> (<%=Web.esc(p.getCliente().getIdentidad())%>)</div>
  <div class="col-md-6"><strong>Tipo:</strong> <%=Web.esc(p.getTipoPrestamo().getNombre())%></div>
  <div class="col-md-4"><strong>Monto:</strong> <%=Formato.moneda(p.getMonto())%></div>
  <div class="col-md-4"><strong>Plazo:</strong> <%=p.getPlazoMeses()%> meses</div>
  <div class="col-md-4"><strong>Tasa anual:</strong> <%=Formato.porcentaje(p.getTasaInteresAnual())%></div>
  <div class="col-md-4"><strong>Cuota mensual:</strong> <%=p.getCuotaMensual() == null ? "Se calcula al aprobar" : Formato.moneda(p.getCuotaMensual())%></div>
  <div class="col-md-4"><strong>Total pagado:</strong> <%=Formato.moneda(p.getTotalPagado())%></div>
  <div class="col-md-4"><strong>Saldo pendiente:</strong> <%=Formato.moneda(p.getSaldoPendiente())%></div>
  <div class="col-md-4"><strong>Solicitud:</strong> <%=Formato.fecha(p.getFechaSolicitud())%></div>
  <div class="col-md-4"><strong>Aprobación:</strong> <%=p.getFechaAprobacion() == null ? "—" : Formato.fecha(p.getFechaAprobacion())%></div>
  <div class="col-md-4"><strong>Desembolso:</strong> <%=p.getFechaDesembolso() == null ? "—" : Formato.fecha(p.getFechaDesembolso())%></div>
  <div class="col-12"><strong>Destino:</strong> <%=p.getDestino() == null ? "—" : Web.esc(p.getDestino())%></div>
  <% if (p.getObservaciones() != null) { %><div class="col-12"><strong>Observaciones:</strong> <%=Web.esc(p.getObservaciones())%></div><% } %>
 </div>

 <hr>
 <div class="d-flex flex-wrap gap-2 align-items-end">
  <% if (estado == EstadoPrestamo.SOLICITADO) { %>
   <a class="btn btn-outline-secondary" href="<%=ctx%>/prestamos?accion=editar&id=<%=p.getId()%>"><i class="bi bi-pencil me-1"></i>Editar</a>
   <form method="post" action="<%=ctx%>/prestamos" class="d-flex gap-2" onsubmit="return confirm('¿Aprobar este préstamo?');">
    <input type="hidden" name="accion" value="aprobar"><input type="hidden" name="id" value="<%=p.getId()%>">
    <button class="btn btn-success" type="submit"><i class="bi bi-check-lg me-1"></i>Aprobar</button>
   </form>
  <% } %>
  <% if (estado == EstadoPrestamo.APROBADO) { %>
   <form method="post" action="<%=ctx%>/prestamos" class="d-flex gap-2 align-items-end" onsubmit="return confirm('¿Desembolsar el préstamo? Se generará el plan de pagos.');">
    <input type="hidden" name="accion" value="desembolsar"><input type="hidden" name="id" value="<%=p.getId()%>">
    <div><label class="form-label mb-0 small">Fecha de desembolso</label><input class="form-control form-control-sm" type="date" name="fecha"></div>
    <button class="btn btn-primary" type="submit"><i class="bi bi-cash-coin me-1"></i>Desembolsar</button>
   </form>
  <% } %>
  <% if (estado == EstadoPrestamo.SOLICITADO || estado == EstadoPrestamo.APROBADO) { %>
   <form method="post" action="<%=ctx%>/prestamos" class="d-flex gap-2 align-items-end">
    <input type="hidden" name="accion" value="rechazar"><input type="hidden" name="id" value="<%=p.getId()%>">
    <div><label class="form-label mb-0 small">Motivo del rechazo *</label><input class="form-control form-control-sm" name="observaciones" maxlength="300" required></div>
    <button class="btn btn-outline-danger" type="submit"><i class="bi bi-x-lg me-1"></i>Rechazar</button>
   </form>
  <% } %>
  <% if (estado.estaVigente()) { %>
   <a class="btn btn-primary" href="<%=ctx%>/pagos?accion=nuevo&prestamoId=<%=p.getId()%>"><i class="bi bi-cash me-1"></i>Registrar pago</a>
  <% } %>
  <a class="btn btn-outline-primary" href="<%=ctx%>/prestamos?accion=plan-pagos&prestamoId=<%=p.getId()%>">Ver plan de pagos</a>
  <a class="btn btn-light" href="<%=ctx%>/prestamos?accion=listar">Volver</a>
 </div>
</div>

<div class="panel view-panel mt-3">
 <h5 class="mb-3">Pagos recibidos</h5>
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>Recibo</th><th>Cuota</th><th>Fecha</th><th>Cuota</th><th>Mora</th><th>Total</th><th>Método</th></tr></thead>
 <tbody>
 <% if (pagos == null || pagos.isEmpty()) { %>
  <tr><td colspan="7" class="empty-state"><i class="bi bi-inbox"></i><strong>Sin pagos todavía</strong></td></tr>
 <% } else { for (Pago g : pagos) { %>
  <tr><td><%=Web.esc(g.getNumeroRecibo())%></td><td>#<%=g.getNumeroCuota()%></td><td><%=Formato.fechaHora(g.getFecha())%></td>
   <td><%=Formato.moneda(g.getMontoCuota())%></td><td><%=Formato.moneda(g.getMora())%></td><td><strong><%=Formato.moneda(g.getTotal())%></strong></td><td><%=g.getMetodo().getDescripcion()%></td></tr>
 <% } } %>
 </tbody></table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
