import { Link } from "react-router-dom";
import "./Navbar.scss";
import Avatar from "@mui/material/Avatar";

const Navbar = () => {
  return (
    <div className="navbar">
      <div className="container">
        <div className="navbarWrapper">
          <div className="navbarRight">
            <Link to={"/"} className="avatarTamplate">
              <Avatar alt="Serhat Oto Tamir" />
              <span>Serhat Oto Tamir</span>
            </Link>
          </div>

          <div className="navbarLeft">
            {/*<button
              style={{
                background: "transparent",
                borderRadius: "20px",
              }}
            >
              <MenuIcon
                style={{
                  background: "transparent",
                  color: "rgb(24, 20, 36)",
                }}
                className="iconn"
              />
            </button> */}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Navbar;
