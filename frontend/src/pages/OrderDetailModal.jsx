import PropTypes from "prop-types";

const money = (v) => `${Number(v || 0).toLocaleString("tr-TR")} ₺`;

const OrderDetailModal = ({ order, onClose }) => {
  const a = order?.address || {};
  const items = order?.orderItemResponseDtos || [];

  return (
    <div className="orders-overlay" onClick={onClose}>
      <div className="orders-modal" onClick={(e) => e.stopPropagation()}>
        <button className="close-btn" onClick={onClose}>
          ×
        </button>
        <h2>Sipariş #{order?.orderCode?.slice(0, 8).toUpperCase()}</h2>
        <p className="muted">{order?.orderCode}</p>

        <div className="order-info-grid">
          <div>
            <h4>Müşteri</h4>
            <p>
              {a.firstName} {a.lastName}
            </p>
            <p>{a.phoneNo}</p>
            <p>{a.username}</p>
          </div>
          <div>
            <h4>Teslimat Adresi</h4>
            <p>{a.addressLine1}</p>
            <p>
              {a.district ? `${a.district} / ` : ""}
              {a.city}
            </p>
          </div>
        </div>

        <table className="order-products">
          <thead>
            <tr>
              <th></th>
              <th>Ürün</th>
              <th>Adet</th>
              <th>Tutar</th>
            </tr>
          </thead>
          <tbody>
            {items.map((item) => (
              <tr key={item.orderItemId}>
                <td>
                  <img src={item.coverImage} alt={item.productName} />
                </td>
                <td>{item.productName}</td>
                <td>{item.quantity}</td>
                <td>{money(item.discountPrice ?? item.price)}</td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="order-summary">
          {order?.customerCouponDto?.couponCode && (
            <div>
              <span>Kupon</span>
              <b>{order.customerCouponDto.couponCode}</b>
            </div>
          )}
          {Number(order?.substractDiscountPrice) > 0 && (
            <div>
              <span>Kupon İndirimi</span>
              <b>-{money(order.substractDiscountPrice)}</b>
            </div>
          )}
          <div>
            <span>Kargo Ücreti</span>
            <b>{money(order?.shippingFee)}</b>
          </div>
          <div className="total">
            <span>Toplam</span>
            <b>{money(order?.totalPrice)}</b>
          </div>
        </div>
      </div>
    </div>
  );
};

OrderDetailModal.propTypes = {
  order: PropTypes.object,
  onClose: PropTypes.func,
};

export default OrderDetailModal;
