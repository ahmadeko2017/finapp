import { useState } from "react";
import { Container, Box, useTheme, useMediaQuery } from "@mui/material";
import Navbar from "../components/Navbar";
import NotificationListener from "../components/NotificationListener";
import Sidebar, { drawerWidth, collapsedWidth } from "../components/Sidebar";
import { useUiStore } from "../store/uiStore";

export default function AppShell({ children }) {
  const theme = useTheme();
  const mdUp = useMediaQuery(theme.breakpoints.up("md"));
  const [mobileOpen, setMobileOpen] = useState(false);
  const sidebarOpenDesktop = useUiStore((s) => s.sidebarOpenDesktop);

  const handleOpenMobileMenu = () => setMobileOpen(true);
  const handleCloseMobileMenu = () => setMobileOpen(false);

  const sidebarWidth = mdUp
    ? sidebarOpenDesktop
      ? drawerWidth
      : collapsedWidth
    : 0;

  return (
    <Box
      sx={{
        display: "flex",
        minHeight: "100vh",
        bgcolor: "background.default"
      }}
    >
      {/* Sidebar desktop (permanent, collapsible) */}
      {mdUp && <Sidebar collapsed={!sidebarOpenDesktop} />}

      {/* Sidebar mobile (temporary overlay) */}
      {!mdUp && (
        <Sidebar
          variant="temporary"
          open={mobileOpen}
          onClose={handleCloseMobileMenu}
        />
      )}

      {/* Main content area */}
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          ml: mdUp ? 0 : 0,
          display: "flex",
          flexDirection: "column"
        }}
      >
        <Navbar onMenuClick={handleOpenMobileMenu} />
        <NotificationListener />
        <Container maxWidth="lg" sx={{ py: 3, flexGrow: 1 }}>
          {children}
        </Container>
      </Box>
    </Box>
  );
}
