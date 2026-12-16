import { useState } from "react";
import { BASE_URL } from "../config/baseApi";
import "./SiparisSorgu.scss";
import { useDispatch, useSelector } from "react-redux";
import { showAlertWithTimeoutKullanici } from "../redux/slices/alertKullaniciSlice";
import { clearLoading, setLoading } from "../redux/slices/loadingSlice";
import axios from "axios";
const SiparisSorgu = () => {
  const [email, setEmail] = useState("");
  const [orders, setOrders] = useState([]);

  const dispatch = useDispatch();
  const { isLoading } = useSelector((state) => state.loading);

  const handleSearch = async (e) => {
    e.preventDefault();

    if (!email.trim()) {
      dispatch(
        showAlertWithTimeoutKullanici({
          message: "Lütfen e-posta adresinizi giriniz.",
          status: "error",
        })
      );
      return;
    }

    dispatch(
      setLoading({
        isLoading: true,
        message: "Siparişler aranıyor...",
      })
    );

    try {
      const ordersResponse = await axios.get(
        // `${BASE_URL}/api/v1/order/username?username=${email}`
        `${BASE_URL}/api/v1/order/username/customer?username=${email}`
      );
      dispatch(
        showAlertWithTimeoutKullanici({
          message: "Siparişler getirildi",
          status: "success",
        })
      );
      setOrders(ordersResponse.data);
    } catch (error) {
      dispatch(
        showAlertWithTimeoutKullanici({
          message: error.response?.data?.message || "Bilinmeyen hata oluştu",
          status: "error",
        })
      );
    } finally {
      dispatch(clearLoading());
    }
  };

  return (
    <div className="siparis-sorgu">
      <div className="siparis-sorgu__container container">
        <h1 className="siparis-sorgu__title">Sipariş Sorgula</h1>
        <p className="siparis-sorgu__description">
          E-posta adresinizi girerek siparişlerinizi görüntüleyebilirsiniz.
        </p>

        {/* E-posta Giriş Formu */}
        <form onSubmit={handleSearch} className="siparis-sorgu__form">
          <div className="form-group">
            <label htmlFor="email" className="form-group__label">
              E-posta Adresi
            </label>
            <input
              type="email"
              id="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="ornek@email.com"
              className="form-group__input"
              required
            />
          </div>
          <div className="form-actions">
            <button
              type="submit"
              className="btn btn--primary"
              disabled={isLoading}
            >
              {isLoading ? "Aranıyor..." : "Siparişleri Ara"}
            </button>
          </div>
        </form>

        {/* Siparişler Tablosu */}
        {orders.length > 0 && (
          <div className="siparis-musteri-container">
            <div className="siparis-musteri-content">
              <table className="siparis-musteri-table">
                <thead className="siparis-musteri-table-header">
                  <tr className="siparis-musteri-table-row">
                    <th className="siparis-musteri-table-cell siparis-musteri-col-order-code">
                      Sipariş Kodu
                    </th>
                    <th className="siparis-musteri-table-cell siparis-musteri-col-products">
                      Ürünler
                    </th>
                    <th className="siparis-musteri-table-cell siparis-musteri-col-status">
                      Kargo Durumu
                    </th>
                  </tr>
                </thead>
                <tbody className="siparis-musteri-table-body">
                  {orders.map((order) => (
                    <tr
                      key={order.orderCode}
                      className="siparis-musteri-table-row"
                    >
                      <td className="siparis-musteri-table-cell">
                        {order.orderCode}
                      </td>
                      <td className="siparis-musteri-table-cell">
                        {(order?.maskedProductNames || []).join(", ") || "-"}
                      </td>
                      <td className="siparis-musteri-table-cell">
                        {order?.cargoStatus || "-"}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default SiparisSorgu;
