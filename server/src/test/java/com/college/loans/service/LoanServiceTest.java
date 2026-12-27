package com.college.loans.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.college.loans.dto.request.NewLoanRequest;
import com.college.loans.dto.request.PickupRequest;
import com.college.loans.dto.request.ReturnRequest;
import com.college.loans.dto.response.LoanResponse;
import com.college.loans.entity.Category;
import com.college.loans.entity.Item;
import com.college.loans.entity.ItemCondition;
import com.college.loans.entity.ItemStatus;
import com.college.loans.entity.Loan;
import com.college.loans.entity.LoanStatus;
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
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

/** The loan rules alone: no server and no database. "Today" is always 20/12/2026. */
@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Jerusalem");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);
    private static final Long STUDENT_USER = 1L;
    private static final Long STUDENT_ID = 10L;
    private static final Long MANAGER = 2L;
    private static final Long ITEM_ID = 100L;
    private static final Long LOAN_ID = 1000L;

    @Mock private LoanRepository loans;
    @Mock private ItemRepository items;
    @Mock private StudentRepository students;
    @Mock private UserRepository users;
    @Mock private ReturnRecordRepository returns;
    @Mock private NotificationService notifications;
    @Mock private AuditService audit;

    private LoanService service;
    private Student student;
    private User manager;
    private Item item;

    @BeforeEach
    void setUp() {
        service = serviceAt(TODAY.atTime(10, 0));

        student = new Student(new User("roi@student.college.ac.il", "hash", "רועי", Role.STUDENT), "200000108");
        student.setId(STUDENT_ID);
        manager = new User("warehouse@college.ac.il", "hash", "יוסי", Role.WAREHOUSE_MANAGER);
        item = new Item("LAP-004", "Lenovo ThinkPad E14", new Category("מחשב נייד"));
        item.setId(ITEM_ID);

        lenient().when(students.lockByUserId(STUDENT_USER)).thenReturn(Optional.of(student));
        lenient().when(items.lockById(ITEM_ID)).thenReturn(Optional.of(item));
        lenient().when(users.findById(MANAGER)).thenReturn(Optional.of(manager));
        lenient().when(loans.save(any(Loan.class))).thenAnswer(call -> call.getArgument(0));
        lenient().when(returns.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    // ---------- booking ----------

    @Test
    @DisplayName("S1.2: a valid booking is saved and waits for pickup")
    void booksItem() {
        LoanResponse loan = book(1, 3);

        assertThat(loan.status()).isEqualTo(LoanStatus.AWAITING_PICKUP);
        assertThat(loan.barcode()).isEqualTo("LAP-004");
        verify(loans).save(any(Loan.class));
    }

    @Test
    @DisplayName("S1.2: exactly 7 days is allowed")
    void allowsSevenDays() {
        assertThat(book(1, 8).status()).isEqualTo(LoanStatus.AWAITING_PICKUP);
    }

    @Test
    @DisplayName("S1.2: 8 days is rejected")
    void rejectsEightDays() {
        assertThatThrownBy(() -> book(1, 9)).isInstanceOf(BadRequestException.class).hasMessageContaining("7 ימים");
        verify(loans, never()).save(any());
    }

    @Test
    @DisplayName("Return before pickup is rejected")
    void rejectsReversedDates() {
        assertThatThrownBy(() -> book(3, 1)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("A pickup date in the past is rejected")
    void rejectsPastDate() {
        assertThatThrownBy(() -> book(-1, 1)).isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("S1.2: a fourth active item is rejected")
    void rejectsFourthItem() {
        when(loans.countByStudentIdAndStatusIn(anyLong(), any())).thenReturn(3L);

        assertThatThrownBy(() -> book(1, 3)).isInstanceOf(ConflictException.class).hasMessageContaining("3 פריטים");
    }

    @Test
    @DisplayName("S1.2: a third active item is still allowed")
    void allowsThirdItem() {
        when(loans.countByStudentIdAndStatusIn(anyLong(), any())).thenReturn(2L);

        assertThat(book(1, 3).status()).isEqualTo(LoanStatus.AWAITING_PICKUP);
    }

    @Test
    @DisplayName("S1.1: overlapping dates are rejected")
    void rejectsOverlap() {
        when(loans.isItemTaken(ITEM_ID, TODAY.plusDays(1), TODAY.plusDays(3), TODAY)).thenReturn(true);

        assertThatThrownBy(() -> book(1, 3)).isInstanceOf(ConflictException.class).hasMessageContaining("תפוס");
    }

    @Test
    @DisplayName("S1.1: an item in inspection cannot be booked")
    void rejectsItemInInspection() {
        item.setStatus(ItemStatus.IN_INSPECTION);

        assertThatThrownBy(() -> book(1, 3)).isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("U5: a blocked student cannot book")
    void rejectsBlockedStudent() {
        student.setBlocked(true);

        assertThatThrownBy(() -> book(1, 3)).isInstanceOf(ConflictException.class).hasMessageContaining("חסום");
    }

    @Test
    @DisplayName("U5: a student with a late loan cannot book")
    void rejectsLateStudent() {
        when(loans.existsByStudentIdAndStatusAndReturnDateBefore(STUDENT_ID, LoanStatus.ON_LOAN, TODAY)).thenReturn(true);

        assertThatThrownBy(() -> book(1, 3)).isInstanceOf(ConflictException.class).hasMessageContaining("באיחור");
    }

    @Test
    @DisplayName("Booking an item that does not exist is 'not found'")
    void rejectsUnknownItem() {
        when(items.lockById(ITEM_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> book(1, 3)).isInstanceOf(NotFoundException.class);
    }

    // ---------- pickup ----------

    @Test
    @DisplayName("S2.1: pickup records the time and the manager")
    void picksUp() {
        Loan loan = loan(LoanStatus.AWAITING_PICKUP);
        when(loans.findFirstByItemBarcodeAndStudentNationalIdAndStatusAndPickupDate(
                "LAP-004", "200000108", LoanStatus.AWAITING_PICKUP, TODAY)).thenReturn(Optional.of(loan));

        service.pickup(new PickupRequest(" LAP-004 ", "200000108"), MANAGER);

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ON_LOAN);
        assertThat(loan.getPickedUpBy()).isSameAs(manager);
        assertThat(loan.getPickedUpAt()).isEqualTo(TODAY.atTime(10, 0));
    }

    @Test
    @DisplayName("S2.1: no booking for today means nothing is handed over")
    void rejectsPickupWithoutBooking() {
        assertThatThrownBy(() -> service.pickup(new PickupRequest("LAP-004", "200000108"), MANAGER))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- return ----------

    @Test
    @DisplayName("S2.3: returned in good condition: the item is free again and the student gets a receipt")
    void returnsGoodItem() {
        Loan loan = loan(LoanStatus.ON_LOAN);

        service.giveBack(LOAN_ID, new ReturnRequest(ItemCondition.OK, null, null), MANAGER);

        assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(item.getStatus()).isEqualTo(ItemStatus.OK);
        verify(notifications).sendReturnReceipt(any());
    }

    @Test
    @DisplayName("S2.3: returned damaged: the item goes to inspection")
    void returnsDamagedItem() {
        loan(LoanStatus.ON_LOAN);

        service.giveBack(LOAN_ID, new ReturnRequest(ItemCondition.DAMAGED, "המסך סדוק", null), MANAGER);

        assertThat(item.getStatus()).isEqualTo(ItemStatus.IN_INSPECTION);
    }

    @Test
    @DisplayName("S2.2: damaged without a description is rejected and nothing changes")
    void rejectsDamageWithoutDescription() {
        Loan loan = loan(LoanStatus.ON_LOAN);

        assertThatThrownBy(() -> service.giveBack(LOAN_ID, new ReturnRequest(ItemCondition.DAMAGED, "  ", null), MANAGER))
                .isInstanceOf(BadRequestException.class);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ON_LOAN);
    }

    @Test
    @DisplayName("Returning the same loan twice is rejected")
    void rejectsSecondReturn() {
        loan(LoanStatus.RETURNED);

        assertThatThrownBy(() -> service.giveBack(LOAN_ID, new ReturnRequest(ItemCondition.OK, null, null), MANAGER))
                .isInstanceOf(ConflictException.class);
    }

    // ---------- bookings that were not collected ----------

    @Test
    @DisplayName("S1.3: before closing time only earlier days are cancelled")
    void keepsTodaysBookingsBeforeClosing() {
        service.cancelUncollected();

        verify(loans).findByStatusAndPickupDateLessThanEqual(LoanStatus.AWAITING_PICKUP, TODAY.minusDays(1));
    }

    @Test
    @DisplayName("S1.3: after closing time today's bookings are cancelled too")
    void cancelsTodaysBookingsAfterClosing() {
        Loan loan = loan(LoanStatus.AWAITING_PICKUP);
        when(loans.findByStatusAndPickupDateLessThanEqual(LoanStatus.AWAITING_PICKUP, TODAY)).thenReturn(List.of(loan));

        int cancelled = serviceAt(TODAY.atTime(20, 5)).cancelUncollected();

        assertThat(cancelled).isEqualTo(1);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.CANCELLED_NOT_COLLECTED);
        verify(notifications).sendCancelled(loan);
    }

    // ---------- privacy ----------

    @Test
    @DisplayName("N3: a student cannot read another student's loans")
    void studentSeesOnlyOwnLoans() {
        LoggedInUser user = new LoggedInUser(STUDENT_USER, "roi@student.college.ac.il", "hash", "רועי", Role.STUDENT);
        when(students.findByUserId(STUDENT_USER)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> service.getLoans(STUDENT_ID + 1, user)).isInstanceOf(AccessDeniedException.class);

        service.getLoans(null, user);
        verify(loans).findWithDetails(STUDENT_ID);
    }

    // ---------- helpers ----------

    private LoanResponse book(int pickupInDays, int returnInDays) {
        return service.book(
                new NewLoanRequest(ITEM_ID, TODAY.plusDays(pickupInDays), TODAY.plusDays(returnInDays)), STUDENT_USER);
    }

    private Loan loan(LoanStatus status) {
        Loan loan = new Loan(student, item, TODAY, TODAY.plusDays(3));
        loan.setId(LOAN_ID);
        loan.setStatus(status);
        lenient().when(loans.findById(LOAN_ID)).thenReturn(Optional.of(loan));
        return loan;
    }

    private LoanService serviceAt(LocalDateTime now) {
        return new LoanService(loans, items, students, users, returns, notifications, audit,
                Clock.fixed(now.atZone(ZONE).toInstant(), ZONE));
    }
}
