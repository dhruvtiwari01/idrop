package com.idrop.controller;

import com.idrop.entity.Rider;
import com.idrop.service.RiderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riders")
@CrossOrigin("*")
public class RiderController {

    @Autowired
    private RiderService riderService;

    @PostMapping("/register")
    public Rider registerRider(@RequestBody Rider rider) {

        return riderService.registerRider(rider);
    }

    @GetMapping("/pending")
    public List<Rider> getPendingRiders() {

        return riderService.getPendingRiders();
    }

    @PutMapping("/{id}/approve")
    public Rider approveRider(@PathVariable Long id) {

        return riderService.approveRider(id);
    }
}
