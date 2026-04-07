import request from "@/utils/request.js";

export const addTravelRouteService = (data) => {
    return request.post("/tTravelRoute/add", data);
};

export const queryTravelRoutePageService = (params) => {
    return request.get("/tTravelRoute/queryPage", { params });
};

export const queryMerchantTravelRoutePageService = (params) => {
    return request.get("/tTravelRoute/queryPageMerchant", { params });
};

export const deleteTravelRouteService = (routeId) => {
    return request.delete(`/tTravelRoute/delete/${routeId}`);
};

export const updateTravelRouteService = (data) => {
    return request.put("/tTravelRoute/update", data);
};

export const updateTravelRouteStatusService = (routeId, status) => {
    return request.put(`/tTravelRoute/updateStatus/${routeId}`, null, {
        params: { status }
    });
};

export const getTravelRouteDetailService = (routeId) => {
    return request.get(`/tTravelRoute/detail/${routeId}`);
};