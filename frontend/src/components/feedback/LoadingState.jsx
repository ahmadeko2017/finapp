import { Box, CircularProgress, Typography } from "@mui/material";

export default function LoadingState({
  message = "Memuat data...",
  compact = false
}) {
  return (
    <Box
      sx={{
        p: compact ? 1 : 2,
        display: "flex",
        alignItems: "center",
        gap: 1
      }}
    >
      <CircularProgress size={compact ? 16 : 20} />
      <Typography variant="body2" color="text.secondary">
        {message}
      </Typography>
    </Box>
  );
}
