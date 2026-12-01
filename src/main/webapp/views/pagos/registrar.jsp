<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.math.BigDecimal,modelo.Prestamo,modelo.Cuota,modelo.enums.MetodoPago,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Registrar pago");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    Cuota cuota = (Cuota) request.getAttribute("cuota");
    BigDecimal mora = (BigDecimal) request.getAttribute("mora");
    if (mora == null) mora = BigDecimal.ZERO;
    String error = (String) request.getAttribute("error");
    int sel = p == null ? 0 : p.getId();
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Registrar pago</h1><p class="subtitle">Se cobra la siguiente cuota pendiente del préstamo, con su mora si está atrasada.</p></div>
</div>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>
<% if (prestamos == null || prestamos.isEmpty()) { %>
 <div class="alert alert-warning">No hay préstamos activos o en mora. Un préstamo recibe pagos después de aprobarlo y desembolsarlo.</div>
<% } %>

<div class="panel form-panel">
 <!-- Paso 1: elegir el préstamo (recarga la página para mostrar la cuota) -->
 <form method="get" action="<%=ctx%>/pagos" class="row g-3">
  <input type="hidden" name="accion" value="nuevo">
  <div class="col-md-9"><label class="form-label">Préstamo *</label>
   <select class="form-select" name="prestamoId" required onchange="this.form.submit()">
    <option value="">Seleccione un préstamo</option>
    <% if (prestamos != null) for (Prestamo x : prestamos) { %>
     <option value="<%=x.getId()%>" <%=x.getId() == sel ? "selected" : ""%>><%=Web.esc(x.getNumeroPrestamo())%> — <%=Web.esc(x.getCliente().getNombreCompleto())%> (<%=x.getEstado().getDescripcion()%>)</option>
    <% } %>
   </select></div>
  <div class="col-md-3 d-flex align-items-end"><button class="btn btn-outline-secondary w-100" type="submit">Ver cuota</button></div>
 </form>

 <% if (p != null) { %>
 <hr>
 <% if (cuota == null) { %>
  <div class="alert alert-info mb-0">El préstamo <%=Web.esc(p.getNumeroPrestamo())%> no tiene cuotas pendientes.</div>
 <% } else { %>
  <div class="row g-3 mb-3">
   <div class="col-md-3"><strong>Cuota:</strong> #<%=cuota.getNumeroCuota()%></div>
   <div class="col-md-3"><strong>Vence:</strong> <%=Formato.fecha(cuota.getFechaVencimiento())%></div>
   <div class="col-md-3"><strong>Monto cuota:</strong> <%=Formato.moneda(cuota.getMontoCuota())%></div>
   <div class="col-md-3"><strong>Mora al día:</strong> <%=Formato.moneda(mora)%></div>
   <div class="col-12 fs-5"><strong>Total a cobrar: <%=Formato.moneda(cuota.getMontoCuota().add(mora))%></strong></div>
  </div>
  <!-- Paso 2: cobrar -->
  <form action="<%=ctx%>/pagos" method="post" class="row g-3" onsubmit="return confirm('¿Registrar el pago de la cuota #<%=cuota.getNumeroCuota()%>?');">
   <input type="hidden" name="prestamo_id" value="<%=p.getId()%>">
   <div class="col-md-6"><label class="form-label">Método de pago *</label>
    <select class="form-select" name="metodo" required><option value="">Seleccione</option>
     <% for (MetodoPago m : MetodoPago.values()) { %><option value="<%=m.name()%>"><%=m.getDescripcion()%></option><% } %>
    </select></div>
   <div class="col-md-6"><label class="form-label">Referencia (tarjeta / transferencia)</label><input class="form-control" name="referencia" maxlength="60"></div>
   <div class="form-actions"><a class="btn btn-light" href="<%=ctx%>/pagos?accion=listar">Cancelar</a><button class="btn btn-primary" type="submit">Registrar pago</button></div>
  </form>
 <% } } %>
</div>
<jsp:include page="/includes/footer.jsp"/>
