
package com.shopsphere.order.controller;

import com.shopsphere.order.security.AuthenticatedUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/orders/test")
    public String test(
            @AuthenticationPrincipal AuthenticatedUser user) {

        return "Authenticated customer ID: " + user.userId()
                + ", Email: " + user.email();
    }
}
