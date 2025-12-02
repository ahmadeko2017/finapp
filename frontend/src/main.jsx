import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from "react-hot-toast";
import { ThemeProvider, CssBaseline } from "@mui/material";
import App from "./App.jsx";
import getTheme from "./theme.js";
import "./index.css";
import { useUiStore } from "./store/uiStore.js";
import i18n from "./i18n.js";

const qc = new QueryClient();

function RootThemeProvider({ children }) {
  const mode = useUiStore((s) => s.themeMode);
  const language = useUiStore((s) => s.language);
  const theme = React.useMemo(() => getTheme(mode), [mode]);

  React.useEffect(() => {
    i18n.changeLanguage(language);
  }, [language]);

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      {children}
    </ThemeProvider>
  );
}

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode>
    <QueryClientProvider client={qc}>
      <BrowserRouter>
        <RootThemeProvider>
          <App />
          <Toaster position="top-right" />
        </RootThemeProvider>
      </BrowserRouter>
    </QueryClientProvider>
  </React.StrictMode>
);
