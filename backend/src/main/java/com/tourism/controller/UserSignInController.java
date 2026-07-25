package com.tourism.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.tourism.Exception.CustomeException;
import com.tourism.bean.UserSignInBean;
import com.tourism.service.UserSignInService;

@RestController
@CrossOrigin(origins = "*")
public class UserSignInController {
	@Autowired
	UserSignInService userSignInService;

	@PostMapping("/user")
	public ResponseEntity<?> saveUserDetaisl(@RequestBody UserSignInBean userSignInBean) {
		ResponseEntity<?> response = null;
		try {
			if (userSignInBean == null) {
				response = new ResponseEntity<>(null, HttpStatus.valueOf(400));
			} else {
				userSignInBean = userSignInService.saveUserDetails(userSignInBean);
				if (userSignInBean == null) {
					return new ResponseEntity<>(null, HttpStatus.valueOf(404));
				} else {
					return new ResponseEntity<>(userSignInBean, HttpStatus.valueOf(201));
				}
			}
		} catch (CustomeException e) {
			throw new CustomeException(e.getMessage());
		} catch (Exception e) {
			System.out.println("Cannot save Additional Host details " + e.getMessage());
			response = new ResponseEntity<>(null, HttpStatus.valueOf(500));
		}
		return response;
	}

	@GetMapping("/users")
	public ResponseEntity<?> loadAllAHDetails() {
		ResponseEntity<?> response;
		try {
			List<UserSignInBean> beanList = userSignInService.loadAllUserDetails();
			if (beanList == null) {
				return new ResponseEntity<>(null, HttpStatus.valueOf(404));
			} else {
				return new ResponseEntity<>(beanList, HttpStatus.valueOf(200));
			}
		} catch (Exception e) {
			System.out.println("Unable to load USer Details due to: " + e.getMessage());
			response = new ResponseEntity<>(null, HttpStatus.valueOf(500));
		}
		return response;

	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody UserSignInBean bean) {
	    try {
	        return ResponseEntity.ok(userSignInService.validateLogin(bean));
	    } catch (RuntimeException e) {

	        if (e.getMessage().equals("User not found")) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	        } else {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
	        }
	    }
	}

}
