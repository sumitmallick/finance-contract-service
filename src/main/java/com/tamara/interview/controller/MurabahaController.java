package com.tamara.interview.controller;

import com.tamara.interview.dto.ApiResponse;
import com.tamara.interview.dto.MurabahaRequest;
import com.tamara.interview.dto.MurabahaResponse;
import com.tamara.interview.service.MurabahaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/murabaha")
@RequiredArgsConstructor
@Tag(name = "Murabaha Financing", description = "API for creating Murabaha repayment plans")
public class MurabahaController {

    private final MurabahaService murabahaService;

    @PostMapping("/repayment-plan")
    @Operation(summary = "Create a Murabaha repayment plan", 
               description = "Creates a repayment plan based on Murabaha financing model")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Repayment plan created successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid input parameters"
        )
    })
    public ResponseEntity<ApiResponse<MurabahaResponse>> createRepaymentPlan(
            @Valid @RequestBody MurabahaRequest request) {
        log.info("POST /api/v1/murabaha/repayment-plan - Customer: {}, Commodity: {}", 
                request.getCustomerId(), request.getCommodityType());
        
        MurabahaResponse response = murabahaService.createRepaymentPlan(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Repayment plan created successfully", response));
    }
}

