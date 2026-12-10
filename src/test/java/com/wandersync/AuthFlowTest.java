package com.wandersync;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowTest {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;

    private void register(String name, String email, String pw, String confirm) throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("displayName", name).param("email", email)
                .param("password", pw).param("confirmPassword", confirm));
    }

    @Test
    void protectedPageRedirectsToLogin() throws Exception {
        mvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void weakPasswordIsRejectedWithMessage() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("displayName", "Weak").param("email", "weak@example.com")
                .param("password", "short").param("confirmPassword", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "password"));
        assertFalse(users.existsByEmailIgnoreCase("weak@example.com"));
    }

    @Test
    void duplicateEmailIsRejectedCaseInsensitively() throws Exception {
        register("First", "dup@example.com", "password1", "password1");
        mvc.perform(post("/register").with(csrf())
                .param("displayName", "Second").param("email", "DUP@example.com")
                .param("password", "password1").param("confirmPassword", "password1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registerForm", "email"));
    }

    @Test
    void registerLoginEditProfileLogout() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("displayName", "Ayaan").param("email", "ayaan@example.com")
                .param("password", "password1").param("confirmPassword", "password1"))
                .andExpect(redirectedUrl("/login?registered"));

        MvcResult login = mvc.perform(formLogin().user("ayaan@example.com").password("password1"))
                .andExpect(authenticated())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();

        mvc.perform(post("/profile").session(session).with(csrf()).param("displayName", "Ayaan K"))
                .andExpect(redirectedUrl("/profile"));
        mvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("displayName", "Ayaan K"));

        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void wrongPasswordFailsLogin() throws Exception {
        register("Usaed", "usaed@example.com", "password1", "password1");
        mvc.perform(formLogin().user("usaed@example.com").password("nope"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}
