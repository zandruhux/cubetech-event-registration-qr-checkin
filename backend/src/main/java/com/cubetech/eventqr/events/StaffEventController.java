package com.cubetech.eventqr.events;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Staff only (everything under /api/staff needs a sign-in): the events staff can pick from. */
@RestController
@RequestMapping("/api/staff/events")
public class StaffEventController {

    private final EventService eventService;

    public StaffEventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<StaffEventResponse> listForStaff() {
        return eventService.listForStaff();
    }
}
