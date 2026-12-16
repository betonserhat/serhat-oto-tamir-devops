import VisibilityIcon from "@mui/icons-material/Visibility";
import ClearIcon from "@mui/icons-material/Clear";
import PropTypes from "prop-types";

const formatDate = (iso) => {
  if (!iso) return "-";
  return new Date(iso).toLocaleString("tr-TR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
};

const OrderTable = ({ orders, canCancel, onViewDetails, onCancel }) => {
  if (!orders?.length) {
    return <div className="orders-empty">Sipariş bulunamadı.</div>;
  }

  return (
    <div className="orders-list">
      {orders.map((order) => {
        const items = order.orderItemResponseDtos || [];
        return (
          <div className="order-card" key={order.id}>
            <div className="order-main">
              <div className="order-code">
                #{order.orderCode?.slice(0, 8).toUpperCase()}
                <span>{formatDate(order.createdAt)}</span>
              </div>

              <div className="order-customer">
                <strong>
                  {order.firstName} {order.lastName}
                </strong>
                <span>{order.address?.phoneNo}</span>
                <span>
                  {order.address?.city}
                  {order.address?.district ? ` / ${order.address.district}` : ""}
                </span>
              </div>

              <div className="order-items">
                {items.slice(0, 3).map((item) => (
                  <img
                    key={item.orderItemId}
                    src={item.coverImage}
                    alt={item.productName}
                    title={`${item.productName} x${item.quantity}`}
                  />
                ))}
                {items.length > 3 && <em>+{items.length - 3}</em>}
                <span className="item-count">
                  {items.reduce((s, i) => s + i.quantity, 0)} ürün
                </span>
              </div>

              <div className="order-total">
                {Number(order.totalPrice).toLocaleString("tr-TR")} ₺
                <span className={`badge ${canCancel ? "ok" : "cancel"}`}>
                  {canCancel ? "Onaylandı" : "İptal"}
                </span>
              </div>

              <div className="order-actions">
                <button title="Detay" onClick={() => onViewDetails(order)}>
                  <VisibilityIcon className="icon" />
                </button>
                {canCancel && (
                  <button
                    title="Siparişi iptal et"
                    className="danger"
                    onClick={() => onCancel(order)}
                  >
                    <ClearIcon className="icon" />
                  </button>
                )}
              </div>
            </div>
          </div>
        );
      })}
    </div>
  );
};

OrderTable.propTypes = {
  orders: PropTypes.array,
  canCancel: PropTypes.bool,
  onViewDetails: PropTypes.func,
  onCancel: PropTypes.func,
};

export default OrderTable;
