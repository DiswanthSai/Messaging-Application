package com.messagingsystem.entity;

// Delivery / read pipeline for a single message row.
// <p>
// These values are persisted as strings in the {@code messages.status} column.
public enum StatusEnums {
    // Message was stored and sent from the sender's perspective.
    SENT,
    // Recipient's client has received the message (optional step for your product).
    DELIVERED,
    // Recipient has read the message; {@code messages.lastSeen} should hold the read time.
    SEEN
}
