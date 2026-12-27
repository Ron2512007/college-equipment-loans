package com.college.loans.controller;

import com.college.loans.dto.response.DueLoanResponse;
import com.college.loans.dto.response.NotificationResponse;
import com.college.loans.security.LoggedInUser;
import com.college.loans.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/mine")
    public List<NotificationResponse> getMine(@AuthenticationPrincipal LoggedInUser user) {
        return notificationService.getForUser(user.id());
    }

    @GetMapping("/due")
    public List<DueLoanResponse> getDue() {
        return notificationService.getDue();
    }
}
