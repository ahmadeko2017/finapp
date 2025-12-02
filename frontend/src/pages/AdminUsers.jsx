import { useQuery } from "@tanstack/react-query";
import api from "../api/client";
import AppShell from "../layout/AppShell";
import {
  Card,
  CardContent,
  Typography,
  Table,
  TableHead,
  TableRow,
  TableCell,
  TableBody,
  Select,
  MenuItem,
  Box
} from "@mui/material";
import toast from "react-hot-toast";
import LoadingState from "../components/feedback/LoadingState";
import EmptyState from "../components/feedback/EmptyState";
import ErrorState from "../components/feedback/ErrorState";
import { useState } from "react";
import ConfirmDialog from "../components/dialogs/ConfirmDialog";

export default function AdminUsers() {
  const [confirm, setConfirm] = useState({
    open: false,
    title: "",
    description: "",
    loading: false,
    action: null
  });

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ["admin-users"],
    queryFn: async () =>
      (await api.get("/api/admin/users", { params: { page: 0, size: 50 } })).data
  });

  const runWithConfirm = (title, description, action) => {
    setConfirm({
      open: true,
      title,
      description,
      loading: false,
      action
    });
  };

  const handleConfirm = async () => {
    if (!confirm.action) {
      setConfirm((c) => ({ ...c, open: false }));
      return;
    }
    try {
      setConfirm((c) => ({ ...c, loading: true }));
      await confirm.action();
      setConfirm((c) => ({ ...c, open: false, loading: false }));
      refetch();
    } catch (e) {
      toast.error(e.response?.data?.message || e.message);
      setConfirm((c) => ({ ...c, loading: false }));
    }
  };

  const changeRole = (id, role) => {
    runWithConfirm(
      "Ubah Role Pengguna",
      `Anda akan mengubah role user ${id} menjadi ${role}. Lanjutkan?`,
      async () => {
        await api.put(`/api/admin/users/${id}/role`, { role });
        toast.success("Role berhasil diupdate");
      }
    );
  };

  const changeStatus = (id, status) => {
    const isSuspend = status === "SUSPENDED";
    runWithConfirm(
      isSuspend ? "Suspend Pengguna" : "Aktifkan Pengguna",
      isSuspend
        ? `Anda akan menonaktifkan (suspend) user ${id}. User tidak dapat melakukan transaksi sampai diaktifkan kembali.`
        : `Anda akan mengaktifkan kembali user ${id}.`,
      async () => {
        await api.put(`/api/admin/users/${id}/status`, { status });
        toast.success("Status berhasil diupdate");
      }
    );
  };

  const hasData = data?.content && data.content.length > 0;

  return (
    <AppShell>
      <Typography variant="h6" gutterBottom>
        Manajemen Pengguna
      </Typography>

      <Card>
        <CardContent>
          {isLoading && <LoadingState message="Memuat data pengguna..." />}

          {error && !isLoading && (
            <ErrorState
              message={error.response?.data?.message || error.message}
              onRetry={refetch}
            />
          )}

          {!isLoading && !error && !hasData && (
            <EmptyState
              title="Belum ada pengguna."
              description="Data pengguna akan muncul di sini setelah ada user terdaftar."
            />
          )}

          {!isLoading && !error && hasData && (
            <Box sx={{ width: "100%", overflowX: "auto" }}>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>ID</TableCell>
                    <TableCell>Nama</TableCell>
                    <TableCell>Email</TableCell>
                    <TableCell>Role</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Created At</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {data.content?.map((u) => (
                    <TableRow key={u.id}>
                      <TableCell>{u.id}</TableCell>
                      <TableCell>{u.name}</TableCell>
                      <TableCell>{u.email}</TableCell>
                      <TableCell>
                        <Select
                          size="small"
                          value={u.role}
                          onChange={(e) => changeRole(u.id, e.target.value)}
                          sx={{ minWidth: 120 }}
                        >
                          <MenuItem value="USER">USER</MenuItem>
                          <MenuItem value="ADMIN">ADMIN</MenuItem>
                          <MenuItem value="AUDITOR">AUDITOR</MenuItem>
                        </Select>
                      </TableCell>
                      <TableCell>
                        <Select
                          size="small"
                          value={u.status}
                          onChange={(e) => changeStatus(u.id, e.target.value)}
                          sx={{ minWidth: 130 }}
                        >
                          <MenuItem value="ACTIVE">ACTIVE</MenuItem>
                          <MenuItem value="SUSPENDED">SUSPENDED</MenuItem>
                        </Select>
                      </TableCell>
                      <TableCell>
                        {u.createdAt
                          ? new Date(u.createdAt).toLocaleString()
                          : "-"}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </Box>
          )}
        </CardContent>
      </Card>

      <ConfirmDialog
        open={confirm.open}
        title={confirm.title}
        description={confirm.description}
        onClose={() => !confirm.loading && setConfirm((c) => ({ ...c, open: false }))}
        onConfirm={handleConfirm}
        confirmText="Lanjutkan"
        cancelText="Batal"
        loading={confirm.loading}
      />
    </AppShell>
  );
}
