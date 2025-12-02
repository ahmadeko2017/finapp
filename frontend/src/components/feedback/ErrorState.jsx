import { Box, Typography, Button } from "@mui/material";
import ErrorOutlineIcon from "@mui/icons-material/ErrorOutline";

export default function ErrorState({
  message = "Terjadi kesalahan saat memuat data.",
  onRetry
}) {
  return (
    <Box
      sx={{
        p: 3,
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        justifyContent: "center",
        textAlign: "center",
        gap: 1.5
      }}
    >
      <ErrorOutlineIcon color="error" />
      <Typography variant="body2" color="error">
        {message}
      </Typography>
      {onRetry && (
        <Button size="small" onClick={onRetry}>
          Coba lagi
        </Button>
      )}
    </Box>
  );
}
