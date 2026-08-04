package com.ikano.ikanotest.api;


import com.ikano.ikanotest.api.dto.*;
import com.ikano.ikanotest.service.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Log4j2
@RequestMapping("/api/registrations")
@Tag(name = "Registrations", description = "Manage the customer registration workflow")
public class RegistrationController {

    private final RegistrationService registerationService;

    public RegistrationController(RegistrationService registerationService) {
        this.registerationService = registerationService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a registration", description = "Returns the current state and version of a registration.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registration found"),
            @ApiResponse(responseCode = "404", description = "Registration not found")
    })
    public RegisterationResponseDto getRegisteration(@PathVariable UUID id){
        return registerationService.getRegisteration(id);
    }

    @PostMapping("/{registrationId}/initiate")
    @Operation(summary = "Initiate a registration", description = "Creates a registration in the STARTED state.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registration initiated"),
            @ApiResponse(responseCode = "409", description = "Idempotency key conflicts with another request")
    })
    public RegisterationResponseDto register(
            @PathVariable UUID registrationId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody RegisterRequestDto requestDto){
        return registerationService.initiate(registrationId,idempotencyKey,requestDto);
    }

    @PutMapping("/{registrationId}/individual-information")
    @Operation(
            summary = "Submit individual information",
            description = "Validates personal information using the policy selected for the registration country and customer type.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Individual information accepted"),
            @ApiResponse(responseCode = "400", description = "Individual information failed validation"),
            @ApiResponse(responseCode = "404", description = "Registration not found"),
            @ApiResponse(responseCode = "409", description = "Idempotency key conflict")
    })
    public ResponseEntity<RegisterationResponseDto> submitIndividualInformation(
            @PathVariable UUID registrationId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody SwedenIndividualInfoRequestDto request) {

        RegisterationResponseDto response =
                registerationService.submitIndividualInformation(
                        registrationId,
                        idempotencyKey,
                        request);

        return ResponseEntity.ok(response);
    }


    @PutMapping("/{registrationId}/consent-tax")
    @Operation(summary = "Submit tax consent", description = "Validates and records the tax-consent step.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tax consent accepted"),
            @ApiResponse(responseCode = "400", description = "Tax consent failed validation"),
            @ApiResponse(responseCode = "404", description = "Registration not found"),
            @ApiResponse(responseCode = "409", description = "Idempotency key conflict")
    })
    public ResponseEntity<RegisterationResponseDto> consentOfTax(
            @PathVariable UUID registrationId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody SwedenIndividualInfoRequestDto info) {

        RegisterationResponseDto response =
                registerationService.consentOfTax(
                        registrationId,
                        idempotencyKey,
                        info);

        return ResponseEntity.ok(response);
    }


    @PutMapping("/{registrationId}/documents")
    @Operation(summary = "Submit documents", description = "Validates and records documents for the registration.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Documents accepted"),
            @ApiResponse(responseCode = "400", description = "Documents failed validation"),
            @ApiResponse(responseCode = "404", description = "Registration not found"),
            @ApiResponse(responseCode = "409", description = "Idempotency key conflict")
    })
    public ResponseEntity<RegisterationResponseDto> consentOfTax(
            @PathVariable UUID registrationId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody List<DocumentInfoDto> documents) {

        RegisterationResponseDto response =
                registerationService.collectDocuments(
                        registrationId,
                        idempotencyKey,
                        documents);

        return ResponseEntity.ok(response);
    }


    @PutMapping("/{registrationId}/complete")
    @Operation(summary = "Complete a registration", description = "Runs completion rules and moves the registration to COMPLETED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registration completed"),
            @ApiResponse(responseCode = "400", description = "Registration failed completion validation"),
            @ApiResponse(responseCode = "404", description = "Registration not found"),
            @ApiResponse(responseCode = "409", description = "Idempotency key conflict")
    })
    public ResponseEntity<RegisterationResponseDto> completeStep(
            @PathVariable UUID registrationId,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        RegisterationResponseDto response =
                registerationService.complete(
                        registrationId,
                        idempotencyKey);

        return ResponseEntity.ok(response);
    }



}
