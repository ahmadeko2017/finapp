import { useState } from "react";
import {
  AppBar,
  Toolbar,
  TextField,
  InputAdornment,
  IconButton,
  Stack,
  Avatar,
  Typography,
  Menu,
  MenuItem,
  Box,
  Tooltip,
  ButtonGroup,
  Button,
  useTheme,
  useMediaQuery
} from "@mui/material";
import {
  Search as SearchIcon,
  DarkMode,
  LightMode,
  Menu as MenuIcon,
  MenuOpen as MenuOpenIcon
} from "@mui/icons-material";
import { useAuthStore } from "../store/authStore";
import { useUiStore } from "../store/uiStore";
import { useQuery } from "@tanstack/react-query";
import api from "../api/client";
import toast from "react-hot-toast";
import { useTranslation } from "react-i18next";

export default function Navbar({ onMenuClick }) {
  const { clear } = useAuthStore();
  const {
    themeMode,
    toggleTheme,
    language,
    setLanguage,
    sidebarOpenDesktop,
    toggleSidebarDesktop
  } = useUiStore();
  const { t } = useTranslation();
  const [anchorEl, setAnchorEl] = useState(null);
  const [search, setSearch] = useState("");

  const theme = useTheme();
  const mdUp = useMediaQuery(theme.breakpoints.up("md"));

  const { data: profile } = useQuery({
    queryKey: ["me-navbar"],
    queryFn: async () => (await api.get("/api/auth/me")).data,
    staleTime: 5 * 60 * 1000
  });

  const menuOpen = Boolean(anchorEl);
  const displayName = profile?.name || "User";
  const displayEmail = profile?.email || "";
  const initials = displayName
    .split(" ")
    .map((p) => p[0])
    .join("")
    .substring(0, 2)
    .toUpperCase();

  const onLogout = async () => {
    try {
      await api.post("/api/auth/logout");
    } catch {
      // ignore error on logout
    } finally {
      clear();
      toast.success(t("navbar.logout"));
    }
  };

  const onSearchSubmit = (e) => {
    e.preventDefault();
    if (!search.trim()) return;
    // Placeholder: integrasi dengan global search/route detail
    toast(`Search: ${search}`);
  };

  const handleAvatarClick = (event) => setAnchorEl(event.currentTarget);
  const handleCloseMenu = () => setAnchorEl(null);
  const handleLanguageChange = (lang) => setLanguage(lang);
  const isDark = themeMode === "dark";

  const sidebarToggleIcon = sidebarOpenDesktop ? <MenuOpenIcon /> : <MenuIcon />;
  const sidebarToggleTooltip = sidebarOpenDesktop ? "Collapse sidebar" : "Expand sidebar";

  // Left bar: sidebar toggle
  const renderLeftBar = () => (
    <Tooltip title={mdUp ? sidebarToggleTooltip : "Open menu"}>
      <IconButton
        edge="start"
        onClick={mdUp ? toggleSidebarDesktop : onMenuClick}
        sx={{ mr: 1 }}
      >
        {mdUp ? sidebarToggleIcon : <MenuIcon />}
      </IconButton>
    </Tooltip>
  );

  // Mid bar: search
  const renderMidBar = () => (
    <Box
      component="form"
      onSubmit={onSearchSubmit}
      sx={{ flexGrow: 1, maxWidth: 640 }}
    >
      <TextField
        fullWidth
        size="small"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        placeholder={t("navbar.searchPlaceholder")}
        InputProps={{
          startAdornment: (
            <InputAdornment position="start">
              <SearchIcon fontSize="small" />
            </InputAdornment>
          )
        }}
      />
    </Box>
  );

  // Right bar: language, theme, profile
  const renderRightBar = () => (
    <Stack
      direction="row"
      spacing={1}
      alignItems="center"
      sx={{ ml: 1 }}
    >
      <ButtonGroup
        variant="outlined"
        size="small"
        sx={{ "& .MuiButton-root": { minWidth: 40, fontSize: 12 } }}
      >
        <Button
          onClick={() => handleLanguageChange("id")}
          variant={language === "id" ? "contained" : "outlined"}
        >
          {t("language.id")}
        </Button>
        <Button
          onClick={() => handleLanguageChange("en")}
          variant={language === "en" ? "contained" : "outlined"}
        >
          {t("language.en")}
        </Button>
      </ButtonGroup>

      <Tooltip title={isDark ? "Switch to light mode" : "Switch to dark mode"}>
        <IconButton onClick={toggleTheme} size="small">
          {isDark ? <LightMode fontSize="small" /> : <DarkMode fontSize="small" />}
        </IconButton>
      </Tooltip>

      {/* Desktop: nama + email + avatar */}
      {mdUp && (
        <Stack direction="row" spacing={1} alignItems="center">
          <Box sx={{ textAlign: "right" }}>
            <Typography variant="body2" fontWeight={600}>
              {displayName}
            </Typography>
            {displayEmail && (
              <Typography variant="caption" color="text.secondary">
                {displayEmail}
              </Typography>
            )}
          </Box>
          <IconButton onClick={handleAvatarClick} size="small">
            <Avatar sx={{ width: 32, height: 32 }}>
              {initials}
            </Avatar>
          </IconButton>
        </Stack>
      )}

      {/* Mobile: hanya avatar, tanpa teks inline */}
      {!mdUp && (
        <IconButton onClick={handleAvatarClick} size="small">
          <Avatar sx={{ width: 32, height: 32 }}>
            {initials}
          </Avatar>
        </IconButton>
      )}
    </Stack>
  );

  return (
    <AppBar
      position="static"
      color="transparent"
      elevation={0}
      sx={{
        borderBottom: (theme) => `1px solid ${theme.palette.divider}`,
        bgcolor: "background.default"
      }}
    >
      <Toolbar
        sx={{
          minHeight: 72,
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          gap: 2
        }}
      >
        {/* Left bar: sidebar toggle */}
        {renderLeftBar()}

        {/* Mid bar: search, mengambil ruang tengah */}
        {renderMidBar()}

        {/* Right bar: language, theme, profile */}
        {renderRightBar()}

        {/* Menu profil (dipakai desktop & mobile) */}
        <Menu
          anchorEl={anchorEl}
          open={menuOpen}
          onClose={handleCloseMenu}
          anchorOrigin={{ vertical: "bottom", horizontal: "right" }}
          transformOrigin={{ vertical: "top", horizontal: "right" }}
        >
          <MenuItem disabled>
            <Box sx={{ display: "flex", flexDirection: "column" }}>
              <Typography variant="body2">{displayName}</Typography>
              {displayEmail && (
                <Typography variant="caption" color="text.secondary">
                  {displayEmail}
                </Typography>
              )}
            </Box>
          </MenuItem>
          <MenuItem onClick={onLogout}>{t("navbar.logout")}</MenuItem>
        </Menu>
      </Toolbar>
    </AppBar>
  );
}
