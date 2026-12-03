<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*,modelo.*,modelo.enums.TipoGarantia,util.Web,util.Formato"%>
<%
    request.setAttribute("tituloPagina", "Garantías y fiadores");
    List<Prestamo> prestamos = (List<Prestamo>) request.getAttribute("prestamos");
    Prestamo prestamo = (Prestamo) request.getAttribute("prestamo");
    List<Garantia> garantias = (List<Garantia>) request.getAttribute("garantias");
    List<Fiador> fiadores = (List<Fiador>) request.getAttribute("fiadores");
    TipoGarantia[] tipos = (TipoGarantia[]) request.getAttribute("tiposGarantia");
    Garantia g = (Garantia) request.getAttribute("garantia");
    Fiador f = (Fiador) request.getAttribute("fiador");
    String ok = (String) session.getAttribute("mensajeGarantias");
    String err = (String) session.getAttribute("errorGarantias");
    if (ok != null) session.removeAttribute("mensajeGarantias");
    if (err != null) session.removeAttribute("errorGarantias");
    String ctx = request.getContextPath();
%>
<jsp:include page="/includes/header.jsp"/>
<jsp:include page="/includes/menu.jsp"/>

<div class="page-heading">
    <div>
        <p class="eyebrow">RESPALDO CREDITICIO</p>
        <h1>Garantías y fiadores</h1>
        <p class="subtitle">Registra bienes en garantía y avales solidarios vinculados a cada préstamo.</p>
    </div>
    <% if (prestamo != null) { %>
        <a class="btn btn-outline-primary btn-sm px-3" href="<%=ctx%>/prestamos?accion=detalle&id=<%=prestamo.getId()%>">
            <i class="bi bi-eye me-1"></i> Volver al préstamo <%=Web.esc(prestamo.getNumeroPrestamo())%>
        </a>
    <% } %>
</div>

<% if (ok != null) { %>
    <div class="alert alert-success d-flex align-items-center gap-2">
        <i class="bi bi-check-circle-fill"></i><span><%=Web.esc(ok)%></span>
    </div>
<% } %>
<% if (err != null) { %>
    <div class="alert alert-danger d-flex align-items-center gap-2">
        <i class="bi bi-exclamation-octagon-fill"></i><span><%=Web.esc(err)%></span>
    </div>
<% } %>

<div class="panel p-3 mb-4">
    <form method="get" action="<%=ctx%>/garantias" class="row g-2 align-items-end">
        <input type="hidden" name="accion" value="listar">
        <div class="col-md-9">
            <label class="form-label">Seleccionar solicitud o préstamo</label>
            <select class="form-select" name="prestamoId" required>
                <option value="">Seleccione un préstamo...</option>
                <% if (prestamos != null) for (Prestamo p : prestamos) { %>
                    <option value="<%=p.getId()%>" <%=prestamo != null && prestamo.getId() == p.getId() ? "selected" : ""%>>
                        <%=Web.esc(p.getNumeroPrestamo())%> — <%=Web.esc(p.getCliente().getNombreCompleto())%> — <%=Web.esc(p.getEstado().getDescripcion())%>
                    </option>
                <% } %>
            </select>
        </div>
        <div class="col-md-3">
            <button class="btn btn-primary w-100" type="submit">
                <i class="bi bi-search me-1"></i> Cargar respaldos
            </button>
        </div>
    </form>
</div>

