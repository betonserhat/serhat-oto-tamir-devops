import Baslik from "./Baslik";
import Acardion from "./Acardion";
import "./WhoFounder.scss";
import { founderData, title, desc } from "./dataWho.json";

const WhoFounder = () => {
  return (
    <div className="whoUsing">
      <div className="container">
        <div className="content">
          <Acardion users={founderData} />
          <div className="left">
            <Baslik title={title} />
            <p>{desc}</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default WhoFounder;
