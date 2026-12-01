package com.fitfair.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitfair.dto.*;
import com.fitfair.enums.DisputeStatus;
import com.fitfair.enums.FreezeRequestStatus;
import com.fitfair.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class IntegrationFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("End-to-end integration: Register -> Login -> Membership -> Freeze -> Staff Approve -> Dispute")
    void testCompleteGymMembershipFreezeAndDisputeFlow() throws Exception {
        // 1. Register a new member
        String username = "testmember_" + System.currentTimeMillis();
        RegisterRequest registerRequest = new RegisterRequest(
                username,
                "password123",
                "Integration Test User",
                username + "@fitfair.test",
                "9998887776"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value(username))
                .andExpect(jsonPath("$.data.role").value(Role.ROLE_MEMBER.name()));

        // 2. Member logs in to establish session
        LoginRequest loginRequest = new LoginRequest(username, "password123");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value(username))
                .andReturn();

        MockHttpSession memberSession = (MockHttpSession) loginResult.getRequest().getSession();

        // 3. Member retrieves personal membership information
        MvcResult memResult = mockMvc.perform(get("/api/memberships/me")
                        .session(memberSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalFreezeDaysUsed").value(0))
                .andReturn();

        ApiResponse<MembershipDto> memResponse = objectMapper.readValue(
                memResult.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, MembershipDto.class)
        );
        MembershipDto membership = memResponse.getData();
        LocalDate initialExpiry = membership.getExpiryDate();

        // 4. Member submits a 7-day freeze request (e.g. 5 days from now for 7 days)
        LocalDate freezeStart = LocalDate.now().plusDays(5);
        LocalDate freezeEnd = freezeStart.plusDays(6); // 7 days inclusive

        FreezeRequestCreateDto freezeCreateDto = new FreezeRequestCreateDto(
                membership.getId(),
                freezeStart,
                freezeEnd,
                "College final exams study leave",
                "Exam schedule timetable"
        );

        MvcResult freezeResult = mockMvc.perform(post("/api/freezes")
                        .session(memberSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(freezeCreateDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value(FreezeRequestStatus.PENDING.name()))
                .andExpect(jsonPath("$.data.requestedDays").value(7))
                .andReturn();

        ApiResponse<FreezeRequestResponseDto> freezeResponse = objectMapper.readValue(
                freezeResult.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, FreezeRequestResponseDto.class)
        );
        Long freezeRequestId = freezeResponse.getData().getId();

        // 5. Staff logs in (using seeded staff account)
        LoginRequest staffLogin = new LoginRequest("staff", "staff123");
        MvcResult staffLoginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(staffLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value(Role.ROLE_STAFF.name()))
                .andReturn();

        MockHttpSession staffSession = (MockHttpSession) staffLoginResult.getRequest().getSession();

        // 6. Staff views pending requests and approves the request
        FreezeDecisionDto approveDecision = new FreezeDecisionDto("Approved: Valid educational exam request");
        mockMvc.perform(post("/api/staff/freezes/" + freezeRequestId + "/approve")
                        .session(staffSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approveDecision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value(FreezeRequestStatus.APPROVED.name()))
                .andExpect(jsonPath("$.data.decidedByStaffName").isNotEmpty());

        // 7. Verify member's revised expiry date is extended by exactly 7 days
        LocalDate expectedNewExpiry = initialExpiry.plusDays(7);
        mockMvc.perform(get("/api/memberships/me")
                        .session(memberSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.expiryDate").value(expectedNewExpiry.toString()))
                .andExpect(jsonPath("$.data.totalFreezeDaysUsed").value(7));

        // 8. Member views membership audit history and verifies extension record
        mockMvc.perform(get("/api/memberships/" + membership.getId() + "/history")
                        .session(memberSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.data[0].daysAdded").value(7))
                .andExpect(jsonPath("$.data[0].actionType").value("FREEZE_APPROVED"));

        // 9. Member submits a dispute
        DisputeCreateDto disputeDto = new DisputeCreateDto(
                freezeRequestId,
                "Query regarding revised expiry calculation",
                "Please confirm if the 7 days were added to original expiry."
        );
        MvcResult disputeResult = mockMvc.perform(post("/api/disputes")
                        .session(memberSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(disputeDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value(DisputeStatus.OPEN.name()))
                .andReturn();

        ApiResponse<DisputeResponseDto> disputeResponse = objectMapper.readValue(
                disputeResult.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, DisputeResponseDto.class)
        );
        Long disputeId = disputeResponse.getData().getId();

        // 10. Staff resolves the dispute with remarks
        DisputeResolveDto resolveDto = new DisputeResolveDto(
                DisputeStatus.RESOLVED,
                "Confirmed: Your membership expiry date has been extended from " + initialExpiry + " to " + expectedNewExpiry
        );
        mockMvc.perform(post("/api/staff/disputes/" + disputeId + "/resolve")
                        .session(staffSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resolveDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(DisputeStatus.RESOLVED.name()))
                .andExpect(jsonPath("$.data.resolutionRemarks").value(containsString("Confirmed")));
    }
}
