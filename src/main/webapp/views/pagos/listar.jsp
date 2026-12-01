<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,java.math.BigDecimal,java.time.LocalDate,modelo.Pago,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Pagos");
    List<Pago> pagos = (List<Pago>) request.getAttribute("pagos");
    int paginaActual = request.getAttribute("paginaActual") == null ? 1 : (Integer)request.getAttribute("paginaActual");
    int totalPaginas = request.getAttribute("totalPaginas") == null ? 1 : (Integer)request.getAttribute("totalPaginas");
    BigDecimal total = (BigDecimal) request.getAttribute("total");
    LocalDate desde = (LocalDate) request.getAttribute("desde");
    LocalDate hasta = (LocalDate) request.getAttribute("hasta");
    String mensaje = (String) session.getAttribute("mensajePagos");
    if (mensaje != null) session.removeAttribute("mensajePagos");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Pagos</h1><p class="subtitle">Administra la información de los pagos de CrediManager.</p></div>
</div>
<% if (mensaje != null) { %><div class="alert alert-success"><%=Web.esc(mensaje)%></div><% } %>

<div class="view-toolbar">
 <div class="view-description">Pagos del <%=Formato.fecha(desde)%> al <%=Formato.fecha(hasta)%> · Total cobrado: <strong><%=Formato.moneda(total)%></strong></div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/pagos?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Registrar pago</a>
</div>
<div class="panel view-panel">
 <form class="filter-bar row g-2" method="get" action="<%=request.getContextPath()%>/pagos">
  <input type="hidden" name="accion" value="listar">
  <div class="col-md-4"><input class="form-control" type="date" name="desde" value="<%=desde%>"></div>
  <div class="col-md-4"><input class="form-control" type="date" name="hasta" value="<%=hasta%>"></div>
  <div class="col-md-3"><button class="btn btn-outline-secondary w-100" type="submit">Filtrar fechas</button></div>
 </form>
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>Recibo</th><th>Préstamo</th><th>Cliente</th><th>Cuota</th><th>Fecha</th><th>Cuota (L)</th><th>Mora</th><th>Total</th><th>Método</th><th>Acciones</th></tr></thead>
 <tbody>
 <% if (pagos == null || pagos.isEmpty()) { %>
  <tr><td colspan="10" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay pagos en estas fechas</strong><span>Registra un pago o cambia el rango de fechas.</span></td></tr>
 <% } else { for (Pago g : pagos) { %>
  <tr>
   <td><strong><%=Web.esc(g.getNumeroRecibo())%></strong></td>
   <td><%=Web.esc(g.getNumeroPrestamo())%></td>
   <td><%=Web.esc(g.getCliente())%><br><small class="text-muted"><%=Web.esc(g.getIdentidadCliente())%></small></td>
   <td>#<%=g.getNumeroCuota()%></td>
   <td><%=Formato.fechaHora(g.getFecha())%></td>
   <td><%=Formato.moneda(g.getMontoCuota())%></td>
   <td><%=Formato.moneda(g.getMora())%><% if (g.getDiasAtraso() > 0) { %><br><small class="text-danger"><%=g.getDiasAtraso()%> días de atraso</small><% } %></td>
   <td><strong><%=Formato.moneda(g.getTotal())%></strong></td>
   <td><%=g.getMetodo().getDescripcion()%><% if (g.getReferencia() != null) { %><br><small class="text-muted"><%=Web.esc(g.getReferencia())%></small><% } %></td>
   <td class="text-nowrap"><a class="btn btn-sm btn-outline-primary" title="Ver préstamo" href="<%=request.getContextPath()%>/prestamos?accion=detalle&id=<%=g.getPrestamoId()%>"><i class="bi bi-eye"></i></a> <a class="btn btn-sm btn-outline-success" title="Descargar recibo PDF" target="_blank" href="<%=request.getContextPath()%>/reportes?accion=recibo&id=<%=g.getId()%>"><i class="bi bi-file-pdf"></i></a></td>
  </tr>
 <% } } %>
 </tbody>
 </table></div>
 <% if(totalPaginas>1){ %><nav class="d-flex justify-content-between align-items-center p-3"><small class="text-secondary">Página <%=paginaActual%> de <%=totalPaginas%></small><div class="btn-group btn-group-sm">
 <%if(paginaActual>1){%><a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/pagos?accion=listar&pagina=<%=paginaActual-1%>&desde=<%=desde%>&hasta=<%=hasta%>">Anterior</a><%}%>
 <%if(paginaActual<totalPaginas){%><a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/pagos?accion=listar&pagina=<%=paginaActual+1%>&desde=<%=desde%>&hasta=<%=hasta%>">Siguiente</a><%}%></div></nav><%}%>
</div>
<jsp:include page="/includes/footer.jsp"/>
