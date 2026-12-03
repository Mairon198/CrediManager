package dao.impl;

import dao.CuotaDAO;
import excepciones.PersistenciaException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import modelo.Cuota;
import modelo.enums.EstadoCuota;

public class CuotaDAOImpl extends CrediDAOBase implements CuotaDAO {

    private static final String COLUMNAS = "cuota_id, prestamo_id, numero_cuota, fecha_vencimiento, capital, interes, "
            + "monto_cuota, saldo_restante, estado, fecha_pago";

    private Cuota mapear(ResultSet rs) throws SQLException {
        Cuota c = new Cuota();
        c.setId(rs.getInt("cuota_id"));
        c.setPrestamoId(rs.getInt("prestamo_id"));
        c.setNumeroCuota(rs.getInt("numero_cuota"));
        c.setFechaVencimiento(fecha(rs, "fecha_vencimiento"));
        c.setCapital(rs.getBigDecimal("capital"));
        c.setInteres(rs.getBigDecimal("interes"));
        c.setMontoCuota(rs.getBigDecimal("monto_cuota"));
        c.setSaldoRestante(rs.getBigDecimal("saldo_restante"));
        c.setEstado(EstadoCuota.valueOf(rs.getString("estado")));
        c.setFechaPago(fecha(rs, "fecha_pago"));
        return c;
    }

    /** Fila de vw_CuotasVencidas: la cuota con datos del cliente, días de atraso y mora. */
    private Cuota mapearVencida(ResultSet rs) throws SQLException {
        Cuota c = new Cuota();
        c.setId(rs.getInt("cuota_id"));
        c.setPrestamoId(rs.getInt("prestamo_id"));
        c.setNumeroPrestamo(rs.getString("numero_prestamo"));
        c.setIdentidadCliente(rs.getString("identificacion"));
        c.setCliente(rs.getString("cliente"));
        c.setTelefonoCliente(rs.getString("telefono"));
        c.setNumeroCuota(rs.getInt("numero_cuota"));
        c.setFechaVencimiento(fecha(rs, "fecha_vencimiento"));
        c.setDiasAtraso(rs.getInt("dias_atraso"));
        c.setMontoCuota(rs.getBigDecimal("monto_cuota"));
        c.setMoraAlDia(rs.getBigDecimal("mora_al_dia"));
        c.setTotalAPagar(rs.getBigDecimal("total_a_pagar"));
        c.setEstado(EstadoCuota.VENCIDA);
        return c;
    }

    @Override
    public List<Cuota> listarPorPrestamo(int prestamoId) throws PersistenciaException {
        return consultarLista("SELECT " + COLUMNAS + " FROM dbo.Cuotas WHERE prestamo_id = ? ORDER BY numero_cuota",
                this::mapear, prestamoId);
    }

    @Override
    public Optional<Cuota> buscarPorId(int cuotaId) throws PersistenciaException {
        return consultarUno("SELECT " + COLUMNAS + " FROM dbo.Cuotas WHERE cuota_id = ?", this::mapear, cuotaId);
    }

    @Override
    public Optional<Cuota> siguientePendiente(int prestamoId) throws PersistenciaException {
        return consultarUno("SELECT TOP (1) " + COLUMNAS + " FROM dbo.Cuotas WHERE prestamo_id = ? AND estado <> 'PAGADA' "
                + "ORDER BY numero_cuota", this::mapear, prestamoId);
    }

    @Override
    public List<Cuota> listarVencidas() throws PersistenciaException {
        return consultarLista("SELECT * FROM dbo.vw_CuotasVencidas ORDER BY dias_atraso DESC, numero_prestamo",
                this::mapearVencida);
    }

    @Override
    public boolean simularAtraso(int cuotaId, java.time.LocalDate nuevoVencimiento) throws PersistenciaException {
        return ejecutarEnTransaccion(cn -> {
            int n = ejecutarUpdate(cn, "UPDATE dbo.Cuotas SET fecha_vencimiento = ?, estado = 'VENCIDA' "
                    + "WHERE cuota_id = ? AND estado <> 'PAGADA'", nuevoVencimiento, cuotaId);
            if (n == 0) return false;
            ejecutarUpdate(cn, "UPDATE dbo.Prestamos SET estado = 'EN_MORA' WHERE estado = 'ACTIVO' "
                    + "AND prestamo_id = (SELECT prestamo_id FROM dbo.Cuotas WHERE cuota_id = ?)", cuotaId);
            return true;
        });
    }

    @Override
    public boolean quitarAtraso(int cuotaId, java.time.LocalDate hoy) throws PersistenciaException {
        return ejecutarEnTransaccion(cn -> {
            int n = ejecutarUpdate(cn, "UPDATE c SET "
                    + "c.fecha_vencimiento = DATEADD(MONTH, c.numero_cuota, p.fecha_desembolso), "
                    + "c.estado = CASE WHEN DATEADD(MONTH, c.numero_cuota, p.fecha_desembolso) < ? THEN 'VENCIDA' ELSE 'PENDIENTE' END "
                    + "FROM dbo.Cuotas c INNER JOIN dbo.Prestamos p ON p.prestamo_id = c.prestamo_id "
                    + "WHERE c.cuota_id = ? AND c.estado <> 'PAGADA' AND p.fecha_desembolso IS NOT NULL", hoy, cuotaId);
            if (n == 0) return false;
            ejecutarUpdate(cn, "UPDATE p SET p.estado = 'ACTIVO' FROM dbo.Prestamos p "
                    + "WHERE p.estado = 'EN_MORA' AND p.prestamo_id = (SELECT prestamo_id FROM dbo.Cuotas WHERE cuota_id = ?) "
                    + "AND NOT EXISTS (SELECT 1 FROM dbo.Cuotas x WHERE x.prestamo_id = p.prestamo_id AND x.estado = 'VENCIDA')", cuotaId);
            return true;
        });
    }
}
