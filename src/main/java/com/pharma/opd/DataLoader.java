package com.pharma.opd;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import com.pharma.opd.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private AppUserRepository appUserRepository;
    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    public void run(String... args) throws Exception {

        // Seed Admin User
        if (!appUserRepository.existsByUsername("admin")) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setFullName("System Administrator");
            admin.setEmail("admin@pharmaopd.com");
            admin.setRole(AppUser.UserRole.ADMIN);
            userDetailsService.saveUser(admin);
        }

        // Seed Doctor User
        if (!appUserRepository.existsByUsername("doctor")) {
            AppUser doc = new AppUser();
            doc.setUsername("doctor");
            doc.setPassword("doctor123");
            doc.setFullName("Dr. Sameer Sharma");
            doc.setRole(AppUser.UserRole.DOCTOR);
            userDetailsService.saveUser(doc);
        }

        // Seed Sample Patient
        if (patientRepository.count() == 0) {
            Patient p = new Patient();
            p.setUhid("UHID-1001");
            p.setName("Rajesh Kumar");
            p.setGender("Male");
            p.setAge(45);
            p.setMobile("9876543210");
            p.setBloodGroup("B+");
            p.setWeight(72.0);
            p.setBp("130/85");
            p.setCity("Mumbai");
            p.setState("Maharashtra");
            patientRepository.save(p);
        }

        // Seed Sample Doctor
        if (doctorRepository.count() == 0) {
            Doctor d = new Doctor();
            d.setName("Dr. Sameer Sharma");
            d.setSpecialization("General Physician");
            d.setQualification("MBBS, MD");
            d.setMobile("9123456789");
            d.setConsultationFees(500.0);
            d.setOpdTiming("10:00 AM - 2:00 PM");
            d.setAvailableDays("Mon-Sat");
            doctorRepository.save(d);
        }

        // Seed Sample Medicines (3 medicines)
        if (medicineRepository.count() == 0) {
            Medicine m1 = new Medicine();
            m1.setName("Paracetamol 500mg");
            m1.setGenericName("Paracetamol");
            m1.setCategory("Tablet");
            m1.setManufacturer("Sun Pharma");
            m1.setBatchNumber("PCM-001");
            m1.setCurrentStock(100);
            m1.setMinStock(20);
            m1.setSalePrice(2.5);
            m1.setPurchasePrice(1.8);
            m1.setMrp(3.0);
            m1.setGstPercentage(5.0);
            m1.setRackLocation("A-1");
            m1.setExpiryDate(LocalDate.now().plusMonths(18));
            medicineRepository.save(m1);

            Medicine m2 = new Medicine();
            m2.setName("Amoxicillin 500mg");
            m2.setGenericName("Amoxicillin");
            m2.setCategory("Capsule");
            m2.setManufacturer("Cipla");
            m2.setBatchNumber("AMX-002");
            m2.setCurrentStock(50);
            m2.setMinStock(15);
            m2.setSalePrice(12.0);
            m2.setPurchasePrice(9.0);
            m2.setMrp(15.0);
            m2.setGstPercentage(12.0);
            m2.setRackLocation("B-3");
            m2.setExpiryDate(LocalDate.now().plusMonths(24));
            medicineRepository.save(m2);

            Medicine m3 = new Medicine();
            m3.setName("Dolo 650");
            m3.setGenericName("Paracetamol 650mg");
            m3.setCategory("Tablet");
            m3.setManufacturer("Micro Labs");
            m3.setBatchNumber("DL-003");
            m3.setCurrentStock(8); // Low stock test
            m3.setMinStock(20);
            m3.setSalePrice(4.0);
            m3.setPurchasePrice(2.5);
            m3.setMrp(5.0);
            m3.setGstPercentage(5.0);
            m3.setRackLocation("A-2");
            m3.setExpiryDate(LocalDate.now().plusDays(45)); // Near expiry test
            medicineRepository.save(m3);
        }
    }
}
