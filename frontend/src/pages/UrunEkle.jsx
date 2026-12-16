import "./urunEkle_UrunEkle.scss";
import { useEffect } from "react";
import LoadingBar from "../components/LoadingBar";
import { useSelector, useDispatch } from "react-redux";
import { getCategories } from "../redux/slices/categorySlice";
import { Formik, Form } from "formik";
import { useUrunEkleForm } from "./useUrunEkleForm";
import ImageUpload from "./urunEkle_components_ImageUpload";
import CategorySelector from "./urunEkle_components_CategorySelector";
import ProductFormFields from "./urunEkle_components_ProductFormFields";

const UrunEkle = () => {
  const dispatch = useDispatch();
  const { categories } = useSelector((state) => state.categories);
  const { isLoading } = useSelector((state) => state.loading);
  const {
    inputRef,
    images,
    coverImage,
    categoryIds,
    handleImageUpload,
    handleRemoveImage,
    handleKapakImageChange,
    handleCategoryChange,
    initialValues,
    validationSchema,
    onSubmit,
  } = useUrunEkleForm();

  useEffect(() => {
    dispatch(getCategories());
  }, [dispatch]);

  return (
    <div className="">
      <LoadingBar isLoading={isLoading} />
      <div className="createProject">
        <Formik
          initialValues={initialValues}
          validationSchema={validationSchema}
          onSubmit={onSubmit}
          validateOnChange={true}
          validateOnBlur={true}
          validateOnMount={true}
        >
          {({ isSubmitting, isValid }) => {
            const isCategorySelected = categoryIds.length > 0;
            const isSubmitDisabled =
              isSubmitting || !isValid || !isCategorySelected;

            return (
              <Form className="formCreate">
                <div className="leftCreate">
                  <ImageUpload
                    isCover
                    coverImage={coverImage}
                    handleKapakImageChange={handleKapakImageChange}
                  />

                  <div className="bottomText">
                    <CategorySelector
                      categories={categories}
                      selectedCategories={categoryIds}
                      onCategoryChange={handleCategoryChange}
                    />
                    <ProductFormFields />

                    <div className="buttonContainer">
                      <button
                        disabled={isSubmitDisabled}
                        className={isSubmitDisabled ? "disabledButton" : ""}
                        type="submit"
                      >
                        {isSubmitting ? "Ekleniyor..." : "Ürün Ekle"}
                      </button>
                    </div>
                  </div>
                </div>

                <div className="rightCreate">
                  <ImageUpload
                    images={images}
                    inputRef={inputRef}
                    handleImageUpload={handleImageUpload}
                    handleRemoveImage={handleRemoveImage}
                  />
                </div>
              </Form>
            );
          }}
        </Formik>
      </div>
    </div>
  );
};

export default UrunEkle;
