package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.entity.Hospital;
import org.backend.bbms.entity.User;
import org.backend.bbms.repositories.HospitalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;

    public Hospital createHospital(Hospital hospital, User currentUser) {
        // Link the hospital record to the authenticated hospital user (same idea as Donor <-> User).
        if (currentUser == null || currentUser.getRoles() != User.Roles.HOSPITAL) {
            throw new RuntimeException("Only HOSPITAL users can create hospital records");
        }
        hospital.setUser(currentUser);
        return hospitalRepository.save(hospital);
    }

    public List<Hospital> getAllHospitals() {
        return hospitalRepository.findAll();
    }

    public Hospital getHospitalById(Long id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospital not found"));
    }

    public Hospital updateHospital(Long id, Hospital updatedHospital) {
        Hospital hospital = getHospitalById(id);
        hospital.setHospitalName(updatedHospital.getHospitalName());
        hospital.setContactPerson(updatedHospital.getContactPerson());
        hospital.setPhone(updatedHospital.getPhone());
        hospital.setAddress(updatedHospital.getAddress());
        return hospitalRepository.save(hospital);
    }

    public void deleteHospital(Long id) {
        hospitalRepository.deleteById(id);
    }
}

