import { createTheme } from "@mui/material/styles";

const base = (mode = "dark") =>
  createTheme({
    palette: {
      mode,
      primary: {
        main: "#16a34a"
      },
      secondary: {
        main: "#0ea5e9"
      },
      background: mode === "dark"
        ? {
            default: "#020617",
            paper: "#020617"
          }
        : {
            default: "#f3f4f6",
            paper: "#ffffff"
          }
    },
    shape: {
      borderRadius: 12
    },
    typography: {
      fontFamily: [
        "Inter",
        "system-ui",
        "-apple-system",
        "BlinkMacSystemFont",
        "Segoe UI",
        "sans-serif"
      ].join(",")
    },
    components: {
      MuiButton: {
        defaultProps: {
          variant: "contained"
        }
      },
      MuiCard: {
        styleOverrides: {
          root: {
            borderRadius: 16
          }
        }
      }
    }
  });

export default base;
