import { useEffect, useRef, useState } from "react";
import "./MrGlide.scss";
import Glide from "@glidejs/glide";
import ChevronRightIcon from "@mui/icons-material/ChevronRight";
import ChevronLeftIcon from "@mui/icons-material/ChevronLeft";
import { productDetailCoverChange } from "../redux/slices/productSlice";
import { useDispatch } from "react-redux";

const MrGlide = ({ images }) => {
  const dispatch = useDispatch();
  const [activeIndex, setActiveIndex] = useState(0);
  const glideRef = useRef(null);

  const handleImageClick = (image, index) => {
    setActiveIndex(index);
    dispatch(productDetailCoverChange(image));
  };

  useEffect(() => {
    if (glideRef.current) {
      glideRef.current.destroy();
    }

    glideRef.current = new Glide(".glideResim", {
      type: "slider",
      startAt: 0,
      perView: 3,
      breakpoints: {
        600: { perView: 1 },
      },
    });

    glideRef.current.mount();

    return () => {
      glideRef.current?.destroy();
      glideRef.current = null;
    };
  }, [images?.length]);

  useEffect(() => {
    setActiveIndex(0);
  }, [images]);

  return (
    <div className="glideResim">
      <div className="glide__track" data-glide-el="track">
        <ul className="glide__slides">
          {images?.map((image, index) => (
            <li
              key={index}
              className={`glide__slide ${
                index === activeIndex ? "active" : ""
              }`}
              onClick={() => handleImageClick(image.url, index)}
              style={{
                cursor: "pointer",
                border:
                  window.innerWidth < "768px" && index === activeIndex
                    ? "2px solid black"
                    : "none",
              }}
            >
              <div className="img">
                <img
                  src={image.url}
                  className="glide__slide-img"
                  alt={`slide-${index}`}
                />
              </div>
            </li>
          ))}
        </ul>
      </div>

      <div className="glide__arrows" data-glide-el="controls">
        <button
          style={{
            border: "none",
            fontSize: "10px",
            backgroundColor: "none",
            top: "45%",
            borderRadius: "30%",
            height: "70px",
            color: "black",
            boxShadow: "none",
            textShadow: "none",
            left: "-50px",
          }}
          className="glide__arrow glide__arrow--left"
          data-glide-dir="<"
        >
          <ChevronLeftIcon
            sx={{
              fontSize: "50px",
              display: "flex",
              justifyContent: "center",
              alignItems: "center",
            }}
          />
        </button>

        <button
          style={{
            border: "none",
            fontSize: "10px",
            backgroundColor: "none",
            borderRadius: "30%",
            top: "45%",
            height: "70px",
            color: "black",
            right: "-50px",
            boxShadow: "none",
            textShadow: "none",
          }}
          className="glide__arrow glide__arrow--right"
          data-glide-dir=">"
        >
          <ChevronRightIcon
            sx={{
              fontSize: "50px",
              display: "flex",
              justifyContent: "center",
              alignItems: "center",
            }}
          />
        </button>
      </div>

      <div className="glide__bullets" data-glide-el="controls[nav]">
        {images?.map((item, index) => (
          <button
            key={`urunImgs${index}`}
            className="glide__bullet"
            data-glide-dir={`=${index}`}
          ></button>
        ))}
      </div>
    </div>
  );
};

export default MrGlide;
