import { createSlice } from "@reduxjs/toolkit";

const emptyAddress = {
  firstName: "",
  lastName: "",
  username: "",
  city: "",
  cityCode: "",
  district: "",
  districtId: "",
  addressLine1: "",
  phoneNo: "",
};

const initialState = {
  selectedAdresId: null,
  address: { ...emptyAddress },
  diffAddress: false,
  code: "",
};

const siparisSlice = createSlice({
  name: "siparisSlice",
  initialState,
  reducers: {
    updataSelectedAdresId: (state, action) => {
      state.selectedAdresId = action.payload;
    },
    updateAddress: (state, action) => {
      state.address = action.payload;
    },
    updateFarkliAdres: (state, action) => {
      state.diffAddress = action.payload;
    },
    resetAdress: (state) => {
      state.address = { ...emptyAddress };
    },
    resetCheckout: () => ({ ...initialState, address: { ...emptyAddress } }),
  },
});

export const {
  updateAddress,
  resetCheckout,
  resetAdress,
  updateFarkliAdres,
  updataSelectedAdresId,
} = siparisSlice.actions;

export default siparisSlice.reducer;
