package com.college.loans.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.college.loans.dto.request.NewLoanRequest;
import com.college.loans.exception.ConflictException;
import com.college.loans.repository.ItemRepository;
import com.college.loans.repository.UserRepository;
import com.college.loans.service.LoanService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Its own database, because the bookings here are really saved. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:race;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
@ActiveProfiles({"demo", "test"})
class BookingRaceTest {

    @Autowired private LoanService loanService;
    @Autowired private ItemRepository items;
    @Autowired private UserRepository users;
    @Autowired private Clock clock;

    @Test
    @DisplayName("Four students book the same item at the same moment: exactly one succeeds")
    void onlyOneBookingWins() throws Exception {
        Long itemId = items.findByBarcode("LAP-004").orElseThrow().getId();
        LocalDate tomorrow = LocalDate.now(clock).plusDays(1);
        NewLoanRequest request = new NewLoanRequest(itemId, tomorrow, tomorrow.plusDays(2));
        List<String> names = List.of("roi.gabay", "maya.mizrahi", "daniel.peretz", "omer.avraham");

        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(names.size())) {
            for (String name : names) {
                Long userId = users.findByEmail(name + "@student.college.ac.il").orElseThrow().getId();
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        loanService.book(request, userId);
                        return true;
                    } catch (ConflictException e) {
                        return false;
                    }
                }));
            }
            start.countDown();
        }

        int booked = 0;
        for (Future<Boolean> result : results) {
            booked += result.get() ? 1 : 0;
        }
        assertThat(booked).isEqualTo(1);
    }
}
