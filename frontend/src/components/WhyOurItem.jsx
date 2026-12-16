import "./WhyOurItem.scss";
import { getIcon } from "./iconMap";

const WhyOurItem = ({ post }) => {
  const Icon = getIcon(post.icon);
  return (
    <li className="glide__slide">
      <div className="postSlide">
        <Icon className="postIcon" />
        <div className="bottomBar">
          <h4>{post.title}</h4>
        </div>
      </div>
    </li>
  );
};

export default WhyOurItem;
