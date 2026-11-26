package com.sangkon.admin.controller;

import com.sangkon.admin.dto.websocket.WebSocketMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.security.Principal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("웹소켓 컨트롤러 - 채팅")
class WebSocketControllerTest {

    private final WebSocketController sut = new WebSocketController();

    @DisplayName("채팅 메시지를 받으면 사용자 이름과 함께 응답 메시지를 반환한다.")
    @Test
    void givenMessageAndPrincipal_whenChatting_thenReturnsGreetingMessage() {
        // Given
        WebSocketMessage message = WebSocketMessage.of("안녕하세요");
        Principal principal = () -> "sd1";

        // When
        WebSocketMessage result = sut.chat(message, principal);

        // Then
        assertThat(result.content()).isEqualTo("안녕하세요 sd1! 안녕하세요라고 하셨나요?");
    }

}
