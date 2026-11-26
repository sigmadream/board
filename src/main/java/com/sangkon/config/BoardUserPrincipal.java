package com.sangkon.config;

import com.sangkon.bbs.dto.UserAccountDto;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface BoardUserPrincipal extends UserDetails, OAuth2User {

    String nickname();

    UserAccountDto toUserAccountDto();

}
