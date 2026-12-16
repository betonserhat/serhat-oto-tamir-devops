import "./FiyatActions.scss";
import HorizontalRuleIcon from "@mui/icons-material/HorizontalRule";
import AddIcon from "@mui/icons-material/Add";
import { useEffect, useMemo, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { addToCart } from "../redux/slices/sepetCartSlice";
import api from "../api/api";
import { BASE_URL } from "../config/baseApi";
import { showAlertWithTimeoutKullanici } from "../redux/slices/alertKullaniciSlice";
import { clearLoading, setLoading } from "../redux/slices/loadingSlice";

const FiyatActions = ({
  id,
  fiyat,
  indirimliFiyat,
  birim,
}) => {
  const { isLogin, isAuthChecked } = useSelector((state) => state.authSlice);
  const [sayi, setSayi] = useState(1);

  const dispatch = useDispatch();
  const { isLoading } = useSelector((state) => state.loading);
  const { role } = useSelector((state) => state.authSlice);

  useEffect(() => {
    setSayi(1);
  }, [id]);

  const azalt = () => {
    if (sayi > 1) {
      setSayi(sayi - 1);
    }
  };

  const arttir = () => {
    if (sayi < 99) {
      setSayi(sayi + 1);
    }
  };

  const handleSepeteEkle = async () => {
    if (!isAuthChecked || isLoading) return;

    dispatch(setLoading({ isLoading: true, message: "Ürün ekleniyor..." }));

    try {
      if (isLogin) {
        await api.put(`${BASE_URL}/api/v1/card`, {
          cardItems: [
            {
              productId: id,
              quantity: sayi,
            },
          ],
        });
      } else {
        dispatch(
          addToCart({
            productId: id,
            quantity: sayi,
          })
        );
      }
      setTimeout(() => {
        dispatch(
          showAlertWithTimeoutKullanici({
            message: "Sepete Eklendi",
            status: "success",
          })
        );
      }, 400);
      setSayi(1);
    } catch (error) {
      setTimeout(() => {
        dispatch(
          showAlertWithTimeoutKullanici({
            message: error.response.data,
            status: "error",
          })
        );
      }, 400);
    } finally {
      setTimeout(() => {
        dispatch(clearLoading());
      }, 400);
    }
  };

  const { displayPrice, basePrice, discountRate } = useMemo(() => {
    const numericFiyat = Number(fiyat) || 0;
    const numericIndirimli = Number(indirimliFiyat) || 0;

    const hasDiscount =
      numericFiyat > 0 &&
      numericIndirimli > 0 &&
      numericIndirimli !== numericFiyat;

    const higherPrice = hasDiscount
      ? Math.max(numericFiyat, numericIndirimli)
      : numericFiyat || numericIndirimli;

    const lowerPrice = hasDiscount
      ? Math.min(numericFiyat, numericIndirimli)
      : numericIndirimli || numericFiyat;

    const rate =
      hasDiscount && higherPrice > 0
        ? Math.round(((higherPrice - lowerPrice) / higherPrice) * 100)
        : 0;

    return {
      displayPrice: lowerPrice,
      basePrice: hasDiscount ? higherPrice : null,
      discountRate: rate,
    };
  }, [fiyat, indirimliFiyat]);

  const isAddDisabled = isLoading;

  const buttonLabel = useMemo(() => {
    if (isLoading) {
      return "Ekleniyor";
    }

    return "Sepete Ekle";
  }, [isLoading]);

  return (
    <div className="fiyatAction">
      <div className="price">
        {basePrice && <span className="fiyat">{basePrice.toFixed(2)} TL</span>}
        <span className="indirimliFiyat">{displayPrice.toFixed(2)} TL</span>
        {discountRate > 0 && (
          <span className="etiket">%{discountRate} indirim</span>
        )}
      </div>

      <div className="buttons">
        <div className="sayac">
          <HorizontalRuleIcon
            className="icon"
            onClick={() => {
              azalt();
            }}
          />
          <span style={{ fontWeight: "bold" }} className="sayi">
            {sayi}
          </span>
          <span className="birim">{birim}</span>
          <AddIcon
            className="icon"
            onClick={() => {
              arttir();
            }}
          />
        </div>
        <div className="sepeteEkle">
          <button
            onClick={handleSepeteEkle}
            className={`btnSepet ${
              isAddDisabled || role === "ADMIN" ? "disabledButton" : ""
            }`}
            disabled={isAddDisabled || role === "ADMIN"}
          >
            {buttonLabel}
          </button>
        </div>

        {/* Favori butonu ileride yeniden eklenecek */}
      </div>
    </div>
  );
};

export default FiyatActions;
