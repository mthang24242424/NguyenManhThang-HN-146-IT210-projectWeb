package com.example.smart_healthcare.config;

import com.example.smart_healthcare.enums.Role;
import com.example.smart_healthcare.model.Doctor;
import com.example.smart_healthcare.model.Medicine;
import com.example.smart_healthcare.model.Specialty;
import com.example.smart_healthcare.model.TestType;
import com.example.smart_healthcare.model.User;
import com.example.smart_healthcare.model.UserProfile;
import com.example.smart_healthcare.repository.DoctorRepository;
import com.example.smart_healthcare.repository.MedicineRepository;
import com.example.smart_healthcare.repository.SpecialtyRepository;
import com.example.smart_healthcare.repository.TestTypeRepository;
import com.example.smart_healthcare.repository.UserProfileRepository;
import com.example.smart_healthcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(1) // Chạy trước các seeder khác
public class DataSeeder implements CommandLineRunner {

    private final SpecialtyRepository specialtyRepository;
    private final TestTypeRepository testTypeRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final DoctorRepository doctorRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedSpecialties();
        seedDoctors();
        seedTestTypes();
        seedMedicines();
        log.info("=== DataSeeder hoàn thành ===");
        log.info("Tài khoản bác sĩ mẫu dùng mật khẩu 123456");
    }

    private void seedSpecialties() {
        List<Specialty> specialties = specialtySeedData();
        if (specialtyRepository.count() > 0) {
            updateExistingSpecialties(specialties);
            return;
        }
        specialtyRepository.saveAll(specialties);
        log.info("Seeded {} specialties", specialties.size());
    }

    private List<Specialty> specialtySeedData() {
        return List.of(
                Specialty.builder().name("Tim mạch")
                        .description("Khám và điều trị các bệnh về tim mạch").build(),
                Specialty.builder().name("Thần kinh")
                        .description("Khám và điều trị các bệnh về thần kinh").build(),
                Specialty.builder().name("Cơ xương khớp")
                        .description("Khám và điều trị các bệnh cơ xương khớp").build(),
                Specialty.builder().name("Tiêu hóa")
                        .description("Khám và điều trị các bệnh về tiêu hóa").build(),
                Specialty.builder().name("Da liễu")
                        .description("Khám và điều trị các bệnh về da liễu").build(),
                Specialty.builder().name("Mắt")
                        .description("Khám và điều trị các bệnh về mắt").build(),
                Specialty.builder().name("Tai mũi họng")
                        .description("Khám và điều trị các bệnh tai mũi họng").build(),
                Specialty.builder().name("Nhi khoa")
                        .description("Khám và điều trị các bệnh trẻ em").build()
        );
    }

    private void updateExistingSpecialties(List<Specialty> seedData) {
        Map<String, Specialty> specialtiesByOldName = Map.of(
                "Tim mach", seedData.get(0),
                "Than kinh", seedData.get(1),
                "Co xuong khop", seedData.get(2),
                "Tieu hoa", seedData.get(3),
                "Da lieu", seedData.get(4),
                "Mat", seedData.get(5),
                "Tai mui hong", seedData.get(6),
                "Nhi khoa", seedData.get(7)
        );

        List<Specialty> existingSpecialties = specialtyRepository.findAll();
        for (Specialty specialty : existingSpecialties) {
            Specialty seed = specialtiesByOldName.get(specialty.getName());
            if (seed == null) {
                seed = seedData.stream()
                        .filter(item -> item.getName().equals(specialty.getName()))
                        .findFirst()
                        .orElse(null);
            }
            if (seed != null) {
                specialty.setName(seed.getName());
                specialty.setDescription(seed.getDescription());
            }
        }
        specialtyRepository.saveAll(existingSpecialties);
        log.info("Updated {} specialties with Vietnamese text", existingSpecialties.size());
    }

    private void seedDoctors() {
        Map<String, Specialty> specialtiesByName = specialtyRepository.findAll().stream()
                .collect(Collectors.toMap(Specialty::getName, specialty -> specialty));

        List<DoctorSeed> seedData = List.of(
                new DoctorSeed("doctor1", "BS. Nguyễn Văn An", "Tim mạch", "doctor1@hospital.com", "0900000002", "BS-001", 5),
                new DoctorSeed("doctor2", "BS. Trần Thị Bích", "Thần kinh", "doctor2@hospital.com", "0900000003", "BS-002", 8),
                new DoctorSeed("doctor3", "BS. Lê Minh Khang", "Tim mạch", "doctor3@hospital.com", "0900000005", "BS-003", 10),
                new DoctorSeed("doctor4", "BS. Phạm Thu Hà", "Thần kinh", "doctor4@hospital.com", "0900000006", "BS-004", 6),
                new DoctorSeed("doctor5", "BS. Hoàng Đức Long", "Cơ xương khớp", "doctor5@hospital.com", "0900000007", "BS-005", 9),
                new DoctorSeed("doctor6", "BS. Đỗ Thị Mai", "Cơ xương khớp", "doctor6@hospital.com", "0900000008", "BS-006", 7),
                new DoctorSeed("doctor7", "BS. Vũ Hải Nam", "Tiêu hóa", "doctor7@hospital.com", "0900000009", "BS-007", 11),
                new DoctorSeed("doctor8", "BS. Bùi Ngọc Lan", "Tiêu hóa", "doctor8@hospital.com", "0900000010", "BS-008", 5),
                new DoctorSeed("doctor9", "BS. Nguyễn Hoài Phương", "Da liễu", "doctor9@hospital.com", "0900000011", "BS-009", 8),
                new DoctorSeed("doctor10", "BS. Trịnh Quốc Huy", "Da liễu", "doctor10@hospital.com", "0900000012", "BS-010", 4),
                new DoctorSeed("doctor11", "BS. Đặng Thanh Tâm", "Mắt", "doctor11@hospital.com", "0900000013", "BS-011", 12),
                new DoctorSeed("doctor12", "BS. Phan Mỹ Linh", "Mắt", "doctor12@hospital.com", "0900000014", "BS-012", 6),
                new DoctorSeed("doctor13", "BS. Lý Anh Tuấn", "Tai mũi họng", "doctor13@hospital.com", "0900000015", "BS-013", 9),
                new DoctorSeed("doctor14", "BS. Cao Thùy Dương", "Tai mũi họng", "doctor14@hospital.com", "0900000016", "BS-014", 5),
                new DoctorSeed("doctor15", "BS. Mai Khánh Vy", "Nhi khoa", "doctor15@hospital.com", "0900000017", "BS-015", 7),
                new DoctorSeed("doctor16", "BS. Đinh Bảo Sơn", "Nhi khoa", "doctor16@hospital.com", "0900000018", "BS-016", 10)
        );

        int saved = 0;
        for (DoctorSeed seed : seedData) {
            Specialty specialty = specialtiesByName.get(seed.specialtyName());
            if (specialty == null) {
                log.warn("Skipping doctor seed {} because specialty {} does not exist",
                        seed.username(), seed.specialtyName());
                continue;
            }

            User user = userRepository.findByUsername(seed.username())
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username(seed.username())
                            .passwordHash(passwordEncoder.encode("123456"))
                            .role(Role.DOCTOR)
                            .active(true)
                            .build()));

            user.setRole(Role.DOCTOR);
            user.setActive(true);
            userRepository.save(user);

            UserProfile profile = userProfileRepository.findByUserUserId(user.getUserId())
                    .orElseGet(() -> UserProfile.builder().user(user).build());
            profile.setFullName(seed.fullName());
            profile.setEmail(seed.email());
            profile.setPhone(seed.phone());
            userProfileRepository.save(profile);

            Doctor doctor = doctorRepository.findByUserUserId(user.getUserId())
                    .orElseGet(() -> Doctor.builder().user(user).build());
            doctor.setSpecialty(specialty);
            doctor.setLicenseNumber(seed.licenseNumber());
            doctor.setExperienceYears(seed.experienceYears());
            doctorRepository.save(doctor);
            saved++;
        }

        log.info("Seeded or updated {} doctors", saved);
    }

    private record DoctorSeed(
            String username,
            String fullName,
            String specialtyName,
            String email,
            String phone,
            String licenseNumber,
            Integer experienceYears
    ) {
    }

    private void seedTestTypes() {
        List<TestType> testTypes = testTypeSeedData();
        if (testTypeRepository.count() > 0) {
            updateExistingTestTypes(testTypes);
            return;
        }
        testTypeRepository.saveAll(testTypes);
        log.info("Seeded {} test types", testTypes.size());
    }

    private List<TestType> testTypeSeedData() {
        return List.of(
                TestType.builder().name("Xét nghiệm máu")
                        .description("Phân tích các chỉ số trong máu").build(),
                TestType.builder().name("Siêu âm bụng")
                        .description("Siêu âm các cơ quan vùng bụng").build(),
                TestType.builder().name("Chụp X-quang")
                        .description("Chụp phim X-quang").build(),
                TestType.builder().name("Chụp MRI")
                        .description("Chụp cộng hưởng từ").build(),
                TestType.builder().name("Điện tim ECG")
                        .description("Đo điện tim").build(),
                TestType.builder().name("Xét nghiệm nước tiểu")
                        .description("Phân tích mẫu nước tiểu").build(),
                TestType.builder().name("Nội soi dạ dày")
                        .description("Nội soi kiểm tra dạ dày").build()
        );
    }

    private void updateExistingTestTypes(List<TestType> seedData) {
        Map<String, TestType> testTypesByOldName = Map.of(
                "Xet nghiem mau", seedData.get(0),
                "Sieu am bung", seedData.get(1),
                "Chup X-quang", seedData.get(2),
                "Chup MRI", seedData.get(3),
                "Dien tim ECG", seedData.get(4),
                "Xet nghiem nuoc tieu", seedData.get(5),
                "Noi soi da day", seedData.get(6)
        );

        List<TestType> existingTestTypes = testTypeRepository.findAll();
        for (TestType testType : existingTestTypes) {
            TestType seed = testTypesByOldName.get(testType.getName());
            if (seed == null) {
                seed = seedData.stream()
                        .filter(item -> item.getName().equals(testType.getName()))
                        .findFirst()
                        .orElse(null);
            }
            if (seed != null) {
                testType.setName(seed.getName());
                testType.setDescription(seed.getDescription());
            }
        }
        testTypeRepository.saveAll(existingTestTypes);
        log.info("Updated {} test types with Vietnamese text", existingTestTypes.size());
    }

    private void seedMedicines() {
        List<Medicine> seedData = medicineSeedData();
        Map<String, Medicine> existingByName = medicineRepository.findAll().stream()
                .collect(Collectors.toMap(
                        medicine -> medicine.getName().toLowerCase(),
                        medicine -> medicine,
                        (first, second) -> first
                ));

        List<Medicine> medicinesToSave = seedData.stream()
                .map(seed -> {
                    Medicine existing = existingByName.get(seed.getName().toLowerCase());
                    if (existing == null) {
                        return seed;
                    }
                    existing.setUnit(seed.getUnit());
                    existing.setStockQuantity(seed.getStockQuantity());
                    existing.setPrice(seed.getPrice());
                    existing.setDescription(seed.getDescription());
                    return existing;
                })
                .toList();

        medicineRepository.saveAll(medicinesToSave);
        log.info("Seeded or updated {} medicines", medicinesToSave.size());
    }

    private List<Medicine> medicineSeedData() {
        return List.of(
                medicine("Paralmax 500mg", "Viên", 240, 550,
                        "Paracetamol 500mg giảm đau, hạ sốt"),
                medicine("Repamax 500mg", "Viên", 180, 400,
                        "Paracetamol 500mg giảm đau nhẹ đến vừa, hạ sốt"),
                medicine("Loratadine 10mg", "Viên", 120, 2000,
                        "Thuốc kháng histamin giảm triệu chứng dị ứng"),
                medicine("Cetirizine 10mg", "Viên", 120, 1800,
                        "Thuốc kháng histamin dùng trong viêm mũi dị ứng, mề đay"),
                medicine("Amlodipine 5mg", "Viên", 150, 2500,
                        "Thuốc điều trị tăng huyết áp, đau thắt ngực ổn định"),

                medicine("Natri Clorid 0.9% Traphaco 10ml", "Chai", 90, 4000,
                        "Dung dịch nhỏ mắt, nhỏ mũi, rửa mắt mũi"),
                medicine("Natri Clorid 0.9% Nam Hà 10ml", "Chai", 90, 4000,
                        "Dung dịch nhỏ mắt, nhỏ mũi hỗ trợ vệ sinh mắt mũi"),
                medicine("Natri Clorid 0.9% Haipharco 10ml", "Chai", 100, 3000,
                        "Dung dịch nhỏ mắt, nhỏ mũi giảm khô mắt, nghẹt mũi"),
                medicine("Natri Clorid 0.9% Pharmedic 500ml", "Chai", 40, 14000,
                        "Dung dịch dùng ngoài vệ sinh răng miệng, họng, vết thương"),
                medicine("Nước muối Vĩnh Phúc Smiles 600ml", "Chai", 45, 10000,
                        "Dung dịch súc miệng, súc họng natri clorid 0.9%"),

                medicine("Oresol cam", "Gói", 120, 1500,
                        "Bù nước và điện giải khi mất nước do tiêu chảy, sốt cao"),
                medicine("Smecta 3g", "Gói", 80, 4500,
                        "Diosmectite hỗ trợ điều trị tiêu chảy cấp và mạn tính"),
                medicine("Hapacol 150mg", "Gói", 100, 2500,
                        "Paracetamol dạng bột pha uống dùng hạ sốt, giảm đau cho trẻ em"),
                medicine("Bột Berberin", "Gói", 90, 2000,
                        "Hỗ trợ giảm rối loạn tiêu hóa theo hướng dẫn sử dụng"),
                medicine("Men vi sinh Enterogermina", "Gói", 60, 9000,
                        "Bào tử lợi khuẩn hỗ trợ cân bằng hệ vi sinh đường ruột"),

                medicine("Eugica", "Hộp", 25, 55000,
                        "Viên nang mềm hỗ trợ giảm ho, đau họng, sổ mũi"),
                medicine("Decolgen Forte", "Hộp", 30, 65000,
                        "Thuốc giảm triệu chứng cảm cúm, nghẹt mũi, đau đầu"),
                medicine("Salonpas", "Hộp", 40, 36000,
                        "Miếng dán giảm đau cơ, đau vai gáy, đau lưng"),
                medicine("Hoạt huyết dưỡng não", "Hộp", 24, 78000,
                        "Sản phẩm hỗ trợ tuần hoàn máu não"),
                medicine("Vitamin C 500mg", "Hộp", 35, 45000,
                        "Bổ sung vitamin C, hỗ trợ tăng sức đề kháng"),

                medicine("Ventolin Nebules 2.5mg", "Ống", 80, 9000,
                        "Salbutamol khí dung hỗ trợ điều trị co thắt phế quản"),
                medicine("Pulmicort Respules 0.5mg/2ml", "Ống", 60, 18000,
                        "Budesonide khí dung dùng theo chỉ định trong bệnh hô hấp"),
                medicine("Nước cất pha tiêm 5ml", "Ống", 120, 1500,
                        "Dung môi pha tiêm vô khuẩn"),
                medicine("Glucose 30% 10ml", "Ống", 80, 3000,
                        "Dung dịch glucose ưu trương dùng theo chỉ định y tế"),
                medicine("Vitamin B1 100mg/2ml", "Ống", 90, 2500,
                        "Dung dịch tiêm thiamin dùng theo chỉ định y tế")
        );
    }

    private Medicine medicine(String name, String unit, int stockQuantity, long price, String description) {
        return Medicine.builder()
                .name(name)
                .unit(unit)
                .stockQuantity(stockQuantity)
                .price(BigDecimal.valueOf(price))
                .description(description)
                .build();
    }
}
