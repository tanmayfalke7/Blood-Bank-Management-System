package org.backend.bbms.services.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.admin.*;
import org.backend.bbms.entity.*;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final BloodInventoryRepository bloodInventoryRepository;

    // --- DASHBOARD ---
    public DashboardStatsDTO getDashboardStats() {
        log.info("Fetching dashboard statistics");
        long totalUsers = userRepository.count();
        long totalDonors = donorRepository.count();
        
        long totalBloodUnits = bloodInventoryRepository.findAll().stream()
                .mapToLong(BloodInventory::getQuantityUnits)
                .sum();
                
        long pendingRequests = bloodRequestRepository.findAll().stream()
                .filter(req -> "PENDING".equalsIgnoreCase(req.getStatus()))
                .count();

        return DashboardStatsDTO.builder()
                .totalUsers(totalUsers)
                .totalDonors(totalDonors)
                .totalBloodUnits(totalBloodUnits)
                .totalPendingRequests(pendingRequests)
                .build();
    }

    // --- USERS ---
    public List<UserDTO> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream().map(user -> 
            UserDTO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .roles(user.getRoles())
                .active(user.isActive())
                .build()
        ).collect(Collectors.toList());
    }

    @Transactional
    public void updateUserStatus(Long userId, boolean active) {
        log.info("Updating status for user id: {} to {}", userId, active);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        user.setActive(active);
        userRepository.save(user);
    }

    @Transactional
    public void updateUserRole(Long userId, User.Roles role) {
        log.info("Updating role for user id: {} to {}", userId, role);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setRoles(role);
        userRepository.save(user);
    }

    // --- BLOOD REQUESTS ---
    public List<BloodRequestDTO> getAllRequests() {
        log.info("Fetching all blood requests");
        return bloodRequestRepository.findAll().stream().map(req -> 
            BloodRequestDTO.builder()
                .requestId(req.getRequestId())
                .hospitalId(req.getHospital() != null ? req.getHospital().getHospitalId() : null)
                .hospitalName(req.getHospital() != null ? req.getHospital().getHospitalName() : "Unknown")
                .bloodGroup(req.getBloodGroup())
                .unitsRequested(req.getUnitsRequested())
                .status(req.getStatus())
                .requestDate(req.getRequestDate())
                .build()
        ).collect(Collectors.toList());
    }

    @Transactional
    public void approveRequest(Long requestId) {
        log.info("Approving blood request with id: {}", requestId);
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with id: " + requestId));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new BadRequestException("Request is already processed: " + request.getStatus());
        }

        // Deduct from inventory
        List<BloodInventory> inventories = bloodInventoryRepository.findAll().stream()
                .filter(inv -> inv.getBloodGroup().equalsIgnoreCase(request.getBloodGroup()))
                .filter(inv -> inv.getQuantityUnits() > 0)
                .collect(Collectors.toList());

        int requiredUnits = request.getUnitsRequested();
        int totalAvailable = inventories.stream().mapToInt(BloodInventory::getQuantityUnits).sum();

        if (totalAvailable < requiredUnits) {
            log.error("Insufficient blood units for {}. Required: {}, Available: {}", request.getBloodGroup(), requiredUnits, totalAvailable);
            throw new BadRequestException("Insufficient blood units for " + request.getBloodGroup());
        }

        for (BloodInventory inv : inventories) {
            if (requiredUnits <= 0) break;
            if (inv.getQuantityUnits() >= requiredUnits) {
                inv.setQuantityUnits(inv.getQuantityUnits() - requiredUnits);
                requiredUnits = 0;
            } else {
                requiredUnits -= inv.getQuantityUnits();
                inv.setQuantityUnits(0);
            }
            inv.setLastUpdated(LocalDateTime.now());
            bloodInventoryRepository.save(inv);
        }

        request.setStatus("APPROVED");
        bloodRequestRepository.save(request);
        log.info("Request {} approved successfully", requestId);
    }

    @Transactional
    public void rejectRequest(Long requestId) {
        log.info("Rejecting blood request with id: {}", requestId);
        BloodRequest request = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with id: " + requestId));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new BadRequestException("Request is already processed: " + request.getStatus());
        }

        request.setStatus("REJECTED");
        bloodRequestRepository.save(request);
    }

    // --- INVENTORY ---
    public List<InventoryDTO> getAllInventory() {
        log.info("Fetching all blood inventory");
        return bloodInventoryRepository.findAll().stream().map(inv -> 
            InventoryDTO.builder()
                .inventoryId(inv.getInventoryId())
                .bloodGroup(inv.getBloodGroup())
                .quantityUnits(inv.getQuantityUnits())
                .expiryDate(inv.getExpiryDate())
                .lastUpdated(inv.getLastUpdated())
                .build()
        ).collect(Collectors.toList());
    }

    @Transactional
    public void addInventory(InventoryDTO dto) {
        if (dto.getQuantityUnits() == null || dto.getQuantityUnits() < 0) {
            throw new BadRequestException("Quantity units must not be null and cannot be negative");
        }

        BloodInventory inventory = bloodInventoryRepository
            .findByBloodGroup(dto.getBloodGroup())
            .orElse(null);

        if (inventory == null) {
            inventory = new BloodInventory();
            inventory.setBloodGroup(dto.getBloodGroup());
            inventory.setQuantityUnits(dto.getQuantityUnits());
            inventory.setExpiryDate(dto.getExpiryDate());
        } else {
            int currentQuantity = inventory.getQuantityUnits() != null ? inventory.getQuantityUnits() : 0;
            inventory.setQuantityUnits(currentQuantity + (dto.getQuantityUnits() != null ? dto.getQuantityUnits() : 0));
            // Update expiryDate to the latest date when adding new stock
            if (dto.getExpiryDate() != null) {
                if (inventory.getExpiryDate() == null || dto.getExpiryDate().isAfter(inventory.getExpiryDate())) {
                    inventory.setExpiryDate(dto.getExpiryDate());
                }
            }
        }

        inventory.setLastUpdated(LocalDateTime.now());
        bloodInventoryRepository.save(inventory);
    }
    @Transactional
    public void updateInventory(Long id, InventoryDTO dto) {
        log.info("Updating inventory with id: {}", id);
        BloodInventory inventory = bloodInventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with id: " + id));

        if (dto.getQuantityUnits() < 0) {
            throw new BadRequestException("Quantity cannot be negative");
        }

        inventory.setBloodGroup(dto.getBloodGroup());
        inventory.setQuantityUnits(dto.getQuantityUnits());
        inventory.setExpiryDate(dto.getExpiryDate());
        inventory.setLastUpdated(LocalDateTime.now());
        bloodInventoryRepository.save(inventory);
    }

    @Transactional
    public void deleteInventory(Long id) {
        log.info("Deleting inventory with id: {}", id);
        BloodInventory inventory = bloodInventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with id: " + id));
        bloodInventoryRepository.delete(inventory);
    }
}
