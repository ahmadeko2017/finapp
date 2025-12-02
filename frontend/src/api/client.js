import axios from "axios";
import { useAuthStore } from "../store/authStore";
import { logger } from "../utils/logger";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL
});

// REQUEST INTERCEPTOR
api.interceptors.request.use(
  (config) => {
    const token = useAuthStore.getState().accessToken;
    if (token) {
      config.headers = config.headers ?? {};
      config.headers.Authorization = `Bearer ${token}`;
    }

    // Logging request (debug level)
    logger.debug("HTTP request", {
      method: config.method,
      url: config.url,
      baseURL: config.baseURL
    });

    return config;
  },
  (error) => {
    // Error saat men-setup request (jarang, tapi penting dicatat)
    logger.error("HTTP request setup error", {
      message: error.message,
      stack: error.stack
    });
    return Promise.reject(error);
  }
);

// RESPONSE INTERCEPTOR
api.interceptors.response.use(
  (response) => {
    const requestId =
      response.headers?.["x-request-id"] ||
      response.headers?.["x-correlation-id"];

    // Logging response (debug level)
    logger.debug("HTTP response", {
      url: response.config?.url,
      method: response.config?.method,
      status: response.status,
      requestId
    });

    return response;
  },
  async (err) => {
    const status = err.response?.status;
    const original = err.config || {};
    const isAuthRequest = original.url?.includes("/api/auth");
    const isRefreshRequest = original.url?.includes("/api/auth/refresh");
    const logoutAndRedirect = () => {
      useAuthStore.getState().clear();
      window.location.replace("/login");
    };

    // Hard fallback: if any request returns 401, force logout and redirect
    if (status === 401) {
      // allow login/register 401 to just bubble; they don't use token anyway
      if (!isAuthRequest || isRefreshRequest) {
        logoutAndRedirect();
        return Promise.reject(err);
      }
    }

    const requestId =
      err.response?.headers?.["x-request-id"] ||
      err.response?.headers?.["x-correlation-id"];

    // Log error sebelum mekanisme refresh token
    logger.error("HTTP error", {
      url: original.url,
      method: original.method,
      status,
      requestId,
      response: err.response?.data
    });

    // Mekanisme refresh token tetap seperti sebelumnya
    if (status === 401 && !original._retry && !isAuthRequest) {
      original._retry = true;
      const state = useAuthStore.getState();
      const refreshToken = state.refreshToken;
      const currentRole = state.role;

      if (refreshToken) {
        try {
          logger.info("Attempting token refresh", { requestId });

          const { data } = await api.post("/api/auth/refresh", {
            refreshToken
          });

          state.setTokens(data.accessToken, data.refreshToken, currentRole);

          original.headers = original.headers ?? {};
          original.headers.Authorization = `Bearer ${data.accessToken}`;

          logger.info("Token refresh success", { requestId });

          return api(original);
        } catch (refreshErr) {
          const refreshStatus = refreshErr.response?.status;
          const refreshRequestId =
            refreshErr.response?.headers?.["x-request-id"] ||
            refreshErr.response?.headers?.["x-correlation-id"];

          logger.error("Token refresh failed", {
            status: refreshStatus,
            requestId: refreshRequestId,
            response: refreshErr.response?.data
          });

          logoutAndRedirect();
          return Promise.reject(refreshErr);
        }
      }
      // Tidak ada refresh token, langsung logout
      logoutAndRedirect();
    } else if (status === 401 && isRefreshRequest) {
      logoutAndRedirect();
    }

    return Promise.reject(err);
  }
);

export default api;
