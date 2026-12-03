package servicio;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import dao.CuotaDAO;
import dao.PagoDAO;
import dao.PrestamoDAO;
import dao.ReporteDAO;
import dao.impl.CuotaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.PrestamoDAOImpl;
import dao.impl.ReporteDAOImpl;
import excepciones.PersistenciaException;
import modelo.Cuota;
import modelo.Pago;
import modelo.Prestamo;
import modelo.ResumenCartera;
import util.Formato;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generación de reportes PDF con OpenPDF. Todos comparten el mismo diseño: encabezado de CrediManager,
 * tabla con títulos en verde, montos alineados a la derecha, fila de totales y una nota explicativa.
 */
public class ReporteService {

    private static final Color VERDE = new Color(6, 95, 70);
    private static final Color VERDE_CLARO = new Color(209, 250, 229);
    private static final Color GRIS_CLARO = new Color(241, 245, 241);
    private static final Font NORMAL = new Font(Font.HELVETICA, 9);
    private static final Font NEGRITA = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font ROJA = new Font(Font.HELVETICA, 9, Font.BOLD, new Color(185, 28, 28));
    private static final ZoneId HONDURAS = ZoneId.of("America/Tegucigalpa");

    private final ReporteDAO reporteDAO;
    private final CuotaDAO cuotaDAO;
    private final PagoDAO pagoDAO;
    private final PrestamoDAO prestamoDAO;

    public ReporteService() {
        this(new ReporteDAOImpl(), new CuotaDAOImpl(), new PagoDAOImpl(), new PrestamoDAOImpl());
    }

    public ReporteService(ReporteDAO r, CuotaDAO c, PagoDAO p) {
        this(r, c, p, new PrestamoDAOImpl());
    }

    public ReporteService(ReporteDAO r, CuotaDAO c, PagoDAO p, PrestamoDAO pr) {
        reporteDAO = r;
        cuotaDAO = c;
        pagoDAO = p;
        prestamoDAO = pr;
    }

    /* ======================= REPORTES ======================= */

    /** Cartera por estado: cantidad de préstamos, monto colocado y saldo pendiente, con total general. */
    public byte[] generarCarteraPdf() throws PersistenciaException {
        List<ResumenCartera> filas = reporteDAO.carteraPorEstado();
        return pdf("Reporte general de cartera por estado", false, doc -> {
            PdfPTable t = tabla(2.4f, 1.2f, 1.8f, 1.8f);
            encabezado(t, "Estado del préstamo", "Cantidad", "Monto colocado", "Saldo pendiente");
            BigDecimal[] total = {BigDecimal.ZERO, BigDecimal.ZERO};
            int cantidad = 0;
            for (ResumenCartera r : filas) {
                celda(t, r.getEstado().getDescripcion(), NORMAL, Element.ALIGN_LEFT);
                celda(t, String.valueOf(r.getCantidad()), NORMAL, Element.ALIGN_RIGHT);
                celda(t, moneda(r.getMontoPrestado()), NORMAL, Element.ALIGN_RIGHT);
                celda(t, moneda(r.getSaldoPendiente()), NEGRITA, Element.ALIGN_RIGHT);
                cantidad += r.getCantidad();
                total[0] = total[0].add(cero(r.getMontoPrestado()));
                total[1] = total[1].add(cero(r.getSaldoPendiente()));
            }
            if (filas.isEmpty()) {
                vacia(t, 4, "No hay préstamos registrados.");
            } else {
                etiquetaTotal(t, "TOTAL GENERAL", 1, VERDE_CLARO);
                PdfPCell c = celda(t, String.valueOf(cantidad), NEGRITA, Element.ALIGN_RIGHT);
                c.setBackgroundColor(VERDE_CLARO);
                montos(t, total, VERDE_CLARO);
            }
            doc.add(t);
            nota(doc, "Monto colocado = capital prestado. Saldo pendiente = valor de las cuotas que aún no se han pagado (sin incluir mora).");
        });
    }

