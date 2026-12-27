package com.college.loans.service;

import com.college.loans.dto.response.DueLoanResponse;
import com.college.loans.dto.response.NotificationResponse;
import com.college.loans.entity.ItemCondition;
import com.college.loans.entity.Loan;
import com.college.loans.entity.Notification;
import com.college.loans.entity.NotificationType;
import com.college.loans.entity.ReturnRecord;
import com.college.loans.repository.LoanRepository;
import com.college.loans.repository.NotificationRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * U3, S1.3, S2.3: messages to students. They are saved and shown on the student's screen.
 * Sending them by e-mail as well needs a mail account of the college, so it is not part of this version.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NotificationRepository notificationRepository;
    private final LoanRepository loanRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<NotificationResponse> getForUser(Long userId) {
        return notificationRepository.findByLoanStudentUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    /** For the manager: who returns tomorrow and who is late. */
    @Transactional(readOnly = true)
    public List<DueLoanResponse> getDue() {
        LocalDate today = LocalDate.now(clock);
        return loanRepository.findDue(today, today.plusDays(1)).stream()
                .map(loan -> new DueLoanResponse(loan.getId(), dueType(loan, today),
                        loan.getStudent().getUser().getFullName(), loan.getStudent().getUser().getEmail(),
                        loan.getItem().getName(), loan.getItem().getBarcode(), loan.getReturnDate()))
                .toList();
    }

    /** U3: a reminder one day before, and a notice on every late day. Running it twice in a day adds nothing. */
    public int sendDailyReminders() {
        LocalDate today = LocalDate.now(clock);
        int sent = 0;
        for (Loan loan : loanRepository.findDue(today, today.plusDays(1))) {
            NotificationType type = dueType(loan, today);
            if (!notificationRepository.existsByLoanIdAndTypeAndCreatedAtGreaterThanEqual(
                    loan.getId(), type, today.atStartOfDay())) {
                save(loan, type, dueMessage(loan, type));
                sent++;
            }
        }
        return sent;
    }

    public void sendCancelled(Loan loan) {
        save(loan, NotificationType.CANCELLED, "ההזמנה של " + loan.getItem().getName() + " ל-"
                + DATE.format(loan.getPickupDate()) + " בוטלה כי הפריט לא נאסף");
    }

    public void sendReturnReceipt(ReturnRecord returnRecord) {
        String description = returnRecord.getDescription() == null ? "" : " (" + returnRecord.getDescription() + ")";
        save(returnRecord.getLoan(), NotificationType.RETURN_RECEIPT, "ההחזרה של "
                + returnRecord.getLoan().getItem().getName() + " נרשמה. מצב הפריט: "
                + inHebrew(returnRecord.getCondition()) + description);
    }

    private void save(Loan loan, NotificationType type, String message) {
        notificationRepository.save(new Notification(loan, type, message, LocalDateTime.now(clock)));
    }

    private static NotificationType dueType(Loan loan, LocalDate today) {
        return loan.isOverdue(today) ? NotificationType.OVERDUE : NotificationType.REMINDER;
    }

    private static String dueMessage(Loan loan, NotificationType type) {
        String item = loan.getItem().getName();
        String date = DATE.format(loan.getReturnDate());
        if (type == NotificationType.OVERDUE) {
            return "הפריט " + item + " היה צריך לחזור ב-" + date + ". עד שיוחזר אי אפשר להזמין ציוד חדש";
        }
        return "תזכורת: מחר (" + date + ") מחזירים את " + item;
    }

    private static String inHebrew(ItemCondition condition) {
        return switch (condition) {
            case OK -> "תקין";
            case MINOR_DEFECT -> "פגם קל";
            case DAMAGED -> "נזק";
            case MISSING_ACCESSORY -> "חסר אביזר";
        };
    }
}
