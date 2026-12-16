import "./Iletisim.scss";
import LocalPhoneIcon from "@mui/icons-material/LocalPhone";
import InstagramIcon from "@mui/icons-material/Instagram";
import EmailIcon from "@mui/icons-material/Email";
import PropTypes from "prop-types";

const Iletisim = ({ contactData }) => {
  // Helper function to capitalize first letter
  const capitalizeFirst = (str) => {
    return str.charAt(0).toUpperCase() + str.slice(1);
  };

  return (
    <div className="iletisim">
      <div className="container">
        <div className="content">
          <div className="map">
            <iframe
              src="https://maps.google.com/maps?q=Adalar%20Oto%20Sanayi%20Sitesi%20%C4%B0stanbul&output=embed"
              className="iframe"
              style={{ border: "0px" }}
              allowFullScreen=""
              loading="lazy"
              referrerPolicy="no-referrer-when-downgrade"
            ></iframe>
          </div>

          <div className="infoIletisim">
            <div className="itemIletisim">
              <h3>Mesai Saatlerimiz</h3>
              <div className="workingHoursGrid">
                {contactData?.openCloseHours?.map((day, index) => (
                  <div key={index} className="workingHoursItem">
                    <h4>{capitalizeFirst(day.day)}:</h4>
                    <p>
                      {day.hour} - {day.endHour}
                    </p>
                  </div>
                ))}
              </div>
            </div>

            <div className="itemIletisim">
              <h3>Adres Bilgilerimiz</h3>
              <p>
                {contactData?.addressLine1} {contactData?.postalCode}{" "}
                {contactData?.district}/{contactData?.city}
              </p>
            </div>

            <div className="itemIletisim">
              <h3>Telefon Numaralarımız</h3>
              <div className="itemList">
                <LocalPhoneIcon />
                <p>
                  <a href={`tel:${contactData?.phoneNo}`}>
                    {contactData?.phoneNo}
                  </a>
                </p>
              </div>
            </div>

            <div className="itemIletisim">
              <h3>Medya Hesaplarımız</h3>
              <div className="medyas">
                <a href={`mailto:${contactData?.email}`} className="itemList">
                  <EmailIcon />
                  <p>{contactData?.email}</p>
                </a>
                <a
                  id="sea"
                  target="_blank"
                  href={contactData?.instagramLink}
                  className="itemList"
                >
                  <InstagramIcon />
                  <p>{contactData?.instagram}</p>
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

Iletisim.propTypes = {
  contactData: PropTypes.shape({
    addressLine1: PropTypes.string,
    postalCode: PropTypes.string,
    district: PropTypes.string,
    city: PropTypes.string,
    phoneNo: PropTypes.string,
    email: PropTypes.string,
    instagramLink: PropTypes.string,
    instagram: PropTypes.string,
    workingHours: PropTypes.string,
    openCloseHours: PropTypes.arrayOf(
      PropTypes.shape({
        day: PropTypes.string.isRequired,
        hour: PropTypes.string.isRequired,
        endHour: PropTypes.string.isRequired,
      })
    ),
  }),
};

export default Iletisim;
