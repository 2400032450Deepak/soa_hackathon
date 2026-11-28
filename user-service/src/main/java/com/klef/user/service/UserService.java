package com.klef.user.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.klef.user.entity.User;
import com.klef.user.repository.UserRepository;

import java.util.Collections;

@Service
public class UserService implements UserDetailsService
{
    @Autowired
    private UserRepository userRepository;


    // =========================================================
    // LOAD USER BY USERNAME (EMAIL)
    // =========================================================

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException
    {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty())
        {
            throw new UsernameNotFoundException(
                    "User not found with email: " + email
            );
        }

        User user = userOptional.get();

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole())
                )
        );
    }
}
