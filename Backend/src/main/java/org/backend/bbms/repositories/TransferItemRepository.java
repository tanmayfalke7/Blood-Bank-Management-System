package org.backend.bbms.repositories;

import org.backend.bbms.entity.TransferItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferItemRepository extends JpaRepository<TransferItem, Long> {

    // Find by transfer ID
    @Query("SELECT ti FROM TransferItem ti WHERE ti.bloodTransfer.transferId = :transferId")
    List<TransferItem> findByTransferId(@Param("transferId") Long transferId);

    // Find by blood unit ID
    @Query("SELECT ti FROM TransferItem ti WHERE ti.bloodUnit.bloodUnitId = :bloodUnitId")
    List<TransferItem> findByBloodUnitId(@Param("bloodUnitId") Long bloodUnitId);

    // Find by component ID
    @Query("SELECT ti FROM TransferItem ti WHERE ti.component.componentId = :componentId")
    List<TransferItem> findByComponentId(@Param("componentId") Long componentId);
}
