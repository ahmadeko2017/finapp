import { create } from "zustand";

const key = "finapp_ui";

const load = () => {
  try {
    return JSON.parse(localStorage.getItem(key) || "null");
  } catch {
    return null;
  }
};

export const useUiStore = create((set) => {
  const initial = load() || {};
  return {
    themeMode: initial.themeMode || "dark",
    language: initial.language || "id",
    sidebarOpenDesktop:
      typeof initial.sidebarOpenDesktop === "boolean" ? initial.sidebarOpenDesktop : true,

    setThemeMode: (mode) => {
      set((state) => {
        const next = { ...state, themeMode: mode };
        localStorage.setItem(
          key,
          JSON.stringify({
            themeMode: next.themeMode,
            language: next.language,
            sidebarOpenDesktop: next.sidebarOpenDesktop
          })
        );
        return next;
      });
    },

    toggleTheme: () => {
      set((state) => {
        const mode = state.themeMode === "dark" ? "light" : "dark";
        const next = { ...state, themeMode: mode };
        localStorage.setItem(
          key,
          JSON.stringify({
            themeMode: next.themeMode,
            language: next.language,
            sidebarOpenDesktop: next.sidebarOpenDesktop
          })
        );
        return next;
      });
    },

    setLanguage: (lang) => {
      set((state) => {
        const next = { ...state, language: lang };
        localStorage.setItem(
          key,
          JSON.stringify({
            themeMode: next.themeMode,
            language: next.language,
            sidebarOpenDesktop: next.sidebarOpenDesktop
          })
        );
        return next;
      });
    },

    setSidebarOpenDesktop: (open) => {
      set((state) => {
        const next = { ...state, sidebarOpenDesktop: open };
        localStorage.setItem(
          key,
          JSON.stringify({
            themeMode: next.themeMode,
            language: next.language,
            sidebarOpenDesktop: next.sidebarOpenDesktop
          })
        );
        return next;
      });
    },

    toggleSidebarDesktop: () => {
      set((state) => {
        const next = { ...state, sidebarOpenDesktop: !state.sidebarOpenDesktop };
        localStorage.setItem(
          key,
          JSON.stringify({
            themeMode: next.themeMode,
            language: next.language,
            sidebarOpenDesktop: next.sidebarOpenDesktop
          })
        );
        return next;
      });
    }
  };
});
