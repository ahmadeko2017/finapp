import { useState } from "react";
import api from "../api/client";
import AppShell from "../layout/AppShell";
import { useQueryClient } from "@tanstack/react-query";
import toast from "react-hot-toast";
import {
  Card,
  CardContent,
  Typography,
  TextField,
  Button,
  Stack
} from "@mui/material";
import ConfirmDialog from "../components/dialogs/ConfirmDialog";

export default function Topup() {
  const [amount, setAmount] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const qc = useQueryClient();

  const parsedAmount = Number(amount) || 0;

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!parsedAmount || parsedAmount <= 0) {
      toast.error("Nominal harus lebih besar dari 0");
      return;
    }
    setConfirmOpen(true);
  };

  const doTopup = async () => {
    try {
      setSubmitting(true);
      await api.post("/api/transactions/topup", { amount: parsedAmount });
      setAmount("");
      toast.success("Top-up sukses");
      qc.invalidateQueries({ queryKey: ["wallet"] });
    } catch (err) {
      toast.error(err.response?.data?.message || err.message);
    } finally {
      setSubmitting(false);
      setConfirmOpen(false);
    }
  };

  return (
    <AppShell>
      <Card sx={{ maxWidth: 600 }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Top-up Saldo
          </Typography>
          <form onSubmit={handleSubmit}>
            <Stack
              direction={{ xs: "column", sm: "row" }}
              spacing={2}
              alignItems={{ xs: "stretch", sm: "center" }}
            >
              <TextField
                label="Nominal"
                type="number"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                fullWidth
                size="small"
                inputProps={{ min: 0 }}
              />
              <Button type="submit" disabled={submitting}>
                {submitting ? "Memproses..." : "Submit"}
              </Button>
            </Stack>
          </form>
        </CardContent>
      </Card>

      <ConfirmDialog
        open={confirmOpen}
        onClose={() => !submitting && setConfirmOpen(false)}
        onConfirm={doTopup}
        title="Konfirmasi Top-up"
        description={`Anda akan melakukan top-up sebesar ${parsedAmount.toLocaleString(
          "id-ID"
        )}. Lanjutkan?`}
        confirmText="Ya, top-up"
        cancelText="Batal"
        loading={submitting}
      />
    </AppShell>
  );
}
