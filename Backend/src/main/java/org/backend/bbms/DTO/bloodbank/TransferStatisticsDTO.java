package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferStatisticsDTO {
    private Long totalTransfers;
    private Long outgoingTransfers;
    private Long incomingTransfers;
    private Long pendingTransfers;
    private Long inTransitTransfers;
    private Long receivedTransfers;
    private Long rejectedTransfers;
}
