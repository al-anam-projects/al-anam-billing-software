
import api from "./apiService";

const dashboardService = {
    getDashboard: async (startDate, endDate) => {
        const response = await api.get("/dashboard/overview", {
            params: {
                startDate,
                endDate,
            },
        });

        return response.data;
    },
};

export default dashboardService;
