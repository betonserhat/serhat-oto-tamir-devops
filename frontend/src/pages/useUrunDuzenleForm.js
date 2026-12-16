import { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate, useParams } from "react-router-dom";
import { productSchema } from "../yup/product";
import { getProductDetailAdmin } from "../redux/slices/productSlice";
import { showAlertWithTimeout } from "../redux/slices/alertSlice";
import { getCategories } from "../redux/slices/categorySlice";
import {
  setLoading,
  clearLoading,
} from "../redux/slices/loadingSlice";
import {
  updateProductText,
  updateCoverImgProduct,
  deleteCoverImgProduct,
  updateImgsProduct,
} from "../api/apiProduct";

const dangerousCharRegex = /^[^<>;'"]*$/;

const emptyInitialValues = {
  id: null,
  name: "",
  shortDescription: "",
  productDescription: "",
  salePrice: "",
  comparePrice: "",
  taxRate: "",
  published: "true",
  categoryIds: [],
};

const buildProductUpdatePayload = (values, categoryIds) => {
  const payload = {
    name: values.name,
    salePrice: Number(values.salePrice),
    comparePrice: Number(values.comparePrice),
    shortDescription: values.shortDescription,
    description: values.productDescription,
    categoryIds,
    productType: "SIMPLE",
    published: values.published === "true" || values.published === true,
    taxRate: Number(values.taxRate),
  };

  return payload;
};

const collectSimpleImageChanges = (images, initialImages) => {
  const newImages = images.filter((image) => image instanceof File);
  const deletedImages = initialImages.filter(
    (initialImage) =>
      !images.some(
        (image) =>
          (image.id && image.id === initialImage.id) || image === initialImage
      )
  );

  return { newImages, deletedImages };
};

const validationSchema = productSchema.shape({
  name: productSchema.fields.name.matches(
    dangerousCharRegex,
    "Geçersiz karakter içeriyor"
  ),
  shortDescription: productSchema.fields.shortDescription.matches(
    dangerousCharRegex,
    "Geçersiz karakter içeriyor"
  ),
  productDescription: productSchema.fields.productDescription.matches(
    dangerousCharRegex,
    "Geçersiz karakter içeriyor"
  ),
});

export const useUrunDuzenleForm = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const inputRef = useRef(null);
  const { productLinkName } = useParams();

  const [initialImages, setInitialImages] = useState([]);
  const [initialCoverImage, setInitialCoverImage] = useState(null);
  const [images, setImages] = useState([]);
  const [coverImage, setCoverImage] = useState(null);
  const [categoryIds, setCategoryIds] = useState([]);
  const [initialCategoryIds, setInitialCategoryIds] = useState([]);
  const [imagesLoaded, setImagesLoaded] = useState(false);

  const { categories, loadingCategoriesStatus } = useSelector(
    (state) => state.categories
  );
  const { productDetailStatus, adminProductDetail } = useSelector(
    (state) => state.products
  );
  const { isLoading } = useSelector((state) => state.loading);

  const resetMediaState = useCallback(() => {
    setImages([]);
    setCoverImage(null);
    setCategoryIds([]);
  }, []);

  useEffect(() => {
    const fetchData = async () => {
      setImagesLoaded(false);
      resetMediaState();

      dispatch(
        setLoading({ isLoading: true, message: "Ürün bilgileri yükleniyor..." })
      );

      if (!productLinkName) return;

      try {
        await dispatch(getProductDetailAdmin(productLinkName)).unwrap();
      } catch (error) {
        dispatch(
          showAlertWithTimeout({
            message: error.response?.data || "Bir hata oluştu",
            status: "error",
          })
        );
      } finally {
        dispatch(clearLoading());
      }
    };

    fetchData();
    dispatch(getCategories());
  }, [dispatch, productLinkName, resetMediaState]);

  useEffect(() => {
    if (!adminProductDetail) return;

    const coverImg = adminProductDetail.coverImage?.url || null;
    setInitialCoverImage(coverImg);
    setCoverImage(coverImg);

    const productImages = adminProductDetail.productImage || [];
    setInitialImages(productImages);
    setImages(productImages);

    const catIds = adminProductDetail.categoryIds || [];
    setCategoryIds(catIds);
    setInitialCategoryIds(catIds);

    setImagesLoaded(true);
  }, [adminProductDetail]);

  const handleImageUpload = useCallback((event) => {
    const files = Array.from(event.target.files || []);
    if (!files.length) return;
    setImages((prev) => [...prev, ...files]);
    event.target.value = "";
  }, []);

  const handleRemoveImage = useCallback((index) => {
    setImages((prev) => prev.filter((_, i) => i !== index));
  }, []);

  const handleKapakImageChange = useCallback((event) => {
    const file = event.target.files?.[0];
    if (!file) return;
    setCoverImage(file);
    event.target.value = "";
  }, []);

  const handleCategoryChange = useCallback((updatedCategories) => {
    setCategoryIds(updatedCategories);
  }, []);

  const syncCoverImage = useCallback(
    async (productId) => {
      if (coverImage instanceof File) {
        const kapakData = new FormData();
        kapakData.append("image", coverImage);
        kapakData.append("id", productId);
        await updateCoverImgProduct(kapakData);
        return;
      }

      if (!coverImage && initialCoverImage) {
        await deleteCoverImgProduct(productId);
      }
    },
    [coverImage, initialCoverImage]
  );

  const syncSimpleImages = useCallback(
    async (productId) => {
      const { newImages, deletedImages } = collectSimpleImageChanges(
        images,
        initialImages
      );

      if (!newImages.length && !deletedImages.length) return;

      const imageFormData = new FormData();
      newImages.forEach((image) => imageFormData.append("newImages", image));
      deletedImages.forEach((image) =>
        imageFormData.append("deleteImages", image.id)
      );

      await updateImgsProduct(productId, imageFormData);
    },
    [images, initialImages]
  );

  const onSubmit = useCallback(
    async (values, { setSubmitting }) => {
      dispatch(
        setLoading({ isLoading: true, message: "Ürün düzenleniyor..." })
      );
      window.scrollTo(0, 0);

      try {
        const payload = buildProductUpdatePayload(values, categoryIds);
        const response = await updateProductText(values.id, payload);

        await syncCoverImage(values.id);
        await syncSimpleImages(values.id);

        const updatedLinkName = response.linkName || productLinkName;
        setImagesLoaded(false);
        await dispatch(getProductDetailAdmin(updatedLinkName)).unwrap();

        if (updatedLinkName !== productLinkName) {
          navigate(`/admins/urunler/${updatedLinkName}`);
        }

        dispatch(
          showAlertWithTimeout({
            message: "Ürün başarıyla düzenlendi.",
            status: "success",
          })
        );
      } catch (error) {
        dispatch(
          showAlertWithTimeout({
            message: error.response?.data?.message || "Bir hata oluştu",
            status: "error",
          })
        );
        console.error("Ürün düzenleme hatası:", error);
      } finally {
        dispatch(clearLoading());
        setSubmitting(false);
      }
    },
    [
      categoryIds,
      dispatch,
      navigate,
      productLinkName,
      syncCoverImage,
      syncSimpleImages,
    ]
  );

  const initialFormikValues = useMemo(() => {
    if (!adminProductDetail) return emptyInitialValues;

    const baseValues = {
      id: adminProductDetail.id,
      name: adminProductDetail.name || "",
      shortDescription: adminProductDetail.shortDescription || "",
      productDescription: adminProductDetail.description || "",
      salePrice: adminProductDetail.salePrice?.toString() || "",
      comparePrice: adminProductDetail.comparePrice?.toString() || "",
      taxRate: adminProductDetail.taxRate?.toString() || "",
      published: adminProductDetail.published?.toString() || "true",
      categoryIds: initialCategoryIds,
      images,
      coverImage,
    };

    return baseValues;
  }, [
    adminProductDetail,
    coverImage,
    images,
    initialCategoryIds,
  ]);

  const formLoading =
    productDetailStatus === "LOADING" ||
    loadingCategoriesStatus ||
    isLoading ||
    !adminProductDetail ||
    (adminProductDetail && !imagesLoaded);

  return {
    inputRef,
    isLoading: formLoading,
    images,
    coverImage,
    initialImages,
    initialCoverImage,
    categories,
    categoryIds,
    initialCategoryIds,
    handleImageUpload,
    handleRemoveImage,
    handleKapakImageChange,
    handleCategoryChange,
    initialValues: initialFormikValues,
    validationSchema,
    onSubmit,
  };
};
