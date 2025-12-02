import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import api from "../api/client";
import AppShell from "../layout/AppShell";
import TransactionTable from "../components/TransactionTable";
import {
  Card,
  CardContent,
  Typography,
  TextField,
  MenuItem,
  Button,
  Stack,
  Box
} from "@mui/material";
import { useTranslation } from "react-i18next";

export default function Transactions() {
  const { t } = useTranslation();
  const [page, setPage] = useState(0);
  const [type, setType] = useState("");
  const [from, setFrom] = useState("");
  const [to, setTo] = useState("");

  const { data, isLoading, error } = useQuery({
    queryKey: ["trx", page, type, from, to],
    queryFn: async () => {
      const params = { page, size: 10 };
      if (type) params.type = type;
      if (from) params.fromDate = from;
      if (to) params.toDate = to;
      return (await api.get("/api/transactions", { params })).data;
    }
  });

  return (
    <AppShell>
      <Typography variant="h6" gutterBottom>
        {t("transactions.title")}
      </Typography>

      <Card sx={{ mb: 2 }}>
        <CardContent>
          <Stack spacing={2} direction={{ xs: "column", md: "row" }} alignItems="center">
            <TextField
              select
              label={t("transactions.typeLabel")}
              size="small"
              sx={{ minWidth: 160 }}
              value={type}
              onChange={(e) => {
                setPage(0);
                setType(e.target.value);
              }}
            >
              <MenuItem value="">{t("transactions.typeAll")}</MenuItem>
              <MenuItem value="TOPUP">{t("transactions.typeTopup")}</MenuItem>
              <MenuItem value="TRANSFER_OUT">{t("transactions.typeOut")}</MenuItem>
              <MenuItem value="TRANSFER_IN">{t("transactions.typeIn")}</MenuItem>
            </TextField>

            <TextField
              label={t("transactions.fromDate")}
              type="date"
              size="small"
              InputLabelProps={{ shrink: true }}
              value={from}
              onChange={(e) => {
                setPage(0);
                setFrom(e.target.value);
              }}
            />
            <TextField
              label={t("transactions.toDate")}
              type="date"
              size="small"
              InputLabelProps={{ shrink: true }}
              value={to}
              onChange={(e) => {
                setPage(0);
                setTo(e.target.value);
              }}
            />
          </Stack>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <TransactionTable data={data} isLoading={isLoading} error={error} />
          <Box sx={{ mt: 2, display: "flex", justifyContent: "space-between" }}>
            <Button
              size="small"
              disabled={page === 0}
              onClick={() => setPage((p) => Math.max(0, p - 1))}
            >
              Prev
            </Button>
            <Typography variant="body2" color="text.secondary">
              {t("transactions.page")} {page + 1}
            </Typography>
            <Button size="small" disabled={data?.last} onClick={() => setPage((p) => p + 1)}>
              Next
            </Button>
          </Box>
        </CardContent>
      </Card>
    </AppShell>
  );
}
