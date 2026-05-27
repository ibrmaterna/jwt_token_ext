package com.example.consumer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jwt-push")
public class JwtPushController {

    @PostMapping
    public ResponseEntity<Void> receiveJwt(@RequestParam("correlationId") String correlationId,
                                           @RequestBody String jwt) {
        System.out.println("CorrelationId: " + correlationId);
        System.out.println("Received JWT: " + jwt);

        // pendingRequests.get(correlationId).complete(jwt);

        return ResponseEntity.ok().build();
    }
}