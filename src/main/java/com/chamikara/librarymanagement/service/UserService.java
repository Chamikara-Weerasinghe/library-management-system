package com.chamikara.librarymanagement.service;

import com.chamikara.librarymanagement.entity.User;

public interface UserService {

    User findByEmail(String email);
}
