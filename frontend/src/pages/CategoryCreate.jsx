import "./CategoryCreate.scss";
import { useCategoryCreate } from "./categoryCreate_hooks_index";
import {
  ImageUploader,
  CategoryForm,
  CategoryCreateSkeleton,
} from "./categoryCreate_components_index";

const CategoryCreate = () => {
  const { formik, categories, handleImageChange, isLoading } =
    useCategoryCreate();

  if (isLoading) {
    return <CategoryCreateSkeleton />;
  }

  return (
    <div className="">
      <div className="categoryCreate">
        <form onSubmit={formik.handleSubmit}>
          <div className="categoryCreate">
            <div className="leftSide">
              <ImageUploader
                formik={formik}
                onImageChange={handleImageChange}
              />
            </div>
            <CategoryForm
              isLoading={isLoading}
              formik={formik}
              categories={categories}
            />
          </div>
        </form>
      </div>
    </div>
  );
};

export default CategoryCreate;
