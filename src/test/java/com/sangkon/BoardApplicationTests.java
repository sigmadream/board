package com.sangkon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@SpringBootTest
class BoardApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void contextLoads() {
    }

    @WithUserDetails("sd4")
    @DisplayName("일반 사용자 sd4가 게시글 상세 페이지(/articles/45)에 정상 접속한다.")
    @Test
    void givenRegularUserSd4_whenRequestingArticle45_thenReturnsOk() throws Exception {
        mvc.perform(get("/articles/45"))
                .andExpect(status().isOk());
    }

    @WithUserDetails("sd4")
    @DisplayName("일반 사용자 sd4가 관리자 페이지(/admin)에 접속하면 403을 반환한다.")
    @Test
    void givenRegularUserSd4_whenRequestingAdmin_thenReturnsForbidden() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

}
