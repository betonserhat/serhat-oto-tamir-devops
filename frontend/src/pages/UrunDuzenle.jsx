import "./urunDuzenle_UrunEkle.scss";
import { useEffect, useMemo } from "react";
import LoadingBar from "../components/LoadingBar";
import { useSelector, useDispatch } from "react-redux";
import { getCategories } from "../redux/slices/categorySlice";
import { Formik, Form } from "formik";
import { useUrunDuzenleForm } from "./useUrunDuzenleForm";
import ImageUpload from "./urunDuzenle_components_ImageUpload";
import CategorySelector from "./urunDuzenle_components_CategorySelector";
import ProductFormFields from "./urunDuzenle_components_ProductFormFields";
import ProductSkeleton from "./ProductSkeleton";

const UrunDuzenle = () => {
  const dispatch = useDispatch();
  const { categories } = useSelector((state) => state.categories);
  const { isLoading } = useSelector((state) => state.loading);
  const {
    inputRef,
    images,
    coverImage,
    initialImages,
    initialCoverImage,
    categoryIds,
    initialCategoryIds,
    handleImageUpload,
    handleRemoveImage,
    handleKapakImageChange,
    handleCategoryChange,
    initialValues,
    validationSchema,
    onSubmit,
    isLoading: formLoading,
  } = useUrunDuzenleForm();

  const simpleImageSignature = useMemo(() => {
    const serialize = (image) => {
      if (!image) return "null";
      if (image instanceof File) {
        return `file:${image.name || ""}:${image.size || 0}:${
          image.lastModified || 0
        }`;
      }
      if (typeof image === "string") {
        return `url:${image}`;
      }
      return `remote:${image.id || ""}:${image.url || ""}:${image.name || ""}`;
    };

    return (list = []) => list.map(serialize).join("|");
  }, []);

  const coverImageSignature = useMemo(() => {
    return (image) => {
      if (!image) return "null";
      if (image instanceof File) {
        return `file:${image.name || ""}:${image.size || 0}:${
          image.lastModified || 0
        }`;
      }
      if (typeof image === "string") {
        return `url:${image}`;
      }
      return `remote:${image.id || ""}:${image.url || ""}:${image.name || ""}`;
    };
  }, []);

  useEffect(() => {
    dispatch(getCategories());
  }, [dispatch]);

  // Loading durumunda skeleton göster
  if (formLoading) {
    return <ProductSkeleton />;
  }

  return (
    <div className="">
      <LoadingBar isLoading={isLoading} />
      <div className="updateProject">
        <Formik
          initialValues={initialValues}
          validationSchema={validationSchema}
          onSubmit={onSubmit}
          enableReinitialize={true}
          validateOnChange={true}
          validateOnBlur={true}
          validateOnMount={true}
        >
          {({ isSubmitting, isValid, dirty }) => {
            // Resim değişikliklerini de kontrol et
            const hasSimpleImageChanges =
              simpleImageSignature(images) !==
              simpleImageSignature(initialImages);

            const hasCoverImageChanges =
              coverImageSignature(coverImage) !==
              coverImageSignature(initialCoverImage);

            const hasImageChanges =
              hasSimpleImageChanges || hasCoverImageChanges;

            // Kategori değişikliklerini kontrol et
            const hasCategoryChanges =
              JSON.stringify([...categoryIds].sort()) !==
              JSON.stringify([...(initialCategoryIds || [])].sort());

            const isFormDirty = dirty || hasImageChanges || hasCategoryChanges;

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
                        disabled={!isFormDirty || isSubmitting || !isValid}
                        className={
                          !isFormDirty || isSubmitting || !isValid
                            ? "disabledButton"
                            : ""
                        }
                        type="submit"
                      >
                        {isSubmitting ? "Düzenleniyor..." : "Ürün Düzenle"}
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

export default UrunDuzenle;
