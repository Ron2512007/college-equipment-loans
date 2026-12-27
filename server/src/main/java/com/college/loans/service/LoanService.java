package com.college.loans.service;

import com.college.loans.dto.request.NewLoanRequest;
import com.college.loans.dto.request.PickupRequest;
import com.college.loans.dto.request.ReturnRequest;
import com.college.loans.dto.response.LoanResponse;
import com.college.loans.entity.Item;
import com.college.loans.entity.ItemCondition;
import com.college.loans.entity.ItemStatus;
import com.college.loans.entity.Loan;
import com.college.loans.entity.LoanStatus;
import com.college.loans.entity.ReturnRecord;
import com.college.loans.entity.Role;
import com.college.loans.entity.Student;
import com.college.loans.entity.User;
import com.college.loans.exception.BadRequestException;
import com.college.loans.exception.ConflictException;
import com.college.loans.exception.NotFoundException;
import com.college.loans.repository.ItemRepository;
import com.college.loans.repository.LoanRepository;
import com.college.loans.repository.ReturnRecordRepository;
import com.college.loans.repository.StudentRepository;
import com.college.loans.repository.UserRepository;
import com.college.loans.security.LoggedInUser;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/** All the loan rules are here. The controller only passes requests in, and the database only stores the result. */
@Service
@RequiredArgsConstructor
@Transactional
public class LoanService {

    static final int MAX_LOAN_DAYS = 7;
    static final int MAX_ACTIVE_ITEMS = 3;
    static final LocalTime CLOSING_TIME = LocalTime.of(20, 0);
    private static final List<LoanStatus> ACTIVE = List.of(LoanStatus.AWAITING_PICKUP, LoanStatus.ON_LOAN);

    private final LoanRepository loanRepository;
    private final ItemRepository itemRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ReturnRecordRepository returnRecordRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final Clock clock;

    /**
     * U1, S1.2, U5: a student books an item.
     * The student and the item rows stay locked until the end, and READ_COMMITTED makes the checks see
     * what the previous booking just saved. Without this, two students could book the same item together.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public LoanResponse book(NewLoanRequest request, Long userId) {
        LocalDate today = LocalDate.now(clock);
        checkDates(request.pickupDate(), request.returnDate(), today);

        Student student = studentRepository.lockByUserId(userId)
                .orElseThrow(() -> new NotFoundException("הסטודנט לא נמצא"));
        checkStudentMayBook(student, today);

        Item item = itemRepository.lockById(request.itemId())
                .orElseThrow(() -> new NotFoundException("הפריט לא נמצא"));
        if (item.getStatus() != ItemStatus.OK) {
            throw new ConflictException("הפריט לא זמין (בבדיקה או הוצא משימוש)");
        }
        if (loanRepository.isItemTaken(item.getId(), request.pickupDate(), request.returnDate(), today)) {
            throw new ConflictException("הפריט כבר תפוס בתאריכים האלה");
        }

        Loan loan = loanRepository.save(new Loan(student, item, request.pickupDate(), request.returnDate()));
        auditService.record("loans", loan.getId(), "INSERT",
                "item=" + item.getBarcode() + ", " + loan.getPickupDate() + " - " + loan.getReturnDate());
        return LoanResponse.from(loan, today);
    }

    /** U2: a manager sees all the loans, a student only their own. */
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoans(Long studentId, LoggedInUser user) {
        Long wanted = studentId;
        if (user.role() == Role.STUDENT) {
            Long ownId = studentRepository.findByUserId(user.id())
                    .orElseThrow(() -> new NotFoundException("הסטודנט לא נמצא"))
                    .getId();
            if (studentId != null && !studentId.equals(ownId)) {
                throw new AccessDeniedException("A student may only see their own loans");
            }
            wanted = ownId;
        }
        LocalDate today = LocalDate.now(clock);
        return loanRepository.findWithDetails(wanted).stream().map(loan -> LoanResponse.from(loan, today)).toList();
    }

