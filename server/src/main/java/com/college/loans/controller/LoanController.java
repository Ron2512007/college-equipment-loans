package com.college.loans.controller;

import com.college.loans.dto.request.NewLoanRequest;
import com.college.loans.dto.request.PickupRequest;
import com.college.loans.dto.request.ReturnRequest;
import com.college.loans.dto.response.CancelledResponse;
import com.college.loans.dto.response.LoanResponse;
import com.college.loans.security.LoggedInUser;
import com.college.loans.service.LoanService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The student and the manager are always taken from the login, never from the request body. */
@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    public List<LoanResponse> getLoans(@RequestParam(required = false) Long studentId,
                                       @AuthenticationPrincipal LoggedInUser user) {
        return loanService.getLoans(studentId, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse book(@Valid @RequestBody NewLoanRequest request, @AuthenticationPrincipal LoggedInUser user) {
        return loanService.book(request, user.id());
    }

    @PostMapping("/pickup")
    public LoanResponse pickup(@Valid @RequestBody PickupRequest request, @AuthenticationPrincipal LoggedInUser user) {
        return loanService.pickup(request, user.id());
    }

    @PostMapping("/{id}/return")
    public LoanResponse giveBack(@PathVariable Long id, @Valid @RequestBody ReturnRequest request,
                                 @AuthenticationPrincipal LoggedInUser user) {
        return loanService.giveBack(id, request, user.id());
    }

    @PostMapping("/cancel-uncollected")
    public CancelledResponse cancelUncollected() {
        return new CancelledResponse(loanService.cancelUncollected());
    }
}
