import "./Counts.scss";
import { dataCounts } from "./dataCounts.json";
import CountCard from "./CountCard";

const Counts = () => {
  return (
    <div className="counts">
      <div className="container">
        <div className="countsContent">
          {dataCounts.map((item, index) => (
            <CountCard key={index} count={item.count} nicelik={item.nicelik} />
          ))}
        </div>
      </div>
    </div>
  );
};

export default Counts;
