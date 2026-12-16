import { Formik, Form, Field, ErrorMessage } from "formik";
import * as Yup from "yup";

const AddressForm = ({
  editMode,
  initialValues,
  onSubmit,
  onCancel,
  citys,
  districts,
  onCityChange,
}) => {
  const validationSchema = Yup.object({
    firstName: Yup.string().required("İsim gereklidir"),
    lastName: Yup.string().required("Soyad gereklidir"),
    username: Yup.string()
      .email("Geçerli bir email adresi giriniz")
      .required("Email gereklidir"),
    addressLine1: Yup.string().required("Adres gereklidir"),
    cityCode: Yup.string().required("Şehir seçimi gereklidir"),
    districtId: Yup.string().required("İlçe seçimi gereklidir"),
    phoneNo: Yup.string()
      .required("Telefon alanı zorunludur")
      .test(
        "telefon-format",
        "Telefon numarası +90 ile başlamalı ve doğru telefon girilmelidir",
        function (value) {
          if (!value) return false;

          // 13 karakter zorunludur

          if (value.length === 13 && value.startsWith("+90")) {
            return true;
          }

          const phoneRegex = /^\+90\s?5\d{2}\s?\d{3}\s?\d{2}\s?\d{2}$/;
          return phoneRegex.test(value);
        }
      ),
  });

  const handleCityChange = (e, setFieldValue) => {
    const cityCode = e.target.value;
    setFieldValue("cityCode", cityCode);
    setFieldValue("districtId", "");
    onCityChange(cityCode);
  };

  return (
    <div className="modall">
      <Formik
        initialValues={initialValues}
        validationSchema={validationSchema}
        onSubmit={onSubmit}
        enableReinitialize
      >
        {({ errors, isSubmitting, setFieldValue, isValid }) => (
          <Form className="modal-content">
            <h3>{editMode ? "Adresi Duzenle" : "Yeni Adres Ekle"}</h3>
            <div className="modelContentSection">
              <div className="left">
                <div>
                  <Field type="text" name="firstName" placeholder="Ad" />
                  <ErrorMessage
                    name="firstName"
                    component="div"
                    className="error-message"
                  />
                </div>

                <div>
                  <Field type="text" name="lastName" placeholder="Soyad" />
                  <ErrorMessage
                    name="lastName"
                    component="div"
                    className="error-message"
                  />
                </div>

                <div>
                  <Field
                    type="tel"
                    name="phoneNo"
                    placeholder="Telefon: +905xxxxxxxxx"
                  />
                  <ErrorMessage
                    name="phoneNo"
                    component="div"
                    className="error-message"
                  />
                </div>

                <div>
                  <Field type="email" name="username" placeholder="E-posta" />
                  <ErrorMessage
                    name="username"
                    component="div"
                    className="error-message"
                  />
                </div>
              </div>

              <div className="right">
                <div>
                  <Field
                    as="textarea"
                    name="addressLine1"
                    placeholder="Açık adres (mahalle, sokak, bina no, daire)"
                  />
                  <ErrorMessage
                    name="addressLine1"
                    component="div"
                    className="error-message"
                  />
                </div>

                <div>
                  <Field
                    as="select"
                    name="cityCode"
                    onChange={(e) => handleCityChange(e, setFieldValue)}
                  >
                    <option value="">İl</option>
                    {citys?.map((item, index) => (
                      <option key={index} value={item.cityCode}>
                        {item.name}
                      </option>
                    ))}
                  </Field>
                  <ErrorMessage
                    name="cityCode"
                    component="div"
                    className="error-message"
                  />
                </div>

                <div>
                  <Field as="select" name="districtId">
                    <option value="">İlçe</option>
                    {districts?.map((item, index) => (
                      <option key={index} value={item.districtId}>
                        {item.name}
                      </option>
                    ))}
                  </Field>
                  <ErrorMessage
                    name="districtId"
                    component="div"
                    className="error-message"
                  />
                </div>
              </div>
            </div>

            <div className="buttons">
              <button type="button" onClick={onCancel}>
                İptal
              </button>
              <button
                type="submit"
                disabled={
                  isSubmitting || !isValid || Object.keys(errors).length > 0
                }
                className={
                  isSubmitting || !isValid || Object.keys(errors).length > 0
                    ? "disabledButton"
                    : "normalButton"
                }
              >
                {isSubmitting
                  ? "Kaydetiliyor..."
                  : editMode
                  ? "Kaydet"
                  : "Oluştur"}
              </button>
            </div>
          </Form>
        )}
      </Formik>
    </div>
  );
};

export default AddressForm;
