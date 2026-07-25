package com.tourism.mapper;

import org.mapstruct.Mapper;

import com.tourism.bean.UserSignInBean;
import com.tourism.model.UserSignInModel;

@Mapper(componentModel = "spring")
public interface UserSignInMapper {
	
	
	  public UserSignInModel copyToModel(UserSignInBean bean);

	  public UserSignInBean copyToBean(UserSignInModel model);
	}

