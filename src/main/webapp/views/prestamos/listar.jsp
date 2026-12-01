<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.Prestamo,modelo.enums.EstadoPrestamo,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Préstamos");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    String estadoSel = (String) request.getAttribute("estado");
    String filtro = (String) request.getAttribute("filtro");
    int paginaActual = request.getAttribute("paginaActual") == null ? 1 : (Integer)request.getAttribute("paginaActual");
    int totalPaginas = request.getAttribute("totalPaginas") == null ? 1 : (Integer)request.getAttribute("totalPaginas");
    String mensaje = (String) session.getAttribute("mensajePrestamos");
    String error = (String) session.getAttribute("errorPrestamos");
    session.removeAttribute("mensajePrestamos");
    session.removeAttribute("errorPrestamos");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Préstamos</h1><p class="subtitle">Administra la información de los préstamos de CrediManager.</p></div>
</div>
<% if (mensaje != null) { %><div class="alert alert-success"><%=Web.esc(mensaje)%></div><% } %>
<% if (error != null) { %><div class="alert alert-danger"><%=Web.esc(error)%></div><% } %>

<div class="view-toolbar">
 <div class="view-description">Consulta de solicitudes y préstamos registrados.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/prestamos?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Nueva solicitud</a>
</div>
<div class="panel view-panel">
 <form class="filter-bar row g-2" method="get" action="<%=request.getContextPath()%>/prestamos">
  <input type="hidden" name="accion" value="listar">
  <div class="col-md-5"><input class="form-control" name="filtro" value="<%=Web.esc(filtro)%>" placeholder="Buscar por N.º préstamo, DNI o nombre..."></div>
  <div class="col-md-4"><select class="form-select" name="estado"><option value="">Todos los estados</option>
   <% for (EstadoPrestamo e : EstadoPrestamo.values()) { %>
    <option value="<%=e.name()%>" <%=e.name().equals(estadoSel) ? "selected" : ""%>><%=e.getDescripcion()%></option>
   <% } %></select></div>
  <div class="col-md-3"><button class="btn btn-outline-secondary w-100" type="submit">Filtrar</button></div>
 </form>
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>N.º préstamo</th><th>Cliente</th><th>Tipo</th><th>Monto</th><th>Plazo</th><th>Cuota</th><th>Saldo</th><th>Fecha</th><th>Estado</th><th>Acciones</th></tr></thead>
 <tbody>
 <% if (prestamos == null || prestamos.isEmpty()) { %>
  <tr><td colspan="10" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay registros para mostrar</strong><span>Registra una solicitud o cambia el filtro.</span></td></tr>
 <% } else { for (Prestamo p : prestamos) { %>
  <tr>
   <td><strong><%=Web.esc(p.getNumeroPrestamo())%></strong></td>
   <td><%=Web.esc(p.getCliente().getNombreCompleto())%><br><small class="text-muted"><%=Web.esc(p.getCliente().getIdentidad())%></small></td>
   <td><%=Web.esc(p.getTipoPrestamo().getNombre())%></td>
   <td><%=Formato.moneda(p.getMonto())%></td>
   <td><%=p.getPlazoMeses()%> meses</td>
   <td><%=p.getCuotaMensual() == null ? "—" : Formato.moneda(p.getCuotaMensual())%></td>
   <td><%=Formato.moneda(p.getSaldoPendiente())%></td>
   <td><%=Formato.fecha(p.getFechaSolicitud())%></td>
   <td><span class="badge bg-secondary"><%=p.getEstado().getDescripcion()%></span></td>
   <td class="text-nowrap">
    <a class="btn btn-sm btn-outline-primary" title="Ver detalle" href="<%=request.getContextPath()%>/prestamos?accion=detalle&id=<%=p.getId()%>"><i class="bi bi-eye"></i></a>
    <% if (p.getEstado() == EstadoPrestamo.SOLICITADO) { %>
    <a class="btn btn-sm btn-outline-secondary" title="Editar" href="<%=request.getContextPath()%>/prestamos?accion=editar&id=<%=p.getId()%>"><i class="bi bi-pencil"></i></a>
    <% } %>
   </td>
  </tr>
 <% } } %>
 </tbody>
 </table></div>
 <% if(totalPaginas>1){ %><nav class="d-flex justify-content-between align-items-center p-3"><small class="text-secondary">Página <%=paginaActual%> de <%=totalPaginas%></small><div class="btn-group btn-group-sm">
 <%if(paginaActual>1){%><a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/prestamos?accion=listar&pagina=<%=paginaActual-1%>&estado=<%=estadoSel==null?"":estadoSel%>&filtro=<%=java.net.URLEncoder.encode(filtro==null?"":filtro,"UTF-8")%>">Anterior</a><%}%>
 <%if(paginaActual<totalPaginas){%><a class="btn btn-outline-secondary" href="<%=request.getContextPath()%>/prestamos?accion=listar&pagina=<%=paginaActual+1%>&estado=<%=estadoSel==null?"":estadoSel%>&filtro=<%=java.net.URLEncoder.encode(filtro==null?"":filtro,"UTF-8")%>">Siguiente</a><%}%></div></nav><%}%>
</div>
<jsp:include page="/includes/footer.jsp"/>
