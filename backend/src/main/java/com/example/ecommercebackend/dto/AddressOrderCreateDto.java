package com.example.ecommercebackend.dto;

import com.example.ecommercebackend.anotation.NotNullField;
import com.example.ecommercebackend.anotation.ValidPhoneNumber;

public record AddressOrderCreateDto(@NotNullField String firstName,
                                    @NotNullField String lastName,
                                    @NotNullField String username,
                                    String countryName,
                                    String countryIso,
                                    @NotNullField String city,
                                    @NotNullField String cityCode,
                                    @NotNullField String district,
                                    @NotNullField Integer districtId,
                                    @NotNullField String addressLine1,
                                    String postalCode,
                                    @NotNullField @ValidPhoneNumber String phoneNo) {

    // Ülke ve posta kodu artık formdan alınmıyor; varsayılan değerler atanır.
    public AddressOrderCreateDto {
        if (countryName == null || countryName.isBlank()) countryName = "TURKIYE";
        if (countryIso == null || countryIso.isBlank()) countryIso = "TR";
        if (postalCode == null) postalCode = "";
    }
}
