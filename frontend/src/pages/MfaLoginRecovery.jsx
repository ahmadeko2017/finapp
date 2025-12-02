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
  recoveryCode: z.string().min(8).max(64)
});

export default function MfaLoginRecovery() {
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
      const { data } = await api.post("/api/auth/mfa/login-recovery", {
        mfaToken,
        recoveryCode: values.recoveryCode
      });
      const role = JSON.parse(atob(data.accessToken.split(".")[1])).role;
      setTokens(data.accessToken, data.refreshToken, role);
      toast.success("Login menggunakan recovery code berhasil");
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
      <Card sx={{ maxWidth: 460, width: "100%" }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Login dengan Recovery Code
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            Masukkan salah satu recovery code yang belum pernah digunakan.
          </Typography>

          <Box component="form" onSubmit={handleSubmit(onSubmit)}>
            <Stack spacing={2}>
              <TextField
                label="Recovery code"
                placeholder="ABCD-EFGH-2345"
                fullWidth
                size="small"
                error={!!errors.recoveryCode}
                helperText={errors.recoveryCode?.message}
                {...register("recoveryCode")}
              />
              <Button type="submit" disabled={isSubmitting}>
                {isSubmitting ? "Processing..." : "Login"}
              </Button>
            </Stack>
          </Box>

          <Typography variant="body2" sx={{ mt: 2 }}>
            Punya akses Authenticator?{" "}
            <Link component={RouterLink} to="/mfa-login" underline="hover">
              Kembali ke login OTP
            </Link>
          </Typography>
        </CardContent>
      </Card>
    </Box>
  );
}
