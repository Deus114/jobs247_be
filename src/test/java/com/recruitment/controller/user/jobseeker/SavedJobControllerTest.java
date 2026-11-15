package com.recruitment.controller.user.jobseeker;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.recruitment.dto.response.common.ApiResponse;
import com.recruitment.dto.response.common.PaginatedResponse;
import com.recruitment.dto.response.user.application.SavedJobResponse;
import com.recruitment.service.SavedJobService;
import com.recruitment.support.NullJwtArgumentResolver;
import com.recruitment.util.constant.Constants;

@ExtendWith(MockitoExtension.class)
class SavedJobControllerTest {

	@Mock
	private SavedJobService savedJobService;

	@InjectMocks
	private SavedJobController savedJobController;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(savedJobController)
				.setCustomArgumentResolvers(
						new PageableHandlerMethodArgumentResolver(),
						new NullJwtArgumentResolver())
				.build();
	}

	@Test
	void getList_returnsPaginatedPayload() throws Exception {
		PaginatedResponse<SavedJobResponse> page = PaginatedResponse.fromPage(
				new PageImpl<>(List.of(), Pageable.ofSize(10), 0));
		when(savedJobService.getList(any(Pageable.class), isNull()))
				.thenReturn(ResponseEntity.ok(ApiResponse.success("ok", page)));

		mockMvc.perform(get(Constants.JOB_SEEKER_SAVED_JOBS_BASE_PATH))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.statusCode").value(200))
				.andExpect(jsonPath("$.data.pagination").exists());
	}
}
