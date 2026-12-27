package com.college.loans.repository;

import com.college.loans.entity.Item;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Optional<Item> findByBarcode(String barcode);

    @Query("select i from Item i join fetch i.category c order by c.name, i.name, i.barcode")
    List<Item> findCatalog();

    /**
     * S1.1: items in status OK with no active loan in these dates.
     * An item that was not returned on time is still outside, so it is not free either.
     */
    @Query("""
            select i from Item i join fetch i.category c
            where i.status = ItemStatus.OK
              and (:categoryId is null or c.id = :categoryId)
              and not exists (
                  select 1 from Loan l
                  where l.item = i
                    and l.status in (LoanStatus.AWAITING_PICKUP, LoanStatus.ON_LOAN)
                    and l.pickupDate <= :to
                    and (l.returnDate >= :from or (l.status = LoanStatus.ON_LOAN and l.returnDate < :today)))
            order by c.name, i.name, i.barcode""")
    List<Item> findAvailable(LocalDate from, LocalDate to, Long categoryId, LocalDate today);

    /** Locks the item's row, so two students cannot book it for the same dates at the same moment. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Item i where i.id = :id")
    Optional<Item> lockById(Long id);
}
