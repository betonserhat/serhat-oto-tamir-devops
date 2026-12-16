import { useMemo } from "react";
import { useSelector } from "react-redux";
import MrGlide from "./MrGlide";
import "./GalleryPriceDetail.scss";
import WhatsAppIcon from "@mui/icons-material/WhatsApp";
import NameAndMarka from "./NameAndMarka";
import FiyatActions from "./FiyatActions";

const GalleryPriceDetail = ({ productDetail, phoneNo, name }) => {
  const { productDetailCover } = useSelector((state) => state.products);

  const galleryImages = useMemo(() => {
    const images = [];

    if (Array.isArray(productDetail?.productImage)) {
      images.push(...productDetail.productImage);
    }

    if (!images.length && productDetail?.coverImage?.url) {
      images.push({ url: productDetail.coverImage.url });
    }

    const uniqueUrls = new Set();
    return images.filter((image) => {
      const url = image?.url;
      if (!url || uniqueUrls.has(url)) {
        return false;
      }
      uniqueUrls.add(url);
      return true;
    });
  }, [productDetail]);

  return (
    <div className="container">
      <div className="mainSectionSide">
        <div className="product-gallery">
          <div className="product-thump">
            <MrGlide images={galleryImages} />
          </div>

          <div className="single-img">
            <img src={productDetailCover} alt="Selected Product" />
          </div>
        </div>

        <div className="rightActionSide">
          <NameAndMarka
            marka={name || ""}
            stokKodu={productDetail.id}
            name={productDetail.name}
            desc={productDetail.description}
          />

          <div className="detailRow">
            <FiyatActions
              id={productDetail.id}
              birim={"Adet"}
              fiyat={productDetail?.salePrice}
              indirimliFiyat={productDetail?.comparePrice}
            />
          </div>

          <a
            href={`https://wa.me/${phoneNo || ""}`}
            target="_blank"
            className="whatsappSiparis"
          >
            <WhatsAppIcon className="icon" />
            <div className="right">
              <div className="text">
                <h3>WhatsApp Sipariş Hattı</h3>
                <p>
                  WhatsApp üzerinden sipariş için <span>buraya</span> tıklayın
                </p>
              </div>
            </div>
          </a>
        </div>
      </div>
    </div>
  );
};

export default GalleryPriceDetail;
