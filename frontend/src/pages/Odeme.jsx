import "./Odeme.scss";
import Paper from "@mui/material/Paper";
import { useEffect } from "react";
import SiparisOzeti from "../components/SiparisOzeti";
import { useDispatch, useSelector } from "react-redux";
import {
  fetchCartItems,
  fetchCartItemsLoggedIn,
} from "../redux/slices/sepetCartSlice";
import { useFormik } from "formik";
import { paymentSchema } from "../yup/payment";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import { BASE_URL } from "../config/baseApi";
import api from "../api/api";
import { clearLoading, setLoading } from "../redux/slices/loadingSlice";
import { showAlertWithTimeoutKullanici } from "../redux/slices/alertKullaniciSlice";

const Odeme = ({ minOrderAmount }) => {
  const dispatch = useDispatch();

  const { baslangıcState, cartItems } = useSelector((state) => state.sepet);
  const { address } = useSelector((state) => state.siparisSlice);
  const { isLogin, isAuthChecked } = useSelector((state) => state.authSlice);
  const navigate = useNavigate();

  useEffect(() => {
    if (!isAuthChecked) return;

    isLogin
      ? dispatch(fetchCartItemsLoggedIn())
      : dispatch(fetchCartItems(baslangıcState));
  }, [baslangıcState, dispatch, isLogin, isAuthChecked]);

  const formik = useFormik({
    initialValues: {
      fullName: "",
      cardNumber: "",
      expiryMonth: "",
      expiryYear: "",
      cvv: "",
      distanceSalesContract: false,
      kvkkConsent: false,
    },
    validationSchema: paymentSchema,
    onSubmit: async (values) => {
      dispatch(setLoading({ isLoading: true, message: "Ödeme alınıyor..." }));

      const payload = {
        code: cartItems?.couponCustomerResponseDto?.code || null,
        address: address,
        paymentCreditCardRequestDto: {
          paymentMethod: "CREDIT_CARD",
          creditCardRequestDto: {
            cardNumber: values.cardNumber,
            cardHolderName: values.fullName,
            expirationMonth: values.expiryMonth,
            expirationYear: values.expiryYear,
            cvv: values.cvv,
          },
        },
        ...(!isLogin && {
          orderItemCreateDtos: baslangıcState,
        }),
      };

      try {
        const response = isLogin
          ? await api.post(`${BASE_URL}/api/v1/payment`, payload)
          : await axios.post(`${BASE_URL}/api/v1/payment`, payload);

        if (response.data && typeof response.data === "string") {
          navigate(`/success-payment?orderCode=${response.data}`);
        } else {
          dispatch(
            showAlertWithTimeoutKullanici({
              message: "Sipariş oluşturulamadı",
              status: "error",
            })
          );
        }
      } catch (error) {
        dispatch(
          showAlertWithTimeoutKullanici({
            message: error?.response?.data || error.message,
            status: "error",
          })
        );
      } finally {
        dispatch(clearLoading());
      }
    },
  });

  return (
    <div className="siparisOdemeSection container">
      <Paper
        sx={{ boxShadow: 4, padding: "3.5rem 3rem", borderRadius: 1 }}
        className="formOdeme"
      >
        <form className="payment-form" onSubmit={formik.handleSubmit}>
          <div className="cardOdeme card-animation">
            <div className="card-content">
              <h2 className="title">Ödeme Bilgileri</h2>

              <input
                type="text"
                name="fullName"
                placeholder="Ad Soyad"
                value={formik.values.fullName}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />

              {formik.touched.fullName && formik.errors.fullName && (
                <div className="error">{formik.errors.fullName}</div>
              )}

              <input
                type="text"
                name="cardNumber"
                inputMode="numeric"
                pattern="\d*"
                placeholder="Kart Numarası"
                maxLength={16}
                value={formik.values.cardNumber}
                onChange={(e) => {
                  const rawValue = e.target.value.replace(/\D/g, "");
                  formik.setFieldValue("cardNumber", rawValue);
                }}
                onBlur={formik.handleBlur}
              />

              {formik.touched.cardNumber && formik.errors.cardNumber && (
                <div className="error">{formik.errors.cardNumber}</div>
              )}

              <div className="input-group">
                <input
                  type="text"
                  name="expiryMonth"
                  placeholder="Ay (MM)"
                  maxLength={2}
                  value={formik.values.expiryMonth}
                  onChange={formik.handleChange}
                  onBlur={formik.handleBlur}
                />

                <input
                  type="text"
                  name="expiryYear"
                  placeholder="Yıl (YYYY)"
                  maxLength={4}
                  value={formik.values.expiryYear}
                  onChange={formik.handleChange}
                  onBlur={formik.handleBlur}
                />
              </div>

              {(formik.touched.expiryMonth && formik.errors.expiryMonth) ||
              (formik.touched.expiryYear && formik.errors.expiryYear) ? (
                <div className="error-group">
                  {formik.touched.expiryMonth && formik.errors.expiryMonth && (
                    <div className="error">{formik.errors.expiryMonth}</div>
                  )}
                  {formik.touched.expiryYear && formik.errors.expiryYear && (
                    <div className="error">{formik.errors.expiryYear}</div>
                  )}
                </div>
              ) : (
                ""
              )}

              <input
                type="text"
                name="cvv"
                placeholder="CVV"
                maxLength={3}
                value={formik.values.cvv}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
              />

              {formik.touched.cvv && formik.errors.cvv && (
                <div className="error">{formik.errors.cvv}</div>
              )}

              <div className="checkbox-container">
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    name="distanceSalesContract"
                    checked={formik.values.distanceSalesContract}
                    onChange={formik.handleChange}
                    onBlur={formik.handleBlur}
                  />
                  <span className="checkmark"></span>
                  <span className="checkbox-text">
                    <a
                      href="/on-bilgilendirme-formu"
                      target="_blank"
                      rel="noopener noreferrer"
                      style={{
                        fontWeight: "bold",
                        textDecoration: "underline",
                      }}
                    >
                      Ön Bilgilendirme Formunu
                    </a>{" "}
                    ve{" "}
                    <a
                      href="/mesafeli-satis-sozlesmesi"
                      target="_blank"
                      rel="noopener noreferrer"
                      style={{
                        fontWeight: "bold",
                        textDecoration: "underline",
                      }}
                    >
                      Mesafeli satış sözleşmelerini
                    </a>{" "}
                    okudum ve kabul ediyorum.
                  </span>
                </label>
                {formik.touched.distanceSalesContract &&
                  formik.errors.distanceSalesContract && (
                    <div className="error">
                      {formik.errors.distanceSalesContract}
                    </div>
                  )}
              </div>

              <div className="checkbox-container">
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    name="kvkkConsent"
                    checked={formik.values.kvkkConsent}
                    onChange={formik.handleChange}
                    onBlur={formik.handleBlur}
                  />
                  <span className="checkmark"></span>
                  <span className="checkbox-text">
                    <a
                      href="/kvkk-aydinlatma-metni"
                      target="_blank"
                      rel="noopener noreferrer"
                      style={{
                        fontWeight: "bold",
                        textDecoration: "underline",
                      }}
                    >
                      KVKK Aydınlatma Metni
                    </a>{" "}
                    ve Kişisel verilerin işlenmesine kabul ediyorum.
                  </span>
                </label>
                {formik.touched.kvkkConsent && formik.errors.kvkkConsent && (
                  <div className="error">{formik.errors.kvkkConsent}</div>
                )}
              </div>

              <div className="submitButtonOde">
                <button
                  className={
                    formik.isSubmitting ? "submitingButon" : "normalButton"
                  }
                  type="submit"
                  disabled={formik.isSubmitting}
                >
                  {formik.isSubmitting ? "Ödeniyor..." : "Öde"}
                </button>
              </div>
            </div>
          </div>
        </form>
      </Paper>

      <SiparisOzeti minOrderAmount={minOrderAmount} cartItems={cartItems} />
    </div>
  );
};

export default Odeme;
