import "./App.scss";
import { Route, Routes, useLocation } from "react-router-dom";
import Anasayfa from "./pages/Anasayfa";
import Header from "./components/Header";
import FooterTop from "./components/FooterTop";
import Footer from "./components/Footer";
import Urunler from "./pages/Urunler";
import { useDispatch, useSelector } from "react-redux";
import UrunDetay from "./pages/UrunDetay";
import ScrollToTop from "./components/ScrollToTop";
import Sepet from "./pages/Sepet";
import Login from "./pages/Login";
import AdminDashboard from "./pages/AdminDashboard";
import UrunEkle from "./pages/UrunEkle";
import CookiePopup from "./components/CookiePopup";

import UrunDuzenle from "./pages/UrunDuzenle";
import CategoryCreate from "./pages/CategoryCreate";
import Profile from "./pages/Profile";
import Bilgiler from "./pages/Bilgiler";
import SifreDegistir from "./pages/SifreDegistir";
import Siparisler from "./pages/Siparisler";
import Ayarlar from "./pages/Ayarlar";
import SiparisOlustur from "./pages/SiparisOlustur";
import KisiAdresleri from "./pages/KisiAdresleri";
import SiparisMusteri from "./pages/SiparisMusteri";
import Dashboard from "./pages/Dashboard";
import AdminLogin from "./pages/AdminLogin";
import { useEffect, useState } from "react";
import { setLogin, setLogout } from "./redux/slices/authSlice";
import api from "./api/api";
import ProtectedRoute from "./context/ProtectedRoute";
import SiparisAlindi from "./pages/SiparisAlindi";
import CategoryForm from "./pages/categoryList_CategoryForm";
import UrunList from "./pages/UrunList";
import CustomerLogin from "./pages/CustomerLogin";
import CuponCreate from "./pages/CuponCreate";
import CuponList from "./pages/CuponList";
import SiparisRed from "./pages/SiparisRed";
import axios from "axios";
import { BASE_URL } from "./config/baseApi";
import GizlilikPolitikasi from "./pages/GizlilikPolitikasi";
import MesafeliSatisSozlesmesi from "./pages/MesafeliSatisSozlesmesi";
import OnBilgilendirmeFormu from "./pages/OnBilgilendirmeFormu";
import IadeIptalPolitikasi from "./pages/IadeIptalPolitikasi";
import KvkkAydinlatmaMetni from "./pages/KvkkAydinlatmaMetni";
import CookiePolicy from "./pages/CookiePolicy";
import Iletisim from "./pages/Iletisim";
import User from "./pages/User";
import SiparisSorgu from "./pages/SiparisSorgu";
import FirmaBilgileri from "./pages/FirmaBilgileri";
import MeslekKurallari from "./pages/MeslekKurallari";
import ProfileNav from "./pages/ProfileNav";

function App() {
  const location = useLocation();
  const isAdminRoute = location.pathname.startsWith("/admin");
  const isAdminPanel = location.pathname.startsWith("/admins");
  const dispatch = useDispatch();
  const { accessToken } = useSelector((state) => state.authSlice);
  const [contactData, setContactData] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const initializeApp = async () => {
      try {
        const silentLogin = async () => {
          try {
            const response = await api.post(
              `${BASE_URL}/api/v1/auth/refresh`,
              {},
              { withCredentials: true }
            );
            const data = response.data;
            dispatch(setLogin(data));
          } catch (error) {
            console.log(error);
            dispatch(setLogout());
          }
        };

        const contact = async () => {
          try {
            const response = await axios.get(
              `${BASE_URL}/api/v1/merchant/public-detail`
            );
            setContactData(response.data);
          } catch (error) {
            console.log(error);
          }
        };

        if (!accessToken) {
          await Promise.all([silentLogin(), contact()]);
        }
      } finally {
        setIsLoading(false);
      }
    };

    initializeApp();
  }, [dispatch, accessToken]);

  if (isLoading) {
    return <div>Yükleniyor</div>;
  }

  return (
    <>
      <CookiePopup />
      {!isAdminPanel && <Header />}
      <ScrollToTop />

      <Routes>
        <Route path="/" element={<Anasayfa />} />
        <Route path="/kategoriler" element={<Urunler />} />
        <Route path="/kategoriler/:categoryLinkName" element={<Urunler />} />
        <Route
          path="/urunler/:productLinkName"
          element={
            <UrunDetay
              name={contactData?.name}
              phoneNo={contactData?.phoneNo}
            />
          }
        />
        <Route
          path="/sepet"
          element={<Sepet minOrderAmount={contactData?.minOrderAmount} />}
        />
        <Route path="/customerlogin" element={<Login />} />
        <Route path="/customerregister" element={<CustomerLogin />} />
        <Route path="/admin-login" element={<AdminLogin />} />
        <Route
          path="/siparis"
          element={
            <SiparisOlustur minOrderAmount={contactData?.minOrderAmount} />
          }
        />
        <Route path="/success-payment" element={<SiparisAlindi />} />
        <Route path="/fail-payment" element={<SiparisRed />} />
        <Route path="/siparis-sorgula" element={<SiparisSorgu />} />

        <Route
          path="/iletisim"
          element={<Iletisim contactData={contactData} />}
        />
        <Route path="/gizlilik-politikasi" element={<GizlilikPolitikasi />} />
        <Route
          path="/mesafeli-satis-sozlesmesi"
          element={<MesafeliSatisSozlesmesi />}
        />
        <Route
          path="/on-bilgilendirme-formu"
          element={<OnBilgilendirmeFormu />}
        />
        <Route
          path="/iade-ve-iptal-politikasi"
          element={<IadeIptalPolitikasi />}
        />
        <Route
          path="/kvkk-aydinlatma-metni"
          element={<KvkkAydinlatmaMetni />}
        />

        <Route path="/cerez-politikasi" element={<CookiePolicy />} />
        <Route path="/firma-bilgileri" element={<FirmaBilgileri />} />
        <Route path="/meslek-kurallari" element={<MeslekKurallari />} />

        <Route
          path="/admins"
          element={
            <ProtectedRoute redirectTo="/admin-login" allowedRoles={["ADMIN"]}>
              <AdminDashboard />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<Dashboard />} />
          <Route path="urunler" element={<UrunList />} />
          <Route path="urunekle" element={<UrunEkle />} />
          <Route path="urunler/:productLinkName" element={<UrunDuzenle />} />
          <Route path="kategoriler" element={<CategoryForm />} />
          <Route path="kategoriekle" element={<CategoryCreate />} />
          <Route path="kuponekle" element={<CuponCreate />} />
          <Route path="kuponlistele" element={<CuponList />} />

          <Route path="siparisler" element={<Siparisler />} />
          <Route path="ayarlar" element={<Ayarlar />} />
          <Route path="kullanicilar" element={<User />} />
        </Route>

        <Route
          path="/profil"
          element={
            <ProtectedRoute>
              <Profile />
            </ProtectedRoute>
          }
        >
          <Route path="bilgiler" element={<Bilgiler />} />
          <Route path="adreslerim" element={<KisiAdresleri />} />
          <Route path="sifredegistir" element={<SifreDegistir />} />
          <Route path="siparislerim" element={<SiparisMusteri />} />
        </Route>

        <Route
          path="/profile-yonlendir"
          element={
            <ProtectedRoute allowedRoles={["CUSTOMER"]}>
              <ProfileNav />
            </ProtectedRoute>
          }
        />
      </Routes>

      {!isAdminRoute && <FooterTop contactData={contactData} />}
      {!isAdminRoute && <Footer contactData={contactData} />}
    </>
  );
}

export default App;
