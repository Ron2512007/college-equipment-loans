package com.college.loans.repository;

import com.college.loans.entity.Loan;
import com.college.loans.entity.LoanStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    /** All the loans, or one student's when studentId is given. */
    @Query("""
            select l from Loan l
            join fetch l.student s join fetch s.user
            join fetch l.item
            left join fetch l.pickedUpBy
            where :studentId is null or s.id = :studentId
            order by l.pickupDate desc, l.id desc""")
    List<Loan> findWithDetails(Long studentId);

    long countByStudentIdAndStatusIn(Long studentId, Collection<LoanStatus> statuses);

    boolean existsByStudentIdAndStatusAndReturnDateBefore(Long studentId, LoanStatus status, LocalDate date);

    /** The same test as in ItemRepository.findAvailable, for one item. */
    @Query("""
            select count(l) > 0 from Loan l
            where l.item.id = :itemId
              and l.status in (LoanStatus.AWAITING_PICKUP, LoanStatus.ON_LOAN)
              and l.pickupDate <= :to
              and (l.returnDate >= :from or (l.status = LoanStatus.ON_LOAN and l.returnDate < :today))""")
    boolean isItemTaken(Long itemId, LocalDate from, LocalDate to, LocalDate today);

    Optional<Loan> findFirstByItemBarcodeAndStudentNationalIdAndStatusAndPickupDate(
            String barcode, String nationalId, LoanStatus status, LocalDate pickupDate);

    List<Loan> findByStatusAndPickupDateLessThanEqual(LoanStatus status, LocalDate date);

    /** U3: items that are still outside and must come back tomorrow, or are late. */
    @Query("""
            select l from Loan l
            join fetch l.student s join fetch s.user
            join fetch l.item
            where l.status = LoanStatus.ON_LOAN and (l.returnDate = :tomorrow or l.returnDate < :today)
            order by l.returnDate, l.id""")
    List<Loan> findDue(LocalDate today, LocalDate tomorrow);
}
