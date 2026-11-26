package com.sangkon.admin.service;

import com.sangkon.admin.dto.UserAccountDto;
import com.sangkon.bbs.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Transactional
@Service
public class UserAccountManagementService {

    private final UserAccountRepository userAccountRepository;

    @Transactional(readOnly = true)
    public List<UserAccountDto> getUserAccounts() {
        return userAccountRepository.findAll().stream()
                .map(UserAccountDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<UserAccountDto> getUserAccounts(Pageable pageable) {
        return userAccountRepository.findAll(pageable).map(UserAccountDto::from);
    }

    @Transactional(readOnly = true)
    public UserAccountDto getUserAccount(String userId) {
        return userAccountRepository.findById(userId)
                .map(UserAccountDto::from)
                .orElseThrow(() -> new NoSuchElementException("회원 계정이 없습니다 - userId: " + userId));
    }

    public void deleteUserAccount(String userId) {
        userAccountRepository.deleteById(userId);
    }

}
