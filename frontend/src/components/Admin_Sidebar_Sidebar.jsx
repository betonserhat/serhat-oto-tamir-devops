import "./Admin_Sidebar_Sidebar.scss";
import InfoOutlinedIcon from "@mui/icons-material/InfoOutlined";
import { NavLink } from "react-router-dom";
import api from "../api/api";
import { BASE_URL } from "../config/baseApi";
import { useDispatch } from "react-redux";
import { setLogout } from "../redux/slices/authSlice";
import LogoutIcon from "@mui/icons-material/Logout";
import PersonIcon from "@mui/icons-material/Person";
import FormatListBulletedIcon from "@mui/icons-material/FormatListBulleted";
import BentoIcon from "@mui/icons-material/Bento";
import LocalActivityIcon from "@mui/icons-material/LocalActivity";
import ShoppingBasketIcon from "@mui/icons-material/ShoppingBasket";
import SettingsIcon from "@mui/icons-material/Settings";

const Sidebar = () => {
  const dispatch = useDispatch();
  return (
    <div className="panelSidebar">
      <div className="top">
        <div className="brandMark">S</div>
        <div className="brandText">
          <h3 className="logo">Serhat Oto Tamir</h3>
          <span>Yönetim Paneli</span>
        </div>
      </div>

      <div className="bottom">
        <ul>
          <li className="groupLabel">Genel</li>
          <li>
            <NavLink to="/admins/dashboard">
              <InfoOutlinedIcon className="icon" />
              <span>Genel Bakış</span>
            </NavLink>
          </li>
          <li>
            <NavLink to="/admins/siparisler">
              <ShoppingBasketIcon className="icon" />
              <span>Siparişler</span>
            </NavLink>
          </li>
          <li className="groupLabel">Katalog</li>
          <li>
            <NavLink to="/admins/urunler">
              <FormatListBulletedIcon className="icon" />
              <span>Ürünler</span>
            </NavLink>
          </li>
          <li>
            <NavLink to="/admins/kategoriler">
              <BentoIcon className="icon" />
              <span>Kategoriler</span>
            </NavLink>
          </li>
          <li>
            <NavLink to="/admins/kuponlistele">
              <LocalActivityIcon className="icon" />
              <span>Kuponlar</span>
            </NavLink>
          </li>
          <li className="groupLabel">Yönetim</li>
          <li>
            <NavLink to="/admins/kullanicilar">
              <PersonIcon className="icon" />
              <span>Müşteriler</span>
            </NavLink>
          </li>
          <li>
            <NavLink to="/admins/ayarlar">
              <SettingsIcon className="icon" />
              <span>Ayarlar</span>
            </NavLink>
          </li>

          <li style={{ marginBottom: "10px" }}>
            <button
              onClick={async () => {
                try {
                  await api.post(`${BASE_URL}/api/v1/auth/refresh/logout`);
                  dispatch(setLogout());
                } catch (error) {
                  console.log(error);
                }
              }}
            >
              <LogoutIcon className="icon" />
              <span>Çıkış Yap</span>
            </button>
          </li>
        </ul>
      </div>
    </div>
  );
};

export default Sidebar;
