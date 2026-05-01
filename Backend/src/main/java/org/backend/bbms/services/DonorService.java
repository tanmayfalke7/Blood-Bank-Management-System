package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.DTO.DonorUpdateRequest;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.repositories.DonorRepository;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonorService {
    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    // Save Donor Info
    public Donor createDonor(Donor donor, User user){
        donor.setUser(user);
        return donorRepository.save(donor);
    }

    // Get All Donors info
    public List<Donor> getAllDonors(){
        return donorRepository.findAll();
    }

    // Get Donor By Id
    public Donor getDonorById(Long id){
        return donorRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Donor not found"));
    }

    // Update Donor info - only update fields that are provided (non-null)
    public Donor updateDonor(Long id, DonorUpdateRequest updatedDonor){
        Donor donor = getDonorById(id);
        if (updatedDonor.getName() != null) donor.setName(updatedDonor.getName());
        if (updatedDonor.getBloodGroup() != null) donor.setBloodGroup(updatedDonor.getBloodGroup());
        if (updatedDonor.getGender() != null) donor.setGender(updatedDonor.getGender());
        if (updatedDonor.getAddress() != null) donor.setAddress(updatedDonor.getAddress());
        if (updatedDonor.getLastDonationDate() != null) donor.setLastDonationDate(updatedDonor.getLastDonationDate());
        if (updatedDonor.getDateOfBirth() != null) donor.setDateOfBirth(updatedDonor.getDateOfBirth());
        if (updatedDonor.getEligible() != null) donor.setEligible(updatedDonor.getEligible());
        if (updatedDonor.getPhone() != null && donor.getUser() != null) {
            donor.getUser().setPhone(updatedDonor.getPhone().trim());
            userRepository.save(donor.getUser());
        }
        return donorRepository.save(donor);
    }

    // Delete donors info
    public void deleteDonor(Long id){
        donorRepository.deleteById(id);
    }

    // Get donors by elligibility
    public List<Donor> getByElligiblityDonors(){
        return donorRepository.findByEligibleTrue();
    }

    // Get donors by Blood Group
    public List<Donor> getByBloodGroup(Donor.BloodGroup bloodGroup){
        return donorRepository.findByBloodGroup(bloodGroup);
    }
}
