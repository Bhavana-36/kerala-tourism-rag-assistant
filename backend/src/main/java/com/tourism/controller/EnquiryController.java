package com.tourism.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.tourism.bean.EnquiryBean;
import com.tourism.model.EnquiryModel;
import com.tourism.service.EnquiryService;

@RestController
@CrossOrigin(origins = "*") // allow frontend
public class EnquiryController 
{
	    @Autowired
	    private EnquiryService service;

	    @PostMapping("/enquiry")
	    public String saveEnquiry(@RequestBody EnquiryModel enquiry) {
	        service.saveEnquiry(enquiry);
	        return "Enquiry Saved Successfully";
	    }

}
