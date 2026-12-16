import { useState, useEffect, useMemo, useCallback } from "react";
import { useDispatch } from "react-redux";
import { BASE_URL } from "../config/baseApi";
import api from "../api/api";
import {
  setLoading,
  clearLoading,
} from "../redux/slices/loadingSlice";
import { showAlertWithTimeout } from "../redux/slices/alertSlice";

export const TABS = [
  { key: "APPROVED", label: "Onaylanan Siparişler" },
  { key: "CANCEL", label: "İptal Edilenler" },
];

const TAB_FILTERS = {
  APPROVED: {
    paymentStatus: "SUCCESS",
    orderStatus: "APPROVED",
    refundOrder: false,
  },
  CANCEL: { orderStatus: "CANCEL", refundOrder: false },
};

export const useOrders = () => {
  const dispatch = useDispatch();
  const [orders, setOrders] = useState([]);
  const [selectedTab, setSelectedTab] = useState("APPROVED");
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [selectedCancel, setSelectedCancel] = useState(null);
  const [query, setQuery] = useState("");
  const [isSubmit, setIsSubmit] = useState(false);

  const fetchOrders = useCallback(async () => {
    dispatch(
      setLoading({ isLoading: true, message: "Siparişler yükleniyor..." })
    );
    try {
      const response = await api.post(
        `${BASE_URL}/api/v1/order/filter?page=0&size=200`,
        {
          ...TAB_FILTERS[selectedTab],
          sortBy: "createdAt",
          sortDirection: "desc",
        }
      );
      setOrders(response.data);
    } catch (error) {
      dispatch(
        showAlertWithTimeout({
          message: error.message || error.response?.data || "Hata Var",
          status: "error",
        })
      );
    } finally {
      dispatch(clearLoading());
    }
  }, [dispatch, selectedTab]);

  useEffect(() => {
    fetchOrders();
  }, [fetchOrders, isSubmit]);

  const filteredOrders = useMemo(() => {
    const q = query.trim().toLocaleLowerCase("tr");
    if (!q) return orders;
    return orders.filter((o) =>
      [o.orderCode, o.firstName, o.lastName, o.address?.phoneNo]
        .filter(Boolean)
        .some((v) => String(v).toLocaleLowerCase("tr").includes(q))
    );
  }, [orders, query]);

  const totalAmount = useMemo(
    () => filteredOrders.reduce((sum, o) => sum + (Number(o.totalPrice) || 0), 0),
    [filteredOrders]
  );

  return {
    orders: filteredOrders,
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
  };
};