    /** S2.1: hand over an item, only when this student booked it for today. */
    public LoanResponse pickup(PickupRequest request, Long managerId) {
        LocalDate today = LocalDate.now(clock);
        Loan loan = loanRepository.findFirstByItemBarcodeAndStudentNationalIdAndStatusAndPickupDate(
                        request.barcode().trim(), request.nationalId().trim(), LoanStatus.AWAITING_PICKUP, today)
                .orElseThrow(() -> new NotFoundException("אין הזמנה תואמת להיום עבור הפריט והסטודנט האלה"));
        if (loan.getItem().getStatus() != ItemStatus.OK) {
            throw new ConflictException("אי אפשר למסור את הפריט: הוא בבדיקה או הוצא משימוש");
        }

        loan.setStatus(LoanStatus.ON_LOAN);
        loan.setPickedUpAt(LocalDateTime.now(clock));
        loan.setPickedUpBy(findManager(managerId));
        auditService.record("loans", loan.getId(), "UPDATE", "AWAITING_PICKUP -> ON_LOAN");
        return LoanResponse.from(loan, today);
    }

    /** S2.2, S2.3: record how the item came back and update the loan, the item and the student. */
    public LoanResponse giveBack(Long loanId, ReturnRequest request, Long managerId) {
        String description = blankToNull(request.description());
        if (request.condition() != ItemCondition.OK && description == null) {
            throw new BadRequestException("כשהפריט לא תקין חובה לכתוב תיאור");
        }
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new NotFoundException("ההשאלה לא נמצאה"));
        if (loan.getStatus() != LoanStatus.ON_LOAN) {
            throw new ConflictException("הפריט לא מושאל כרגע");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        ReturnRecord returnRecord = returnRecordRepository.save(new ReturnRecord(
                loan, request.condition(), description, blankToNull(request.photoUrl()), findManager(managerId), now));
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnedAt(now);

        Item item = loan.getItem();
        if (item.getStatus() != ItemStatus.RETIRED) {
            item.setStatus(request.condition() == ItemCondition.OK ? ItemStatus.OK : ItemStatus.IN_INSPECTION);
        }

        notificationService.sendReturnReceipt(returnRecord);
        auditService.record("loans", loanId, "UPDATE", "ON_LOAN -> RETURNED, condition=" + request.condition());
        return LoanResponse.from(loan, now.toLocalDate());
    }

    /** S1.3: cancel bookings that nobody collected. Today's bookings are cancelled only after closing time. */
    public int cancelUncollected() {
        LocalDateTime now = LocalDateTime.now(clock);
        boolean closed = !now.toLocalTime().isBefore(CLOSING_TIME);
        LocalDate lastMissedDay = closed ? now.toLocalDate() : now.toLocalDate().minusDays(1);

        List<Loan> missed = loanRepository.findByStatusAndPickupDateLessThanEqual(
                LoanStatus.AWAITING_PICKUP, lastMissedDay);
        for (Loan loan : missed) {
            loan.setStatus(LoanStatus.CANCELLED_NOT_COLLECTED);
            notificationService.sendCancelled(loan);
            auditService.record("loans", loan.getId(), "UPDATE", "AWAITING_PICKUP -> CANCELLED_NOT_COLLECTED");
        }
        return missed.size();
    }

    private void checkDates(LocalDate pickup, LocalDate giveBack, LocalDate today) {
        if (pickup.isBefore(today)) {
            throw new BadRequestException("אי אפשר להזמין לתאריך שעבר");
        }
        if (giveBack.isBefore(pickup)) {
            throw new BadRequestException("תאריך ההחזרה לא יכול להיות לפני תאריך האיסוף");
        }
        if (ChronoUnit.DAYS.between(pickup, giveBack) > MAX_LOAN_DAYS) {
            throw new BadRequestException("אפשר לשאול לכל היותר " + MAX_LOAN_DAYS + " ימים");
        }
    }

    private void checkStudentMayBook(Student student, LocalDate today) {
        if (student.isBlocked()) {
            throw new ConflictException("הסטודנט חסום להשאלות");
        }
        if (loanRepository.existsByStudentIdAndStatusAndReturnDateBefore(student.getId(), LoanStatus.ON_LOAN, today)) {
            throw new ConflictException("יש השאלה באיחור. צריך להחזיר אותה לפני הזמנה חדשה");
        }
        if (loanRepository.countByStudentIdAndStatusIn(student.getId(), ACTIVE) >= MAX_ACTIVE_ITEMS) {
            throw new ConflictException("אפשר להחזיק עד " + MAX_ACTIVE_ITEMS + " פריטים בו-זמנית");
        }
    }

    private User findManager(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("המנהל לא נמצא"));
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
