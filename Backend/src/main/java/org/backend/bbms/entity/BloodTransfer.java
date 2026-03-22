package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blood_transfers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloodTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_id")
    private Long transferId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_type", nullable = false, length = 20)
    private TransferType transferType;

    @Column(name = "source_blood_bank", nullable = false, length = 200)
    private String sourceBloodBank;

    @Column(name = "destination_blood_bank", nullable = false, length = 200)
    private String destinationBloodBank;

    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;

    @Column(name = "transfer_time", nullable = false)
    private LocalTime transferTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransferStatus status;

    @Column(name = "received_date")
    private LocalDate receivedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by")
    private User receivedBy;

    @Column(name = "transport_conditions", length = 500)
    private String transportConditions;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "bloodTransfer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransferItem> transferItems = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // Enums
    public enum TransferType {
        OUTGOING,
        INCOMING
    }

    public enum TransferStatus {
        PENDING,
        IN_TRANSIT,
        RECEIVED,
        REJECTED
    }

    // Helper methods
    public void addTransferItem(TransferItem item) {
        transferItems.add(item);
        item.setBloodTransfer(this);
    }

    public void removeTransferItem(TransferItem item) {
        transferItems.remove(item);
        item.setBloodTransfer(null);
    }
}
