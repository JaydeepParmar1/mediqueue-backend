package com.mediqueue.mediqueue_backend;

import com.mediqueue.mediqueue_backend.entity.*;
import com.mediqueue.mediqueue_backend.entity.enums.*;
import com.mediqueue.mediqueue_backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final SpecializationRepository specRepo;
    private final DoctorRepository doctorRepo;
    private final DoctorScheduleRepository scheduleRepo;
    private final AppointmentRepository appointmentRepo;
    private final PaymentRepository paymentRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepo,
                      SpecializationRepository specRepo,
                      DoctorRepository doctorRepo,
                      DoctorScheduleRepository scheduleRepo,
                      AppointmentRepository appointmentRepo,
                      PaymentRepository paymentRepo,
                      PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.specRepo = specRepo;
        this.doctorRepo = doctorRepo;
        this.scheduleRepo = scheduleRepo;
        this.appointmentRepo = appointmentRepo;
        this.paymentRepo = paymentRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.existsByEmail("admin@mediqueue.com")) {
            return;
        }

        createUser("Clinic Admin", "admin@mediqueue.com", "9000000001", "admin123", Role.ADMIN, null);
        createUser("Neha Joshi", "reception@mediqueue.com", "9000000002", "reception123", Role.RECEPTIONIST, null);

        Specialization cardiology = createSpec("Cardiology");
        Specialization pediatrics = createSpec("Pediatrics");
        Specialization general = createSpec("General Medicine");
        Specialization orthopedics = createSpec("Orthopedics");
        Specialization dermatology = createSpec("Dermatology");
        Specialization ent = createSpec("ENT");
        Specialization gynecology = createSpec("Gynecology");

        Doctor doc1 = createDoctor(
                createUser("Dr. Rajesh Sharma", "sharma@mediqueue.com", "9000000003", "doctor123", Role.DOCTOR, null),
                14, "600.00", "101", Set.of(cardiology, general)
        );
        Doctor doc2 = createDoctor(
                createUser("Dr. Priya Mehta", "mehta@mediqueue.com", "9000000004", "doctor123", Role.DOCTOR, null),
                9, "500.00", "102", Set.of(pediatrics)
        );
        Doctor doc3 = createDoctor(
                createUser("Dr. Vikram Nair", "nair@mediqueue.com", "9000000005", "doctor123", Role.DOCTOR, null),
                11, "700.00", "103", Set.of(orthopedics)
        );
        Doctor doc4 = createDoctor(
                createUser("Dr. Ananya Kapoor", "kapoor@mediqueue.com", "9000000006", "doctor123", Role.DOCTOR, null),
                7, "550.00", "104", Set.of(dermatology)
        );
        Doctor doc5 = createDoctor(
                createUser("Dr. Suresh Iyer", "iyer@mediqueue.com", "9000000007", "doctor123", Role.DOCTOR, null),
                16, "450.00", "105", Set.of(ent, general)
        );
        Doctor doc6 = createDoctor(
                createUser("Dr. Kavita Rao", "rao@mediqueue.com", "9000000008", "doctor123", Role.DOCTOR, null),
                10, "650.00", "106", Set.of(gynecology)
        );

        List<DayOfWeek> allDays = List.of(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
        );
        List<DayOfWeek> monToSat = List.of(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
        );

        addSchedule(doc1, allDays, LocalTime.of(9, 0), LocalTime.of(22, 0), 15);
        addSchedule(doc2, monToSat, LocalTime.of(9, 0), LocalTime.of(22, 0), 15);
        addSchedule(doc3, monToSat, LocalTime.of(10, 0), LocalTime.of(21, 0), 20);
        addSchedule(doc4, monToSat, LocalTime.of(10, 0), LocalTime.of(20, 0), 15);
        addSchedule(doc5, allDays, LocalTime.of(9, 0), LocalTime.of(21, 0), 10);
        addSchedule(doc6, monToSat, LocalTime.of(9, 30), LocalTime.of(20, 30), 20);

        User p1 = createUser("Aarav Verma", "patient@mediqueue.com", "9000000011", "patient123", Role.PATIENT, LocalDate.of(1998, 5, 14));
        User p2 = createUser("Sneha Kulkarni", "sneha@mediqueue.com", "9000000012", "patient123", Role.PATIENT, LocalDate.of(1992, 11, 3));
        User p3 = createUser("Rohan Deshmukh", "rohan@mediqueue.com", "9000000013", "patient123", Role.PATIENT, LocalDate.of(1985, 2, 22));
        User p4 = createUser("Meera Krishnan", "meera@mediqueue.com", "9000000014", "patient123", Role.PATIENT, LocalDate.of(1960, 8, 19));
        User p5 = createUser("Aditya Bansal", "aditya@mediqueue.com", "9000000015", "patient123", Role.PATIENT, LocalDate.of(2001, 4, 7));
        User p6 = createUser("Pooja Malhotra", "pooja@mediqueue.com", "9000000016", "patient123", Role.PATIENT, LocalDate.of(1995, 9, 28));
        User p7 = createUser("Harshvardhan Rawat", "harsh@mediqueue.com", "9000000017", "patient123", Role.PATIENT, LocalDate.of(1958, 1, 12));
        User p8 = createUser("Ishita Sen", "ishita@mediqueue.com", "9000000018", "patient123", Role.PATIENT, LocalDate.of(2016, 6, 30));
        User p9 = createUser("Karan Gill", "karan@mediqueue.com", "9000000019", "patient123", Role.PATIENT, LocalDate.of(1989, 12, 5));
        User p10 = createUser("Divya Chauhan", "divya@mediqueue.com", "9000000020", "patient123", Role.PATIENT, LocalDate.of(1997, 3, 17));

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        createAppointment(p1, doc1, today, LocalTime.of(9, 0), LocalDateTime.of(today, LocalTime.of(9, 0)), 1, AppointmentType.BOOKED, AppointmentStatus.COMPLETED, 2, PaymentStatus.PAID);
        createAppointment(p2, doc1, today, LocalTime.of(9, 15), LocalDateTime.of(today, LocalTime.of(9, 15)), 2, AppointmentType.BOOKED, AppointmentStatus.COMPLETED, 2, PaymentStatus.PAID);
        createAppointment(p3, doc1, today, LocalTime.of(9, 30), LocalDateTime.of(today, LocalTime.of(9, 30)), 3, AppointmentType.BOOKED, AppointmentStatus.NO_SHOW, 2, PaymentStatus.PENDING);
        createAppointment(p5, doc1, today, LocalTime.of(9, 45), LocalDateTime.of(today, LocalTime.of(9, 45)), 4, AppointmentType.BOOKED, AppointmentStatus.CANCELLED, 2, PaymentStatus.PENDING);
        createAppointment(p4, doc1, today, LocalTime.of(10, 0), LocalDateTime.of(today, LocalTime.of(10, 0)), 5, AppointmentType.BOOKED, AppointmentStatus.IN_CONSULTATION, 2, PaymentStatus.PENDING);
        createAppointment(p7, doc1, today, null, now.minusMinutes(10), 6, AppointmentType.EMERGENCY, AppointmentStatus.IN_WAITING_ROOM, 1, PaymentStatus.PENDING);
        createAppointment(p6, doc1, today, LocalTime.of(10, 15), LocalDateTime.of(today, LocalTime.of(10, 15)), 7, AppointmentType.BOOKED, AppointmentStatus.IN_WAITING_ROOM, 2, PaymentStatus.PENDING);
        createAppointment(p9, doc1, today, LocalTime.of(10, 30), LocalDateTime.of(today, LocalTime.of(10, 30)), 8, AppointmentType.BOOKED, AppointmentStatus.IN_WAITING_ROOM, 2, PaymentStatus.PENDING);
        createAppointment(p10, doc1, today, null, now.minusMinutes(25), 9, AppointmentType.WALK_IN, AppointmentStatus.IN_WAITING_ROOM, 3, PaymentStatus.PENDING);
        createAppointment(p2, doc1, today, LocalTime.of(10, 45), LocalDateTime.of(today, LocalTime.of(10, 45)), 10, AppointmentType.BOOKED, AppointmentStatus.CHECKED_IN, 2, PaymentStatus.PENDING);
        createAppointment(p5, doc1, today, null, now.minusMinutes(5), 11, AppointmentType.WALK_IN, AppointmentStatus.CHECKED_IN, 3, PaymentStatus.PENDING);
        createAppointment(p1, doc1, today, LocalTime.of(20, 0), LocalDateTime.of(today, LocalTime.of(20, 0)), 12, AppointmentType.BOOKED, AppointmentStatus.BOOKED, 2, PaymentStatus.PENDING);
        createAppointment(p3, doc1, today, LocalTime.of(20, 30), LocalDateTime.of(today, LocalTime.of(20, 30)), 13, AppointmentType.BOOKED, AppointmentStatus.BOOKED, 2, PaymentStatus.PENDING);
        createAppointment(p6, doc1, today, LocalTime.of(21, 0), LocalDateTime.of(today, LocalTime.of(21, 0)), 14, AppointmentType.BOOKED, AppointmentStatus.BOOKED, 2, PaymentStatus.PENDING);

        createAppointment(p8, doc2, today, LocalTime.of(9, 30), LocalDateTime.of(today, LocalTime.of(9, 30)), 1, AppointmentType.BOOKED, AppointmentStatus.COMPLETED, 2, PaymentStatus.PAID);
        createAppointment(p6, doc2, today, LocalTime.of(10, 0), LocalDateTime.of(today, LocalTime.of(10, 0)), 2, AppointmentType.BOOKED, AppointmentStatus.IN_CONSULTATION, 2, PaymentStatus.PENDING);
        createAppointment(p10, doc2, today, null, now.minusMinutes(12), 3, AppointmentType.WALK_IN, AppointmentStatus.IN_WAITING_ROOM, 3, PaymentStatus.PENDING);
        createAppointment(p8, doc2, today, LocalTime.of(20, 15), LocalDateTime.of(today, LocalTime.of(20, 15)), 4, AppointmentType.BOOKED, AppointmentStatus.BOOKED, 2, PaymentStatus.PENDING);

        createAppointment(p3, doc3, today, LocalTime.of(10, 0), LocalDateTime.of(today, LocalTime.of(10, 0)), 1, AppointmentType.BOOKED, AppointmentStatus.COMPLETED, 2, PaymentStatus.PAID);
        createAppointment(p9, doc3, today, LocalTime.of(20, 0), LocalDateTime.of(today, LocalTime.of(20, 0)), 2, AppointmentType.BOOKED, AppointmentStatus.BOOKED, 2, PaymentStatus.PENDING);
    }

    private User createUser(String name, String email, String phone, String rawPassword, Role role, LocalDate dob) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setDateOfBirth(dob);
        return userRepo.save(u);
    }

    private Specialization createSpec(String name) {
        Specialization s = new Specialization();
        s.setName(name);
        return specRepo.save(s);
    }

    private Doctor createDoctor(User user, int experienceYears, String fee, String roomNo, Set<Specialization> specs) {
        Doctor d = new Doctor();
        d.setUser(user);
        d.setExperienceYears(experienceYears);
        d.setConsultationFee(new BigDecimal(fee));
        d.setRoomNo(roomNo);
        d.setSpecializations(specs);
        return doctorRepo.save(d);
    }

    private void addSchedule(Doctor doc, List<DayOfWeek> days, LocalTime start, LocalTime end, int slotMinutes) {
        for (DayOfWeek day : days) {
            DoctorSchedule s = new DoctorSchedule();
            s.setDoctor(doc);
            s.setDayOfWeek(day);
            s.setStartTime(start);
            s.setEndTime(end);
            s.setSlotMinutes(slotMinutes);
            scheduleRepo.save(s);
        }
    }

    private void createAppointment(User patient, Doctor doctor, LocalDate date, LocalTime slotTime,
                                   LocalDateTime effectiveTime, int token, AppointmentType type,
                                   AppointmentStatus status, int priorityRank, PaymentStatus paymentStatus) {
        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setAppointmentDate(date);
        appt.setSlotTime(slotTime);
        appt.setEffectiveTime(effectiveTime);
        appt.setTokenNumber(token);
        appt.setType(type);
        appt.setStatus(status);
        appt.setPriorityRank(priorityRank);
        appointmentRepo.save(appt);

        Payment payment = new Payment();
        payment.setAppointment(appt);
        payment.setAmount(doctor.getConsultationFee());
        payment.setStatus(paymentStatus);
        paymentRepo.save(payment);
    }
}