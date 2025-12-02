import { useForm } from "react-hook-form";
import { yupResolver } from "@hookform/resolvers/yup";
import * as yup from "yup";
import api from "../api/client";
import { useAuthStore } from "../store/authStore";
import { useNavigate, Link as RouterLink } from "react-router-dom";
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Stack,
  Link
} from "@mui/material";
import toast from "react-hot-toast";
import LanguageToggle from "../components/LanguageToggle";
import { useTranslation } from "react-i18next";

const schema = yup.object({
  email: yup.string().email().required(),
  password: yup.string().min(6).required()
});

export default function Login() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const setTokens = useAuthStore((s) => s.setTokens);
  const setMfaToken = useAuthStore((s) => s.setMfaToken);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting }
  } = useForm({ resolver: yupResolver(schema) });

  const onSubmit = async (values) => {
    try {
      const { data } = await api.post("/api/auth/login", values);

      if (data.mfaRequired) {
        if (!data.mfaToken) {
          toast.error("MFA token tidak tersedia. Silakan coba lagi.");
          return;
        }
        setMfaToken(data.mfaToken);
        toast.success("Masukkan kode 2FA untuk menyelesaikan login.");
        navigate("/mfa-login");
        return;
      }

      let role = data.role ?? null;
      if (!role && data.accessToken) {
        try {
          role = JSON.parse(atob(data.accessToken.split(".")[1])).role ?? null;
        } catch {
          role = null;
        }
      }
      setTokens(data.accessToken, data.refreshToken, role);
      toast.success("Login success");
      navigate("/");
    } catch (err) {
      toast.error(err.response?.data?.message || err.message);
    }
  };

  return (
    <Box
      sx={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        bgcolor: "background.default",
        position: "relative"
      }}
    >
      <Box sx={{ position: "absolute", top: 16, right: 16 }}>
        <LanguageToggle size="small" />
      </Box>

      <Card sx={{ maxWidth: 420, width: "100%" }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            {t("auth.loginTitle")}
          </Typography>
          <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
            <Stack spacing={2}>
              <TextField
                label={t("auth.email")}
                fullWidth
                size="small"
                {...register("email")}
                error={!!errors.email}
                helperText={errors.email?.message}
              />
              <TextField
                label={t("auth.password")}
                type="password"
                fullWidth
                size="small"
                {...register("password")}
                error={!!errors.password}
                helperText={errors.password?.message}
              />
              <Button
                type="submit"
                variant="contained"
                disabled={isSubmitting}
              >
                {t("auth.loginButton")}
              </Button>

              <Typography variant="body2" color="text.secondary">
                {t("auth.registerTitle")}{" "}
                <Link component={RouterLink} to="/register">
                  {t("auth.registerButton")}
                </Link>
              </Typography>
            </Stack>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
}
