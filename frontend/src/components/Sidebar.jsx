import {
  Drawer,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Typography,
  Box,
  Divider,
  Tooltip
} from "@mui/material";
import {
  Dashboard as DashboardIcon,
  AccountBalanceWallet as WalletIcon,
  Send as SendIcon,
  ListAlt as ListAltIcon,
  Security as SecurityIcon,
  AdminPanelSettings as AdminIcon
} from "@mui/icons-material";
import { Link as RouterLink, useLocation } from "react-router-dom";
import { useAuthStore } from "../store/authStore";
import { useTranslation } from "react-i18next";

const drawerWidth = 220;
const collapsedWidth = 72;

function NavItem({ to, icon, label, collapsed }) {
  const location = useLocation();
  const selected = location.pathname === to;

  const content = (
    <ListItemButton
      component={RouterLink}
      to={to}
      selected={selected}
      sx={{ borderRadius: 2, mb: 0.5, mx: 1, justifyContent: collapsed ? "center" : "flex-start" }}
    >
      <ListItemIcon
        sx={{
          minWidth: collapsed ? "auto" : 32,
          mr: collapsed ? 0 : 1,
          justifyContent: "center"
        }}
      >
        {icon}
      </ListItemIcon>
      {!collapsed && <ListItemText primary={label} />}
    </ListItemButton>
  );

  if (collapsed) {
    return <Tooltip title={label}>{content}</Tooltip>;
  }
  return content;
}

export default function Sidebar({
  variant = "permanent",
  open,
  onClose,
  collapsed = false
}) {
  const { role } = useAuthStore();
  const { t } = useTranslation();
  const rbacEnabled = import.meta.env.VITE_RBAC_ENABLED === "true";
  const enableAudit = import.meta.env.VITE_ENABLE_AUDIT_LOG_PANEL === "true";

  const canSeeAdmin = !rbacEnabled || role === "ADMIN";
  const canSeeAudit = enableAudit && (!rbacEnabled || role === "ADMIN" || role === "AUDITOR");

  const width = collapsed ? collapsedWidth : drawerWidth;

  return (
    <Drawer
      variant={variant}
      open={variant === "temporary" ? open : undefined}
      onClose={variant === "temporary" ? onClose : undefined}
      ModalProps={{ keepMounted: true }}
      sx={{
        width,
        flexShrink: 0,
        "& .MuiDrawer-paper": {
          width,
          boxSizing: "border-box",
          borderRight: (theme) => `1px solid ${theme.palette.divider}`,
          bgcolor: "background.paper",
          overflowX: "hidden"
        }
      }}
    >
      <Toolbar sx={{ px: collapsed ? 1 : 2, justifyContent: collapsed ? "center" : "flex-start" }}>
        {collapsed ? (
          <Typography variant="h6" fontWeight={700}>
            {t("app.name").charAt(0)}
          </Typography>
        ) : (
          <Box>
            <Typography variant="h6" fontWeight={700}>
              {t("app.name")}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {t("app.subtitle")}
            </Typography>
          </Box>
        )}
      </Toolbar>
      <Divider />
      <Box sx={{ mt: 1 }}>
        <List dense>
          <NavItem
            to="/"
            icon={<DashboardIcon fontSize="small" />}
            label={t("nav.dashboard")}
            collapsed={collapsed}
          />
          <NavItem
            to="/topup"
            icon={<WalletIcon fontSize="small" />}
            label={t("nav.topup")}
            collapsed={collapsed}
          />
          <NavItem
            to="/transfer"
            icon={<SendIcon fontSize="small" />}
            label={t("nav.transfer")}
            collapsed={collapsed}
          />
          <NavItem
            to="/transactions"
            icon={<ListAltIcon fontSize="small" />}
            label={t("nav.transactions")}
            collapsed={collapsed}
          />
          <NavItem
            to="/mfa"
            icon={<SecurityIcon fontSize="small" />}
            label={t("nav.mfa")}
            collapsed={collapsed}
          />
          {canSeeAdmin && (
            <NavItem
              to="/admin/users"
              icon={<AdminIcon fontSize="small" />}
              label={t("nav.admin")}
              collapsed={collapsed}
            />
          )}
          {canSeeAudit && (
            <NavItem
              to="/audit"
              icon={<ListAltIcon fontSize="small" />}
              label={t("nav.audit")}
              collapsed={collapsed}
            />
          )}
        </List>
      </Box>
    </Drawer>
  );
}

export { drawerWidth, collapsedWidth };
