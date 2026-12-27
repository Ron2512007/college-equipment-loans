package com.college.loans.config;

import com.college.loans.entity.Category;
import com.college.loans.entity.Item;
import com.college.loans.entity.ItemCondition;
import com.college.loans.entity.ItemStatus;
import com.college.loans.entity.Loan;
import com.college.loans.entity.LoanStatus;
import com.college.loans.entity.ReturnRecord;
import com.college.loans.entity.Role;
import com.college.loans.entity.Student;
import com.college.loans.entity.User;
import com.college.loans.repository.CategoryRepository;
import com.college.loans.repository.ItemRepository;
import com.college.loans.repository.LoanRepository;
import com.college.loans.repository.ReturnRecordRepository;
import com.college.loans.repository.StudentRepository;
import com.college.loans.repository.UserRepository;
import com.college.loans.service.NotificationService;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Demo data, only in the "demo" profile. The dates are relative to today, so every case works on any day.
 * It saves through the repositories and not through LoanService, because it needs loans that began in the past.
 */
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {

    /** One password for all the demo users. database/2-mock-data.sql uses the same one. */
    public static final String PASSWORD = "Demo2026!";

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final LoanRepository loanRepository;
    private final ReturnRecordRepository returnRecordRepository;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Override
    @Transactional
    public void run(String... args) {
        String hash = passwordEncoder.encode(PASSWORD);

        User manager = userRepository.save(new User("warehouse@college.ac.il", hash, "יוסי מנהל המחסן", Role.WAREHOUSE_MANAGER));
        userRepository.save(new User("admin@college.ac.il", hash, "רונית מנהלת המערכת", Role.ADMIN));

        Student noa = student(hash, "noa.cohen", "נועה כהן", "200000017");
        Student itay = student(hash, "itay.levi", "איתי לוי", "200000025");
        Student maya = student(hash, "maya.mizrahi", "מאיה מזרחי", "200000033");
        Student daniel = student(hash, "daniel.peretz", "דניאל פרץ", "200000041");
        Student shira = student(hash, "shira.biton", "שירה ביטון", "200000058");
        Student omer = student(hash, "omer.avraham", "עומר אברהם", "200000066");
        Student yael = student(hash, "yael.dahan", "יעל דהן", "200000074");
        Student ori = student(hash, "ori.azulay", "אורי אזולאי", "200000082");
        Student tamar = student(hash, "tamar.friedman", "תמר פרידמן", "200000090");
        student(hash, "roi.gabay", "רועי גבאי", "200000108");
        tamar.setBlocked(true);

        Category laptops = categoryRepository.save(new Category("מחשב נייד"));
        Category cameras = categoryRepository.save(new Category("מצלמה"));
        Category tripods = categoryRepository.save(new Category("חצובה"));
        Category projectors = categoryRepository.save(new Category("מקרן"));
        Category audio = categoryRepository.save(new Category("ציוד שמע"));
        Category measuring = categoryRepository.save(new Category("ציוד מדידה"));
        Category kits = categoryRepository.save(new Category("ערכת פיתוח"));
        Category tablets = categoryRepository.save(new Category("טאבלט"));
        Category other = categoryRepository.save(new Category("אחר"));

        item("LAP-001", "Dell Latitude 5440", laptops);
        item("LAP-002", "Dell Latitude 5440", laptops);
        Item lap3 = item("LAP-003", "Lenovo ThinkPad E14", laptops);
        item("LAP-004", "Lenovo ThinkPad E14", laptops);
        item("LAP-005", "MacBook Air M2", laptops);
        item("CAM-001", "Canon EOS 250D", cameras);
        Item cam2 = item("CAM-002", "Sony ZV-E10", cameras);
        Item cam3 = item("CAM-003", "GoPro HERO12", cameras);
        item("TRI-001", "Manfrotto Compact", tripods);
        item("TRI-002", "Manfrotto Befree", tripods);
        Item prj1 = item("PRJ-001", "Epson EB-W51", projectors);
        item("PRJ-002", "BenQ MW560", projectors);
        Item aud1 = item("AUD-001", "מיקרופון אלחוטי Rode Wireless GO II", audio);
        item("AUD-002", "רמקול נייד JBL Charge 5", audio);
        Item mes1 = item("MES-001", "מולטימטר Fluke 117", measuring);
        Item mes2 = item("MES-002", "אוסצילוסקופ Rigol DS1054Z", measuring);
        item("MES-003", "ספק כוח מעבדתי Korad KA3005D", measuring);
        Item dev1 = item("DEV-001", "ערכת Arduino Uno Starter", kits);
        item("DEV-002", "ערכת Arduino Uno Starter", kits);
        Item dev3 = item("DEV-003", "Raspberry Pi 5 Kit", kits);
        Item tab1 = item("TAB-001", "iPad 10th Gen", tablets);
        item("TAB-002", "Samsung Galaxy Tab S9 FE", tablets);
        item("OTH-001", "כבל HDMI 5 מטר", other);
        item("OTH-002", "מפצל USB-C", other).setStatus(ItemStatus.RETIRED);

        handedOver(booking(noa, lap3, -5, 1), manager);      // returns tomorrow: reminder
        handedOver(booking(itay, cam2, -7, -2), manager);    // late: overdue notice, may not book
        Loan mayaLoan = handedOver(booking(maya, cam3, -10, -6), manager);
        Loan danielLoan = handedOver(booking(daniel, prj1, -9, -4), manager);
        booking(shira, tab1, 0, 3);                          // waits for pickup today
        booking(omer, dev1, 2, 5);
        booking(yael, aud1, -1, 2);                          // not collected yesterday: will be cancelled
        booking(ori, mes1, 3, 6);                            // Ori holds three active items: the maximum
        booking(ori, mes2, 3, 6);
        booking(ori, dev3, 3, 6);

        returned(mayaLoan, ItemCondition.OK, null, manager);
        returned(danielLoan, ItemCondition.DAMAGED, "העדשה של המקרן סדוקה, כבל החשמל תקין", manager);
        notificationService.sendDailyReminders();
    }

    private Student student(String hash, String mailName, String fullName, String nationalId) {
        User user = userRepository.save(new User(mailName + "@student.college.ac.il", hash, fullName, Role.STUDENT));
        return studentRepository.save(new Student(user, nationalId));
    }

    private Item item(String barcode, String name, Category category) {
        return itemRepository.save(new Item(barcode, name, category));
    }

    private Loan booking(Student student, Item item, int pickupInDays, int returnInDays) {
        LocalDate today = LocalDate.now(clock);
        return loanRepository.save(new Loan(student, item, today.plusDays(pickupInDays), today.plusDays(returnInDays)));
    }

    private Loan handedOver(Loan loan, User manager) {
        loan.setStatus(LoanStatus.ON_LOAN);
        loan.setPickedUpAt(loan.getPickupDate().atTime(9, 30));
        loan.setPickedUpBy(manager);
        return loan;
    }

    private void returned(Loan loan, ItemCondition condition, String description, User manager) {
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnedAt(loan.getReturnDate().atTime(12, 0));
        loan.getItem().setStatus(condition == ItemCondition.OK ? ItemStatus.OK : ItemStatus.IN_INSPECTION);
        notificationService.sendReturnReceipt(returnRecordRepository.save(
                new ReturnRecord(loan, condition, description, null, manager, loan.getReturnedAt())));
    }
}
