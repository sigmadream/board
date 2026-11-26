package com.sangkon.admin.domain.converter;

import com.sangkon.admin.domain.constant.RoleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("도메인 컨버터 - 관리자 권한 변환")
class RoleTypesConverterTest {

    private final RoleTypesConverter sut = new RoleTypesConverter();

    @DisplayName("권한 집합을 알파벳 순으로 정렬된 콤마 구분 문자열로 변환한다.")
    @Test
    void givenRoleTypes_whenConvertingToDatabaseColumn_thenReturnsSortedJoinedString() {
        // Given
        Set<RoleType> roles = Set.of(RoleType.MANAGER, RoleType.DEVELOPER);

        // When
        String result = sut.convertToDatabaseColumn(roles);

        // Then
        assertThat(result).isEqualTo("DEVELOPER,MANAGER");
    }

    @DisplayName("콤마 구분 문자열을 권한 집합으로 변환한다.")
    @Test
    void givenJoinedString_whenConvertingToEntityAttribute_thenReturnsRoleTypeSet() {
        // Given
        String dbData = "MANAGER,DEVELOPER";

        // When
        Set<RoleType> result = sut.convertToEntityAttribute(dbData);

        // Then
        assertThat(result).containsExactlyInAnyOrder(RoleType.MANAGER, RoleType.DEVELOPER);
    }

}
