package dk.rentaldress.dal;

import dk.rentaldress.be.Dress;
import dk.rentaldress.be.DressStatus;
import dk.rentaldress.be.DressType;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link IDressDAO}.
 */
public class DressDAO implements IDressDAO {

    @Override
    public List<Dress> searchAvailableDresses(String designType, Integer size, String color)
            throws SQLException {

        List<Dress> dresses = new ArrayList<>();

        String sql = "{call usp_SearchAvailableDresses(?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            // Each filter is optional. Pass a typed SQL NULL when not used so the
            // procedure's COALESCE(...) treats it as "no filter".
            if (designType == null || designType.isBlank()) {
                stmt.setNull(1, Types.NVARCHAR);
            } else {
                stmt.setString(1, designType);
            }

            if (size == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, size);
            }

            if (color == null || color.isBlank()) {
                stmt.setNull(3, Types.NVARCHAR);
            } else {
                stmt.setString(3, color);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    dresses.add(mapRow(rs));
                }
            }
        }
        return dresses;
    }

    @Override
    public List<Dress> getAllDresses() throws SQLException {
        List<Dress> dresses = new ArrayList<>();

        String sql = "{call usp_GetAllDresses}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                dresses.add(mapRow(rs));
            }
        }
        return dresses;
    }

    @Override
    public List<DressType> getDressTypes() throws SQLException {
        List<DressType> types = new ArrayList<>();

        String sql = "{call usp_GetDressTypes}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                DressType t = new DressType();
                t.setDressTypeId(rs.getInt("DressTypeId"));
                t.setTypeName(rs.getString("TypeName"));
                t.setRentalPrice(rs.getBigDecimal("RentalPrice"));
                t.setCleaningFee(rs.getBigDecimal("CleaningFee"));
                t.setDeposit(rs.getBigDecimal("Deposit"));
                types.add(t);
            }
        }
        return types;
    }

    @Override
    public void completeCleaning(int dressId) throws SQLException {
        String sql = "{call usp_CompleteCleaning(?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, dressId);
            stmt.execute();
        }
    }

    /**
     * Builds a {@link Dress} from the current result-set row. The column names
     * match those returned by usp_SearchAvailableDresses / usp_GetAllDresses.
     */
    private Dress mapRow(ResultSet rs) throws SQLException {
        Dress d = new Dress();
        d.setDressId(rs.getInt("DressId"));
        d.setBarcode(rs.getString("Barcode"));
        d.setTypeName(rs.getString("TypeName"));
        d.setSize(rs.getInt("Size"));
        d.setColor(rs.getString("Color"));
        d.setStatus(DressStatus.fromCode(rs.getString("StatusCode")));
        d.setTimesRented(rs.getInt("TimesRented"));
        d.setMaxRentals(rs.getInt("MaxRentals"));
        d.setRentalPrice(rs.getBigDecimal("RentalPrice"));
        d.setCleaningFee(rs.getBigDecimal("CleaningFee"));
        d.setDeposit(rs.getBigDecimal("Deposit"));
        return d;
    }
}
