import "./Acardion.scss";
import { getIcon } from "./iconMap";

function Acardion({ users }) {
  return (
    <div className="acardion-template">
      <ul className="acardion">
        {users?.map((user, index) => {
          const Icon = getIcon(user.icon);
          return (
            <li key={index}>
              <div className="iconBox">
                <Icon className="boxIcon" />
              </div>
              <div className="content">
                <span>
                  <h2>{user.name}</h2>
                  <p>{user.job}</p>
                </span>
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
}

export default Acardion;
