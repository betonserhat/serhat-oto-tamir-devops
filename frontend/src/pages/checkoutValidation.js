import * as Yup from "yup";

// Tehlikeli karakterleri engelleyen regex (harf, rakam, boşluk, bazı noktalama işaretleri)
const safeTextRegex = /^[a-zA-Z0-9ğüşöçıİĞÜŞÖÇ\s.,\-/:]+$/;
const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export const checkoutValidation = Yup.object().shape({
  diffAddress: Yup.boolean(),

  // Kayıtlı adres seçimi (yeni adres girilmiyorsa zorunlu)
  selectedAdresId: Yup.string().when("diffAddress", {
    is: false,
    then: (schema) => schema.required("Lütfen bir kayıtlı adres seçiniz"),
    otherwise: (schema) => schema.notRequired(),
  }),

  address: Yup.object().when("diffAddress", {
    is: true,
    then: (schema) =>
      schema.shape({
        firstName: Yup.string()
          .required("Ad zorunlu")
          .matches(safeTextRegex, "Geçersiz karakter"),
        lastName: Yup.string()
          .required("Soyad zorunlu")
          .matches(safeTextRegex, "Geçersiz karakter"),
        phoneNo: Yup.string()
          .required("Telefon zorunlu")
          .matches(/^\+905\d{9}$/, "5xx ile başlayan 10 haneli numara giriniz"),
        username: Yup.string()
          .required("E-posta zorunlu")
          .matches(emailRegex, "Geçerli bir e-posta giriniz"),
        cityCode: Yup.string().required("İl seçiniz"),
        districtId: Yup.string().required("İlçe seçiniz"),
        addressLine1: Yup.string()
          .required("Adres zorunlu")
          .matches(safeTextRegex, "Geçersiz karakter"),
      }),
    otherwise: (schema) => schema.notRequired(),
  }),
});
