package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.Utils.BloodGroupUtil;
import org.backend.bbms.entity.BloodInventory;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.repositories.BloodInventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BloodInventorySyncService {

    private final BloodInventoryRepository bloodInventoryRepository;

    @Transactional
    public void syncStatusChange(
            BloodUnit bloodUnit,
            BloodUnit.BloodUnitStatus oldStatus,
            BloodUnit.BloodUnitStatus newStatus
    ) {
        boolean wasCounted = isInventoryCountedStatus(oldStatus);
        boolean isCounted = isInventoryCountedStatus(newStatus);

        if (wasCounted == isCounted) {
            if (isCounted) {
                updateExpiryIfLater(bloodUnit);
            }
            return;
        }

        adjustQuantity(bloodUnit, isCounted ? 1 : -1);
    }

    private boolean isInventoryCountedStatus(BloodUnit.BloodUnitStatus status) {
        return status == BloodUnit.BloodUnitStatus.COLLECTED
                || status == BloodUnit.BloodUnitStatus.TESTING
                || status == BloodUnit.BloodUnitStatus.TESTED_NEGATIVE
                || status == BloodUnit.BloodUnitStatus.PROCESSING
                || status == BloodUnit.BloodUnitStatus.AVAILABLE
                || status == BloodUnit.BloodUnitStatus.RESERVED;
    }

    private void adjustQuantity(BloodUnit bloodUnit, int delta) {
        String bloodGroup = BloodGroupUtil.toDisplay(bloodUnit.getBloodGroup());
        BloodInventory inventory = bloodInventoryRepository.findByBloodGroup(bloodGroup)
                .orElseGet(() -> BloodInventory.builder()
                        .bloodGroup(bloodGroup)
                        .quantityUnits(0)
                        .build());

        int currentQuantity = inventory.getQuantityUnits() != null ? inventory.getQuantityUnits() : 0;
        inventory.setQuantityUnits(Math.max(0, currentQuantity + delta));

        if (delta > 0) {
            if (inventory.getExpiryDate() == null || bloodUnit.getExpiryDate().isAfter(inventory.getExpiryDate())) {
                inventory.setExpiryDate(bloodUnit.getExpiryDate());
            }
        } else if (inventory.getQuantityUnits() == 0) {
            inventory.setExpiryDate(null);
        }

        inventory.setLastUpdated(LocalDateTime.now());
        bloodInventoryRepository.save(inventory);
    }

    private void updateExpiryIfLater(BloodUnit bloodUnit) {
        bloodInventoryRepository.findByBloodGroup(BloodGroupUtil.toDisplay(bloodUnit.getBloodGroup()))
                .ifPresent(inventory -> {
                    if (inventory.getExpiryDate() == null || bloodUnit.getExpiryDate().isAfter(inventory.getExpiryDate())) {
                        inventory.setExpiryDate(bloodUnit.getExpiryDate());
                        inventory.setLastUpdated(LocalDateTime.now());
                        bloodInventoryRepository.save(inventory);
                    }
                });
    }
}