<% if (prestamo != null) { %>
<div class="info-callout mb-4 d-flex justify-content-between align-items-center flex-wrap gap-2">
    <div>
        <i class="bi bi-shield-lock-fill me-1"></i>
        <strong><%=Web.esc(prestamo.getNumeroPrestamo())%></strong> · Titular: <%=Web.esc(prestamo.getCliente().getNombreCompleto())%> · Monto: <%=Formato.moneda(prestamo.getMonto())%>
    </div>
    <span class="status-pill status-<%=prestamo.getEstado().name().toLowerCase()%>"><%=prestamo.getEstado().getDescripcion()%></span>
</div>

<div class="row g-4">
    <div class="col-xl-6">
        <div class="panel h-100">
            <div class="panel-heading mb-3">
                <div>
                    <h2><%=g == null ? "Registrar garantía real" : "Editar garantía"%></h2>
                    <p>Hipotecaria, prendaria, documentaria u otra</p>
                </div>
                <span class="heading-icon"><i class="bi bi-house-lock"></i></span>
            </div>

            <form method="post" action="<%=ctx%>/garantias" class="row g-3" novalidate>
                <input type="hidden" name="accion" value="guardarGarantia">
                <input type="hidden" name="prestamoId" value="<%=prestamo.getId()%>">
                <input type="hidden" name="garantiaId" value="<%=g == null ? 0 : g.getId()%>">

                <div class="col-md-6">
                    <label class="form-label">Tipo de garantía *</label>
                    <select class="form-select" name="tipo" required>
                        <option value="">Seleccione</option>
                        <% if (tipos != null) for (TipoGarantia t : tipos) { %>
                            <option value="<%=t.name()%>" <%=g != null && g.getTipo() == t ? "selected" : ""%>><%=Web.esc(t.getDescripcion())%></option>
                        <% } %>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Valor estimado (L) *</label>
                    <input class="form-control" type="number" name="valorEstimado" min="0.01" step="0.01" required
                           value="<%=g == null ? "" : g.getValorEstimado()%>">
                </div>
                <div class="col-12">
                    <label class="form-label">Descripción detallada del bien *</label>
                    <textarea class="form-control" name="descripcion" rows="2" maxlength="300" required
                              placeholder="Matrícula, placa, serie o ubicación física..."><%=g == null ? "" : Web.esc(g.getDescripcion())%></textarea>
                </div>
                <div class="col-12 d-flex gap-2">
                    <button class="btn btn-primary" type="submit">
                        <i class="bi bi-save me-1"></i> <%=g == null ? "Guardar garantía" : "Actualizar garantía"%>
                    </button>
                    <% if (g != null) { %>
                        <a class="btn btn-outline-secondary" href="<%=ctx%>/garantias?prestamoId=<%=prestamo.getId()%>">Cancelar</a>
                    <% } %>
                </div>
            </form>

            <hr class="my-4">
            <h6 class="fw-bold mb-3">Garantías asociadas (<%=garantias == null ? 0 : garantias.size()%>)</h6>
            <div class="table-responsive">
                <table class="table table-sm align-middle mb-0">
                    <thead>
                        <tr><th>Tipo</th><th>Descripción</th><th class="text-end">Valor</th><th class="text-end">Acciones</th></tr>
                    </thead>
                    <tbody>
                    <% if (garantias == null || garantias.isEmpty()) { %>
                        <tr><td colspan="4" class="text-secondary text-center py-3">Sin garantías registradas.</td></tr>
                    <% } else for (Garantia x : garantias) { %>
                        <tr>
                            <td><span class="fw-semibold text-dark"><%=Web.esc(x.getTipo().getDescripcion())%></span></td>
                            <td><%=Web.esc(x.getDescripcion())%></td>
                            <td class="text-end fw-semibold"><%=Formato.moneda(x.getValorEstimado())%></td>
                            <td class="text-end text-nowrap">
                                <a class="btn btn-sm btn-outline-primary btn-icon" href="<%=ctx%>/garantias?accion=editarGarantia&id=<%=x.getId()%>"><i class="bi bi-pencil"></i></a>
                                <form class="d-inline" method="post" action="<%=ctx%>/garantias" onsubmit="return confirm('¿Desactivar esta garantía?')">
                                    <input type="hidden" name="accion" value="desactivarGarantia">
                                    <input type="hidden" name="prestamoId" value="<%=prestamo.getId()%>">
                                    <input type="hidden" name="id" value="<%=x.getId()%>">
                                    <button class="btn btn-sm btn-outline-danger btn-icon" type="submit"><i class="bi bi-trash"></i></button>
                                </form>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col-xl-6">
        <div class="panel h-100">
            <div class="panel-heading mb-3">
                <div>
                    <h2><%=f == null ? "Registrar fiador solidario" : "Editar fiador"%></h2>
                    <p>Datos personales y solvencia mensual del aval</p>
                </div>
                <span class="heading-icon"><i class="bi bi-person-check"></i></span>
            </div>

            <form method="post" action="<%=ctx%>/garantias" id="formFiador" class="row g-2" novalidate>
                <input type="hidden" name="accion" value="guardarFiador">
                <input type="hidden" name="prestamoId" value="<%=prestamo.getId()%>">
                <input type="hidden" name="fiadorId" value="<%=f == null ? 0 : f.getId()%>">

                <div class="col-md-6">
                    <label class="form-label">Identidad / DNI *</label>
                    <input class="form-control" name="identificacion" placeholder="0801-1990-12345"
                           pattern="[0-9]{4}-[0-9]{4}-[0-9]{5}" required value="<%=f == null ? "" : Web.esc(f.getIdentidad())%>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Teléfono</label>
                    <input class="form-control" name="telefono" placeholder="9999-9999"
                           pattern="[0-9]{4}-?[0-9]{4}" value="<%=f == null ? "" : Web.esc(f.getTelefono())%>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Nombres *</label>
                    <input class="form-control" name="nombre" maxlength="60" required value="<%=f == null ? "" : Web.esc(f.getNombre())%>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Apellidos *</label>
                    <input class="form-control" name="apellido" maxlength="60" required value="<%=f == null ? "" : Web.esc(f.getApellido())%>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Parentesco / Relación</label>
                    <input class="form-control" name="parentesco" maxlength="40" value="<%=f == null ? "" : Web.esc(f.getParentesco())%>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Ingreso mensual (L)</label>
                    <input class="form-control" type="number" name="ingresoMensual" min="0" step="0.01"
                           value="<%=f == null ? "0.00" : f.getIngresoMensual()%>">
                </div>
                <div class="col-12">
                    <label class="form-label">Dirección</label>
                    <input class="form-control" name="direccion" maxlength="200" value="<%=f == null ? "" : Web.esc(f.getDireccion())%>">
                </div>
                <div class="col-12 d-flex gap-2 mt-3">
                    <button class="btn btn-primary" type="submit">
                        <i class="bi bi-person-plus me-1"></i> <%=f == null ? "Guardar fiador" : "Actualizar fiador"%>
                    </button>
                    <% if (f != null) { %>
                        <a class="btn btn-outline-secondary" href="<%=ctx%>/garantias?prestamoId=<%=prestamo.getId()%>">Cancelar</a>
                    <% } %>
                </div>
            </form>

            <hr class="my-4">
            <h6 class="fw-bold mb-3">Fiadores asociados (<%=fiadores == null ? 0 : fiadores.size()%>)</h6>
            <div class="table-responsive">
                <table class="table table-sm align-middle mb-0">
                    <thead>
                        <tr><th>Identidad</th><th>Nombre completo</th><th class="text-end">Ingreso</th><th class="text-end">Acciones</th></tr>
                    </thead>
                    <tbody>
                    <% if (fiadores == null || fiadores.isEmpty()) { %>
                        <tr><td colspan="4" class="text-secondary text-center py-3">Sin fiadores registrados.</td></tr>
                    <% } else for (Fiador x : fiadores) { %>
                        <tr>
                            <td><span class="code-chip"><%=Web.esc(x.getIdentidad())%></span></td>
                            <td class="fw-semibold text-dark"><%=Web.esc(x.getNombreCompleto())%></td>
                            <td class="text-end"><%=Formato.moneda(x.getIngresoMensual())%></td>
                            <td class="text-end text-nowrap">
                                <a class="btn btn-sm btn-outline-primary btn-icon" href="<%=ctx%>/garantias?accion=editarFiador&id=<%=x.getId()%>"><i class="bi bi-pencil"></i></a>
                                <form class="d-inline" method="post" action="<%=ctx%>/garantias" onsubmit="return confirm('¿Desactivar este fiador?')">
                                    <input type="hidden" name="accion" value="desactivarFiador">
                                    <input type="hidden" name="prestamoId" value="<%=prestamo.getId()%>">
                                    <input type="hidden" name="id" value="<%=x.getId()%>">
                                    <button class="btn btn-sm btn-outline-danger btn-icon" type="submit"><i class="bi bi-trash"></i></button>
                                </form>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
<% } %>
<jsp:include page="/includes/footer.jsp"/>
