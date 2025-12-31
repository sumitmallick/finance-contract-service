package com.tamara.interview.exception;

import com.tamara.interview.dto.ErrorResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tamara.interview.controller.ExampleEntityController;
import com.tamara.interview.service.ExampleEntityService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("GlobalExceptionHandler Integration Tests")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExampleEntityService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should handle ResourceNotFoundException")
    void handleResourceNotFoundException_ReturnsNotFound() throws Exception {
        // Given
        when(service.findById(anyLong()))
                .thenThrow(new ResourceNotFoundException("ExampleEntity", 999L));

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/entities/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andReturn();

        // Then
        String content = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(content, ErrorResponse.class);
        
        assertThat(errorResponse.getStatus()).isEqualTo(404);
        assertThat(errorResponse.getError()).isEqualTo("Resource Not Found");
        assertThat(errorResponse.getMessage()).contains("not found");
    }

    @Test
    @DisplayName("Should handle BusinessException")
    void handleBusinessException_ReturnsBadRequest() throws Exception {
        // Given
        when(service.findById(anyLong()))
                .thenThrow(new BusinessException("Business logic error", "BUSINESS_ERROR"));

        // When
        MvcResult result = mockMvc.perform(get("/api/v1/entities/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andReturn();

        // Then
        String content = result.getResponse().getContentAsString();
        ErrorResponse errorResponse = objectMapper.readValue(content, ErrorResponse.class);
        
        assertThat(errorResponse.getStatus()).isEqualTo(400);
        assertThat(errorResponse.getError()).isEqualTo("Business Error");
        assertThat(errorResponse.getMessage()).contains("Business logic error");
    }
}

