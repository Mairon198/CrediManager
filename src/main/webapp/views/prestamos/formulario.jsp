<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.Cliente,modelo.TipoPrestamo,util.Formato,util.Web"%>
<%
    Prestamo p = (Prestamo) request.getAttribute("prestamo");
    List<Cliente> clientes = (List<Cliente>) request.getAttribute("clientes");
    List<TipoPrestamo> tipos = (List<TipoPrestamo>) request.getAttribute("tipos");
    String error = (String) request.getAttribute("error");
    boolean edicion = p != null && p.getId() > 0;
    int clienteSel = p == null || p.getCliente() == null ? 0 : p.getCliente().getId();
    int tipoSel = p == null || p.getTipoPrestamo() == null ? 0 : p.getTipoPrestamo().getId();
    String titulo = edicion ? "Editar solicitud " + p.getNumeroPrestamo() : "Nueva solicitud de préstamo";
    request.setAttribute("tituloPagina", titulo);
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1><%=Web.esc(titulo)%></h1><p class="subtitle">La tasa de interés y la mora se toman del tipo de préstamo.</p></div>
</div>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>
<% if (clientes == null || clientes.isEmpty()) { %><div class="alert alert-warning">No hay clientes activos. <a href="<%=request.getContextPath()%>/clientes?accion=nuevo">Registra un cliente</a> primero.</div><% } %>
<% if (tipos == null || tipos.isEmpty()) { %><div class="alert alert-warning">No hay tipos de préstamo activos. <a href="<%=request.getContextPath()%>/tipos?accion=nuevo">Registra un tipo de préstamo</a> primero.</div><% } %>

<div class="panel form-panel"><form action="<%=request.getContextPath()%>/prestamos" method="post" class="row g-3">
<input type="hidden" name="accion" value="guardar">
<% if (edicion) { %><input type="hidden" name="prestamo_id" value="<%=p.getId()%>"><% } %>
<div class="col-md-6"><label class="form-label">Cliente *</label>
 <select class="form-select" name="cliente_id" required><option value="">Seleccione un cliente</option>
 <% if (clientes != null) for (Cliente c : clientes) { %>
  <option value="<%=c.getId()%>" <%=c.getId() == clienteSel ? "selected" : ""%>><%=Web.esc(c.getNombreCompleto())%> — <%=Web.esc(c.getIdentidad())%></option>
 <% } %></select></div>
<div class="col-md-6"><label class="form-label">Tipo de préstamo *</label>
 <select class="form-select" name="tipo_prestamo_id" id="tipo" required><option value="">Seleccione un tipo</option>
 <% if (tipos != null) for (TipoPrestamo t : tipos) { %>
  <option value="<%=t.getId()%>" <%=t.getId() == tipoSel ? "selected" : ""%>
   data-info="Tasa <%=Formato.porcentaje(t.getTasaInteresAnual())%> anual · Monto <%=Formato.moneda(t.getMontoMinimo())%> a <%=Formato.moneda(t.getMontoMaximo())%> · Plazo <%=t.getPlazoMinimoMeses()%> a <%=t.getPlazoMaximoMeses()%> meses<%=t.isRequiereGarantia() ? " · Requiere garantía o fiador" : ""%>"><%=Web.esc(t.getNombre())%></option>
 <% } %></select>
 <div class="form-text" id="tipoInfo"></div></div>
<div class="col-md-6"><label class="form-label">Monto solicitado (L) *</label><input class="form-control" type="number" min="1" step="0.01" name="monto" required value="<%=p == null || p.getMonto() == null || p.getMonto().signum() == 0 ? "" : p.getMonto().toPlainString()%>"></div>
<div class="col-md-6"><label class="form-label">Plazo (meses) *</label><input class="form-control" type="number" min="1" name="plazo_meses" required value="<%=p == null || p.getPlazoMeses() == 0 ? "" : p.getPlazoMeses()%>"></div>
<div class="col-12"><label class="form-label">Destino del préstamo</label><textarea class="form-control" name="destino" maxlength="200" rows="3"><%=p == null || p.getDestino() == null ? "" : Web.esc(p.getDestino())%></textarea></div>
<div class="form-actions"><a class="btn btn-light" href="<%=request.getContextPath()%>/prestamos?accion=listar">Cancelar</a><button class="btn btn-primary" type="submit"><%=edicion ? "Guardar cambios" : "Guardar solicitud"%></button></div>
</form></div>
<script>
 (function () {
  var sel = document.getElementById('tipo'), info = document.getElementById('tipoInfo');
  function mostrar() { var o = sel.options[sel.selectedIndex]; info.textContent = o ? (o.getAttribute('data-info') || '') : ''; }
  sel.addEventListener('change', mostrar); mostrar();
 })();
</script>
<jsp:include page="/includes/footer.jsp"/>
