import "./Anasayfa.scss";
import FullImg from "../components/FullImg";
import { useEffect } from "react";
import { getProductsCategoryLinkNameUser } from "../redux/slices/productSlice";
import { useDispatch, useSelector } from "react-redux";
import { showAlertWithTimeoutKullanici } from "../redux/slices/alertKullaniciSlice";
import { setLoading } from "../redux/slices/loadingSlice";
import WhoFounder from "../components/WhoFounder";
import WhyOur from "../components/WhyOur";
import SliderLeft from "../components/SliderLeft";
import FadeInSection from "../components/FadeInSection";
import AnaProduct from "../components/AnaProduct";
import SikcaSorulan from "../components/SikcaSorulan";
import PopulerProduct from "../components/PopulerProduct";
import Slider from "../components/Slider";
import AnasayfaSkeleton from "./AnasayfaSkeleton";

const Anasayfa = () => {
  const dispatch = useDispatch();
  const { products } = useSelector((state) => state.products);
  const isLoading = useSelector((state) => state.loading.isLoading);

  const sections2 = [
    <PopulerProduct
      key="populer-product"
      title={"Fırsat Ürünleri"}
      desc={"Ürünlerimiz sayfasına göz atın"}
      products={products}
    />,
    <WhoFounder key="who-founder" />,
    <WhyOur key="why-our" loading={isLoading} />,
  ];

  useEffect(() => {
    const getProductsAnasayfa = async () => {
      dispatch(setLoading({ isLoading: true }));
      try {
        await dispatch(
          getProductsCategoryLinkNameUser({
            linkName: "firsat-urunleri",
            min: 0,
            max: 30000,
          })
        ).unwrap();
      } catch (error) {
        dispatch(
          showAlertWithTimeoutKullanici({
            message: error.message,
            status: "error",
          })
        );
      } finally {
        dispatch(setLoading({ isLoading: false }));
      }
    };

    getProductsAnasayfa();
  }, [dispatch]);

  if (isLoading) {
    return <AnasayfaSkeleton />;
  }

  return (
    <div className="anasayfa">
      <div className="topSideAnasayfa">
        <div className="container">
          <div className="topSideAnasayfaContent">
            <Slider loading={isLoading} />
            <SliderLeft />
          </div>
        </div>
      </div>

      <FadeInSection>
        <AnaProduct />
      </FadeInSection>

      <FullImg />

      {sections2.map((Section, index) => (
        <FadeInSection key={index}>{Section}</FadeInSection>
      ))}

      <SikcaSorulan />
    </div>
  );
};

export default Anasayfa;
