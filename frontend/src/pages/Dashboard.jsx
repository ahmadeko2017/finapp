import { useQuery } from "@tanstack/react-query";
import api from "../api/client";
import AppShell from "../layout/AppShell";
import { Card, CardContent, Typography, CircularProgress, Box } from "@mui/material";
import { useTranslation } from "react-i18next";

export default function Dashboard() {
  const { t } = useTranslation();
  const { data, isLoading, error } = useQuery({
    queryKey: ["wallet"],
    queryFn: async () => (await api.get("/api/wallet/me")).data
  });

  return (
    <AppShell>
      <Typography variant="h5" fontWeight={600} gutterBottom>
        {t("dashboard.title")}
      </Typography>

      {isLoading && (
        <Box sx={{ display: "flex", alignItems: "center", gap: 1 }}>
          <CircularProgress size={20} />
          <Typography variant="body2">{t("dashboard.loading")}</Typography>
        </Box>
      )}

      {error && <Typography color="error">{error.message}</Typography>}

      {data && (
        <Card sx={{ mt: 2 }}>
          <CardContent>
            <Typography variant="body2" color="text.secondary">
              {t("dashboard.balanceLabel")}
            </Typography>
            <Typography variant="h4" sx={{ mt: 1 }}>
              Rp {Number(data.balance).toLocaleString("id-ID")}
            </Typography>
          </CardContent>
        </Card>
      )}
    </AppShell>
  );
}
