import "./Ayarlar.scss";
import AyarForm from "./AyarForm";
import SettingsSkeleton from "./SettingsSkeleton";
import StoreInfo from "./StoreInfo";
import WorkingHours from "./WorkingHours";
import { useAyarlar } from "./ayarlar_hooks_index";

const Ayarlar = () => {
  const {
    isLoading,
    formik,
    cities,
    districts,
    onToggle,
    isOpen,
    initialValuesMe,
  } = useAyarlar();

  if (isLoading) {
    return <SettingsSkeleton />;
  }

  return (
    <div className="ayarlar">
      <div className="">
        <div className="ayarlarContent">
          <form onSubmit={formik.handleSubmit}>
            <div className="settingsForm">
              <div className="leftSide">
                <StoreInfo />
              </div>

              <div className="rightSection">
                <WorkingHours
                  isOpen={isOpen}
                  onToggle={onToggle}
                  formik={formik}
                />
                <AyarForm
                  cities={cities}
                  districts={districts}
                  isLoading={isLoading}
                  formik={formik}
                  initialValuesMe={initialValuesMe}
                />
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Ayarlar;
