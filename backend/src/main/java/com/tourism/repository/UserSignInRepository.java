package com.tourism.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tourism.model.UserSignInModel;

public interface UserSignInRepository extends JpaRepository<UserSignInModel, Long>{

	UserSignInModel findByUserEmail(String userEmail);

}
