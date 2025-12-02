import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Box
} from "@mui/material";
import LoadingState from "./feedback/LoadingState";
import EmptyState from "./feedback/EmptyState";
import ErrorState from "./feedback/ErrorState";

export default function TransactionTable({ data, isLoading, error, onRetry }) {
  if (isLoading) {
    return <LoadingState />;
  }

  if (error) {
    const message =
      error.response?.data?.message || error.message || "Gagal memuat transaksi.";
    return <ErrorState message={message} onRetry={onRetry} />;
  }

  if (!data?.content?.length) {
    return (
      <EmptyState
        title="Belum ada transaksi."
        description="Transaksi Anda akan muncul di sini setelah melakukan top-up atau transfer."
      />
    );
  }

  return (
    <Box sx={{ width: "100%", overflowX: "auto" }}>
      <Table size="small">
        <TableHead>
          <TableRow>
            <TableCell>Tanggal</TableCell>
            <TableCell align="center">Tipe</TableCell>
            <TableCell align="right">Jumlah</TableCell>
            <TableCell align="right">Saldo Setelah</TableCell>
            <TableCell align="right">Counterparty</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {data.content.map((t) => (
            <TableRow key={t.id}>
              <TableCell>
                {t.createdAt
                  ? new Date(t.createdAt).toLocaleString()
                  : "-"}
              </TableCell>
              <TableCell align="center">{t.type}</TableCell>
              <TableCell align="right">{t.amount}</TableCell>
              <TableCell align="right">{t.balanceAfter}</TableCell>
              <TableCell align="right">{t.counterpartyId ?? "-"}</TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </Box>
  );
}
