package com.tourism.serviceImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tourism.Exception.CustomeException;
import com.tourism.bean.UserSignInBean;
import com.tourism.mapper.UserSignInMapper;
import com.tourism.model.UserSignInModel;
import com.tourism.repository.UserSignInRepository;
import com.tourism.security.JwtUtil;
import com.tourism.service.UserSignInService;
import com.tourism.util.TourisumEncryption;

@Service
public class UserSignInServiceImpl implements UserSignInService{

	@Autowired
	UserSignInRepository userSignInRepository;
	
	@Autowired
	UserSignInMapper userSignInMapper;
	
	@Autowired
	JwtUtil jwtUtil;
	@Override
	public UserSignInBean saveUserDetails(UserSignInBean userSignInBean)
	{
		try {
			userSignInBean.setUserPassword(TourisumEncryption.encrypt(userSignInBean.getUserPassword()));
			if(userSignInBean.getRole() == null)
			{
				userSignInBean.setRole("user");
			}
		userSignInBean = userSignInMapper.copyToBean(
				userSignInRepository.save(userSignInMapper.copyToModel(userSignInBean)));
		} catch (CustomeException e) {
		      throw e;
	    } catch (Exception e) {
	      e.printStackTrace();
	      throw new CustomeException(
	          "Unable to save User Details due to :"
	              + e.getMessage());
	    }
		return userSignInBean;
	}

	@Override
	public Map<String, Object> validateLogin(UserSignInBean bean) {
		UserSignInModel user = userSignInRepository.findByUserEmail(bean.getUserEmail());
		if (user == null) {
			throw new RuntimeException("User not found");
		}
		String decryptedPassword = null;
		try {
			decryptedPassword = TourisumEncryption.decrypt(user.getUserPassword());
		} catch (Exception e) {
			e.printStackTrace();
		}
		if (!bean.getUserPassword().equals(decryptedPassword)) {
			throw new RuntimeException("Invalid password");
		}
		String token = jwtUtil.generateToken(user.getUserEmail(), user.getRole());
		Map<String, Object> response = new HashMap<>();
		response.put("token", token);
		response.put("userName", user.getUserName());
		response.put("role", user.getRole());

		return response;
	}
	@Override
	public List<UserSignInBean> loadAllUserDetails() {
		List<UserSignInBean> userBeans = new ArrayList<>();
	    try {
	      List<UserSignInBean> beansList = userSignInRepository.findAll().parallelStream()
	          .map(model -> userSignInMapper.copyToBean(model)).collect(Collectors.toList());
	     
	      userBeans.addAll(beansList);
	    } catch (Exception e) {
	      e.printStackTrace();
	    }
	    return userBeans;
	  }


}
