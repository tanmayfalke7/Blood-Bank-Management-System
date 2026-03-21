package org.backend.bbms.services.bloodbank;

import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface BloodTransferService {

    // Create transfer
    BloodTransferDTO createTransfer(BloodTransferCreateDTO createDTO, User user);

    // Get transfer by ID
    BloodTransferDTO getTransferById(Long transferId);

    // Get all transfers with pagination
    Page<BloodTransferDTO> getAllTransfers(Pageable pageable);

    // Get transfers by type
    Page<BloodTransferDTO> getTransfersByType(String transferType, Pageable pageable);

    // Get transfers by status
    Page<BloodTransferDTO> getTransfersByStatus(String status, Pageable pageable);

    // Get transfers by date range
    Page<BloodTransferDTO> getTransfersByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable);

    // Get outgoing transfers
    Page<BloodTransferDTO> getOutgoingTransfers(Pageable pageable);

    // Get incoming transfers
    Page<BloodTransferDTO> getIncomingTransfers(Pageable pageable);

    // Update transfer status
    BloodTransferDTO updateTransferStatus(Long transferId, TransferStatusUpdateDTO statusUpdateDTO, User user);

    // Receive transfer
    BloodTransferDTO receiveTransfer(Long transferId, TransferReceiveDTO receiveDTO, User user);

    // Get pending transfers
    List<BloodTransferDTO> getPendingTransfers();

    // Get in-transit transfers
    List<BloodTransferDTO> getInTransitTransfers();

    // Get transfer statistics
    TransferStatisticsDTO getTransferStatistics();
}
