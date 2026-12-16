import AddIcon from "@mui/icons-material/Add";
import RemoveIcon from "@mui/icons-material/Remove";

const UrunListesi = ({ cartItems, updateQuantity }) => {
  const items = cartItems?.details ?? cartItems?.cardItemResponseDtos ?? [];

  return (
    <div className="urunTable">
      <div className="table-wrapper">
        <table className="shopTable">
          <thead>
            <tr>
              <th className="product-thumbnail">Resim</th>
              <th className="product-name">İsim</th>
              <th className="product-price">Fiyat</th>

              <th className="product-subtotal">Toplam</th>
              <th className="controls">Adet</th>
            </tr>
          </thead>
          <tbody className="cart-wrapper">
            {items.length > 0 ? (
              items.map((item, index) => {
                const productId = item.productId ?? item.id;
                const title = item.title ?? item.productName;
                const price = item.comparePrice ?? item.productPrice ?? 0;
                const quantity = item.quantity ?? 0;
                const total = (Number(price) || 0) * (Number(quantity) || 0);
                const image =
                  item.coverImage ??
                  item.imageUrl ??
                  item.productImageUrl ??
                  item.productImage ??
                  item.coverImageUrl;

                return (
                  <tr
                    className="cart-item"
                    key={`${productId}-${index}`}
                  >
                    <td className="cart-image">
                      {image ? (
                        <img src={image} alt={title} />
                      ) : (
                        <div className="no-image">Görsel Yok</div>
                      )}
                    </td>
                    <td className="product-name">
                      <div>{title}</div>
                    </td>
                    <td className="product-price">{price}₺</td>
                    <td className="product-subtotal">{total.toFixed(2)} ₺</td>
                    <td className="controls">
                      <div className="buttonss">
                        <button onClick={() => updateQuantity(item, -1)}>
                          <RemoveIcon className="iconControl" />
                        </button>
                        {quantity}
                        <button onClick={() => updateQuantity(item, +1)}>
                          <AddIcon className="iconControl" />
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })
            ) : (
              <tr>
                <td
                  colSpan="6"
                  style={{
                    textAlign: "center",
                    padding: "2rem",
                    fontSize: "0.9rem",
                  }}
                >
                  Sepet Boş
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default UrunListesi;
