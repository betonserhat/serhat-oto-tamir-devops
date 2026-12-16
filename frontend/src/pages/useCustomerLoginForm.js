import { useDispatch } from "react-redux";
import { useNavigate } from "react-router-dom";
import { useFormik } from "formik";
import { customerLoginValidationSchema } from "./customerLoginValidation";
import axios from "axios";
import { showAlertWithTimeoutKullanici } from "../redux/slices/alertKullaniciSlice";
import { BASE_URL } from "../config/baseApi";
import { clearLoading, setLoading } from "../redux/slices/loadingSlice";

export const useCustomerLoginForm = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const formik = useFormik({
    initialValues: {
      firstName: "",
      lastName: "",
      username: "",
      password: "",
      rePassword: "",
      privacyPolicy: false,
    },
    validationSchema: customerLoginValidationSchema,
    onSubmit: async (values, { setSubmitting }) => {
      dispatch(setLoading({ isLoading: true, message: "Ürün ekleniyor..." }));
      try {
        await axios.post(`${BASE_URL}/api/v1/customer`, values);
        setTimeout(() => {
          dispatch(
            showAlertWithTimeoutKullanici({
              message: "Hesabınız oluşturuldu, giriş yapabilirsiniz",
              status: "success",
            })
          );
        }, 400);
        navigate("/customerlogin");
      } catch (error) {
        setTimeout(() => {
          dispatch(
            showAlertWithTimeoutKullanici({
              message:
                error.response?.data?.message || "Bilinmeyen hata oluştu",
              status: "error",
            })
          );
        }, 400);
      } finally {
        dispatch(clearLoading());
        setSubmitting(false);
      }
    },
  });

  return formik;
};
