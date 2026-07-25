package com.tourism.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
	public class EnquiryModel {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "ID")
	    private Long id;
	    @Column(name = "Name")
	    private String name;
	    @Column(name = "Email")
	    private String email;
	    @Column(name = "Country")
	    private String country;
	    @Column(name = "Contact")
	    private String contact;
	    @Column(name = "ArrivalDate")
	    private String arrivalDate;
	    @Column(name = "DepartureDate")
	    private String departureDate;
	    @Column(name = "Place")
	    private String place;
	    @Column(name = "Adults")
	    private int adults;
	    @Column(name = "Children")
	    private int children;
	    @Column(name = "Rooms")
	    private int rooms;

	    @Column(name = "Info")
	    private String info;
	    
	    public EnquiryModel() {
			// TODO Auto-generated constructor stub
		}
	    

		public EnquiryModel(Long id, String name, String email, String country, String contact, String arrivalDate,
				String departureDate, String place, int adults, int children, int rooms, String info) {
			super();
			this.id = id;
			this.name = name;
			this.email = email;
			this.country = country;
			this.contact = contact;
			this.arrivalDate = arrivalDate;
			this.departureDate = departureDate;
			this.place = place;
			this.adults = adults;
			this.children = children;
			this.rooms = rooms;
			this.info = info;
		}


		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getCountry() {
			return country;
		}

		public void setCountry(String country) {
			this.country = country;
		}

		public String getContact() {
			return contact;
		}

		public void setContact(String contact) {
			this.contact = contact;
		}

		public String getArrivalDate() {
			return arrivalDate;
		}

		public void setArrivalDate(String arrivalDate) {
			this.arrivalDate = arrivalDate;
		}

		public String getDepartureDate() {
			return departureDate;
		}

		public void setDepartureDate(String departureDate) {
			this.departureDate = departureDate;
		}

		public String getPlace() {
			return place;
		}

		public void setPlace(String place) {
			this.place = place;
		}

		public int getAdults() {
			return adults;
		}

		public void setAdults(int adults) {
			this.adults = adults;
		}

		public int getChildren() {
			return children;
		}

		public void setChildren(int children) {
			this.children = children;
		}

		public int getRooms() {
			return rooms;
		}

		public void setRooms(int rooms) {
			this.rooms = rooms;
		}

		public String getInfo() {
			return info;
		}

		public void setInfo(String info) {
			this.info = info;
		}

	}

