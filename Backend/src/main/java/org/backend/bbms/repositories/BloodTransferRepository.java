package org.backend.bbms.repositories;

import org.backend.bbms.entity.BloodTransfer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BloodTransferRepository extends JpaRepository<BloodTransfer, Long> {

    // Find by transfer type
    Page<BloodTransfer> findByTransferType(BloodTransfer.TransferType transferType, Pageable pageable);

    // Find by status
    Page<BloodTransfer> findByStatus(BloodTransfer.TransferStatus status, Pageable pageable);

    // Find by transfer type and status
    Page<BloodTransfer> findByTransferTypeAndStatus(
            BloodTransfer.TransferType transferType,
            BloodTransfer.TransferStatus status,
            Pageable pageable
    );

    // Find by date range
    @Query("SELECT bt FROM BloodTransfer bt WHERE bt.transferDate BETWEEN :startDate AND :endDate")
    Page<BloodTransfer> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // Find outgoing transfers
    @Query("SELECT bt FROM BloodTransfer bt WHERE bt.transferType = 'OUTGOING' ORDER BY bt.transferDate DESC, bt.transferTime DESC")
    Page<BloodTransfer> findOutgoingTransfers(Pageable pageable);

    // Find incoming transfers
    @Query("SELECT bt FROM BloodTransfer bt WHERE bt.transferType = 'INCOMING' ORDER BY bt.transferDate DESC, bt.transferTime DESC")
    Page<BloodTransfer> findIncomingTransfers(Pageable pageable);

    // Find pending transfers
    @Query("SELECT bt FROM BloodTransfer bt WHERE bt.status = 'PENDING' ORDER BY bt.transferDate ASC, bt.transferTime ASC")
    List<BloodTransfer> findPendingTransfers();

    // Find in-transit transfers
    @Query("SELECT bt FROM BloodTransfer bt WHERE bt.status = 'IN_TRANSIT' ORDER BY bt.transferDate ASC, bt.transferTime ASC")
    List<BloodTransfer> findInTransitTransfers();

    // Count by status
    @Query("SELECT COUNT(bt) FROM BloodTransfer bt WHERE bt.status = :status")
    Long countByStatus(@Param("status") BloodTransfer.TransferStatus status);

    // Count by transfer type
    @Query("SELECT COUNT(bt) FROM BloodTransfer bt WHERE bt.transferType = :transferType")
    Long countByTransferType(@Param("transferType") BloodTransfer.TransferType transferType);

    // Find by source blood bank
    Page<BloodTransfer> findBySourceBloodBankContainingIgnoreCase(String sourceBloodBank, Pageable pageable);

    // Find by destination blood bank
    Page<BloodTransfer> findByDestinationBloodBankContainingIgnoreCase(String destinationBloodBank, Pageable pageable);
}
