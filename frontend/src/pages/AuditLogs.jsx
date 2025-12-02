import { useQuery } from "@tanstack/react-query";
import api from "../api/client";
import AppShell from "../layout/AppShell";
import {
  Card,
  CardContent,
  Typography,
  CircularProgress,
  Stack,
  Chip,
  Box
} from "@mui/material";

export default function AuditLogs() {
  const { data, isLoading, error } = useQuery({
    queryKey: ["audit"],
    queryFn: async () =>
      (await api.get("/api/audit", { params: { page: 0, size: 100 } })).data
  });

  return (
    <AppShell>
      <Typography variant="h6" gutterBottom>
        Audit Logs
      </Typography>

      {isLoading && (
        <Box sx={{ display: "flex", alignItems: "center", gap: 1 }}>
          <CircularProgress size={20} />
          <Typography variant="body2">Memuat audit log...</Typography>
        </Box>
      )}

      {error && (
        <Typography color="error">
          {error.message}
        </Typography>
      )}

      {data && (
        <Stack spacing={2} sx={{ mt: 2 }}>
          {data.content?.map((a) => (
            <Card key={a.id}>
              <CardContent>
                <Stack
                  direction="row"
                  justifyContent="space-between"
                  alignItems="center"
                  spacing={2}
                >
                  <Typography variant="body2" color="text.secondary">
                    {new Date(a.createdAt).toLocaleString()}
                  </Typography>
                  <Chip label={a.action} size="small" color="secondary" />
                </Stack>
                <Typography variant="body2" sx={{ mt: 1 }}>
                  actorId: {a.actor?.id} &nbsp; | &nbsp; targetId: {a.targetId ?? "-"}
                </Typography>
                {a.metadataJson && (
                  <Box
                    component="pre"
                    sx={{
                      mt: 1,
                      p: 1.5,
                      fontSize: 12,
                      bgcolor: "rgba(15,23,42,0.9)",
                      borderRadius: 1,
                      overflowX: "auto"
                    }}
                  >
                    {a.metadataJson}
                  </Box>
                )}
              </CardContent>
            </Card>
          ))}
        </Stack>
      )}
    </AppShell>
  );
}
