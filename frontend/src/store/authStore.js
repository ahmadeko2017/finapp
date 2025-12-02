import { create } from "zustand";

const key = "finapp_auth";

const normalize = (raw) => {
  if (!raw) return null;
  if (raw.accessToken && typeof raw.accessToken === "object") {
    return {
      accessToken: raw.accessToken.accessToken ?? null,
      refreshToken: raw.accessToken.refreshToken ?? raw.refreshToken ?? null,
      role: raw.accessToken.role ?? raw.role ?? null
    };
  }
  return raw;
};

const load = () => {
  try {
    const raw = JSON.parse(localStorage.getItem(key) || "null");
    return normalize(raw);
  } catch {
    return null;
  }
};

export const useAuthStore = create((set) => ({
  accessToken: load()?.accessToken || null,
  refreshToken: load()?.refreshToken || null,
  role: load()?.role || null,
  mfaToken: null,

  setTokens: (accessToken, refreshToken, role) => {
    const payload = (typeof accessToken === "object" && accessToken !== null && accessToken.accessToken)
      ? {
          accessToken: accessToken.accessToken,
          refreshToken: accessToken.refreshToken ?? refreshToken ?? null,
          role: accessToken.role ?? role ?? null
        }
      : { accessToken, refreshToken, role };

    localStorage.setItem(key, JSON.stringify(payload));
    set({ ...payload, mfaToken: null });
  },

  setMfaToken: (mfaToken) => set({ mfaToken }),

  clear: () => {
    localStorage.removeItem(key);
    set({ accessToken: null, refreshToken: null, role: null, mfaToken: null });
  }
}));
