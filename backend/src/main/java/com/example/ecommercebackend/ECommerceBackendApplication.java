package com.example.ecommercebackend;

import org.springframework.beans.factory.annotation.Value;
import com.example.ecommercebackend.service.AdminService;
import com.example.ecommercebackend.dto.AdminCreateDto;
import com.example.ecommercebackend.config.EncryptionUtils;
import com.example.ecommercebackend.dto.CityDto;
import com.example.ecommercebackend.dto.DistrictDto;
import com.example.ecommercebackend.entity.Merchant;
import com.example.ecommercebackend.entity.OpenCloseHour;
import com.example.ecommercebackend.entity.Country;
import com.example.ecommercebackend.entity.Address;
import com.example.ecommercebackend.entity.City;
import com.example.ecommercebackend.entity.District;
import com.example.ecommercebackend.entity.Role;
import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.init.InitLoader;
import com.example.ecommercebackend.repository.MerchantRepository;
import com.example.ecommercebackend.repository.CountryRepository;
import com.example.ecommercebackend.repository.AdminRepository;
import com.example.ecommercebackend.repository.CityRepository;
import com.example.ecommercebackend.repository.DistrictRepository;
import com.example.ecommercebackend.repository.RoleRepository;
import com.example.ecommercebackend.service.MerchantService;
import com.example.ecommercebackend.service.CityService;
import com.example.ecommercebackend.service.DistrictService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

@SpringBootApplication
public class ECommerceBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ECommerceBackendApplication.class, args);
	}

	@Bean
	public CommandLineRunner init(InitLoader initLoader,
								  MerchantRepository merchantRepository,
								  CountryRepository countryRepository,
								  CityRepository cityRepository,
								  DistrictRepository districtRepository,
								  MerchantService merchantService,
								  AdminService adminService,
								  AdminRepository adminRepository,
								  @Value("${DEFAULT_ADMIN_USERNAME:admin@serhatotamir.com}") String defaultAdminUsername,
								  @Value("${DEFAULT_ADMIN_PASSWORD:}") String defaultAdminPassword,
								  @Value("${DEFAULT_ADMIN_PHONE:+905550000000}") String defaultAdminPhone) {
		return args -> {
			initLoader.loadInitialCountrySql();

			if (merchantRepository.findAll().isEmpty()) {
				List<OpenCloseHour> openCloseHours = new LinkedList<>();
				OpenCloseHour pazartesi = new OpenCloseHour("pazartesi","09:00","18:00");
				OpenCloseHour sali = new OpenCloseHour("sali","09:00","18:00");
				OpenCloseHour carsamba = new OpenCloseHour("çarşamba","09:00","18:00");
				OpenCloseHour persembe = new OpenCloseHour("perşembe","09:00","18:00");
				OpenCloseHour cuma = new OpenCloseHour("cuma","09:00","18:00");
				OpenCloseHour cumartesi = new OpenCloseHour("cumartesi","09:00","18:00");
				OpenCloseHour pazar = new OpenCloseHour("pazar","09:00","18:00");
				openCloseHours.add(pazartesi);
				openCloseHours.add(sali);
				openCloseHours.add(carsamba);
				openCloseHours.add(persembe);
				openCloseHours.add(cuma);
				openCloseHours.add(cumartesi);
				openCloseHours.add(pazar);

				List<Address> sendingAddress = new ArrayList<>();
				Address address = new Address(
						"Mağaza Adresi",
						countryRepository.findByUpperName("TURKIYE").get(),
						"Serhat",
						"Oto",
						"info@serhatotamir.com",
						cityRepository.findByCityCode("34").orElse(null),
						districtRepository.findByDistrictId(107062).orElse(null),
						"Oto Sanayi Sitesi No: 1",
						"34000",
						"+905550000000",
						false,
						true
				);


				sendingAddress.add(address);

				Merchant merchant = new Merchant(
						"Serhat Oto Tamir",
						new Address(
								"Mağaza Adresi",
								countryRepository.findByUpperName("TURKIYE").get(),
								"Serhat",
								"Oto",
								"info@serhatotamir.com",
								cityRepository.findByCityCode("34").orElse(null),
								districtRepository.findByDistrictId(107062).orElse(null),
								"Oto Sanayi Sitesi No: 1",
								"34000",
								"+905550000000",
								false,
								true
								),
						"https://www.google.com/maps",
						sendingAddress,
						null,
						"+905550000000",
						"info@serhatotamir.com",
						BigDecimal.valueOf(1000),
						BigDecimal.valueOf(75),
						"",
						"@serhatotamir",
						"https://www.instagram.com/serhatotamir",
						"Serhat Oto Tamir; binek ve ticari araçlar için kaliteli oto yedek parçayı güvenilir, hızlı ve uygun fiyatla kapınıza getirir.",
						openCloseHours
				);
				merchantRepository.save(merchant);
			}


			// Hiç admin yoksa varsayılan admini oluştur (bilgiler .env'den okunur)
			if (adminRepository.count() == 0) {
				if (defaultAdminPassword == null || defaultAdminPassword.isBlank()) {
					System.out.println("DEFAULT_ADMIN_PASSWORD tanımlı değil, varsayılan admin oluşturulmadı.");
				} else {
					adminService.createAdmin(new AdminCreateDto(
							"Admin",
							"Yönetici",
							defaultAdminUsername,
							defaultAdminPassword,
							defaultAdminPassword,
							defaultAdminPhone
					));
					System.out.println("Varsayılan admin oluşturuldu: " + defaultAdminUsername);
				}
			}










		};
	}



}
