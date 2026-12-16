import { useSelector } from "react-redux";
import { useOrders, TABS } from "./siparisler_hooks_index";
import { OrderTable, OrderDetailModal, OrdersSkeleton } from "./siparisler_components_index";
import CancelOnayPopUp from "./CancelOnayPopUp";
import "./Siparisler.scss";

const Siparisler = () => {
  const { isLoading } = useSelector((state) => state.loading);
  const {
    orders,
    totalAmount,
    selectedTab,
    setSelectedTab,
    selectedOrder,
    setSelectedOrder,
    selectedCancel,
    setSelectedCancel,
    query,
    setQuery,
    setIsSubmit,
  } = useOrders();

  if (isLoading) {
    return <OrdersSkeleton />;
  }

  return (
    <div className="orders-page">
      <div className="orders-head">
        <div>
          <h1>Siparişler</h1>
          <p>
            {orders.length} sipariş · Toplam{" "}
            <strong>{totalAmount.toLocaleString("tr-TR")} ₺</strong>
          </p>
        </div>
        <input
          type="search"
          className="orders-search"
          placeholder="Sipariş kodu, ad veya telefon ara..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      <div className="orders-tabs">
        {TABS.map((tab) => (
          <button
            key={tab.key}
            className={selectedTab === tab.key ? "active" : ""}
            onClick={() => setSelectedTab(tab.key)}
          >
            {tab.label}
          </button>
        ))}
      </div>

      <OrderTable
        orders={orders}
        canCancel={selectedTab === "APPROVED"}
        onViewDetails={setSelectedOrder}
        onCancel={setSelectedCancel}
      />

      {selectedOrder && (
        <OrderDetailModal
          order={selectedOrder}
          onClose={() => setSelectedOrder(null)}
        />
      )}

      {selectedCancel && (
        <CancelOnayPopUp
          order={selectedCancel}
          onClose={() => setSelectedCancel(null)}
          setIsSubmit={setIsSubmit}
        />
      )}
    </div>
  );
};

export default Siparisler;
