import api from "../api/client";
import { useAuthStore } from "../store/authStore";
import { useNavigate, Link as RouterLink } from "react-router-dom";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import toast from "react-hot-toast";
import {
  Box,
  Card,
  CardContent,
  TextField,
  Typography,
  Button,
  Stack,
  Link
} from "@mui/material";

const schema = z.object({
  code: z.string().regex(/^\d{6}$/, "OTP harus 6 digit")
});

export default function MfaLogin() {
  const mfaToken = useAuthStore((s) => s.mfaToken);
  const setTokens = useAuthStore((s) => s.setTokens);
  const nav = useNavigate();

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm({
    resolver: zodResolver(schema)
  });

  const onSubmit = async (values) => {
    try {
      if (!mfaToken) {
        toast.error("MFA token tidak ditemukan. Silakan login ulang.");
        nav("/login");
        return;
      }
      const { data } = await api.post("/api/auth/mfa/login", { mfaToken, code: values.code });
      const role = JSON.parse(atob(data.accessToken.split(".")[1])).role;
      setTokens(data.accessToken, data.refreshToken, role);
      toast.success("Verifikasi OTP berhasil");
      nav("/");
    } catch (e) {
      toast.error(e.response?.data?.message || e.message);
    }
  };

  return (
    <Box
      sx={{
        minHeight: "100vh",
        bgcolor: "background.default",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        p: 2
      }}
    >
      <Card sx={{ maxWidth: 420, width: "100%" }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Verifikasi OTP
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Masukkan kode 6 digit dari aplikasi Authenticator.
          </Typography>

          <Box component="form" onSubmit={handleSubmit(onSubmit)}>
            <Stack spacing={2}>
              <TextField
                label="OTP"
                placeholder="123456"
                inputProps={{ maxLength: 6, style: { textAlign: "center", letterSpacing: "0.3em" } }}
                error={!!errors.code}
                helperText={errors.code?.message}
                {...register("code")}
              />
              <Button type="submit" disabled={isSubmitting}>
                {isSubmitting ? "Processing..." : "Verify"}
              </Button>
            </Stack>
          </Box>

          <Typography variant="body2" sx={{ mt: 2 }}>
            Tidak bisa akses Authenticator?{" "}
            <Link component={RouterLink} to="/mfa-login-recovery" underline="hover">
              Gunakan recovery code
            </Link>
          </Typography>
        </CardContent>
      </Card>
    </Box>
  );
}
