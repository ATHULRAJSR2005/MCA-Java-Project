package com.courier.model;


public class Courier {

    private String trackingId;
    private String senderName;
    private String senderAddress;
    private String receiverName;
    private String receiverAddress;
    private double packageWeight;
    private String status;
    private String ownerUsername;

    public Courier() {
    }

    public Courier(String trackingId, String senderName, String senderAddress,
                    String receiverName, String receiverAddress, double packageWeight) {
        this.trackingId = trackingId;
        this.senderName = senderName;
        this.senderAddress = senderAddress;
        this.receiverName = receiverName;
        this.receiverAddress = receiverAddress;
        this.packageWeight = packageWeight;
        this.status = "Booked";
    }

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderAddress() { return senderAddress; }
    public void setSenderAddress(String senderAddress) { this.senderAddress = senderAddress; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public double getPackageWeight() { return packageWeight; }
    public void setPackageWeight(double packageWeight) { this.packageWeight = packageWeight; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }

    public boolean isValidTrackingId() {
        return trackingId != null && trackingId.trim().matches("^CTS[0-9]{6}$");
    }

    public boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty()
                && name.trim().matches("^[a-zA-Z\\s]{2,50}$");
    }

    public boolean isValidAddress(String address) {
        return address != null && address.trim().length() >= 5;
    }

    public boolean isValidWeight(double weight) {
        return weight > 0 && weight <= 50.0;
    }

    public boolean isValidCourier() {
        return isValidTrackingId()
                && isValidName(senderName)
                && isValidAddress(senderAddress)
                && isValidName(receiverName)
                && isValidAddress(receiverAddress)
                && isValidWeight(packageWeight);
    }

    @Override
    public String toString() {
        return "Courier{" +
                "trackingId='" + trackingId + '\'' +
                ", senderName='" + senderName + '\'' +
                ", receiverName='" + receiverName + '\'' +
                ", packageWeight=" + packageWeight +
                ", status='" + status + '\'' +
                ", ownerUsername='" + ownerUsername + '\'' +
                '}';
    }
}
