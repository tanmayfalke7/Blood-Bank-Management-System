package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.*;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BloodTransferServiceImpl implements BloodTransferService {

    private final BloodTransferRepository bloodTransferRepository;
    private final TransferItemRepository transferItemRepository;
    private final BloodUnitRepository bloodUnitRepository;
    private final BloodComponentRepository bloodComponentRepository;

    @Override
    @Transactional
    public BloodTransferDTO createTransfer(BloodTransferCreateDTO createDTO, User user) {
        log.info("Creating transfer from {} to {}", createDTO.getSourceBloodBank(), createDTO.getDestinationBloodBank());

        // Validate transfer type
        BloodTransfer.TransferType transferType;
        try {
            transferType = BloodTransfer.TransferType.valueOf(createDTO.getTransferType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid transfer type: " + createDTO.getTransferType());
        }

        // Create transfer
        BloodTransfer transfer = new BloodTransfer();
        transfer.setTransferType(transferType);
        transfer.setSourceBloodBank(createDTO.getSourceBloodBank());
        transfer.setDestinationBloodBank(createDTO.getDestinationBloodBank());
        transfer.setTransferDate(createDTO.getTransferDate());
        transfer.setTransferTime(createDTO.getTransferTime());
        transfer.setStatus(BloodTransfer.TransferStatus.PENDING);
        transfer.setTransportConditions(createDTO.getTransportConditions());
        transfer.setNotes(createDTO.getNotes());
        transfer.setCreatedBy(user);

        // Save transfer first
        BloodTransfer savedTransfer = bloodTransferRepository.save(transfer);

        // Create transfer items
        for (TransferItemCreateDTO itemDTO : createDTO.getTransferItems()) {
            if (itemDTO.getBloodUnitId() != null && itemDTO.getComponentId() != null) {
                throw new BadRequestException("Transfer item cannot contain both blood unit ID and component ID");
            }

            TransferItem item = new TransferItem();
            item.setBloodTransfer(savedTransfer);
            item.setQuantity(itemDTO.getQuantity());
            item.setNotes(itemDTO.getNotes());

            // Set blood unit or component
            if (itemDTO.getBloodUnitId() != null) {
                BloodUnit bloodUnit = bloodUnitRepository.findById(itemDTO.getBloodUnitId())
                        .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found: " + itemDTO.getBloodUnitId()));
                item.setBloodUnit(bloodUnit);
            } else if (itemDTO.getComponentId() != null) {
                BloodComponent component = bloodComponentRepository.findById(itemDTO.getComponentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Component not found: " + itemDTO.getComponentId()));
                item.setComponent(component);
            } else {
                throw new BadRequestException("Either blood unit ID or component ID must be provided");
            }

            savedTransfer.addTransferItem(item);
        }

        // Save transfer with items
        savedTransfer = bloodTransferRepository.save(savedTransfer);

        log.info("Transfer created successfully with ID: {}", savedTransfer.getTransferId());
        return convertToDTO(savedTransfer);
    }

    @Override
    @Transactional(readOnly = true)
    public BloodTransferDTO getTransferById(Long transferId) {
        BloodTransfer transfer = bloodTransferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer not found: " + transferId));
        return convertToDTO(transfer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodTransferDTO> getAllTransfers(Pageable pageable) {
        return bloodTransferRepository.findAll(pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodTransferDTO> getTransfersByType(String transferType, Pageable pageable) {
        BloodTransfer.TransferType type;
        try {
            type = BloodTransfer.TransferType.valueOf(transferType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid transfer type: " + transferType);
        }
        return bloodTransferRepository.findByTransferType(type, pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodTransferDTO> getTransfersByStatus(String status, Pageable pageable) {
        BloodTransfer.TransferStatus transferStatus;
        try {
            transferStatus = BloodTransfer.TransferStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + status);
        }
        return bloodTransferRepository.findByStatus(transferStatus, pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodTransferDTO> getTransfersByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return bloodTransferRepository.findByDateRange(startDate, endDate, pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodTransferDTO> getOutgoingTransfers(Pageable pageable) {
        return bloodTransferRepository.findOutgoingTransfers(pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodTransferDTO> getIncomingTransfers(Pageable pageable) {
        return bloodTransferRepository.findIncomingTransfers(pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional
    public BloodTransferDTO updateTransferStatus(Long transferId, TransferStatusUpdateDTO statusUpdateDTO, User user) {
        log.info("Updating transfer {} status to {}", transferId, statusUpdateDTO.getStatus());

        BloodTransfer transfer = bloodTransferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer not found: " + transferId));

        // Validate status
        BloodTransfer.TransferStatus newStatus;
        try {
            newStatus = BloodTransfer.TransferStatus.valueOf(statusUpdateDTO.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + statusUpdateDTO.getStatus());
        }

        // Validate status transition
        validateStatusTransition(transfer.getStatus(), newStatus);

        transfer.setStatus(newStatus);
        if (statusUpdateDTO.getNotes() != null) {
            transfer.setNotes(transfer.getNotes() != null ? 
                    transfer.getNotes() + "\n" + statusUpdateDTO.getNotes() : 
                    statusUpdateDTO.getNotes());
        }

        BloodTransfer updatedTransfer = bloodTransferRepository.save(transfer);
        log.info("Transfer {} status updated to {}", transferId, newStatus);

        return convertToDTO(updatedTransfer);
    }

    @Override
    @Transactional
    public BloodTransferDTO receiveTransfer(Long transferId, TransferReceiveDTO receiveDTO, User user) {
        log.info("Receiving transfer {}", transferId);

        BloodTransfer transfer = bloodTransferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer not found: " + transferId));

        // Validate transfer can be received
        if (transfer.getStatus() != BloodTransfer.TransferStatus.IN_TRANSIT) {
            throw new BadRequestException("Transfer must be in IN_TRANSIT status to be received. Current status: " + transfer.getStatus());
        }

        // Update transfer
        transfer.setStatus(BloodTransfer.TransferStatus.RECEIVED);
        transfer.setReceivedDate(receiveDTO.getReceivedDate());
        transfer.setReceivedBy(user);
        if (receiveDTO.getNotes() != null) {
            transfer.setNotes(transfer.getNotes() != null ? 
                    transfer.getNotes() + "\n" + receiveDTO.getNotes() : 
                    receiveDTO.getNotes());
        }

        // Update item conditions
        if (receiveDTO.getItemConditions() != null) {
            for (TransferItemConditionDTO conditionDTO : receiveDTO.getItemConditions()) {
                TransferItem item = transferItemRepository.findById(conditionDTO.getTransferItemId())
                        .orElseThrow(() -> new ResourceNotFoundException("Transfer item not found: " + conditionDTO.getTransferItemId()));

                item.setConditionOnReceipt(conditionDTO.getConditionOnReceipt());
                if (conditionDTO.getNotes() != null) {
                    item.setNotes(item.getNotes() != null ?
                            item.getNotes() + "\n" + conditionDTO.getNotes() :
                            conditionDTO.getNotes());
                }
                transferItemRepository.save(item);
            }
        }

        BloodTransfer receivedTransfer = bloodTransferRepository.save(transfer);
        log.info("Transfer {} received successfully", transferId);

        return convertToDTO(receivedTransfer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodTransferDTO> getPendingTransfers() {
        return bloodTransferRepository.findPendingTransfers().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodTransferDTO> getInTransitTransfers() {
        return bloodTransferRepository.findInTransitTransfers().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TransferStatisticsDTO getTransferStatistics() {
        TransferStatisticsDTO stats = new TransferStatisticsDTO();
        
        stats.setTotalTransfers(bloodTransferRepository.count());
        stats.setOutgoingTransfers(bloodTransferRepository.countByTransferType(BloodTransfer.TransferType.OUTGOING));
        stats.setIncomingTransfers(bloodTransferRepository.countByTransferType(BloodTransfer.TransferType.INCOMING));
        stats.setPendingTransfers(bloodTransferRepository.countByStatus(BloodTransfer.TransferStatus.PENDING));
        stats.setInTransitTransfers(bloodTransferRepository.countByStatus(BloodTransfer.TransferStatus.IN_TRANSIT));
        stats.setReceivedTransfers(bloodTransferRepository.countByStatus(BloodTransfer.TransferStatus.RECEIVED));
        stats.setRejectedTransfers(bloodTransferRepository.countByStatus(BloodTransfer.TransferStatus.REJECTED));
        
        return stats;
    }

    // Helper methods
    private void validateStatusTransition(BloodTransfer.TransferStatus currentStatus, BloodTransfer.TransferStatus newStatus) {
        // Define valid transitions
        boolean isValid = switch (currentStatus) {
            case PENDING -> newStatus == BloodTransfer.TransferStatus.IN_TRANSIT || 
                           newStatus == BloodTransfer.TransferStatus.REJECTED;
            case IN_TRANSIT -> newStatus == BloodTransfer.TransferStatus.RECEIVED || 
                              newStatus == BloodTransfer.TransferStatus.REJECTED;
            case RECEIVED, REJECTED -> false; // Terminal states
        };

        if (!isValid) {
            throw new BadRequestException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }

    private BloodTransferDTO convertToDTO(BloodTransfer transfer) {
        BloodTransferDTO dto = new BloodTransferDTO();
        dto.setTransferId(transfer.getTransferId());
        dto.setTransferType(transfer.getTransferType().name());
        dto.setSourceBloodBank(transfer.getSourceBloodBank());
        dto.setDestinationBloodBank(transfer.getDestinationBloodBank());
        dto.setTransferDate(transfer.getTransferDate());
        dto.setTransferTime(transfer.getTransferTime());
        dto.setStatus(transfer.getStatus().name());
        dto.setReceivedDate(transfer.getReceivedDate());
        dto.setReceivedByName(transfer.getReceivedBy() != null ? transfer.getReceivedBy().getUsername() : null);
        dto.setTransportConditions(transfer.getTransportConditions());
        dto.setNotes(transfer.getNotes());
        dto.setCreatedByName(transfer.getCreatedBy() != null ? transfer.getCreatedBy().getUsername() : null);
        dto.setCreatedAt(transfer.getCreatedAt());
        dto.setUpdatedAt(transfer.getUpdatedAt());

        // Convert transfer items
        List<TransferItemDTO> itemDTOs = transfer.getTransferItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList());
        dto.setTransferItems(itemDTOs);

        return dto;
    }

    private TransferItemDTO convertItemToDTO(TransferItem item) {
        TransferItemDTO dto = new TransferItemDTO();
        dto.setTransferItemId(item.getTransferItemId());
        dto.setQuantity(item.getQuantity());
        dto.setConditionOnReceipt(item.getConditionOnReceipt());
        dto.setNotes(item.getNotes());

        if (item.getBloodUnit() != null) {
            dto.setBloodUnitId(item.getBloodUnit().getBloodUnitId());
            dto.setBloodUnitBarcode(item.getBloodUnit().getBarcode());
            String rhSymbol = item.getBloodUnit().getRhFactor() == BloodUnit.RhFactor.POSITIVE ? "+" : "-";
            dto.setBloodGroup(item.getBloodUnit().getBloodGroup().name() + rhSymbol);
        }

        if (item.getComponent() != null) {
            dto.setComponentId(item.getComponent().getComponentId());
            dto.setComponentCode(item.getComponent().getComponentCode());
            String rhSymbol = item.getComponent().getRhFactor() == BloodUnit.RhFactor.POSITIVE ? "+" : "-";
            dto.setBloodGroup(item.getComponent().getBloodGroup().name() + rhSymbol);
            dto.setComponentType(item.getComponent().getComponentType().getName());
        }

        return dto;
    }
}
