import { useEffect, useMemo, useState } from "react";
import "./SiparisOlustur.scss";
import Adres from "./Adres";
import Odeme from "./Odeme";
import { Step, StepLabel, Stepper } from "@mui/material";
import { useDispatch, useSelector } from "react-redux";
import OdemeSkeleton from "./OdemeSkeleton";
import { fetchCartItemsLoggedIn } from "../redux/slices/sepetCartSlice";
import { useNavigate } from "react-router-dom";

const SiparisOlustur = ({ minOrderAmount }) => {
  const [activeStep, setActiveStep] = useState(0);
  const steps = ["Adres Bilgisi", "Ödeme"];
  const { isAuthChecked, isLogin } = useSelector((state) => state.authSlice);
  const { baslangıcState } = useSelector((state) => state.sepet);
  const [hazir, setHazir] = useState(false);
  const [flag, setFlag] = useState(false);

  const dispatch = useDispatch();
  const navigate = useNavigate();

  const handleNext = () => {
    if (activeStep < steps.length - 1) {
      if (hazir) {
        setActiveStep((prevActiveStep) => prevActiveStep + 1);
        setFlag(true);
      } else {
        setFlag(true);
        window.scrollTo({ top: 250, behavior: "smooth" });
      }
    }
  };

  const handleBack = () => {
    if (activeStep > 0) {
      setActiveStep((prevActiveStep) => prevActiveStep - 1);
    }
    if (activeStep === 0) {
      navigate("/sepet");
    }
  };

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, [activeStep]);

  const StepContent = useMemo(() => {
    switch (activeStep) {
      case 0:
        return (
          <Adres
            setHazir={setHazir}
            minOrderAmount={minOrderAmount}
            flag={flag}
            setFlag={setFlag}
          />
        );
      case 1:
        return <Odeme minOrderAmount={minOrderAmount} />;
      default:
        return null;
    }
  }, [activeStep, flag]);

  useEffect(() => {
    if (!isAuthChecked) return;

    const fetchData = async () => {
      if (isLogin) {
        try {
          const response = await dispatch(fetchCartItemsLoggedIn()).unwrap();
          const hasCartItems =
            Array.isArray(response?.details) && response.details.length > 0;
          if (!hasCartItems) {
            navigate("/kategoriler");
          }
        } catch (error) {
          console.error("Sepet verisi alınırken hata:", error);
          navigate("/kategoriler");
        }
      } else {
        const hasLocalCart =
          Array.isArray(baslangıcState) && baslangıcState.length > 0;
        if (!hasLocalCart) {
          navigate("/kategoriler");
        }
      }
    };

    fetchData();
  }, [isAuthChecked, isLogin, baslangıcState]);

  if (!isAuthChecked) {
    return <OdemeSkeleton />;
  }

  return (
    <div className="SiparisOlustur">
      <div className="container">
        <div className="siparisOlusturContent">
          <Stepper
            className="airDropsStepper"
            activeStep={activeStep}
            alternativeLabel
          >
            {steps.map((label) => (
              <Step key={label}>
                <StepLabel>{label}</StepLabel>
              </Step>
            ))}
          </Stepper>

          <div className="ucusBilgileri">
            <div className="airDropSection">{StepContent}</div>
          </div>

          <div className="airDropController">
            <button
              className={activeStep < 0 ? "buttonDisabled" : "button"}
              disabled={activeStep < 0}
              onClick={handleBack}
            >
              {activeStep === 0 ? "Sepete Dön" : "Geri"}
            </button>
            {activeStep !== steps.length - 1 && (
              <button
                id="bitirButtonuu"
                className="button"
                onClick={handleNext}
              >
                İleri
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default SiparisOlustur;
