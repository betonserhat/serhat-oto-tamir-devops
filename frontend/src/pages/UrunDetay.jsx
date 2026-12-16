import { useEffect } from "react";
import "./UrunDetay.scss";
import { useParams } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import {
  getProductDetail,
  getProductsCategoryLinkNameUser,
} from "../redux/slices/productSlice";
import GalleryPriceDetail from "../components/GalleryPriceDetail";
import ProjelerGlide from "../components/urunDetayGlide_ProjelerGlide";
import Baslik from "../components/Baslik";
import UrunDetaySkeleton from "./UrunDetaySkeleton";
import { clearLoading, setLoading } from "../redux/slices/loadingSlice";
import { showAlertWithTimeoutKullanici } from "../redux/slices/alertKullaniciSlice";
import SikcaSorulan from "../components/SikcaSorulan";

const UrunDetay = ({ phoneNo, name }) => {
  const { productLinkName } = useParams();
  const dispatch = useDispatch();
  const { products, productDetail, productsStatus, productDetailStatus } =
    useSelector((state) => state.products);

  useEffect(() => {
    const fetchData = async () => {
      dispatch(
        setLoading({ isLoading: true, message: "Urun Detay Yukleniyor" })
      );
      try {
        await dispatch(getProductDetail(productLinkName)).unwrap();
        await dispatch(
          getProductsCategoryLinkNameUser({
            linkName: "firsat-urunleri",
            min: 0,
            max: 30000,
          })
        ).unwrap();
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
        dispatch(clearLoading());
      }
    };

    fetchData();
  }, [dispatch, productLinkName]);

  return (
    <>
      {productDetailStatus == "SUCCESS" && productsStatus == "SUCCESS" ? (
        <div className="projeDetay">
          <GalleryPriceDetail
            productDetail={productDetail}
            phoneNo={phoneNo}
            name={name}
          />

          <div className="digerUrunler">
            <div className="container">
              <Baslik
                title={"Fırsat Ürünleri"}
                desc={"Sizler İçin En İyisi Burada Diyebiliriz"}
              />

              <ProjelerGlide
                key={window.location.pathname}
                perView={5}
                products={products}
              />
            </div>
          </div>

          <SikcaSorulan />
        </div>
      ) : (
        <UrunDetaySkeleton />
      )}
    </>
  );
};

export default UrunDetay;
