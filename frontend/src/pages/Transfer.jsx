import { useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import api from "../api/client";
import AppShell from "../layout/AppShell";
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

export default function Transfer() {
  const [toUserId, setToUserId] = useState("");
  const [amount, setAmount] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const qc = useQueryClient();

  const parsedAmount = Number(amount) || 0;
  const parsedToUserId = Number(toUserId) || 0;

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!parsedToUserId || parsedToUserId <= 0) {
      toast.error("User ID tujuan tidak valid");
      return;
    }
    if (!parsedAmount || parsedAmount <= 0) {
      toast.error("Nominal harus lebih besar dari 0");
      return;
    }
    setConfirmOpen(true);
  };

  const doTransfer = async () => {
    try {
      setSubmitting(true);
      await api.post("/api/transactions/transfer", {
        toUserId: parsedToUserId,
        amount: parsedAmount
      });
      toast.success("Transfer sukses");
      setAmount("");
      setToUserId("");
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
            Transfer Antar Pengguna
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Masukkan ID user tujuan dan nominal yang akan dikirim.
          </Typography>
          <form onSubmit={handleSubmit}>
            <Stack spacing={2}>
              <TextField
                label="User ID Tujuan"
                type="number"
                value={toUserId}
                onChange={(e) => setToUserId(e.target.value)}
                size="small"
              />
              <TextField
                label="Nominal"
                type="number"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                size="small"
                inputProps={{ min: 0 }}
              />
              <Button
                type="submit"
                sx={{ alignSelf: "flex-start" }}
                disabled={submitting}
              >
                {submitting ? "Memproses..." : "Kirim"}
              </Button>
            </Stack>
          </form>
        </CardContent>
      </Card>

      <ConfirmDialog
        open={confirmOpen}
        onClose={() => !submitting && setConfirmOpen(false)}
        onConfirm={doTransfer}
        title="Konfirmasi Transfer"
        description={`Anda akan mengirim ${parsedAmount.toLocaleString(
          "id-ID"
        )} ke user ID ${parsedToUserId}. Pastikan data sudah benar.`}
        confirmText="Ya, kirim"
        cancelText="Batal"
        loading={submitting}
      />
    </AppShell>
  );
}
