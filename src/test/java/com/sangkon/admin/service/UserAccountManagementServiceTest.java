package com.sangkon.admin.service;

import com.sangkon.admin.dto.UserAccountDto;
import com.sangkon.bbs.domain.UserAccount;
import com.sangkon.bbs.repository.UserAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.BDDMockito.*;

@DisplayName("비즈니스 로직 - 회원 관리")
@ExtendWith(MockitoExtension.class)
class UserAccountManagementServiceTest {

    @InjectMocks private UserAccountManagementService sut;
    @Mock private UserAccountRepository userAccountRepository;

    @DisplayName("회원 목록을 조회하면, 회원 리스트를 반환한다.")
    @Test
    void givenNothing_whenSearchingUserAccounts_thenReturnsUserAccountList() {
        // Given
        UserAccount expectedAccount = UserAccount.of("sdTest", "pw", "sd-test@email.com", "sd-test", "test memo");
        given(userAccountRepository.findAll()).willReturn(List.of(expectedAccount));

        // When
        List<UserAccountDto> result = sut.getUserAccounts();

        // Then
        assertThat(result).first()
                .hasFieldOrPropertyWithValue("userId", expectedAccount.getUserId())
                .hasFieldOrPropertyWithValue("nickname", expectedAccount.getNickname());
        then(userAccountRepository).should().findAll();
    }

    @DisplayName("회원 ID로 조회하면, 회원 정보를 반환한다.")
    @Test
    void givenUserId_whenSearchingUserAccount_thenReturnsUserAccount() {
        // Given
        String userId = "sdTest";
        UserAccount expectedAccount = UserAccount.of(userId, "pw", "sd-test@email.com", "sd-test", "test memo");
        given(userAccountRepository.findById(userId)).willReturn(Optional.of(expectedAccount));

        // When
        UserAccountDto result = sut.getUserAccount(userId);

        // Then
        assertThat(result)
                .hasFieldOrPropertyWithValue("userId", expectedAccount.getUserId())
                .hasFieldOrPropertyWithValue("nickname", expectedAccount.getNickname());
        then(userAccountRepository).should().findById(userId);
    }

    @DisplayName("존재하지 않는 회원 ID로 조회하면, 예외를 던진다.")
    @Test
    void givenNonexistentUserId_whenSearchingUserAccount_thenThrowsException() {
        // Given
        String userId = "nonexistent";
        given(userAccountRepository.findById(userId)).willReturn(Optional.empty());

        // When
        Throwable t = catchThrowable(() -> sut.getUserAccount(userId));

        // Then
        assertThat(t).isInstanceOf(NoSuchElementException.class);
        then(userAccountRepository).should().findById(userId);
    }

    @DisplayName("회원 ID로 삭제하면, 회원 계정을 삭제한다.")
    @Test
    void givenUserId_whenDeletingUserAccount_thenDeletesUserAccount() {
        // Given
        String userId = "sdTest";
        willDoNothing().given(userAccountRepository).deleteById(userId);

        // When
        sut.deleteUserAccount(userId);

        // Then
        then(userAccountRepository).should().deleteById(userId);
    }

}
