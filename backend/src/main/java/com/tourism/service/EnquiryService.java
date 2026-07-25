package com.tourism.service;

import org.springframework.stereotype.Service;

import com.tourism.bean.EnquiryBean;
import com.tourism.model.EnquiryModel;

@Service
public interface EnquiryService {

	EnquiryModel saveEnquiry(EnquiryModel enquiry);

}
