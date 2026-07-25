package com.tourism.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tourism.model.EnquiryModel;
import com.tourism.repository.EnquiryRepository;
import com.tourism.service.EnquiryService;

@Service
public class EnquiryServiceImpl implements EnquiryService
{
	@Autowired
     EnquiryRepository repository;

	@Override
	public EnquiryModel saveEnquiry(EnquiryModel enquiry) {
		return repository.save(enquiry);
	}

}
