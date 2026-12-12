package com.courier.service;

import com.courier.db.DBConnection;
import com.courier.exception.InvalidInputException;
import com.courier.model.Courier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** MySQL-backed courier operations. */
public class CourierServiceImpl implements CourierOperations {
    private static final CourierServiceImpl INSTANCE = new CourierServiceImpl();
    private static final List<String> STATUSES = Arrays.asList(
            "Booked", "In Transit", "Out for Delivery", "Delivered", "Cancelled");

    public static CourierServiceImpl getInstance() { return INSTANCE; }

    @Override
    public void registerCourier(Courier courier) throws InvalidInputException {
        validateCourier(courier);
        String sql = "INSERT INTO couriers(tracking_id,sender_name,sender_address,receiver_name," +
                "receiver_address,package_weight,status,owner_username) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, courier.getTrackingId().trim());
            ps.setString(2, courier.getSenderName().trim());
            ps.setString(3, courier.getSenderAddress().trim());
            ps.setString(4, courier.getReceiverName().trim());
            ps.setString(5, courier.getReceiverAddress().trim());
            ps.setDouble(6, courier.getPackageWeight());
            ps.setString(7, "Booked");
            ps.setString(8, courier.getOwnerUsername().trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) throw new InvalidInputException(
                    "A courier with tracking ID " + courier.getTrackingId() + " already exists.");
            throw new InvalidInputException("Database error while saving courier. Check MySQL connection.");
        }
    }

    private void validateCourier(Courier c) throws InvalidInputException {
        if (c == null) throw new InvalidInputException("Courier object cannot be null.");
        if (!c.isValidTrackingId()) throw new InvalidInputException(
                "Invalid tracking ID. Format must be CTS followed by 6 digits (e.g. CTS100234).");
        if (!c.isValidName(c.getSenderName())) throw new InvalidInputException("Invalid sender name.");
        if (!c.isValidAddress(c.getSenderAddress())) throw new InvalidInputException("Invalid sender address.");
        if (!c.isValidName(c.getReceiverName())) throw new InvalidInputException("Invalid receiver name.");
        if (!c.isValidAddress(c.getReceiverAddress())) throw new InvalidInputException("Invalid receiver address.");
        if (!c.isValidWeight(c.getPackageWeight())) throw new InvalidInputException(
                "Invalid package weight. Must be between 0 and 50 kg.");
        if (c.getOwnerUsername() == null || c.getOwnerUsername().trim().isEmpty())
            throw new InvalidInputException("Courier owner is required.");
    }

    @Override
    public void updateStatus(String trackingId, String newStatus) throws InvalidInputException {
        if (trackingId == null || trackingId.trim().isEmpty())
            throw new InvalidInputException("Tracking ID cannot be empty.");
        if (newStatus == null || !STATUSES.contains(newStatus.trim()))
            throw new InvalidInputException("Invalid status. Allowed values: " + STATUSES);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE couriers SET status=? WHERE tracking_id=?")) {
            ps.setString(1, newStatus.trim());
            ps.setString(2, trackingId.trim());
            if (ps.executeUpdate() == 0)
                throw new InvalidInputException("No courier found with tracking ID: " + trackingId);
        } catch (SQLException e) {
            throw new InvalidInputException("Database error while updating courier status.");
        }
    }

    @Override
    public void deleteCourier(String trackingId) throws InvalidInputException {
        if (trackingId == null || trackingId.trim().isEmpty())
            throw new InvalidInputException("Tracking ID cannot be empty.");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM couriers WHERE tracking_id=?")) {
            ps.setString(1, trackingId.trim());
            if (ps.executeUpdate() == 0)
                throw new InvalidInputException("No courier found with tracking ID: " + trackingId);
        } catch (SQLException e) {
            throw new InvalidInputException("Database error while deleting courier.");
        }
    }

    @Override
    public Courier trackCourier(String trackingId) throws InvalidInputException {
        if (trackingId == null || trackingId.trim().isEmpty())
            throw new InvalidInputException("Tracking ID cannot be empty.");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM couriers WHERE tracking_id=?")) {
            ps.setString(1, trackingId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new InvalidInputException(
                        "No courier found with tracking ID: " + trackingId);
                return mapCourier(rs);
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database error while tracking courier.");
        }
    }

    @Override
    public List<Courier> getAllCouriers() {
        List<Courier> result = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM couriers ORDER BY created_at DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(mapCourier(rs));
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load courier records. Check MySQL connection.", e);
        }
    }

    @Override
    public List<Courier> getCouriersByOwner(String username) {
        List<Courier> result = new ArrayList<>();
        if (username == null || username.trim().isEmpty()) return result;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM couriers WHERE owner_username=? ORDER BY created_at DESC")) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapCourier(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load customer courier records.", e);
        }
    }

    private Courier mapCourier(ResultSet rs) throws SQLException {
        Courier c = new Courier(rs.getString("tracking_id"), rs.getString("sender_name"),
                rs.getString("sender_address"), rs.getString("receiver_name"),
                rs.getString("receiver_address"), rs.getDouble("package_weight"));
        c.setStatus(rs.getString("status"));
        c.setOwnerUsername(rs.getString("owner_username"));
        return c;
    }
}