    /** Cuotas vencidas: cliente, días de atraso, cuota, mora al día y total a pagar, con total general. */
    public byte[] generarMoraPdf() throws PersistenciaException {
        List<Cuota> filas = cuotaDAO.listarVencidas();
        return pdf("Reporte de cuotas vencidas y mora", false, doc -> {
            PdfPTable t = tabla(1.3f, 2.3f, 1.2f, 0.8f, 1.2f, 0.9f, 1.3f, 1.2f, 1.4f);
            encabezado(t, "Préstamo", "Cliente", "Teléfono", "Cuota", "Vencimiento", "Atraso", "Monto cuota", "Mora al día", "Total a pagar");
            BigDecimal[] total = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};
            Set<Integer> prestamos = new HashSet<>();
            for (Cuota c : filas) {
                celda(t, nvl(c.getNumeroPrestamo()), NORMAL, Element.ALIGN_LEFT);
                celda(t, nvl(c.getCliente()), NORMAL, Element.ALIGN_LEFT);
                celda(t, nvl(c.getTelefonoCliente()), NORMAL, Element.ALIGN_LEFT);
                celda(t, "#" + c.getNumeroCuota(), NORMAL, Element.ALIGN_CENTER);
                celda(t, fecha(c.getFechaVencimiento()), NORMAL, Element.ALIGN_LEFT);
                celda(t, c.getDiasAtraso() + " días", c.getDiasAtraso() > 30 ? ROJA : NORMAL, Element.ALIGN_RIGHT);
                celda(t, moneda(c.getMontoCuota()), NORMAL, Element.ALIGN_RIGHT);
                celda(t, moneda(c.getMoraAlDia()), ROJA, Element.ALIGN_RIGHT);
                celda(t, moneda(c.getTotalAPagar()), NEGRITA, Element.ALIGN_RIGHT);
                total[0] = total[0].add(cero(c.getMontoCuota()));
                total[1] = total[1].add(cero(c.getMoraAlDia()));
                total[2] = total[2].add(cero(c.getTotalAPagar()));
                prestamos.add(c.getPrestamoId());
            }
            if (filas.isEmpty()) {
                vacia(t, 9, "No hay cuotas vencidas. Toda la cartera está al día.");
            } else {
                etiquetaTotal(t, "TOTAL GENERAL: " + filas.size() + " cuota(s) vencida(s) de " + prestamos.size() + " préstamo(s)", 6, VERDE_CLARO);
                montos(t, total, VERDE_CLARO);
            }
            doc.add(t);
            nota(doc, "Ordenado de mayor a menor atraso. En rojo: la mora y los atrasos de más de 30 días. "
                    + "Mora al día = cuota × % de mora mensual × días de atraso / 30.");
        });
    }

    /**
     * Clientes con préstamo vigente (activo o en mora): monto prestado, lo abonado (cuotas + mora pagada),
     * la mora pendiente al día de hoy y lo que resta por pagar (saldo de cuotas + mora pendiente).
     */
    public byte[] generarClientesConPrestamoPdf() throws PersistenciaException {
        List<Prestamo> vigentes = new ArrayList<>();
        for (Prestamo p : prestamoDAO.listar()) {
            if (p.isActivo() && p.getEstado() != null && p.getEstado().estaVigente()) vigentes.add(p);
        }
        vigentes.sort(Comparator.comparing((Prestamo p) -> p.getCliente().getNombreCompleto(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Prestamo::getNumeroPrestamo));
        // Mora pendiente por préstamo, sumando la mora al día de sus cuotas vencidas
        Map<Integer, BigDecimal> moraPendiente = new HashMap<>();
        for (Cuota c : cuotaDAO.listarVencidas()) {
            moraPendiente.merge(c.getPrestamoId(), cero(c.getMoraAlDia()), BigDecimal::add);
        }
        return pdf("Clientes con préstamo vigente: saldos y mora", false, doc -> {
            PdfPTable t = tabla(2.4f, 1.6f, 1.3f, 1f, 1.4f, 1.4f, 1.3f, 1.5f);
            encabezado(t, "Cliente", "Identidad", "Préstamo", "Estado", "Monto prestado", "Abonado", "Mora pendiente", "Resta por pagar");
            BigDecimal[] total = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};
            int clientes = 0;
            for (int i = 0; i < vigentes.size(); ) {
                int clienteId = vigentes.get(i).getCliente().getId();
                BigDecimal[] sub = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};
                int prestamosCliente = 0;
                clientes++;
                while (i < vigentes.size() && vigentes.get(i).getCliente().getId() == clienteId) {
                    Prestamo p = vigentes.get(i++);
                    BigDecimal mora = moraPendiente.getOrDefault(p.getId(), BigDecimal.ZERO);
                    BigDecimal abonado = cero(p.getTotalPagado()).add(cero(p.getMoraPagada()));
                    BigDecimal resta = cero(p.getSaldoPendiente()).add(mora);
                    BigDecimal[] fila = {cero(p.getMonto()), abonado, mora, resta};
                    celda(t, prestamosCliente == 0 ? p.getCliente().getNombreCompleto() : "", NORMAL, Element.ALIGN_LEFT);
                    celda(t, prestamosCliente == 0 ? nvl(p.getCliente().getIdentidad()) : "", NORMAL, Element.ALIGN_LEFT);
                    celda(t, nvl(p.getNumeroPrestamo()), NORMAL, Element.ALIGN_LEFT);
                    celda(t, p.getEstado().getDescripcion(), NORMAL, Element.ALIGN_LEFT);
                    celda(t, moneda(fila[0]), NORMAL, Element.ALIGN_RIGHT);
                    celda(t, moneda(fila[1]), NORMAL, Element.ALIGN_RIGHT);
                    celda(t, mora.signum() > 0 ? moneda(mora) : "-", mora.signum() > 0 ? ROJA : NORMAL, Element.ALIGN_RIGHT);
                    celda(t, moneda(fila[3]), NEGRITA, Element.ALIGN_RIGHT);
                    for (int k = 0; k < 4; k++) {
                        sub[k] = sub[k].add(fila[k]);
                        total[k] = total[k].add(fila[k]);
                    }
                    prestamosCliente++;
                }
                if (prestamosCliente > 1) {
                    etiquetaTotal(t, "Subtotal del cliente (" + prestamosCliente + " préstamos)", 4, GRIS_CLARO);
                    montos(t, sub, GRIS_CLARO);
                }
            }
            if (vigentes.isEmpty()) {
                vacia(t, 8, "No hay clientes con préstamos vigentes.");
            } else {
                etiquetaTotal(t, "TOTAL GENERAL: " + clientes + " cliente(s), " + vigentes.size() + " préstamo(s)", 4, VERDE_CLARO);
                montos(t, total, VERDE_CLARO);
            }
            doc.add(t);
            nota(doc, "Abonado = cuotas pagadas + mora pagada. Mora pendiente = mora al día de hoy de las cuotas vencidas. "
                    + "Resta por pagar = saldo de las cuotas pendientes + mora pendiente.");
        });
    }

    /** Recibo de un pago, en hoja vertical para imprimir o entregar al cliente. */
    public byte[] generarReciboPdf(int pagoId) throws PersistenciaException {
        Pago p = pagoDAO.buscarPorId(pagoId).orElseThrow(() -> new IllegalArgumentException("No se encontró el pago solicitado."));
        return pdf("Recibo de pago " + nvl(p.getNumeroRecibo()), true, doc -> {
            PdfPTable datos = tabla(1.3f, 2.2f);
            seccion(datos, "Datos del cliente");
            par(datos, "Cliente", nvl(p.getCliente()));
            par(datos, "Identidad", nvl(p.getIdentidadCliente()));
            seccion(datos, "Datos del pago");
            par(datos, "Número de recibo", nvl(p.getNumeroRecibo()));
            par(datos, "Fecha y hora", p.getFecha() == null ? "-" : p.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a")));
            par(datos, "Préstamo", nvl(p.getNumeroPrestamo()));
            par(datos, "Cuota pagada", "#" + p.getNumeroCuota()
                    + (p.getFechaVencimiento() == null ? "" : "  (vencía el " + fecha(p.getFechaVencimiento()) + ")"));
            par(datos, "Método de pago", p.getMetodo() == null ? "-" : p.getMetodo().getDescripcion());
            if (p.getReferencia() != null && !p.getReferencia().isBlank()) par(datos, "Referencia", p.getReferencia());
            par(datos, "Atendido por", nvl(p.getCajero()));
            doc.add(datos);

            PdfPTable detalle = tabla(2.2f, 1.3f);
            detalle.setSpacingBefore(14);
            encabezado(detalle, "Concepto", "Monto");
            celda(detalle, "Monto de la cuota", NORMAL, Element.ALIGN_LEFT);
            celda(detalle, moneda(p.getMontoCuota()), NORMAL, Element.ALIGN_RIGHT);
            boolean conMora = p.getMora() != null && p.getMora().signum() > 0;
            celda(detalle, "Mora" + (p.getDiasAtraso() > 0 ? " (" + p.getDiasAtraso() + " días de atraso)" : ""), NORMAL, Element.ALIGN_LEFT);
            celda(detalle, conMora ? moneda(p.getMora()) : "-", conMora ? ROJA : NORMAL, Element.ALIGN_RIGHT);
            Font grande = new Font(Font.HELVETICA, 12, Font.BOLD);
            PdfPCell e = celda(detalle, "TOTAL PAGADO", grande, Element.ALIGN_LEFT);
            PdfPCell v = celda(detalle, moneda(p.getTotal()), grande, Element.ALIGN_RIGHT);
            for (PdfPCell c : new PdfPCell[]{e, v}) {
                c.setPadding(8);
                c.setBackgroundColor(VERDE_CLARO);
            }
            doc.add(detalle);
            nota(doc, "Este recibo es el comprobante del pago aplicado a la cuota indicada. Consérvelo para cualquier aclaración.");
        });
    }

    /* ======================= DISEÑO COMÚN ======================= */

    private interface Contenido {
        void agregar(Document d) throws Exception;
    }

    /** Documento con el encabezado de CrediManager. vertical = A4 vertical (recibo); si no, A4 horizontal. */
    private byte[] pdf(String titulo, boolean vertical, Contenido contenido) throws PersistenciaException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document d = new Document(vertical ? PageSize.A4 : PageSize.A4.rotate(), 32, 32, 36, 36);
            PdfWriter.getInstance(d, out);
            d.open();
            Paragraph h = new Paragraph("CrediManager", new Font(Font.HELVETICA, 18, Font.BOLD));
            h.setAlignment(Element.ALIGN_CENTER);
            d.add(h);
            Paragraph subt = new Paragraph(titulo, new Font(Font.HELVETICA, 13, Font.BOLD));
            subt.setAlignment(Element.ALIGN_CENTER);
            subt.setSpacingAfter(16);
            d.add(subt);
            String generado = LocalDateTime.now(HONDURAS).format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a"));
            d.add(new Paragraph("Generado: " + generado, new Font(Font.HELVETICA, 9, Font.ITALIC)));
            d.add(Chunk.NEWLINE);
            contenido.agregar(d);
            d.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo generar el PDF: " + e.getMessage(), e);
        }
    }

    private static PdfPTable tabla(float... anchos) {
        PdfPTable t = new PdfPTable(anchos);
        t.setWidthPercentage(100);
        t.setHeaderRows(0);
        return t;
    }

    /** Fila de títulos en verde; se repite si la tabla continúa en otra página. */
    private static void encabezado(PdfPTable t, String... titulos) {
        Font f = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
        for (String s : titulos) {
            PdfPCell c = new PdfPCell(new Phrase(s, f));
            c.setBackgroundColor(VERDE);
            c.setPadding(6);
            t.addCell(c);
        }
        t.setHeaderRows(1);
    }

    private static PdfPCell celda(PdfPTable t, String texto, Font f, int alineacion) {
        PdfPCell c = new PdfPCell(new Phrase(texto, f));
        c.setHorizontalAlignment(alineacion);
        c.setPadding(5);
        t.addCell(c);
        return c;
    }

    /** Celda de texto de una fila de totales, que ocupa varias columnas. */
    private static void etiquetaTotal(PdfPTable t, String etiqueta, int columnas, Color fondo) {
        PdfPCell e = new PdfPCell(new Phrase(etiqueta, NEGRITA));
        e.setColspan(columnas);
        e.setPadding(5);
        e.setBackgroundColor(fondo);
        t.addCell(e);
    }

    private static void montos(PdfPTable t, BigDecimal[] valores, Color fondo) {
        for (BigDecimal m : valores) {
            PdfPCell c = new PdfPCell(new Phrase(moneda(m), NEGRITA));
            c.setHorizontalAlignment(Element.ALIGN_RIGHT);
            c.setPadding(5);
            c.setBackgroundColor(fondo);
            t.addCell(c);
        }
    }

    private static void vacia(PdfPTable t, int columnas, String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, NORMAL));
        c.setColspan(columnas);
        c.setPadding(8);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        t.addCell(c);
    }

    private static void nota(Document doc, String texto) throws DocumentException {
        Paragraph n = new Paragraph(texto, new Font(Font.HELVETICA, 8, Font.ITALIC));
        n.setSpacingBefore(8);
        doc.add(n);
    }

    /** Fila de título de sección (recibo). */
    private static void seccion(PdfPTable t, String titulo) {
        PdfPCell c = new PdfPCell(new Phrase(titulo, new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE)));
        c.setColspan(2);
        c.setPadding(6);
        c.setBackgroundColor(VERDE);
        t.addCell(c);
    }

    /** Fila etiqueta / valor (recibo). */
    private static void par(PdfPTable t, String etiqueta, String valor) {
        PdfPCell e = new PdfPCell(new Phrase(etiqueta, NEGRITA));
        e.setPadding(5);
        e.setBackgroundColor(new Color(246, 247, 245));
        t.addCell(e);
        celda(t, valor, NORMAL, Element.ALIGN_LEFT);
    }

    private static String moneda(BigDecimal n) {
        return Formato.moneda(n == null ? BigDecimal.ZERO : n);
    }

    private static String fecha(java.time.LocalDate f) {
        return f == null ? "-" : Formato.fecha(f);
    }

    private static BigDecimal cero(BigDecimal n) {
        return n == null ? BigDecimal.ZERO : n;
    }

    private static String nvl(String s) {
        return s == null ? "-" : s;
    }
}
