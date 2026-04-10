package com.parkinglot;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class PaymentReceipt {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String receiptId;
    private final Ticket ticket;
    private final LocalDateTime exitTime;
    private final long durationMinutes;
    private final double amountCharged;

    public PaymentReceipt(Ticket ticket, LocalDateTime exitTime, long durationMinutes, double amountCharged) {
        this.receiptId       = UUID.randomUUID().toString();
        this.ticket          = ticket;
        this.exitTime        = exitTime;
        this.durationMinutes = durationMinutes;
        this.amountCharged   = amountCharged;
    }

    public String getReceiptId()       { return receiptId; }
    public Ticket getTicket()          { return ticket; }
    public LocalDateTime getExitTime() { return exitTime; }
    public long getDurationMinutes()   { return durationMinutes; }
    public double getAmountCharged()   { return amountCharged; }

    @Override
    public String toString() {
        long h = durationMinutes / 60, m = durationMinutes % 60;
        return "=== RECEIPT ===" + "\n"
                + "Receipt ID: " + receiptId + "\n"
                + "Vehicle   : " + ticket.getVehicle() + "\n"
                + "Entry     : " + ticket.getEntryTime().format(FMT) + "\n"
                + "Exit      : " + exitTime.format(FMT) + "\n"
                + "Duration  : " + h + "h " + m + "m\n"
                + "Amount    : Rs. " + String.format("%.2f", amountCharged) + "\n"
                + "===============";
    }
}
