
import api from "./apiService";

const BASE_URL = "/business-settings";

const businessSettingsService = {

  getActive: async () => {
    const response = await api.get(`${BASE_URL}/active`);
    return response.data;
  },

  create: async (data) => {
    const response = await api.post(BASE_URL, data);
    return response.data;
  },

  update: async (data) => {
    const response = await api.put(`${BASE_URL}/active`, data);
    return response.data;
  },

  uploadLogo: async (file) => {
    const formData = new FormData();
    formData.append("file", file);

    const response = await api.post(
      `${BASE_URL}/active/logo`,
      formData
    );

    return response.data;
  },

  deleteLogo: async () => {
    const response = await api.delete(
      `${BASE_URL}/active/logo`
    );

    return response.data;
  }
};

export default businessSettingsService;
