package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.repositories.DonorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonorService {
    private final DonorRepository donorRepository;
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

    // Update Donor info
    public Donor updateDonor(Long id, Donor updatedDonor){
        Donor donor = getDonorById(id);
        donor.setName(updatedDonor.getName());
        donor.setBloodGroup(updatedDonor.getBloodGroup());
        donor.setGender(updatedDonor.getGender());
        donor.setAddress(updatedDonor.getAddress());
        donor.setLastDonationDate(updatedDonor.getLastDonationDate());
        donor.setDateOfBirth(updatedDonor.getDateOfBirth());
        donor.setEligible(updatedDonor.isEligible());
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
