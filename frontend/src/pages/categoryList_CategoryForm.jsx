import { useDispatch } from "react-redux";
import { Link } from "react-router-dom";
import AddIcon from "@mui/icons-material/Add";
import EditIcon from "@mui/icons-material/Edit";
import { useCategoryForm } from "./useCategoryForm";
import ImageUploader from "./categoryList_components_ImageUploader";
import FormFields from "./FormFields";
import DeleteConfirmationModal from "./DeleteConfirmationModal";
import { setSelectedCategory } from "../redux/slices/categorySlice";
import "./CategoryForm.scss";

const CategoryForm = () => {
  const dispatch = useDispatch();
  const {
    showPopupCategory,
    categories,
    selectedCategory,
    renderedImage,
    isFormChanged,
    isLoading,
    formik,
    handleKapakImageChange,
    handleConfirmDeleteCategory,
    handleOpenDeletePopup,
    handleCloseDeletePopup,
  } = useCategoryForm();

  const all = (categories || []).flatMap((c) => [
    { ...c, parentName: null },
    ...(c.subCategories || []).map((s) => ({ ...s, parentName: c.categoryName })),
  ]);

  return (
    <div className="category-page">
      <div className="pageHead">
        <div>
          <h1>Kategoriler</h1>
          <p>{all.length} kategori listeleniyor</p>
        </div>
        <Link to="/admins/kategoriekle" className="addButton">
          <AddIcon fontSize="small" />
          Kategori Ekle
        </Link>
      </div>

      {all.length === 0 ? (
        <div className="emptyBox">Henüz kategori eklenmemiş.</div>
      ) : (
        <div className="categoryGrid">
          {all.map((cat) => (
            <div className="categoryItem" key={cat.id}>
              <div className="thumb">
                {cat.coverImage?.url ? (
                  <img src={cat.coverImage.url} alt={cat.categoryName} />
                ) : (
                  <span>{cat.categoryName?.[0]}</span>
                )}
              </div>
              <div className="info">
                <strong>{cat.categoryName}</strong>
                <span>
                  {cat.parentName
                    ? `${cat.parentName} alt kategorisi`
                    : cat.subCategories?.length
                    ? `${cat.subCategories.length} alt kategori`
                    : "Ana kategori"}
                </span>
                <em className={cat.active ? "on" : "off"}>
                  {cat.active ? "Aktif" : "Pasif"}
                </em>
              </div>
              <button
                type="button"
                className="editBtn"
                title="Düzenle"
                onClick={() => dispatch(setSelectedCategory(cat))}
              >
                <EditIcon fontSize="small" />
              </button>
            </div>
          ))}
        </div>
      )}

      {selectedCategory && (
        <div
          className="categoryOverlay"
          onClick={() => dispatch(setSelectedCategory(null))}
        >
          <form
            onSubmit={formik.handleSubmit}
            className="category-form categoryModal"
            onClick={(e) => e.stopPropagation()}
          >
            <button
              type="button"
              className="closeBtn"
              onClick={() => dispatch(setSelectedCategory(null))}
            >
              ×
            </button>
            <h2>Kategoriyi Düzenle</h2>

            <div className="categoryEdit">
              <div className="leftSide">
                <ImageUploader
                  renderedImage={renderedImage}
                  handleKapakImageChange={handleKapakImageChange}
                  formik={formik}
                />
              </div>

              <div className="rightSection">
                <FormFields formik={formik} />

                <div className="buttonContainer">
                  <button
                    disabled={isLoading}
                    className={isLoading ? "disabled" : "delete"}
                    type="button"
                    onClick={handleOpenDeletePopup}
                  >
                    Sil
                  </button>

                  <button
                    disabled={!isFormChanged || isLoading}
                    className={!isFormChanged || isLoading ? "disabled" : ""}
                    type="submit"
                  >
                    {isLoading ? "Düzenleniyor..." : "Kaydet"}
                  </button>
                </div>
              </div>
            </div>
          </form>
        </div>
      )}

      <DeleteConfirmationModal
        showPopupCategory={showPopupCategory}
        handleCloseDeletePopup={handleCloseDeletePopup}
        handleConfirmDeleteCategory={handleConfirmDeleteCategory}
      />
    </div>
  );
};

export default CategoryForm;
