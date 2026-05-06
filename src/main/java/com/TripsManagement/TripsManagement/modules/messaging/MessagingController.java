package com.TripsManagement.TripsManagement.modules.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook/whatsapp")
@RequiredArgsConstructor
public class MessagingController {

    private final WhatsAppCommandHandler handler;

    @PostMapping
    public void receiveMessage(@RequestParam String From,
                               @RequestParam String Body) {

        handler.handle(From, Body);
    }
}