package com.sangkon.admin.dto.security;

import com.sangkon.admin.domain.constant.RoleType;
import com.sangkon.admin.dto.AdminAccountDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("보안 DTO - 어드민 Principal")
class BoardAdminPrincipalTest {

    @DisplayName("BoardAdminPrincipal을 AdminAccountDto로 역변환할 때 ROLE_ 접두사를 정상적으로 매핑한다.")
    @Test
    void givenBoardAdminPrincipal_whenConvertingToDto_thenMapsRoleTypesCorrectly() {
        // Given
        Set<RoleType> roles = Set.of(RoleType.ADMIN, RoleType.MANAGER);
        BoardAdminPrincipal principal = BoardAdminPrincipal.of(
                "sd1",
                "pw",
                roles,
                "sd1@test.com",
                "sd1",
                "memo"
        );

        // When
        AdminAccountDto result = principal.toDto();

        // Then
        assertThat(result.userId()).isEqualTo("sd1");
        assertThat(result.roleTypes()).containsExactlyInAnyOrder(RoleType.ADMIN, RoleType.MANAGER);
    }

}
