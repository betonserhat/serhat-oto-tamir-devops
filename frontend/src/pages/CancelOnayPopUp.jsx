import { useDispatch } from "react-redux";
import api from "../api/api";
import { BASE_URL } from "../config/baseApi";
import "./CancelOnayPopUp.scss";
import { showAlertWithTimeout } from "../redux/slices/alertSlice";
import { useState } from "react";

const CancelOnayPopUp = ({ order, onClose, setIsSubmit }) => {
  const [isLoading, setIsloading] = useState(false);
  const dispatch = useDispatch();

  const handleDeleteSubmit = async (e) => {
    e.preventDefault();
    setIsloading(true);
    try {
      await api.post(
        `${BASE_URL}/api/v1/order/cargo-cancel?orderCode=${order.orderCode}`
      );

      setTimeout(() => {
        dispatch(
          showAlertWithTimeout({
            message: "Sipariş iptal edildi",
            status: "success",
          })
        );
      }, 400);
    } catch (error) {
      setTimeout(() => {
        dispatch(
          showAlertWithTimeout({
            message: error?.response?.data || error.message || "Hata Oluştu",
            status: "error",
          })
        );
      }, 400);
    } finally {
      setIsloading(false);
      onClose();
      setIsSubmit((prev) => !prev);
    }
  };

  return (
    <div className="popupAdresler">
      <form onSubmit={handleDeleteSubmit} className="popupAdresler-inner">
        <p>Bu siparişi iptal etmek istediğinize emin misiniz?</p>
        <div className="popupAdresler-buttons">
          <button
            onClick={() => {
              onClose();
            }}
            type="button"
            className="cancel"
          >
            Vazgeç
          </button>
          <button
            disabled={isLoading}
            type="submit"
            className={isLoading ? "confirm disabled" : "confirm"}
          >
            {isLoading ? "İptal Ediliyor..." : "İptal Et"}
          </button>
        </div>
      </form>
    </div>
  );
};

export default CancelOnayPopUp;
