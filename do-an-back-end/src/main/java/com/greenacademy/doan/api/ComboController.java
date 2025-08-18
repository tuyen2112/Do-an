package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.ComboRequest;
import com.greenacademy.doan.model.response.ComboResponse;
import com.greenacademy.doan.service.ComboService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/combos")
@RequiredArgsConstructor
public class ComboController {

    private final ComboService comboService;

    // =============== PUBLIC ENDPOINTS ===============

    @GetMapping
    public ResponseEntity<Page<ComboResponse>> getAllCombos(Pageable pageable) {
        try {
            return ResponseEntity.ok(comboService.getAllCombos(pageable));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComboResponse> getComboById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(comboService.getComboById(id));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // =============== ADMIN-ONLY ENDPOINTS ===============

    @PostMapping
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<ComboResponse> createCombo(@Valid @RequestBody ComboRequest request) {
        try {
            return new ResponseEntity<>(comboService.createCombo(request), HttpStatus.CREATED);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<ComboResponse> updateCombo(@PathVariable Integer id, @Valid @RequestBody ComboRequest request) {
        try {
            return ResponseEntity.ok(comboService.updateCombo(id, request));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> deleteCombo(@PathVariable Integer id) {
        try {
            comboService.deleteCombo(id);
            return ResponseEntity.noContent().build();
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}