import "./List.scss";
import TeamListCard from "./urunler_teamListCard_TeamListCard";
import FadeInSection from "./FadeInSection";
import DashboardIcon from "@mui/icons-material/Dashboard";

const List = ({
  toggleSidebar,
  currentItems,
  products,
  categoryName,
  query,
  setQuery,
  sort,
  setSort,
}) => {
  return (
    <div className="projeList">
      <div className="title">
        <div onClick={toggleSidebar} className="titleContent">
          <h3 className="anaa" style={{ fontSize: "1.1rem" }}>
            {categoryName}
          </h3>

          <h3 className="katt" style={{ display: "none", fontSize: "1.1rem" }}>
            Diğer Kategoriler
          </h3>
          <div className="filterIconContent">
            <DashboardIcon
              style={{ fontSize: "1.3rem" }}
              className="iconFilter"
            />
          </div>
        </div>
        <hr />
        <div className="toolbar">
          <input
            className="search"
            type="search"
            placeholder="Bu listede ürün ara..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          <select value={sort} onChange={(e) => setSort(e.target.value)}>
            <option value="price-asc">Fiyat: Düşükten yükseğe</option>
            <option value="price-desc">Fiyat: Yüksekten düşüğe</option>
            <option value="name">İsme göre (A-Z)</option>
          </select>
          <span className="count">{products?.length || 0} ürün</span>
        </div>
      </div>

      <div className="list">
        {products?.length > 0 ? (
          currentItems?.map((product, index) => (
            <FadeInSection key={index}>
              <TeamListCard product={product} />
            </FadeInSection>
          ))
        ) : (
          <p className="noDaire">Ürünler Bulunamadı...</p>
        )}
      </div>
    </div>
  );
};

export default List;
