<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Cuota,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Plan de pagos");
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Cuota> cuotas = (List<Cuota>) request.getAttribute("cuotas");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    String error = (String) request.getAttribute("error");
    int sel = p == null ? 0 : p.getId();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Plan de pagos</h1><p class="subtitle">Calendario de cuotas y saldos del préstamo seleccionado.</p></div>
</div>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>

<div class="view-toolbar">
 <form class="d-flex gap-2" method="get" action="<%=request.getContextPath()%>/prestamos">
  <input type="hidden" name="accion" value="plan-pagos">
  <select class="form-select form-select-sm" name="prestamoId" required>
   <option value="">Seleccione un préstamo</option>
   <% if (prestamos != null) for (Prestamo x : prestamos) { %>
    <option value="<%=x.getId()%>" <%=x.getId() == sel ? "selected" : ""%>><%=Web.esc(x.getNumeroPrestamo())%> — <%=Web.esc(x.getCliente().getNombreCompleto())%> (<%=x.getEstado().getDescripcion()%>)</option>
   <% } %>
  </select>
  <button class="btn btn-outline-secondary btn-sm" type="submit">Consultar</button>
 </form>
 <% if (p != null) { %><a class="btn btn-outline-primary btn-sm" href="<%=request.getContextPath()%>/prestamos?accion=detalle&id=<%=p.getId()%>">Ver detalle</a><% } %>
</div>

<% if (p != null) { %>
<div class="alert alert-light border">
 <strong><%=Web.esc(p.getNumeroPrestamo())%></strong> · <%=Web.esc(p.getCliente().getNombreCompleto())%> ·
 Monto <%=Formato.moneda(p.getMonto())%> · Cuota <%=p.getCuotaMensual() == null ? "—" : Formato.moneda(p.getCuotaMensual())%> ·
 Saldo <%=Formato.moneda(p.getSaldoPendiente())%>
</div>
<% } %>

<div class="panel view-panel">
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>N.º cuota</th><th>Vencimiento</th><th>Capital</th><th>Interés</th><th>Total cuota</th><th>Saldo</th><th>Estado</th><th>Fecha de pago</th></tr></thead>
 <tbody>
 <% if (cuotas == null || cuotas.isEmpty()) { %>
  <tr><td colspan="8" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay cuotas para mostrar</strong>
   <span><%=p == null ? "Selecciona un préstamo." : "El plan de pagos se genera cuando el préstamo se desembolsa."%></span></td></tr>
 <% } else { for (Cuota c : cuotas) { %>
  <tr>
   <td>#<%=c.getNumeroCuota()%></td>
   <td><%=Formato.fecha(c.getFechaVencimiento())%></td>
   <td><%=Formato.moneda(c.getCapital())%></td>
   <td><%=Formato.moneda(c.getInteres())%></td>
   <td><strong><%=Formato.moneda(c.getMontoCuota())%></strong></td>
   <td><%=Formato.moneda(c.getSaldoRestante())%></td>
   <td><span class="badge <%="PAGADA".equals(c.getEstado().name()) ? "bg-success" : "VENCIDA".equals(c.getEstado().name()) ? "bg-danger" : "bg-secondary"%>"><%=c.getEstado().getDescripcion()%></span></td>
   <td><%=c.getFechaPago() == null ? "—" : Formato.fecha(c.getFechaPago())%></td>
  </tr>
 <% } } %>
 </tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
