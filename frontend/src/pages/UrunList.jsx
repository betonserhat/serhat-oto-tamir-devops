import "./UrunList.scss";
import { Link } from "react-router-dom";
import AddIcon from "@mui/icons-material/Add";
import { useUrunList } from "./useUrunList";
import {
  ProductTable,
  NoProductsMessage,
  ProductListSkeleton,
} from "./UrunList_components_index";
import Pagination from "../components/Pagination";
import { STATUS } from "../utils/status";

const UrunList = () => {
  const {
    products,
    totalCount,
    currentItems,
    setCurrentItems,
    query,
    setQuery,
    productsStatus,
  } = useUrunList();

  if (productsStatus === STATUS.LOADING) {
    return <ProductListSkeleton />;
  }

  return (
    <div className="urunList">
      <div className="urunListContent">
        <div className="pageHead">
          <div>
            <h1>Ürünler</h1>
            <p>{totalCount} ürün listeleniyor</p>
          </div>
          <div className="headActions">
            <input
              type="search"
              className="pageSearch"
              placeholder="Ürün ara..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
            <Link to="/admins/urunekle" className="addButton">
              <AddIcon fontSize="small" />
              Ürün Ekle
            </Link>
          </div>
        </div>

        {products.length > 0 ? (
          <>
            <ProductTable currentItems={currentItems} />
            <Pagination
              itemsPerPage={20}
              items={products}
              setCurrentItems={setCurrentItems}
            />
          </>
        ) : (
          <NoProductsMessage />
        )}
      </div>
    </div>
  );
};

export default UrunList;
