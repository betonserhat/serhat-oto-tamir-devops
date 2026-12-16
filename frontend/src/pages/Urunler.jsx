import "./Urunler.scss";
import { useEffect, useMemo, useState, useRef } from "react";

import { useParams } from "react-router-dom";
import CategoryName from "../components/CategoryName";
import SideBar from "../components/urunler_sidebar_SideBar";
import List from "../components/List";
import Pagination from "../components/Pagination";
import { useDispatch, useSelector } from "react-redux";
import { getProductsCategoryLinkNameUser } from "../redux/slices/productSlice";
import {
  getCategoriesUser,
  getCategoryByCategoryLinkName,
} from "../redux/slices/categorySlice";
import { setLoading } from "../redux/slices/loadingSlice";
import UrunlerSkeleton from "./UrunlerSkeleton";

const Urunler = () => {
  const dispatch = useDispatch();
  const { isLoading } = useSelector((state) => state.loading);
  const [currentItems, setCurrentItems] = useState([]);
  const { categoryLinkName } = useParams();
  const { products } = useSelector((state) => state.products);
  const { categories } = useSelector((state) => state.categories);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [value, setValue] = useState([0, 30000]);
  const [query, setQuery] = useState("");
  const [sort, setSort] = useState("price-asc");

  const visibleProducts = useMemo(() => {
    const q = query.trim().toLocaleLowerCase("tr");
    let list = (products || []).filter(
      (p) =>
        !q ||
        p.name?.toLocaleLowerCase("tr").includes(q) ||
        p.shortDescription?.toLocaleLowerCase("tr").includes(q)
    );
    const price = (p) => Number(p.comparePrice ?? p.salePrice) || 0;
    list = [...list];
    if (sort === "price-asc") list.sort((a, b) => price(a) - price(b));
    if (sort === "price-desc") list.sort((a, b) => price(b) - price(a));
    if (sort === "name") list.sort((a, b) => a.name.localeCompare(b.name, "tr"));
    return list;
  }, [products, query, sort]);

  const debounceTimerRef = useRef(null);
  const prevCategoryRef = useRef(categoryLinkName);
  const prevValueRef = useRef([0, 30000]);

  const toggleSidebar = () => {
    setSidebarOpen(!sidebarOpen);
  };

  const handleValueChange = (newValue) => {
    setValue(newValue);

    if (debounceTimerRef.current) {
      clearTimeout(debounceTimerRef.current);
    }

    debounceTimerRef.current = setTimeout(() => {
      fetchProducts(categoryLinkName, newValue);
      setSidebarOpen(false);
    }, 500);
  };

  const fetchProducts = async (categoryName, priceRange) => {
    dispatch(setLoading({ isLoading: true }));
    try {
      await dispatch(
        getProductsCategoryLinkNameUser({
          linkName: categoryName,
          min: priceRange[0],
          max: priceRange[1],
        })
      ).unwrap();
    } catch (error) {
      console.log(error);
    } finally {
      setTimeout(() => {
        dispatch(setLoading({ isLoading: false }));
      }, 400);
    }
  };

  useEffect(() => {
    const fetchData = async () => {
      dispatch(setLoading({ isLoading: true }));
      try {
        await dispatch(getCategoriesUser()).unwrap();
        if (categoryLinkName) {
          const category = await dispatch(
            getCategoryByCategoryLinkName(categoryLinkName)
          ).unwrap();
          setSelectedCategory(category);
        } else {
          setSelectedCategory(null);
        }

        // Category değiştiyse value'yu sıfırla ve fetch yap
        if (prevCategoryRef.current !== categoryLinkName) {
          setValue([0, 30000]);
          prevValueRef.current = [0, 30000];

          await fetchProducts(categoryLinkName, [0, 30000]);
        } else {
          // Category aynıysa sadece mevcut value ile fetch yap
          await fetchProducts(categoryLinkName, value);
        }

        prevCategoryRef.current = categoryLinkName;
      } catch (error) {
        console.log(error);
      } finally {
        setTimeout(() => {
          dispatch(setLoading({ isLoading: false }));
        }, 400);
      }
    };
    setSidebarOpen(false);
    fetchData();
  }, [dispatch, categoryLinkName]);

  useEffect(() => {
    return () => {
      if (debounceTimerRef.current) {
        clearTimeout(debounceTimerRef.current);
      }
    };
  }, []);

  if (isLoading) {
    return <UrunlerSkeleton />;
  }

  return (
    <div className="projeler">
      <CategoryName
        title={selectedCategory?.name || "Tüm Ürünler"}
        img={selectedCategory?.coverImage?.url}
      />

      <div className="container">
        <div className="contentProjeler">
          <SideBar
            categories={categories}
            categoryLinkName={categoryLinkName}
            sidebarOpen={sidebarOpen}
            setSidebarOpen={setSidebarOpen}
            value={value}
            setValue={handleValueChange}
          />

          <div className="contentProjelerRight">
            <List
              products={visibleProducts}
              query={query}
              setQuery={setQuery}
              sort={sort}
              setSort={setSort}
              currentItems={currentItems}
              toggleSidebar={toggleSidebar}
              categoryName={selectedCategory?.name || "Tüm Ürünler"}
            />

            <Pagination
              itemsPerPage={12}
              items={visibleProducts}
              setCurrentItems={setCurrentItems}
            />
          </div>
        </div>
      </div>
    </div>
  );
};

export default Urunler;
