import { useSelector, useDispatch } from "react-redux";
import {
  updateAddress,
  updateFarkliAdres,
  resetAdress,
  updataSelectedAdresId,
  resetCheckout,
} from "../redux/slices/siparisSlice";
import { Paper } from "@mui/material";
import "./Adres.scss";
import SiparisOzeti from "../components/SiparisOzeti";
import { useEffect, useState } from "react";
import {
  fetchCartItems,
  fetchCartItemsLoggedIn,
} from "../redux/slices/sepetCartSlice";
import { getAdress, getCity, getDistrict } from "../api/apiAdress";
import DoneOutlineIcon from "@mui/icons-material/DoneOutline";
import { showAlertWithTimeout } from "../redux/slices/alertSlice";
import OdemeSkeleton from "./OdemeSkeleton";
import { clearLoading, setLoading } from "../redux/slices/loadingSlice";
import { checkoutValidation } from "./checkoutValidation";
import * as Yup from "yup";

export default function Adres({ minOrderAmount, setHazir, flag, setFlag }) {
  const dispatch = useDispatch();
  const { address, diffAddress, selectedAdresId } = useSelector(
    (state) => state.siparisSlice
  );
  const { status, baslangıcState, cartItems } = useSelector(
    (state) => state.sepet
  );
  const { isLoading } = useSelector((state) => state.loading);
  const { isLogin, isAuthChecked } = useSelector((state) => state.authSlice);
  const [addressesOlan, setAddressesOlan] = useState([]);
  const [citys, setCitys] = useState([]);
  const [districts, setDistricts] = useState([]);
  const [errors, setErrors] = useState({});

  const fetchAddresses = async () => {
    try {
      const response = await getAdress();
      if (response.length === 0) {
        dispatch(updateFarkliAdres(true));
      }
      setAddressesOlan(response);
    } catch (error) {
      dispatch(
        showAlertWithTimeout({ message: error.message, status: "error" })
      );
    }
  };

  useEffect(() => {
    if (!isAuthChecked) return;

    const fetchData = async () => {
      dispatch(setLoading({ isLoading: true, message: "Yükleniyor" }));
      dispatch(resetCheckout());
      setFlag(false);

      try {
        if (isLogin) {
          await dispatch(fetchCartItemsLoggedIn()).unwrap();
          await fetchAddresses();
        } else {
          await dispatch(fetchCartItems(baslangıcState)).unwrap();
          dispatch(updateFarkliAdres(true));
        }
        setCitys(await getCity());
      } catch (error) {
        dispatch(
          showAlertWithTimeout({ message: error.message, status: "error" })
        );
      } finally {
        setTimeout(() => dispatch(clearLoading()), 350);
      }
    };

    fetchData();
  }, [baslangıcState, dispatch, isLogin, isAuthChecked]);

  useEffect(() => {
    if (!address.cityCode) {
      setDistricts([]);
      return;
    }
    getDistrict(address.cityCode)
      .then(setDistricts)
      .catch((error) => console.log(error));
  }, [address.cityCode]);

  useEffect(() => {
    const validateForm = async () => {
      try {
        await checkoutValidation.validate(
          { address, diffAddress, selectedAdresId },
          { abortEarly: false }
        );
        setErrors({});
        setHazir(true);
      } catch (err) {
        if (err instanceof Yup.ValidationError) {
          const newErrors = {};
          err.inner.forEach((e) => {
            newErrors[e.path] = e.message;
          });
          setErrors(newErrors);
        }
        setHazir(false);
      }
    };

    validateForm();
  }, [address, diffAddress, selectedAdresId]);

  const set = (patch) => dispatch(updateAddress({ ...address, ...patch }));
  const err = (key) =>
    flag && errors[`address.${key}`] ? (
      <span className="error">{errors[`address.${key}`]}</span>
    ) : null;

  if (isLoading || status == "LOADING") {
    return <OdemeSkeleton />;
  }

  return (
    <div className="siparisAdresSection">
      <Paper sx={{ boxShadow: 4, borderRadius: 1 }} className="formAdres">
        <form className="address-formm" onSubmit={(e) => e.preventDefault()}>
          {!isLogin && (
            <div className="warning">
              Zaten üye misiniz? <a href="/customerlogin">Giriş yapın</a>
            </div>
          )}

          {isLogin && addressesOlan.length > 0 && (
            <label className="checkbox">
              <input
                type="checkbox"
                checked={diffAddress}
                onClick={() => {
                  dispatch(resetAdress());
                  dispatch(updataSelectedAdresId(null));
                }}
                onChange={(e) => dispatch(updateFarkliAdres(e.target.checked))}
              />
              Farklı bir adres girmek istiyorum
            </label>
          )}

          {diffAddress && (
            <div className="adressAsil">
              <h2>Teslimat Bilgileri</h2>

              <div className="row two">
                <div>
                  <input
                    placeholder="Ad"
                    value={address.firstName}
                    onChange={(e) => set({ firstName: e.target.value })}
                  />
                  {err("firstName")}
                </div>
                <div>
                  <input
                    placeholder="Soyad"
                    value={address.lastName}
                    onChange={(e) => set({ lastName: e.target.value })}
                  />
                  {err("lastName")}
                </div>
              </div>

              <div className="row two">
                <div>
                  <div className="phone-input-wrapper">
                    <div className="phone-prefix">+90</div>
                    <input
                      maxLength={10}
                      type="tel"
                      inputMode="numeric"
                      placeholder="5xx xxx xx xx"
                      value={address.phoneNo.replace("+90", "")}
                      onChange={(e) =>
                        set({
                          phoneNo: `+90${e.target.value.replace(/\D/g, "")}`,
                        })
                      }
                    />
                  </div>
                  {err("phoneNo")}
                </div>
                <div>
                  <input
                    type="email"
                    placeholder="E-posta"
                    value={address.username}
                    onChange={(e) => set({ username: e.target.value })}
                  />
                  {err("username")}
                </div>
              </div>

              <div className="row two">
                <div>
                  <select
                    value={address.cityCode}
                    onChange={(e) => {
                      const selectedCity = citys.find(
                        (city) => city.cityCode === e.target.value
                      );
                      set({
                        cityCode: e.target.value,
                        city: selectedCity ? selectedCity.name : "",
                        districtId: "",
                        district: "",
                      });
                    }}
                  >
                    <option value="">İl</option>
                    {citys.map((city) => (
                      <option key={city.cityCode} value={city.cityCode}>
                        {city.name}
                      </option>
                    ))}
                  </select>
                  {err("cityCode")}
                </div>
                <div>
                  <select
                    value={address.districtId}
                    disabled={!address.cityCode}
                    onChange={(e) => {
                      const selectedDistrict = districts.find(
                        (d) => d.districtId == e.target.value
                      );
                      set({
                        districtId: e.target.value,
                        district: selectedDistrict ? selectedDistrict.name : "",
                      });
                    }}
                  >
                    <option value="">İlçe</option>
                    {districts.map((district) => (
                      <option
                        key={district.districtId}
                        value={district.districtId}
                      >
                        {district.name}
                      </option>
                    ))}
                  </select>
                  {err("districtId")}
                </div>
              </div>

              <div>
                <textarea
                  rows={3}
                  placeholder="Açık adres (mahalle, sokak, bina no, daire)"
                  value={address.addressLine1}
                  onChange={(e) => set({ addressLine1: e.target.value })}
                />
                {err("addressLine1")}
              </div>
            </div>
          )}

          {isLogin && addressesOlan.length > 0 && !diffAddress && (
            <div>
              <div className="adresesContent">
                {addressesOlan.map((adres) => (
                  <div
                    key={adres.id}
                    onClick={() => {
                      dispatch(updataSelectedAdresId(adres.id));
                      dispatch(updateAddress(adres));
                    }}
                    className={
                      selectedAdresId == adres.id
                        ? "kayitliAdres paper selectedAdres"
                        : "kayitliAdres paper"
                    }
                  >
                    <div className="top">
                      <h4 className="adressTitle">
                        {adres.firstName} {adres.lastName}
                      </h4>
                      {selectedAdresId == adres.id && (
                        <DoneOutlineIcon className="iconTop" />
                      )}
                    </div>
                    <div className="phone">
                      <p className="name">{adres.phoneNo}</p>
                    </div>
                    <div className="section">
                      <p className="adres">
                        {adres.addressLine1} <br />
                        {adres.district} / {adres.city}
                      </p>
                    </div>
                  </div>
                ))}
              </div>

              {flag && errors["selectedAdresId"] && (
                <span className="error">{errors["selectedAdresId"]}</span>
              )}
            </div>
          )}
        </form>
      </Paper>

      <SiparisOzeti minOrderAmount={minOrderAmount} cartItems={cartItems} />
    </div>
  );
}
