<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,modelo.TipoPrestamo,util.Formato,util.Web"%>
<%
    request.setAttribute("tituloPagina", "Tipos de préstamo");
    List<TipoPrestamo> tipos = (List<TipoPrestamo>) request.getAttribute("tipos");
    String mensaje = (String) session.getAttribute("mensajeTipos");
    if (mensaje != null) session.removeAttribute("mensajeTipos");
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>
<div class="page-heading">
 <div><p class="eyebrow">GESTIÓN DE CARTERA</p><h1>Tipos de préstamo</h1><p class="subtitle">Administra la información de los tipos de préstamo de CrediManager.</p></div>
</div>
<% if (mensaje != null) { %><div class="alert alert-success"><%=Web.esc(mensaje)%></div><% } %>

<div class="view-toolbar">
 <div class="view-description">Catálogo de productos crediticios disponibles.</div>
 <a class="btn btn-primary btn-sm px-3" href="<%=request.getContextPath()%>/tipos?accion=nuevo"><i class="bi bi-plus-lg me-1"></i>Nuevo tipo</a>
</div>
<div class="panel view-panel">
 <div class="table-responsive">
 <table class="table table-hover align-middle mb-0">
 <thead><tr><th>Nombre</th><th>Tasa anual</th><th>Monto mínimo</th><th>Monto máximo</th><th>Plazo (meses)</th><th>Mora</th><th>Estado</th><th>Acciones</th></tr></thead>
 <tbody>
 <% if (tipos == null || tipos.isEmpty()) { %>
  <tr><td colspan="8" class="empty-state"><i class="bi bi-inbox"></i><strong>No hay registros para mostrar</strong><span>Registra el primer tipo de préstamo.</span></td></tr>
 <% } else { for (TipoPrestamo t : tipos) { %>
  <tr>
   <td><strong><%=Web.esc(t.getNombre())%></strong><% if (t.isRequiereGarantia()) { %> <span class="badge bg-info text-dark">Requiere garantía</span><% } %></td>
   <td><%=Formato.porcentaje(t.getTasaInteresAnual())%></td>
   <td><%=Formato.moneda(t.getMontoMinimo())%></td>
   <td><%=Formato.moneda(t.getMontoMaximo())%></td>
   <td><%=t.getPlazoMinimoMeses()%> – <%=t.getPlazoMaximoMeses()%></td>
   <td><%=Formato.porcentaje(t.getPorcentajeMora())%></td>
   <td><span class="badge <%=t.isActivo() ? "bg-success" : "bg-secondary"%>"><%=t.isActivo() ? "Activo" : "Inactivo"%></span></td>
   <td class="text-nowrap">
    <a class="btn btn-sm btn-outline-primary" title="Editar" href="<%=request.getContextPath()%>/tipos?accion=editar&id=<%=t.getId()%>"><i class="bi bi-pencil"></i></a>
    <% if (t.isActivo()) { %>
    <form class="d-inline" method="post" action="<%=request.getContextPath()%>/tipos" onsubmit="return confirm('¿Desactivar este tipo de préstamo?');">
     <input type="hidden" name="accion" value="desactivar"><input type="hidden" name="id" value="<%=t.getId()%>">
     <button class="btn btn-sm btn-outline-danger" title="Desactivar" type="submit"><i class="bi bi-x-circle"></i></button>
    </form>
    <% } %>
   </td>
  </tr>
 <% } } %>
 </tbody>
 </table></div>
</div>
<jsp:include page="/includes/footer.jsp"/>
