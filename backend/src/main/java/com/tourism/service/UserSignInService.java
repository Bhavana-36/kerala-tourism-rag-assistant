package com.tourism.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.tourism.bean.UserSignInBean;

@Service
public interface UserSignInService {

	UserSignInBean saveUserDetails(UserSignInBean userSignInBean);


	List<UserSignInBean> loadAllUserDetails();

	Map<String, Object> validateLogin(UserSignInBean bean);

}
