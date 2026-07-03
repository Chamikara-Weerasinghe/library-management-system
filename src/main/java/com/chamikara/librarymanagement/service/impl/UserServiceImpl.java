package com.chamikara.librarymanagement.service.impl;

import com.chamikara.librarymanagement.entity.User;
import com.chamikara.librarymanagement.repository.UserRepository;
import com.chamikara.librarymanagement.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
}
