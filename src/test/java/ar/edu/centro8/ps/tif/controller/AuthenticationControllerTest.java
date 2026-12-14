package ar.edu.centro8.ps.tif.controller;

import ar.edu.centro8.ps.tif.service.UserDetailsServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthenticationControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new AuthenticationController(mock(UserDetailsServiceImp.class))).build();
    }

    @Test
    void redirectsGoogleLoginToSpringOAuth() throws Exception {
        mockMvc.perform(get("/auth/google"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/oauth2/authorization/google"));
    }

    @Test
    void redirectsGithubLoginToSpringOAuth() throws Exception {
        mockMvc.perform(get("/auth/github"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/oauth2/authorization/github"));
    }

    @Test
    void rejectsUnsupportedOAuthProvider() throws Exception {
        mockMvc.perform(get("/auth/facebook"))
                .andExpect(status().isNotFound());
    }
}
