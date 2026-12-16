import { useEffect, useMemo, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import {
  getProductsCategory,
  resetTheProducts,
} from "../redux/slices/productSlice";
import {
  setLoading,
  clearLoading,
} from "../redux/slices/loadingSlice";
import { showAlertWithTimeout } from "../redux/slices/alertSlice";

export const useUrunList = () => {
  const dispatch = useDispatch();
  const { products, productsStatus } = useSelector((state) => state.products);
  const [currentItems, setCurrentItems] = useState([]);
  const [query, setQuery] = useState("");

  // Sayfa açılınca tüm ürünler direkt yüklenir
  useEffect(() => {
    const fetchAll = async () => {
      dispatch(resetTheProducts());
      dispatch(
        setLoading({ isLoading: true, message: "Ürünler yükleniyor..." })
      );
      try {
        await dispatch(getProductsCategory(null)).unwrap();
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
    fetchAll();
  }, [dispatch]);

  const filteredProducts = useMemo(() => {
    const q = query.trim().toLocaleLowerCase("tr");
    if (!q) return products || [];
    return (products || []).filter(
      (p) =>
        p.name?.toLocaleLowerCase("tr").includes(q) ||
        p.shortDescription?.toLocaleLowerCase("tr").includes(q)
    );
  }, [products, query]);

  return {
    products: filteredProducts,
    totalCount: products?.length || 0,
    currentItems,
    setCurrentItems,
    query,
    setQuery,
    productsStatus,
  };
};
