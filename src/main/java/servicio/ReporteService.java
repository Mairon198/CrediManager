package servicio;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import dao.CuotaDAO;
import dao.PagoDAO;
import dao.ReporteDAO;
import dao.impl.CuotaDAOImpl;
import dao.impl.PagoDAOImpl;
import dao.impl.ReporteDAOImpl;
import excepciones.PersistenciaException;
import modelo.Cuota;
import modelo.Pago;
import modelo.ResumenCartera;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Generación de reportes PDF con OpenPDF. */
public class ReporteService {
    private final ReporteDAO reporteDAO; private final CuotaDAO cuotaDAO; private final PagoDAO pagoDAO;
    public ReporteService(){this(new ReporteDAOImpl(),new CuotaDAOImpl(),new PagoDAOImpl());}
    public ReporteService(ReporteDAO r,CuotaDAO c,PagoDAO p){reporteDAO=r;cuotaDAO=c;pagoDAO=p;}
    public byte[] generarCarteraPdf() throws PersistenciaException {
        List<ResumenCartera> filas=reporteDAO.carteraPorEstado();
        return pdf("Reporte de cartera",doc->{
            PdfPTable t=new PdfPTable(new float[]{2,1,2,2});t.setWidthPercentage(100);
            encabezado(t,"Estado","Cantidad","Monto colocado","Saldo pendiente");
            for(ResumenCartera r:filas){t.addCell(r.getEstado().getDescripcion());t.addCell(String.valueOf(r.getCantidad()));t.addCell(moneda(r.getMontoPrestado()));t.addCell(moneda(r.getSaldoPendiente()));}
            doc.add(t);
        });
    }
    public byte[] generarMoraPdf() throws PersistenciaException {
        List<Cuota> filas=cuotaDAO.listarVencidas();
        return pdf("Reporte de cuotas vencidas y mora",doc->{
            PdfPTable t=new PdfPTable(new float[]{1.4f,2,1.4f,1,1.2f,1.2f});t.setWidthPercentage(100);
            encabezado(t,"Préstamo","Cliente","Vencimiento","Días","Cuota","Mora actual");
            for(Cuota c:filas){t.addCell(nvl(c.getNumeroPrestamo()));t.addCell(nvl(c.getCliente()));t.addCell(c.getFechaVencimiento()==null?"-":c.getFechaVencimiento().toString());t.addCell(String.valueOf(c.getDiasAtraso()));t.addCell(moneda(c.getMontoCuota()));t.addCell(moneda(c.getMoraAlDia()));}
            if(filas.isEmpty()){PdfPCell celda=new PdfPCell(new Phrase("No hay cuotas vencidas."));celda.setColspan(6);t.addCell(celda);}doc.add(t);
        });
    }
    public byte[] generarReciboPdf(int pagoId) throws PersistenciaException {
        Pago p=pagoDAO.buscarPorId(pagoId).orElseThrow(()->new IllegalArgumentException("No se encontró el pago solicitado."));
        return pdf("Recibo de pago",doc->{
            doc.add(new Paragraph("Número de recibo: "+nvl(p.getNumeroRecibo())));
            doc.add(new Paragraph("Fecha: "+(p.getFecha()==null?"-":p.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))));
            doc.add(new Paragraph("Cliente: "+nvl(p.getCliente())));
            doc.add(new Paragraph("Identidad: "+nvl(p.getIdentidadCliente())));
            doc.add(new Paragraph("Préstamo: "+nvl(p.getNumeroPrestamo())));
            doc.add(new Paragraph("Cuota: "+p.getNumeroCuota()));doc.add(new Paragraph("Método: "+p.getMetodo()));
            doc.add(new Paragraph("Monto de cuota: "+moneda(p.getMontoCuota())));
            doc.add(new Paragraph("Mora: "+moneda(p.getMora())));
            Paragraph total=new Paragraph("TOTAL PAGADO: "+moneda(p.getTotal()),new Font(Font.HELVETICA,14,Font.BOLD));total.setSpacingBefore(12);doc.add(total);
            if(p.getReferencia()!=null&&!p.getReferencia().isBlank())doc.add(new Paragraph("Referencia: "+p.getReferencia()));
            doc.add(new Paragraph("Cajero: "+nvl(p.getCajero())));
        });
    }
    private interface Contenido {void agregar(Document d)throws Exception;}
    private byte[] pdf(String titulo,Contenido contenido)throws PersistenciaException{
        try(ByteArrayOutputStream out=new ByteArrayOutputStream()){
            Document d=new Document(PageSize.A4.rotate(),32,32,36,36);PdfWriter.getInstance(d,out);d.open();
            Paragraph h=new Paragraph("CrediManager",new Font(Font.HELVETICA,18,Font.BOLD));h.setAlignment(Element.ALIGN_CENTER);d.add(h);
            Paragraph subt=new Paragraph(titulo,new Font(Font.HELVETICA,13,Font.BOLD));subt.setAlignment(Element.ALIGN_CENTER);subt.setSpacingAfter(16);d.add(subt);
            d.add(new Paragraph("Generado: "+LocalDate.now(),new Font(Font.HELVETICA,9,Font.ITALIC)));d.add(Chunk.NEWLINE);
            contenido.agregar(d);d.close();return out.toByteArray();
        }catch(Exception e){throw new PersistenciaException("No se pudo generar el PDF: "+e.getMessage(),e);}
    }
    private static void encabezado(PdfPTable t,String... titulos){Font f=new Font(Font.HELVETICA,9,Font.BOLD,java.awt.Color.WHITE);for(String s:titulos){PdfPCell c=new PdfPCell(new Phrase(s,f));c.setBackgroundColor(new java.awt.Color(35,75,125));c.setPadding(6);t.addCell(c);}}
    private static String moneda(BigDecimal n){return "L "+(n==null?BigDecimal.ZERO:n).setScale(2,java.math.RoundingMode.HALF_UP).toPlainString();}
    private static String nvl(String s){return s==null?"-":s;}
}
