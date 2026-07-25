package com.tourism.serviceImpl;

import com.tourism.util.TourisumEncryption;

public class test {
public static void main(String[] args) {
	
	try {
	String password = 	TourisumEncryption.encrypt("password123");
		System.out.println("password is : "+password);
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
	
}
}
